package com.osmanjan.idphoto.repo

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.provider.MediaStore
import com.osmanjan.idphoto.model.IdSpec
import com.osmanjan.idphoto.model.MixedEntry
import com.osmanjan.idphoto.model.PaperSize
import com.osmanjan.idphoto.model.PhotoPaper
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** 混搭记录里的单个规格条目（存规格 key 与张数，展示时按当前语言拼句）。 */
data class RecordEntry(val specKey: String, val count: Int)

/**
 * 一条已导出的排版记录。只存原始参数（规格 key / 条目 / 张数 / 格式 / 时间 / uri），
 * 不存本地化句子；展示时按当前语言拼出对应文案，避免每种语言各记一条。
 */
data class RecordItem(
    val uri: String,
    val savedAt: Long,
    val format: String,
    val type: String = TYPE_SINGLE,
    val specKey: String? = null,
    val entries: List<RecordEntry> = emptyList(),
    val count: Int = 0
) {
    companion object {
        const val TYPE_SINGLE = "single"
        const val TYPE_MIXED = "mixed"
        const val TYPE_CODE = "code"
    }
}

/** 网格布局信息，供自定义模式点选单张使用。 */
data class LayoutInfo(
    val cols: Int,
    val rows: Int,
    val startX: Int,
    val startY: Int,
    val sw: Int,
    val sh: Int
)

/** 混搭合成结果：位图、实排张数、是否有条目超出相纸被省略。 */
data class MixedSheetResult(
    val bitmap: Bitmap,
    val count: Int,
    val overflowed: Boolean,
    val cells: List<MixedCell> = emptyList()
)

/** 混搭中单个已绘制格子在相纸上的矩形（像素），供点选命中与高亮框定位。 */
data class MixedCell(
    val x: Int,
    val y: Int,
    val sw: Int,
    val sh: Int
)

object PhotoRepository {

    // ---------------- 选图解码 ----------------

    fun decodeBitmap(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        val maxSide = 1600
        while (bounds.outWidth / sample > maxSide || bounds.outHeight / sample > maxSide) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    }

    // ---------------- 排版合成 ----------------

    /** 该规格在所选相纸上的网格布局信息。 */
    fun layoutInfo(spec: IdSpec, paper: PaperSize): LayoutInfo {
        val sw = spec.pxWidth
        val sh = spec.pxHeight
        val gap = PhotoPaper.GAP_PX
        val cols = ((paper.pxWidth + gap) / (sw + gap)).coerceAtLeast(1)
        val rows = ((paper.pxHeight + gap) / (sh + gap)).coerceAtLeast(1)
        val gridW = cols * sw + (cols - 1) * gap
        val gridH = rows * sh + (rows - 1) * gap
        val startX = (paper.pxWidth - gridW) / 2
        val startY = (paper.pxHeight - gridH) / 2
        return LayoutInfo(cols, rows, startX, startY, sw, sh)
    }

    /** 该规格在所选相纸上可排的张数。 */
    fun paperCount(spec: IdSpec, paper: PaperSize): Int =
        layoutInfo(spec, paper).let { it.cols * it.rows }

    /** 把源图 center-crop 到指定宽高。 */
    private fun centerCrop(src: Bitmap, dstW: Int, dstH: Int): Bitmap {
        val scale = max(dstW.toFloat() / src.width, dstH.toFloat() / src.height)
        val sw = (src.width * scale).roundToInt()
        val sh = (src.height * scale).roundToInt()
        val scaled = Bitmap.createScaledBitmap(src, sw, sh, true)
        val dx = (sw - dstW) / 2
        val dy = (sh - dstH) / 2
        return Bitmap.createBitmap(scaled, dx.coerceAtLeast(0), dy.coerceAtLeast(0), dstW, dstH)
    }

    /** 顺时针旋转 90°，用于横放装箱的格子。 */
    private fun rotate90(src: Bitmap): Bitmap {
        val m = Matrix().apply { postRotate(90f) }
        return Bitmap.createBitmap(src, 0, 0, src.width, src.height, m, true)
    }

    /** 智能边框：背景到白色的归一化距离阈值。距离 ≤ 此值判为接近白/浅灰，需要画参考线。 */
    private const val SMART_BORDER_WHITE_DIST = 0.30f

    /**
     * 智能边框：采样照片最外圈四条边带的主色（中位数聚合，避开中心人脸），
     * 计算其到相纸白色背景的距离。只有接近白/浅灰、会和白底融在一起时才画框；
     * 蓝底/其他彩色/深色与白底对比明显，边界本身清楚，不画框。
     */
    fun analyzeBorderNeeded(src: Bitmap): Boolean {
        val w = src.width
        val h = src.height
        if (w <= 0 || h <= 0) return true
        val band = (min(w, h) * 0.06f).roundToInt().coerceIn(4, min(w, h) / 4)
        val step = 4
        val rs = ArrayList<Int>()
        val gs = ArrayList<Int>()
        val bs = ArrayList<Int>()

        fun collect(x: Int, y: Int) {
            val px = src.getPixel(x, y)
            rs.add(Color.red(px)); gs.add(Color.green(px)); bs.add(Color.blue(px))
        }
        for (y in 0 until band step step) {
            for (x in 0 until w step step) { collect(x, y); collect(x, h - 1 - y) }
        }
        for (x in 0 until band step step) {
            for (y in band until h - band step step) { collect(x, y); collect(w - 1 - x, y) }
        }
        if (rs.isEmpty()) return true

        val r = rs.sorted()[rs.size / 2]
        val g = gs.sorted()[gs.size / 2]
        val b = bs.sorted()[bs.size / 2]
        val dr = (255 - r).toFloat()
        val dg = (255 - g).toFloat()
        val db = (255 - b).toFloat()
        val dist = sqrt(dr * dr + dg * dg + db * db) / sqrt(3f * 255f * 255f)
        return dist <= SMART_BORDER_WHITE_DIST
    }

    /**
     * 按所选规格与相纸排版，返回合成位图与张数。borderOn 总开关；smart 模式按背景与白底接近程度自动判断。
     * overrides：格子序号（行×列+列）→ 替换位图，缺省格子用主底片。
     */
    fun buildSheet(
        src: Bitmap,
        spec: IdSpec,
        paper: PaperSize,
        borderOn: Boolean,
        borderMode: String,
        overrides: Map<Int, Bitmap> = emptyMap()
    ): Pair<Bitmap, Int> {
        val sheet = Bitmap.createBitmap(paper.pxWidth, paper.pxHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        canvas.drawColor(Color.WHITE)

        val info = layoutInfo(spec, paper)
        val defaultTile = centerCrop(src, info.sw, info.sh)
        val overrideTiles = overrides.mapValues { (_, b) -> centerCrop(b, info.sw, info.sh) }

        val borderPaint = Paint().apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }

        for (r in 0 until info.rows) {
            for (c in 0 until info.cols) {
                val idx = r * info.cols + c
                val x = info.startX + c * (info.sw + PhotoPaper.GAP_PX)
                val y = info.startY + r * (info.sh + PhotoPaper.GAP_PX)
                val tile = overrideTiles[idx] ?: defaultTile
                canvas.drawBitmap(tile, x.toFloat(), y.toFloat(), null)
                // 逐格单独判断：固定模式始终画；智能模式按这张贴图自身底色到白色的距离判断。
                val drawBorder = when {
                    !borderOn -> false
                    borderMode == SettingsRepository.BORDER_SMART -> analyzeBorderNeeded(tile)
                    else -> true
                }
                if (drawBorder) {
                    canvas.drawRect(
                        x.toFloat() + 1f, y.toFloat() + 1f,
                        x + info.sw - 1f, y + info.sh - 1f,
                        borderPaint
                    )
                }
            }
        }
        return sheet to (info.cols * info.rows)
    }

    /** 混搭布局中一张已落位照片（坐标为相纸像素，含居中偏移）。 */
    private data class MixedPlaced(
        val spec: IdSpec,
        val x: Int,
        val y: Int,
        val w: Int,
        val h: Int,
        val rotated: Boolean
    )

    /**
     * 混搭纯布局：二维紧密装箱（Guillotine 分割），允许旋转 90° 横放填缝。
     * 四周留统一页边距；每张同时试竖放/横放两种朝向，挑最贴合的自由矩形；先放大规格落位，
     * 剩余空间切块给小规格。整组按面积加权重心对齐相纸中心（单张即自身中心），超出边距时回退贴边。
     * 不绘制位图，供实际合成与容量预演复用。
     */
    private fun layoutMixed(
        entries: List<MixedEntry>,
        paper: PaperSize
    ): Pair<List<MixedPlaced>, Boolean> {
        val gap = PhotoPaper.GAP_PX
        val margin = 36
        val usableW = paper.pxWidth - margin * 2
        val usableH = paper.pxHeight - margin * 2

        // 扁平化为逐张规格序列，按面积从大到小落位，大的先占角、小的填空隙
        val tiles = entries.filter { it.count > 0 }
            .flatMap { e -> List(e.count) { e.spec } }
            .sortedByDescending { it.pxWidth * it.pxHeight }

        data class FreeRect(val x: Int, val y: Int, val w: Int, val h: Int)
        data class RawPlaced(val spec: IdSpec, val x: Int, val y: Int, val w: Int, val h: Int, val rotated: Boolean)

        val free = ArrayList<FreeRect>().apply { add(FreeRect(margin, margin, usableW, usableH)) }
        val raw = ArrayList<RawPlaced>()
        var overflowed = false

        for (spec in tiles) {
            val sw = spec.pxWidth
            val sh = spec.pxHeight
            // 同时试竖放 (sw×sh) 与横放 (sh×sw)，选短边浪费最小、剩余面积最小的位置
            var bestIdx = -1
            var best: FreeRect? = null
            var bestRot = false
            var bestScore = Int.MAX_VALUE
            free.forEachIndexed { i, r ->
                if (r.w >= sw && r.h >= sh) {
                    val wasteW = r.w - sw
                    val wasteH = r.h - sh
                    val score = min(wasteW, wasteH) * 100000 + wasteW * wasteH
                    if (score < bestScore) { bestScore = score; bestIdx = i; best = r; bestRot = false }
                }
                if (r.w >= sh && r.h >= sw) {
                    val wasteW = r.w - sh
                    val wasteH = r.h - sw
                    val score = min(wasteW, wasteH) * 100000 + wasteW * wasteH
                    if (score < bestScore) { bestScore = score; bestIdx = i; best = r; bestRot = true }
                }
            }
            val r = best
            if (r == null) { overflowed = true; continue }
            free.removeAt(bestIdx)

            val pw = if (bestRot) sh else sw
            val ph = if (bestRot) sw else sh
            raw.add(RawPlaced(spec, r.x, r.y, pw, ph, bestRot))

            // 剩余空间切成两块：右侧条只占本张高度，下方条占原宽，两块不相交
            val lw = r.w - pw - gap
            val lh = r.h - ph - gap
            if (lw > 0 && ph > 0) free.add(FreeRect(r.x + pw + gap, r.y, lw, ph))
            if (lh > 0 && r.w > 0) free.add(FreeRect(r.x, r.y + ph + gap, r.w, lh))
        }

        // 包围盒几何居中：整组在可用区内水平/垂直居中，四边留白等宽；超出边距时回退贴边，不溢出纸面
        var offX = 0
        var offY = 0
        if (raw.isNotEmpty()) {
            var minX = Int.MAX_VALUE
            var minY = Int.MAX_VALUE
            var maxX = Int.MIN_VALUE
            var maxY = Int.MIN_VALUE
            raw.forEach {
                minX = min(minX, it.x); minY = min(minY, it.y)
                maxX = max(maxX, it.x + it.w); maxY = max(maxY, it.y + it.h)
            }
            val contentW = maxX - minX
            val contentH = maxY - minY
            offX = margin + (usableW - contentW) / 2 - minX
            offY = margin + (usableH - contentH) / 2 - minY
            if (maxX + offX > paper.pxWidth - margin) offX = paper.pxWidth - margin - maxX
            if (minX + offX < margin) offX = margin - minX
            if (maxY + offY > paper.pxHeight - margin) offY = paper.pxHeight - margin - maxY
            if (minY + offY < margin) offY = margin - minY
        }

        val placed = raw.map { MixedPlaced(it.spec, it.x + offX, it.y + offY, it.w, it.h, it.rotated) }
        return placed to overflowed
    }

    /** 预演：给定条目在所选相纸上能否全部放下（不画图）。用于容量闸门与自动精简。 */
    fun canFitMixed(entries: List<MixedEntry>, paper: PaperSize): Boolean {
        val total = entries.filter { it.count > 0 }.sumOf { it.count }
        if (total == 0) return true
        val (placed, overflowed) = layoutMixed(entries, paper)
        return !overflowed && placed.size == total
    }

    /**
     * 混搭合成：基于 layoutMixed 的布局绘制位图。返回合成位图、实排张数、是否截断，以及每格矩形供点选。
     * overrides：格子序号（绘制顺序）→ 替换位图，缺省格子用主底片。
     */
    fun buildMixedSheet(
        src: Bitmap,
        entries: List<MixedEntry>,
        paper: PaperSize,
        borderOn: Boolean,
        borderMode: String,
        overrides: Map<Int, Bitmap> = emptyMap()
    ): MixedSheetResult {
        val sheet = Bitmap.createBitmap(paper.pxWidth, paper.pxHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        canvas.drawColor(Color.WHITE)

        val (placedList, overflowed) = layoutMixed(entries, paper)

        val cells = ArrayList<MixedCell>()
        val borderPaint = Paint().apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }

        placedList.forEachIndexed { i, p ->
            // 先裁到原始竖版，再按朝向旋转；边框判断基于旋转前的底色
            var tile = overrides[i]?.let { centerCrop(it, p.spec.pxWidth, p.spec.pxHeight) }
                ?: centerCrop(src, p.spec.pxWidth, p.spec.pxHeight)
            if (p.rotated) tile = rotate90(tile)
            canvas.drawBitmap(tile, p.x.toFloat(), p.y.toFloat(), null)
            cells.add(MixedCell(p.x, p.y, p.w, p.h))
            val drawBorder = when {
                !borderOn -> false
                borderMode == SettingsRepository.BORDER_SMART -> analyzeBorderNeeded(tile)
                else -> true
            }
            if (drawBorder) {
                canvas.drawRect(
                    p.x.toFloat() + 1f, p.y.toFloat() + 1f,
                    p.x + p.w - 1f, p.y + p.h - 1f,
                    borderPaint
                )
            }
        }
        return MixedSheetResult(sheet, placedList.size, overflowed, cells)
    }

    /**
     * 号码照：上方按规格裁好证件照，下方白底黑字写号码，单张出图、不排版。
     * typeface 为内嵌开源商用字体（Roboto）；号码为空时只留空白号码条。字号按号码长度自适应缩放到不超宽。
     */
    fun buildCodeSheet(
        src: Bitmap,
        spec: IdSpec,
        number: String,
        typeface: Typeface?
    ): Bitmap {
        // 最终出图尺寸仍为原证件照规格（一寸就是一寸），号码条压在画布底部，不额外撑高。
        val canvasW = spec.pxWidth
        val canvasH = spec.pxHeight
        val mmPx = 300.0 / 25.4

        val paint = Paint().apply {
            this.typeface = typeface
            color = Color.BLACK
            isAntiAlias = true
            isFakeBoldText = true
        }
        val text = number.trim()

        // 宽度：号码左右各留 0.35mm（合计与照片宽差 0.7mm）；字号先按宽度收敛。
        val padX = (0.35 * mmPx).roundToInt()
        val maxW = canvasW - padX * 2
        var fontSize = canvasH * 0.18f
        paint.textSize = fontSize
        var tw = if (text.isNotEmpty()) paint.measureText(text) else 0f
        while (text.isNotEmpty() && tw > maxW && fontSize > 12f) {
            fontSize -= 2f
            paint.textSize = fontSize
            tw = paint.measureText(text)
        }
        val fm = paint.fontMetrics
        val textH = fm.descent - fm.ascent

        // 号码条高度固定：空号码与填号码用同一高度，照片区恒定，避免切换时照片缩放跳动。
        val stripH = (textH + 0.5 * mmPx).roundToInt()
            .coerceIn(40, (canvasH * 0.35f).roundToInt())
        val photoH = canvasH - stripH
        val photo = centerCrop(src, canvasW, photoH)

        val sheet = Bitmap.createBitmap(canvasW, canvasH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(photo, 0f, 0f, null)

        if (text.isNotEmpty()) {
            val fm2 = paint.fontMetrics
            val h2 = fm2.descent - fm2.ascent
            val ty = photoH + (stripH - h2) / 2f - fm2.ascent
            canvas.drawText(text, (canvasW - tw) / 2f, ty, paint)
        }
        return sheet
    }

    // ---------------- 导出到相册 ----------------

    fun exportToGallery(
        context: Context,
        sheet: Bitmap,
        type: String,
        specKey: String?,
        entries: List<RecordEntry>,
        count: Int
    ): RecordItem? {
        val resolver = context.contentResolver
        val name = "idphoto_${System.currentTimeMillis()}.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/IdPhoto")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        return try {
            resolver.openOutputStream(uri)?.use { out ->
                sheet.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            RecordItem(
                uri = uri.toString(),
                savedAt = System.currentTimeMillis(),
                format = SettingsRepository.FORMAT_IMAGE,
                type = type,
                specKey = specKey,
                entries = entries,
                count = count
            )
        } catch (e: Exception) {
            null
        }
    }

    /** 把相纸排版导出为 PDF（按所选相纸毫米尺寸换算 PDF 点）。 */
    fun exportPdfToGallery(
        context: Context,
        sheet: Bitmap,
        paper: PaperSize,
        type: String,
        specKey: String?,
        entries: List<RecordEntry>,
        count: Int
    ): RecordItem? {
        val resolver = context.contentResolver
        val wPt = (paper.widthMm / 25.4 * 72).roundToInt()
        val hPt = (paper.heightMm / 25.4 * 72).roundToInt()

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(wPt, hPt, 0).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas
        canvas.drawRect(0f, 0f, wPt.toFloat(), hPt.toFloat(), Paint().apply { color = Color.WHITE })
        canvas.drawBitmap(sheet, null, Rect(0, 0, wPt, hPt), Paint())
        doc.finishPage(page)

        val name = "idphoto_${System.currentTimeMillis()}.pdf"
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, name)
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.RELATIVE_PATH, "Download/IdPhoto")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: run {
            doc.close(); return null
        }
        return try {
            resolver.openOutputStream(uri)?.use { doc.writeTo(it) }
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            doc.close()
            RecordItem(
                uri = uri.toString(),
                savedAt = System.currentTimeMillis(),
                format = SettingsRepository.FORMAT_PDF,
                type = type,
                specKey = specKey,
                entries = entries,
                count = count
            )
        } catch (e: Exception) {
            doc.close()
            null
        }
    }

    // ---------------- 记录持久化（缓存目录 JSON，系统「清除缓存」可直接删除） ----------------

    private const val PREF = "idphoto_history"
    private const val KEY = "history"
    private const val HISTORY_FILE = "history.json"

    private fun parseHistory(raw: String): List<RecordItem> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val entries = o.optJSONArray("entries")?.let { ea ->
                (0 until ea.length()).map { j ->
                    val e = ea.getJSONObject(j)
                    RecordEntry(e.getString("specKey"), e.getInt("count"))
                }
            } ?: emptyList()
            RecordItem(
                uri = o.getString("uri"),
                savedAt = o.getLong("savedAt"),
                format = o.optString("format", SettingsRepository.FORMAT_IMAGE),
                type = o.optString("type", RecordItem.TYPE_SINGLE),
                specKey = o.optString("specKey").takeIf { it.isNotEmpty() }
                    ?: o.optString("specName").takeIf { it.isNotEmpty() },
                entries = entries,
                count = o.optInt("count", 0)
            )
        }
    }.getOrDefault(emptyList())

    fun loadHistory(context: Context): List<RecordItem> {
        val file = File(context.cacheDir, HISTORY_FILE)
        var raw = if (file.exists()) runCatching { file.readText() }.getOrNull() else null
        // 兼容旧版 SharedPreferences：首次把旧记录迁移到缓存文件
        if (raw.isNullOrEmpty()) {
            val legacy = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .getString(KEY, "")?.takeIf { it.isNotEmpty() }
            if (!legacy.isNullOrEmpty()) {
                val migrated = parseHistory(legacy)
                if (migrated.isNotEmpty()) saveHistory(context, migrated)
                return migrated
            }
            return emptyList()
        }
        return parseHistory(raw)
    }

    fun saveHistory(context: Context, history: List<RecordItem>) {
        val arr = JSONArray()
        history.forEach { item ->
            val eArr = JSONArray()
            item.entries.forEach { e ->
                eArr.put(JSONObject().apply {
                    put("specKey", e.specKey)
                    put("count", e.count)
                })
            }
            arr.put(JSONObject().apply {
                put("uri", item.uri)
                put("savedAt", item.savedAt)
                put("format", item.format)
                put("type", item.type)
                put("specKey", item.specKey ?: "")
                put("count", item.count)
                put("entries", eArr)
            })
        }
        runCatching {
            File(context.cacheDir, HISTORY_FILE).writeText(arr.toString())
        }
    }

    /** 从记录 uri 解码一张缩小缩略图（供记录卡片预览）。 */
    fun decodeThumbnail(context: Context, uri: String, maxSide: Int = 200): Bitmap? {
        return runCatching {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            while (bounds.outWidth / sample > maxSide || bounds.outHeight / sample > maxSide) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            resolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it, null, opts) }
        }.getOrNull()
    }
}
