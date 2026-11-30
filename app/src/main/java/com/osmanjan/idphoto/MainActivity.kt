package com.osmanjan.idphoto

import android.graphics.Bitmap
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.content.res.ResourcesCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.osmanjan.idphoto.i18n.Lang
import com.osmanjan.idphoto.i18n.LocalLang
import com.osmanjan.idphoto.i18n.UG_FONT_FAMILY
import com.osmanjan.idphoto.i18n.paperLabel
import com.osmanjan.idphoto.i18n.specLabel
import com.osmanjan.idphoto.i18n.tr
import com.osmanjan.idphoto.model.IdSpec
import com.osmanjan.idphoto.model.MixedEntry
import com.osmanjan.idphoto.model.PAPER_LIST
import com.osmanjan.idphoto.model.PaperSize
import com.osmanjan.idphoto.model.PhotoPaper
import com.osmanjan.idphoto.model.SPEC_LIST
import com.osmanjan.idphoto.repo.LayoutInfo
import com.osmanjan.idphoto.repo.MixedCell
import com.osmanjan.idphoto.repo.MixedSheetResult
import com.osmanjan.idphoto.repo.PhotoRepository
import com.osmanjan.idphoto.repo.RecordEntry
import com.osmanjan.idphoto.repo.RecordItem
import com.osmanjan.idphoto.repo.SettingsRepository
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.FloatingActionButton
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBar
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarItem
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Switch
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.LocalContentColor
import io.github.suqi8.coui.kmp.theme.lightColorScheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------------- 配色（壳工程默认浅色） ----------------
private val BG = Color(0xFFF1F2F4)
private val CARD = Color(0xFFFFFFFF)
private val BLUE = Color(0xFF0A59F7)
private val TXT = Color(0xFF16181A)
private val SUB = Color(0xFF8A8D93)
private val LINE = Color(0xFFEDEEF0)
private val LIGHT_BLUE = Color(0xFFEEF3FB)
private val RED = Color(0xFFE5484D)

// bidi 方向控制：维语 RTL 语境里在数字前插入 RLM(U+200F)，锚定方向，避免文字与数字打架
private const val RLM = "\u200F"
private fun numIsolated(part: String) = RLM + part

/** 维语下给每个数字前补 RLM；前一字符已是 RLM 时不重复插入。 */
private fun String.markRlmBeforeDigits(): String {
    if (isEmpty()) return this
    val sb = StringBuilder()
    for (ch in this) {
        if (ch.isDigit() && (sb.isEmpty() || sb.last() != RLM.first())) sb.append(RLM)
        sb.append(ch)
    }
    return sb.toString()
}

/** 先快后慢的入场缓动（沿用旧 APP 弹窗）。 */
private val decel = Easing { t -> 1f - (1f - t) * (1f - t) * (1f - t) }

private enum class Tab {
    RECORD,
    SPEC,
    SETTINGS
}

/** 规格页内的模式：单规格网格 / 多规格混搭。号码照为长按标题滑出的独立底部抽屉，不走此枚举。 */
private enum class SheetMode {
    SINGLE,
    MIXED
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 边缘到边缘：内容延伸到状态栏下方，由布局自行避让；浅色页面用深色状态栏图标
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        setContent {
            COUITheme(colors = lightColorScheme()) {
                CompositionLocalProvider(LocalContentColor provides TXT) {
                    Root()
                }
            }
        }
    }
}

@Composable
private fun Root() {
    val context = LocalContext.current
    var tab by remember { mutableStateOf(Tab.SPEC) }
    var srcBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var spec by remember { mutableStateOf(SPEC_LIST.first()) }
    var mode by remember { mutableStateOf(SheetMode.SINGLE) }
    var mixedEntries by remember {
        mutableStateOf(
            listOf(
                MixedEntry(SPEC_LIST.first { it.name == "一寸" }, 4),
                MixedEntry(SPEC_LIST.first { it.name == "二寸" }, 2)
            )
        )
    }
    var history by remember { mutableStateOf(PhotoRepository.loadHistory(context)) }

    // 偏好设置
    var format by remember { mutableStateOf(SettingsRepository.loadFormat(context)) }
    var borderOn by remember { mutableStateOf(SettingsRepository.loadBorder(context)) }
    var borderMode by remember { mutableStateOf(SettingsRepository.loadBorderMode(context)) }
    var customMode by remember { mutableStateOf(SettingsRepository.loadCustomMode(context)) }
    var paper by remember {
        mutableStateOf(
            PAPER_LIST.firstOrNull { it.name == SettingsRepository.loadPaperName(context) }
                ?: PAPER_LIST.first { it.name == SettingsRepository.DEFAULT_PAPER }
        )
    }
    var lang by remember { mutableStateOf(Lang.fromCode(SettingsRepository.loadLang(context))) }
    var sheetOpen by remember { mutableStateOf(false) }
    // 号码照专属底部抽屉（长按规格标题滑出，整页界面在抽屉内）
    var codeOpen by remember { mutableStateOf(false) }
    // 记录预览抽屉：点开某条记录先看成品图，预览内再决定是否另存（另存不入记录）
    var previewItem by remember { mutableStateOf<RecordItem?>(null) }
    // 清空记录二次确认弹窗
    var showClearConfirm by remember { mutableStateOf(false) }
    // 开源库声明抽屉
    var ossOpen by remember { mutableStateOf(false) }
    // 逐格替换：格子序号 → 替换位图；待回填的选中格子集合
    var tileOverrides by remember { mutableStateOf<Map<Int, Bitmap>>(emptyMap()) }
    var mixedOverrides by remember { mutableStateOf<Map<Int, Bitmap>>(emptyMap()) }
    var pendingFill by remember { mutableStateOf<Set<Int>?>(null) }
    // 号码照分支
    var codeNumber by remember { mutableStateOf("") }
    val codeTypeface = remember {
        runCatching { ResourcesCompat.getFont(context, R.font.roboto_regular) }.getOrNull()
    }

    val pickLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        srcBitmap = PhotoRepository.decodeBitmap(context, uri)
        tileOverrides = emptyMap()
        mixedOverrides = emptyMap()
        if (srcBitmap == null) Toast.makeText(context, tr("toast_read_fail", lang), Toast.LENGTH_SHORT).show()
    }

    // 多选一对多：选一张图回填到之前勾选的多个格子（按当前模式回填对应覆盖表）
    val replaceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        val fill = pendingFill
        pendingFill = null
        if (uri == null || fill.isNullOrEmpty()) return@rememberLauncherForActivityResult
        val bmp = PhotoRepository.decodeBitmap(context, uri)
        if (bmp == null) {
            Toast.makeText(context, tr("toast_read_fail", lang), Toast.LENGTH_SHORT).show(); return@rememberLauncherForActivityResult
        }
        if (mode == SheetMode.MIXED) {
            mixedOverrides = mixedOverrides + fill.associateWith { bmp }
        } else {
            tileOverrides = tileOverrides + fill.associateWith { bmp }
        }
    }

    // 排版合成结果：相纸位图 + 张数（规格/相纸/边框/模式/逐格替换变化时重排）
    val sheet = remember(srcBitmap, spec, paper, borderOn, borderMode, tileOverrides) {
        srcBitmap?.let { PhotoRepository.buildSheet(it, spec, paper, borderOn, borderMode, tileOverrides) }
    }

    // 混搭合成结果：同一张底片按多规格分块排版
    val mixedSheet = remember(srcBitmap, mixedEntries, paper, borderOn, borderMode, mixedOverrides) {
        srcBitmap?.let { PhotoRepository.buildMixedSheet(it, mixedEntries, paper, borderOn, borderMode, mixedOverrides) }
    }

    // 号码照固定按二寸标准出图，不随页面规格切换
    val codeSpec = SPEC_LIST.first { it.name == "二寸" }

    // 号码照合成结果：上方证件照，下方白底黑字号码，单张出图
    val codeSheet = remember(srcBitmap, codeNumber, codeTypeface) {
        srcBitmap?.let { PhotoRepository.buildCodeSheet(it, codeSpec, codeNumber, codeTypeface) }
    }

    val onPick = {
        pickLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val onRequestReplaceFill: (Set<Int>) -> Unit = { fill ->
        pendingFill = fill
        replaceLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    fun onExport() {
        val (bitmap, count) = sheet ?: run {
            Toast.makeText(context, tr("toast_pick_first", lang), Toast.LENGTH_SHORT).show(); return
        }
        val isPdf = format == SettingsRepository.FORMAT_PDF
        val item = if (isPdf) {
            PhotoRepository.exportPdfToGallery(
                context, bitmap, paper,
                RecordItem.TYPE_SINGLE, spec.name, emptyList(), count
            )
        } else {
            PhotoRepository.exportToGallery(
                context, bitmap,
                RecordItem.TYPE_SINGLE, spec.name, emptyList(), count
            )
        }
        if (item != null) {
            history = listOf(item) + history
            PhotoRepository.saveHistory(context, history)
            val dest = if (isPdf) "Download/IdPhoto" else "Pictures/IdPhoto"
            Toast.makeText(context, tr("toast_saved", lang).replace("{dest}", dest), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, tr("toast_save_fail", lang), Toast.LENGTH_SHORT).show()
        }
    }

    fun onExportMixed() {
        val result = mixedSheet ?: run {
            Toast.makeText(context, tr("toast_pick_first", lang), Toast.LENGTH_SHORT).show(); return
        }
        val count = result.count
        if (count <= 0) {
            Toast.makeText(context, tr("mixed_empty_entry", lang), Toast.LENGTH_SHORT).show(); return
        }
        val entries = mixedEntries.filter { it.count > 0 }
            .map { RecordEntry(it.spec.name, it.count) }
        val isPdf = format == SettingsRepository.FORMAT_PDF
        val item = if (isPdf) {
            PhotoRepository.exportPdfToGallery(
                context, result.bitmap, paper,
                RecordItem.TYPE_MIXED, null, entries, count
            )
        } else {
            PhotoRepository.exportToGallery(
                context, result.bitmap,
                RecordItem.TYPE_MIXED, null, entries, count
            )
        }
        if (item != null) {
            history = listOf(item) + history
            PhotoRepository.saveHistory(context, history)
            val dest = if (isPdf) "Download/IdPhoto" else "Pictures/IdPhoto"
            Toast.makeText(context, tr("toast_saved", lang).replace("{dest}", dest), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, tr("toast_save_fail", lang), Toast.LENGTH_SHORT).show()
        }
    }

    // 号码照：仅导单张 JPG，不拼版、不出 PDF
    fun onExportCode() {
        val bitmap = codeSheet ?: run {
            Toast.makeText(context, tr("toast_pick_first", lang), Toast.LENGTH_SHORT).show(); return
        }
        if (codeNumber.isBlank()) {
            Toast.makeText(context, tr("code_empty_number", lang), Toast.LENGTH_SHORT).show(); return
        }
        // 号码照记录不带规格，类型置 CODE，展示时只显示「号码照」
        val item = PhotoRepository.exportToGallery(
            context, bitmap,
            RecordItem.TYPE_CODE, null, emptyList(), 1
        )
        if (item != null) {
            history = listOf(item) + history
            PhotoRepository.saveHistory(context, history)
            codeOpen = false
            Toast.makeText(context, tr("toast_saved", lang).replace("{dest}", "Pictures/IdPhoto"), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, tr("toast_save_fail", lang), Toast.LENGTH_SHORT).show()
        }
    }

    // 清空全部导出记录（不删除相册里已保存的图片）
    fun onClearHistory() {
        history = emptyList()
        PhotoRepository.saveHistory(context, history)
        Toast.makeText(context, tr("record_cleared", lang), Toast.LENGTH_SHORT).show()
    }

    // 点开记录：先进入预览抽屉；PDF 记录不支持再次保存，直接提示
    fun onOpenPreview(item: RecordItem) {
        if (item.format == SettingsRepository.FORMAT_PDF) {
            Toast.makeText(context, tr("record_resave_pdf", lang), Toast.LENGTH_SHORT).show(); return
        }
        previewItem = item
    }

    // 预览内再次保存：把成品图另存一份到相册，但不写入历史记录（避免重复堆积）
    fun onSaveAgain(item: RecordItem) {
        val bmp = PhotoRepository.decodeBitmap(context, Uri.parse(item.uri)) ?: run {
            Toast.makeText(context, tr("toast_save_fail", lang), Toast.LENGTH_SHORT).show(); return
        }
        val saved = PhotoRepository.exportToGallery(
            context, bmp, item.type, item.specKey, item.entries, item.count
        )
        if (saved != null) {
            previewItem = null
            Toast.makeText(context, tr("toast_saved", lang).replace("{dest}", "Pictures/IdPhoto"), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, tr("toast_save_fail", lang), Toast.LENGTH_SHORT).show()
        }
    }

    // COUI 库内部 LocalTextStyles 未对外部模块暴露 Kotlin 符号，通过反射接入，
    // 以便把库内部渲染的导航标签等文字也套上维语字体；反射失败则降级不覆盖。
    val couiLocal = remember {
        runCatching {
            val cls = Class.forName("io.github.suqi8.coui.kmp.theme.TextStylesKt")
            cls.getMethod("getLocalTextStyles").invoke(null) as? ProvidableCompositionLocal<Any>
        }.getOrNull()
    }
    val baseStyles = couiLocal?.current
    val resolvedStyles = if (lang == Lang.UG && baseStyles != null)
        remember(baseStyles) { applyUghFontToCouiStyles(baseStyles, UG_FONT_FAMILY) }
    else baseStyles

    val providerValues = buildList {
        add(LocalLang provides lang)
        add(LocalLayoutDirection provides if (lang == Lang.UG) LayoutDirection.Rtl else LayoutDirection.Ltr)
        if (couiLocal != null && resolvedStyles != null) add(couiLocal provides resolvedStyles)
    }.toTypedArray()

    CompositionLocalProvider(*providerValues) {
    Box(Modifier.fillMaxSize().background(BG)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            // 顶栏
            Row(
                Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    Modifier
                        .weight(1f)
                        .pointerInput(tab) {
                            detectTapGestures(onLongPress = {
                                if (tab == Tab.SPEC) codeOpen = true
                            })
                        }
                ) {
                    Txt(when (tab) {
                        Tab.RECORD -> tr("title_record", lang)
                        Tab.SPEC -> tr("title_spec", lang)
                        Tab.SETTINGS -> tr("title_settings", lang)
                    }, 28, TXT, FontWeight.Bold)
                }
                if (tab == Tab.SPEC) {
                    LtrSegment {
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(LINE)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            listOf(
                                SheetMode.SINGLE to tr("mode_single", lang),
                                SheetMode.MIXED to tr("mode_mixed", lang)
                            ).forEach { (m, label) ->
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (mode == m) BLUE else Color.Transparent)
                                        .clickable { mode = m }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Txt(label, 13, if (mode == m) Color.White else TXT, FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }

            Box(Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        (fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 28 })
                            .togetherWith(fadeOut(tween(150)))
                    },
                    label = "tab"
                ) { t ->
                    when (t) {
                        Tab.RECORD -> RecordTab(
                            history = history,
                            onClear = { showClearConfirm = true },
                            onOpen = ::onOpenPreview
                        )
                        Tab.SPEC -> when (mode) {
                            SheetMode.SINGLE -> SpecTab(
                                spec = spec,
                                paper = paper,
                                sheet = sheet,
                                borderOn = borderOn,
                                borderMode = borderMode,
                                customMode = customMode,
                                overrides = tileOverrides,
                                onSelect = { spec = it },
                                onPaperChange = {
                                    paper = it; SettingsRepository.savePaperName(context, it.name)
                                },
                                onPick = onPick,
                                onExport = ::onExport,
                                onBorderChange = {
                                    borderOn = it; SettingsRepository.saveBorder(context, it)
                                },
                                onBorderModeChange = {
                                    borderMode = it; SettingsRepository.saveBorderMode(context, it)
                                },
                                onCustomChange = {
                                    customMode = it; SettingsRepository.saveCustomMode(context, it)
                                },
                                onOpenSheet = { sheetOpen = true },
                                onRequestReplaceFill = onRequestReplaceFill
                            )
                            SheetMode.MIXED -> MixedTab(
                                paper = paper,
                                entries = mixedEntries,
                                sheet = mixedSheet,
                                customMode = customMode,
                                overrides = mixedOverrides,
                                onEntriesChange = { mixedEntries = it },
                                onPick = onPick,
                                onExport = ::onExportMixed,
                                onOpenSheet = { sheetOpen = true },
                                onRequestReplaceFill = onRequestReplaceFill
                            )
                        }
                        Tab.SETTINGS -> SettingsTab(
                            format = format,
                            lang = lang,
                            onFormatChange = {
                                format = it; SettingsRepository.saveFormat(context, it)
                            },
                            onLangChange = {
                                lang = it; SettingsRepository.saveLang(context, it.code)
                            },
                            onOpenOss = { ossOpen = true }
                        )
                    }
                }
            }

            Spacer(Modifier.height(96.dp))
        }

        // COUI 浮动导航 + 中间凸起「规格」
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.82f)
                .padding(bottom = 16.dp)
                .height(72.dp)
        ) {
            // 底栏胶囊固定按中文 LTR 规则排布：图标位置与顺序不变，仅标签文字按 LTR 排，不随全局维语 RTL 镜像
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                FloatingNavigationBar(
                    modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                    defaultWindowInsetsPadding = false
                ) {
                    FloatingNavigationBarItem(
                        selected = tab == Tab.RECORD, onClick = { tab = Tab.RECORD },
                        icon = IcHistory, label = tr("nav_record", lang)
                    )
                    FloatingNavigationBarItem(
                        selected = false, onClick = {}, icon = EmptyIcon, label = ""
                    )
                    FloatingNavigationBarItem(
                        selected = tab == Tab.SETTINGS, onClick = { tab = Tab.SETTINGS },
                        icon = IcGear, label = tr("nav_settings", lang)
                    )
                }
            }
            FloatingActionButton(
                onClick = { tab = Tab.SPEC },
                containerColor = BLUE,
                modifier = Modifier.align(Alignment.TopCenter).size(56.dp)
            ) {
                Icon(
                    imageVector = IcLayoutGrid,
                    contentDescription = tr("title_spec", lang),
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // 底部选项抽屉（遮罩与面板动画封装在 OptionsSheet 内部）
        if (sheetOpen) {
            OptionsSheet(
                spec = spec,
                paper = paper,
                borderOn = borderOn,
                borderMode = borderMode,
                customMode = customMode,
                mixed = mode == SheetMode.MIXED,
                onSelect = { spec = it },
                onPaperChange = {
                    paper = it; SettingsRepository.savePaperName(context, it.name)
                },
                onBorderChange = {
                    borderOn = it; SettingsRepository.saveBorder(context, it)
                },
                onBorderModeChange = {
                    borderMode = it; SettingsRepository.saveBorderMode(context, it)
                },
                onCustomChange = {
                    customMode = it; SettingsRepository.saveCustomMode(context, it)
                },
                onClose = { sheetOpen = false }
            )
        }

        // 号码照专属底部抽屉：长按规格标题滑出，整页界面（预览/号码/保存）都在抽屉内
        if (codeOpen) {
            CodeSheet(
                sheet = codeSheet,
                number = codeNumber,
                onNumberChange = { codeNumber = it },
                onPick = onPick,
                onExport = ::onExportCode,
                onClose = { codeOpen = false }
            )
        }

        // 记录预览抽屉：点开记录先看成品图，预览内另存（不入记录）
        previewItem?.let { item ->
            RecordPreviewSheet(
                item = item,
                onSave = ::onSaveAgain,
                onClose = { previewItem = null }
            )
        }

        // 清空记录二次确认弹窗
        if (showClearConfirm) {
            ConfirmDialog(
                title = tr("record_clear_title", lang),
                message = tr("record_clear_msg", lang),
                confirmText = tr("record_clear", lang),
                onConfirm = {
                    showClearConfirm = false
                    onClearHistory()
                },
                onDismiss = { showClearConfirm = false }
            )
        }

        // 开源库声明抽屉
        if (ossOpen) {
            OssSheet(onClose = { ossOpen = false })
        }
    }
    }
}

// ---------------- 记录页 ----------------

@Composable
private fun RecordTab(
    history: List<RecordItem>,
    onClear: () -> Unit,
    onOpen: (RecordItem) -> Unit
) {
    val lang = LocalLang.current
    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 110.dp)
    ) {
        if (history.isEmpty()) {
            Spacer(Modifier.height(60.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, LINE, RoundedCornerShape(20.dp)),
                cornerRadius = 20.dp,
                insideMargin = PaddingValues(24.dp)
            ) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(LIGHT_BLUE),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = IcImage, contentDescription = tr("title_record", lang), tint = BLUE, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Txt(tr("record_empty_title", lang), 18, TXT, FontWeight.Bold)
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Txt(tr("record_recent", lang), 15, TXT, FontWeight.Medium, Modifier.weight(1f))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onClear() }
                        .padding(8.dp)
                ) {
                    Icon(imageVector = IcTrash, contentDescription = tr("record_clear", lang), tint = RED, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            history.forEach { item -> HistoryRow(item, onOpen) }
        }
    }

    // 记录页专属：底部双层渐变雾面，声明在滚动列之后，叠在本页内容最上层
    Box(
        Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .height(160.dp)
            .background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.25f to BG.copy(alpha = 0.65f),
                    0.6f to BG.copy(alpha = 0.95f),
                    1f to BG
                )
            )
    )
    Box(
        Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .height(90.dp)
            .background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    1f to BG.copy(alpha = 0.98f)
                )
            )
    )
    }
}

/** 记录标题按当前语言由参数拼出；号码照只显示「号码照」，不带规格。 */
private fun recordTitle(item: RecordItem, lang: Lang): String = when (item.type) {
    RecordItem.TYPE_CODE -> tr("mode_code", lang)
    RecordItem.TYPE_MIXED -> item.entries.joinToString(" · ") {
        "${specLabel(it.specKey, lang)}×${numIsolated(it.count.toString())}"
    }
    else -> "${specLabel(item.specKey ?: "", lang)} · ${numIsolated(item.count.toString())} ${tr("count_unit", lang)}"
}

@Composable
private fun HistoryRow(item: RecordItem, onOpen: (RecordItem) -> Unit) {
    val lang = LocalLang.current
    val context = LocalContext.current
    val time = SimpleDateFormat("MM-dd HH:mm", Locale.US).format(Date(item.savedAt))
    val fmt = if (item.format == SettingsRepository.FORMAT_PDF) "PDF" else "JPG"

    var thumb by remember(item.uri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(item.uri) {
        thumb = if (item.format == SettingsRepository.FORMAT_PDF) {
            null
        } else {
            PhotoRepository.decodeThumbnail(context, item.uri)
        }
    }

    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CARD)
            .border(1.dp, LINE, RoundedCornerShape(14.dp))
            .clickable { onOpen(item) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(LIGHT_BLUE),
            contentAlignment = Alignment.Center
        ) {
            val t = thumb
            if (t != null) {
                Image(
                    bitmap = t.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(imageVector = IcImage, contentDescription = null, tint = BLUE, modifier = Modifier.size(26.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            LtrSegment {
                Txt(recordTitle(item, lang), 15, TXT, FontWeight.Medium)
            }
            Spacer(Modifier.height(2.dp))
            LtrSegment {
                Txt(time, 12, SUB)
            }
        }
        Box(
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(LIGHT_BLUE)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Txt(fmt, 11, BLUE, FontWeight.Medium)
        }
    }
}

// ---------------- 记录预览抽屉 ----------------

@Composable
private fun RecordPreviewSheet(
    item: RecordItem,
    onSave: (RecordItem) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val config = LocalConfiguration.current
    val density = LocalDensity.current
    val lang = LocalLang.current
    val hPx = with(density) { config.screenHeightDp.dp.toPx() }
    val y = remember { Animatable(hPx) }
    var closing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val enterTitle = remember { Animatable(0f) }
    val enterBody = remember { Animatable(0f) }

    var preview by remember(item.uri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(item.uri) {
        preview = PhotoRepository.decodeThumbnail(context, item.uri, 800)
    }

    LaunchedEffect(Unit) {
        launch { y.animateTo(0f, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium)) }
        launch { enterTitle.animateTo(1f, tween(260, delayMillis = 60, easing = decel)) }
        launch { enterBody.animateTo(1f, tween(260, delayMillis = 170, easing = decel)) }
    }

    val close: () -> Unit = {
        if (!closing) {
            closing = true
            scope.launch {
                y.animateTo(hPx, tween(160))
                onClose()
            }
        }
    }
    BackHandler { close() }

    val progress = (1f - y.value / hPx).coerceIn(0f, 1f)

    Box(Modifier.fillMaxSize()) {
        // 遮罩：随滑入进度淡入，点按关闭
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f * progress))
                .pointerInput(Unit) { detectTapGestures { close() } }
        )
        // 面板：从底部弹簧滑入
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .offset { IntOffset(0, y.value.roundToInt()) }
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(CARD)
                .navigationBarsPadding()
        ) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val sheetMaxH = maxHeight
                Column(Modifier.fillMaxWidth()) {
                    // 托条 + 标题（托条区域可拖拽关闭）
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = enterTitle.value
                                translationY = (1f - enterTitle.value) * 14.dp.toPx()
                            }
                            .pointerInput(Unit) {
                                detectVerticalDragGestures(
                                    onDragEnd = {
                                        if (y.value > hPx * 0.22f) close()
                                        else scope.launch {
                                            y.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
                                        }
                                    },
                                    onDragCancel = {
                                        scope.launch {
                                            y.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
                                        }
                                    }
                                ) { change, drag ->
                                    change.consume()
                                    scope.launch { y.snapTo((y.value + drag).coerceIn(0f, hPx)) }
                                }
                            }
                    ) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Box(Modifier.size(width = 40.dp, height = 4.dp).clip(CircleShape).background(LINE))
                            }
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LtrSegment {
                                    Txt(recordTitle(item, lang), 18, TXT, FontWeight.Bold)
                                }
                                Spacer(Modifier.weight(1f))
                                Txt(tr("sheet_done", lang), 14, BLUE, FontWeight.Medium, modifier = Modifier.clickable { close() })
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))

                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = sheetMaxH - 170.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .graphicsLayer {
                                alpha = enterBody.value
                                translationY = (1f - enterBody.value) * 14.dp.toPx()
                            }
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, LINE, RoundedCornerShape(20.dp)),
                            cornerRadius = 20.dp,
                            insideMargin = PaddingValues(20.dp)
                        ) {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                val bmp = preview
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 280.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, LINE, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = tr("record_preview", lang),
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Box(
                                            Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(LIGHT_BLUE),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(imageVector = IcImage, contentDescription = null, tint = BLUE, modifier = Modifier.size(32.dp))
                                        }
                                    }
                                }
                                Spacer(Modifier.height(18.dp))
                                PrimaryButton(tr("record_save_again", lang), icon = IcDownload, onClick = { onSave(item) })
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

// ---------------- 通用确认弹窗 ----------------

@Composable
private fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalLang.current
    BackHandler { onDismiss() }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .pointerInput(Unit) { detectTapGestures { onDismiss() } }
    ) {
        Column(
            Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(CARD)
                .padding(24.dp)
                .pointerInput(Unit) { detectTapGestures { } }
        ) {
            Txt(title, 18, TXT, FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Txt(message, 14, SUB)
            Spacer(Modifier.height(22.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onDismiss() }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Txt(tr("spec_cancel", lang), 15, SUB, FontWeight.Medium)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onConfirm() }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Txt(confirmText, 15, RED, FontWeight.Medium)
                }
            }
        }
    }
}

// ---------------- 开源库声明抽屉 ----------------

private data class OssLib(val name: String, val licenseKey: String)

private val OSS_LIBS = listOf(
    OssLib("AndroidX Jetpack Compose", "oss_apache"),
    OssLib("Kotlinx Coroutines", "oss_apache"),
    OssLib("Roboto Font", "oss_apache"),
    OssLib("UKIJ Tor Font", "oss_lgpl"),
    OssLib("COUI (coui-kmp)", "oss_apache"),
    OssLib("COUI Kit (ItosEO)", "oss_mpl")
)

@Composable
private fun OssSheet(onClose: () -> Unit) {
    val config = LocalConfiguration.current
    val density = LocalDensity.current
    val lang = LocalLang.current
    val hPx = with(density) { config.screenHeightDp.dp.toPx() }
    val y = remember { Animatable(hPx) }
    var closing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val enterTitle = remember { Animatable(0f) }
    val enterBody = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { y.animateTo(0f, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium)) }
        launch { enterTitle.animateTo(1f, tween(260, delayMillis = 60, easing = decel)) }
        launch { enterBody.animateTo(1f, tween(260, delayMillis = 170, easing = decel)) }
    }

    val close: () -> Unit = {
        if (!closing) {
            closing = true
            scope.launch {
                y.animateTo(hPx, tween(160))
                onClose()
            }
        }
    }
    BackHandler { close() }

    val progress = (1f - y.value / hPx).coerceIn(0f, 1f)

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f * progress))
                .pointerInput(Unit) { detectTapGestures { close() } }
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .offset { IntOffset(0, y.value.roundToInt()) }
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(CARD)
                .navigationBarsPadding()
        ) {
            Column(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = enterTitle.value }
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    if (y.value > hPx * 0.22f) close()
                                    else scope.launch {
                                        y.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
                                    }
                                }
                            ) { change, drag ->
                                change.consume()
                                scope.launch { y.snapTo((y.value + drag).coerceIn(0f, hPx)) }
                            }
                        }
                ) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Box(Modifier.size(width = 40.dp, height = 4.dp).clip(CircleShape).background(LINE))
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Txt(tr("oss_title", lang), 18, TXT, FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            Txt(tr("sheet_done", lang), 14, BLUE, FontWeight.Medium, modifier = Modifier.clickable { close() })
                        }
                    }
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .graphicsLayer { alpha = enterBody.value }
                ) {
                    Spacer(Modifier.height(8.dp))
                    OSS_LIBS.forEach { lib ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp,
                            insideMargin = PaddingValues(16.dp)
                        ) {
                            Column {
                                Txt(lib.name, 15, TXT, FontWeight.Medium)
                                Spacer(Modifier.height(2.dp))
                                Txt(tr(lib.licenseKey, lang), 12, SUB)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    Txt(tr("oss_note", lang), 12, SUB)
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}

// ---------------- 规格页 ----------------

@Composable
private fun SpecTab(
    spec: IdSpec,
    paper: PaperSize,
    sheet: Pair<Bitmap, Int>?,
    borderOn: Boolean,
    borderMode: String,
    customMode: Boolean,
    overrides: Map<Int, Bitmap>,
    onSelect: (IdSpec) -> Unit,
    onPaperChange: (PaperSize) -> Unit,
    onPick: () -> Unit,
    onExport: () -> Unit,
    onBorderChange: (Boolean) -> Unit,
    onBorderModeChange: (String) -> Unit,
    onCustomChange: (Boolean) -> Unit,
    onOpenSheet: () -> Unit,
    onRequestReplaceFill: (Set<Int>) -> Unit
) {
    val info = remember(spec, paper) { PhotoRepository.layoutInfo(spec, paper) }
    var selectedCell by remember(spec, paper, customMode) { mutableStateOf<Pair<Int, Int>?>(null) }
    var multiSelect by remember(spec, paper, customMode) { mutableStateOf(false) }
    var multiSelected by remember(spec, paper, customMode) { mutableStateOf<Set<Int>>(emptySet()) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val lang = LocalLang.current

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)
        ) {
            // 制作卡片：选图 / 预览 / 保存
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, LINE, RoundedCornerShape(20.dp)),
                cornerRadius = 20.dp,
                insideMargin = PaddingValues(20.dp)
            ) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    val result = sheet
                    if (result == null) {
                        Box(
                            Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(LIGHT_BLUE),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = IcImage, contentDescription = tr("spec_pick_album", lang), tint = BLUE, modifier = Modifier.size(32.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        Txt(tr("spec_empty_title", lang), 18, TXT, FontWeight.Bold)
                        Spacer(Modifier.height(18.dp))
                        PrimaryButton(tr("spec_pick_album", lang), onClick = onPick)
                    } else {
                        val sheetBmp = result.first
                        // 网格预览整块固定 LTR：位图从左起排列，选框 offset 与点击坐标都按左起基准，
                        // 避免 RTL 下选框被方向感知定位镜像到对称列。
                        LtrSegment {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .onSizeChanged { boxSize = it }
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, LINE, RoundedCornerShape(14.dp))
                                .pointerInput(customMode, multiSelect, info) {
                                    if (customMode) {
                                        detectTapGestures { off ->
                                            if (boxSize.width <= 0 || boxSize.height <= 0) return@detectTapGestures
                                            val sx = off.x / boxSize.width * sheetBmp.width
                                            val sy = off.y / boxSize.height * sheetBmp.height
                                            val hit = hitTest(info, sx, sy) ?: return@detectTapGestures
                                            val idx = hit.first * info.cols + hit.second
                                            if (multiSelect) {
                                                multiSelected = if (idx in multiSelected) multiSelected - idx else multiSelected + idx
                                            } else {
                                                val cur = selectedCell
                                                selectedCell = if (cur != null && cur.first == hit.first && cur.second == hit.second) null else hit
                                            }
                                        }
                                    }
                                }
                        ) {
                            Image(
                                bitmap = sheetBmp.asImageBitmap(),
                                contentDescription = tr("title_spec", lang),
                                modifier = Modifier.fillMaxWidth()
                            )
                            selectedCell?.let { (r, c) ->
                                CellFrame(r, c, info, boxSize, sheetBmp, density)
                            }
                            multiSelected.forEach { idx ->
                                val r = idx / info.cols
                                val c = idx % info.cols
                                CellFrame(r, c, info, boxSize, sheetBmp, density)
                            }
                        }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) {
                                Txt(specLabel(spec.name, lang), 16, TXT, FontWeight.Medium)
                                Spacer(Modifier.height(2.dp))
                                LtrSegment {
                                    Txt("${numIsolated(spec.mmLabel)} · ${paperLabel(paper.name, lang)} · ${numIsolated(result.second.toString())} ${tr("count_unit", lang)}", 13, SUB)
                                }
                            }
                        }
                        if (customMode) {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (multiSelect) {
                                    Txt(tr("spec_selected_count", lang).replace("{n}", numIsolated(multiSelected.size.toString())), 13, SUB)
                                    Spacer(Modifier.width(8.dp))
                                    MiniButton(tr("spec_replace", lang), accent = true) {
                                        if (multiSelected.isNotEmpty()) {
                                            onRequestReplaceFill(multiSelected)
                                            multiSelect = false
                                            multiSelected = emptySet()
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    MiniButton(tr("spec_cancel", lang), accent = false) {
                                        multiSelect = false
                                        multiSelected = emptySet()
                                        selectedCell = null
                                    }
                                } else {
                                    selectedCell?.let { (r, c) ->
                                        val idx = r * info.cols + c
                                        MiniButton(tr("spec_replace", lang), accent = true) {
                                            onRequestReplaceFill(setOf(idx))
                                            selectedCell = null
                                        }
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    MiniButton(tr("spec_multi", lang), accent = false) {
                                        multiSelect = true
                                        selectedCell = null
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        PrimaryButton(tr("spec_save", lang), icon = IcDownload, onClick = onExport)
                        Spacer(Modifier.height(10.dp))
                        Box(
                            Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onPick)
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(imageVector = IcImagePlus, contentDescription = null, tint = BLUE, modifier = Modifier.size(18.dp))
                                Txt(tr("spec_repick", lang), 14, BLUE, FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // 抽屉入口
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, LINE, RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenSheet),
                cornerRadius = 20.dp,
                insideMargin = PaddingValues(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Txt(tr("spec_options", lang), 15, TXT, FontWeight.Medium)
                    }
                    Icon(imageVector = IcChevronRight, contentDescription = tr("spec_options", lang), tint = SUB, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

// ---------------- 号码照专属底部抽屉（长按规格标题滑出，整页界面在抽屉内） ----------------

@Composable
private fun CodeSheet(
    sheet: Bitmap?,
    number: String,
    onNumberChange: (String) -> Unit,
    onPick: () -> Unit,
    onExport: () -> Unit,
    onClose: () -> Unit
) {
    val config = LocalConfiguration.current
    val density = LocalDensity.current
    val lang = LocalLang.current
    val clipboard = LocalClipboardManager.current
    val pasteNumber: () -> Unit = {
        val raw = clipboard.getText()?.text.orEmpty()
        val cleaned = raw.filter { it.isDigit() || it == 'x' || it == 'X' }
            .uppercase().take(18)
        if (cleaned.isNotEmpty()) onNumberChange(cleaned)
    }
    val hPx = with(density) { config.screenHeightDp.dp.toPx() }
    val y = remember { Animatable(hPx) }
    var closing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val enterTitle = remember { Animatable(0f) }
    val enterBody = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { y.animateTo(0f, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium)) }
        launch { enterTitle.animateTo(1f, tween(260, delayMillis = 60, easing = decel)) }
        launch { enterBody.animateTo(1f, tween(260, delayMillis = 170, easing = decel)) }
    }

    val close: () -> Unit = {
        if (!closing) {
            closing = true
            scope.launch {
                y.animateTo(hPx, tween(160))
                onClose()
            }
        }
    }
    BackHandler { close() }

    val progress = (1f - y.value / hPx).coerceIn(0f, 1f)

    Box(Modifier.fillMaxSize()) {
        // 遮罩：随滑入进度淡入，点按关闭
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f * progress))
                .pointerInput(Unit) { detectTapGestures { close() } }
        )
        // 面板：从底部弹簧滑入
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .offset { IntOffset(0, y.value.roundToInt()) }
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(CARD)
                .navigationBarsPadding()
                .imePadding()
        ) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val sheetMaxH = maxHeight
                Column(Modifier.fillMaxWidth()) {
                    // 托条 + 标题（托条区域可拖拽关闭）
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = enterTitle.value
                                translationY = (1f - enterTitle.value) * 14.dp.toPx()
                            }
                            .pointerInput(Unit) {
                                detectVerticalDragGestures(
                                    onDragEnd = {
                                        if (y.value > hPx * 0.22f) close()
                                        else scope.launch {
                                            y.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
                                        }
                                    },
                                    onDragCancel = {
                                        scope.launch {
                                            y.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
                                        }
                                    }
                                ) { change, drag ->
                                    change.consume()
                                    scope.launch { y.snapTo((y.value + drag).coerceIn(0f, hPx)) }
                                }
                            }
                    ) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Box(Modifier.size(width = 40.dp, height = 4.dp).clip(CircleShape).background(LINE))
                            }
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Txt(tr("mode_code", lang), 18, TXT, FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                Txt(tr("sheet_done", lang), 14, BLUE, FontWeight.Medium, modifier = Modifier.clickable { close() })
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))

                    // 选项区：超高可滚动
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = sheetMaxH - 150.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .graphicsLayer {
                                alpha = enterBody.value
                                translationY = (1f - enterBody.value) * 14.dp.toPx()
                            }
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, LINE, RoundedCornerShape(20.dp)),
                            cornerRadius = 20.dp,
                            insideMargin = PaddingValues(20.dp)
                        ) {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                val result = sheet
                                if (result == null) {
                                    Box(
                                        Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(LIGHT_BLUE),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(imageVector = IcImage, contentDescription = tr("spec_pick_album", lang), tint = BLUE, modifier = Modifier.size(32.dp))
                                    }
                                    Spacer(Modifier.height(16.dp))
                                    Txt(tr("spec_empty_title", lang), 18, TXT, FontWeight.Bold)
                                    Spacer(Modifier.height(18.dp))
                                    PrimaryButton(tr("spec_pick_album", lang), onClick = onPick)
                                } else {
                                    LtrSegment {
                                        Box(
                                            Modifier
                                                .width(210.dp)
                                                .height(280.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .border(1.dp, LINE, RoundedCornerShape(14.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                bitmap = result.asImageBitmap(),
                                                contentDescription = tr("mode_code", lang),
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.fillMaxSize().padding(8.dp)
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(14.dp))
                                    LtrSegment {
                                        Row(
                                            Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(LIGHT_BLUE)
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                Modifier.weight(1f),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (number.isEmpty()) {
                                                    Txt(
                                                        tr("code_number_hint", lang), 15, SUB,
                                                        modifier = Modifier.fillMaxWidth(), align = TextAlign.Center
                                                    )
                                                }
                                                BasicTextField(
                                                    value = number,
                                                    onValueChange = { v ->
                                                        onNumberChange(
                                                            v.filter { it.isDigit() || it == 'x' || it == 'X' }
                                                                .uppercase().take(18)
                                                        )
                                                    },
                                                    singleLine = true,
                                                    textStyle = TextStyle(
                                                        fontSize = 15.sp, color = TXT, textAlign = TextAlign.Center
                                                    ),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Box(
                                                Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { pasteNumber() }
                                                    .padding(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = IcClipPaste,
                                                    contentDescription = tr("code_paste", lang),
                                                    tint = BLUE,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(14.dp))
                                    PrimaryButton(tr("spec_save", lang), icon = IcDownload, onClick = onExport)
                                    Spacer(Modifier.height(10.dp))
                                    Box(
                                        Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onPick)
                                            .padding(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(imageVector = IcImagePlus, contentDescription = null, tint = BLUE, modifier = Modifier.size(18.dp))
                                            Txt(tr("spec_repick", lang), 14, BLUE, FontWeight.Medium)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}


// ---------------- 混搭排版页 ----------------

@Composable
private fun MixedTab(
    paper: PaperSize,
    entries: List<MixedEntry>,
    sheet: MixedSheetResult?,
    customMode: Boolean,
    overrides: Map<Int, Bitmap>,
    onEntriesChange: (List<MixedEntry>) -> Unit,
    onPick: () -> Unit,
    onExport: () -> Unit,
    onOpenSheet: () -> Unit,
    onRequestReplaceFill: (Set<Int>) -> Unit
) {
    val lang = LocalLang.current
    val density = LocalDensity.current
    var expandedIndex by remember { mutableStateOf<Int?>(null) }
    var selectedCell by remember(sheet) { mutableStateOf<Int?>(null) }
    var multiSelect by remember(sheet) { mutableStateOf(false) }
    var multiSelected by remember(sheet) { mutableStateOf<Set<Int>>(emptySet()) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    val maxCount = 20

    // 相纸换小/换成大规格导致超容量时，自动从大规格起逐张减到放得下，每规格至少留 1 张
    LaunchedEffect(entries, paper) {
        if (entries.isEmpty()) return@LaunchedEffect
        var cur = entries
        while (!PhotoRepository.canFitMixed(cur, paper)) {
            val idx = cur.indices.filter { cur[it].count > 1 }
                .maxByOrNull { cur[it].spec.pxWidth * cur[it].spec.pxHeight }
            if (idx == null) break
            cur = cur.mapIndexed { i, e -> if (i == idx) e.copy(count = e.count - 1) else e }
        }
        if (cur != entries) onEntriesChange(cur)
    }

    fun canIncAt(index: Int): Boolean {
        val e = entries[index]
        if (e.count >= maxCount) return false
        val trial = entries.mapIndexed { i, x -> if (i == index) x.copy(count = x.count + 1) else x }
        return PhotoRepository.canFitMixed(trial, paper)
    }

    val unusedSpec = SPEC_LIST.firstOrNull { s -> entries.none { it.spec.name == s.name } }
    val canAdd = unusedSpec != null && PhotoRepository.canFitMixed(entries + MixedEntry(unusedSpec, 1), paper)

    fun update(index: Int, transform: (MixedEntry) -> MixedEntry) {
        onEntriesChange(entries.mapIndexed { i, e -> if (i == index) transform(e) else e })
    }
    fun remove(index: Int) {
        onEntriesChange(entries.filterIndexed { i, _ -> i != index })
        if (expandedIndex == index) expandedIndex = null
    }
    fun addEntry() {
        val unused = unusedSpec ?: return
        onEntriesChange(entries + MixedEntry(unused, 1))
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, LINE, RoundedCornerShape(20.dp)),
                cornerRadius = 20.dp,
                insideMargin = PaddingValues(20.dp)
            ) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    val result = sheet
                    if (result == null) {
                        Box(
                            Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(LIGHT_BLUE),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = IcImage, contentDescription = tr("spec_pick_album", lang), tint = BLUE, modifier = Modifier.size(32.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        Txt(tr("spec_empty_title", lang), 18, TXT, FontWeight.Bold)
                        Spacer(Modifier.height(18.dp))
                        PrimaryButton(tr("spec_pick_album", lang), onClick = onPick)
                    } else {
                        val cells = result.cells
                        LtrSegment {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .onSizeChanged { boxSize = it }
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, LINE, RoundedCornerShape(14.dp))
                                    .pointerInput(customMode, cells) {
                                        if (customMode) {
                                            detectTapGestures { off ->
                                                if (boxSize.width <= 0 || boxSize.height <= 0) return@detectTapGestures
                                                val sx = off.x / boxSize.width * result.bitmap.width
                                                val sy = off.y / boxSize.height * result.bitmap.height
                                                val hit = cells.indexOfFirst {
                                                    sx >= it.x && sx <= it.x + it.sw && sy >= it.y && sy <= it.y + it.sh
                                                }
                                                if (hit < 0) return@detectTapGestures
                                                if (multiSelect) {
                                                    multiSelected = if (hit in multiSelected) multiSelected - hit else multiSelected + hit
                                                } else {
                                                    selectedCell = if (selectedCell == hit) null else hit
                                                }
                                            }
                                        }
                                    }
                            ) {
                                Image(
                                    bitmap = result.bitmap.asImageBitmap(),
                                    contentDescription = tr("mode_mixed", lang),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                selectedCell?.let { idx ->
                                    cells.getOrNull(idx)?.let { MixedCellFrame(it, boxSize, result.bitmap, density) }
                                }
                                multiSelected.forEach { idx ->
                                    cells.getOrNull(idx)?.let { MixedCellFrame(it, boxSize, result.bitmap, density) }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) {
                                LtrSegment {
                                    Txt("${paperLabel(paper.name, lang)} · ${tr("mixed_total", lang).replace("{n}", numIsolated(result.count.toString()))}", 13, SUB)
                                }
                                if (result.overflowed) {
                                    Spacer(Modifier.height(2.dp))
                                    Txt(tr("mixed_overflow", lang), 12, SUB)
                                }
                            }
                        }

                        if (customMode) {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (multiSelect) {
                                    Txt(tr("spec_selected_count", lang).replace("{n}", numIsolated(multiSelected.size.toString())), 13, SUB)
                                    Spacer(Modifier.width(8.dp))
                                    MiniButton(tr("spec_replace", lang), accent = true) {
                                        if (multiSelected.isNotEmpty()) {
                                            onRequestReplaceFill(multiSelected)
                                            multiSelect = false
                                            multiSelected = emptySet()
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    MiniButton(tr("spec_cancel", lang), accent = false) {
                                        multiSelect = false
                                        multiSelected = emptySet()
                                        selectedCell = null
                                    }
                                } else {
                                    selectedCell?.let { idx ->
                                        MiniButton(tr("spec_replace", lang), accent = true) {
                                            onRequestReplaceFill(setOf(idx))
                                            selectedCell = null
                                        }
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    MiniButton(tr("spec_multi", lang), accent = false) {
                                        multiSelect = true
                                        selectedCell = null
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        entries.forEachIndexed { index, entry ->
                            val inc = canIncAt(index)
                            MixedEntryRow(
                                entry = entry,
                                expanded = expandedIndex == index,
                                canDec = entry.count > 1,
                                canInc = inc,
                                incBlocked = entry.count < maxCount && !inc,
                                onExpandToggle = {
                                    expandedIndex = if (expandedIndex == index) null else index
                                },
                                onSpecChange = { spec -> update(index) { it.copy(spec = spec) } },
                                onInc = { update(index) { it.copy(count = (it.count + 1).coerceAtMost(maxCount)) } },
                                onDec = { update(index) { it.copy(count = (it.count - 1).coerceAtLeast(1)) } },
                                onRemove = { remove(index) }
                            )
                            Spacer(Modifier.height(8.dp))
                        }

                        if (entries.size < SPEC_LIST.size) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (canAdd) LIGHT_BLUE else LINE)
                                    .clickable(enabled = canAdd) { addEntry() }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(imageVector = IcPlus, contentDescription = null, tint = if (canAdd) BLUE else SUB, modifier = Modifier.size(18.dp))
                                    Txt(tr("mixed_add", lang), 14, if (canAdd) BLUE else SUB, FontWeight.Medium)
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        PrimaryButton(tr("spec_save", lang), icon = IcDownload, onClick = onExport)
                        Spacer(Modifier.height(10.dp))
                        Box(
                            Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onPick)
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(imageVector = IcImagePlus, contentDescription = null, tint = BLUE, modifier = Modifier.size(18.dp))
                                Txt(tr("spec_repick", lang), 14, BLUE, FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, LINE, RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenSheet),
                cornerRadius = 20.dp,
                insideMargin = PaddingValues(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Txt(tr("spec_options", lang), 15, TXT, FontWeight.Medium)
                    }
                    Icon(imageVector = IcChevronRight, contentDescription = tr("spec_options", lang), tint = SUB, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun MixedEntryRow(
    entry: MixedEntry,
    expanded: Boolean,
    canDec: Boolean,
    canInc: Boolean,
    incBlocked: Boolean,
    onExpandToggle: () -> Unit,
    onSpecChange: (IdSpec) -> Unit,
    onInc: () -> Unit,
    onDec: () -> Unit,
    onRemove: () -> Unit
) {
    val lang = LocalLang.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, LINE, RoundedCornerShape(16.dp))
            .background(CARD)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(
                    Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onExpandToggle),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Txt(specLabel(entry.spec.name, lang), 16, TXT, FontWeight.Medium)
                    Icon(
                        imageVector = if (expanded) IcChevronDown else IcChevronRight,
                        contentDescription = tr("mixed_pick_spec", lang),
                        tint = SUB,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.height(2.dp))
                LtrSegment { Txt(entry.spec.mmLabel, 13, SUB) }
                if (incBlocked) {
                    Spacer(Modifier.height(2.dp))
                    LtrSegment { Txt(tr("mixed_full", lang), 12, SUB) }
                }
            }
            Icon(
                imageVector = IcTrash,
                contentDescription = tr("mixed_delete", lang),
                tint = SUB,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onRemove)
                    .padding(8.dp)
            )
            Spacer(Modifier.width(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (canDec) LIGHT_BLUE else LINE)
                        .clickable(enabled = canDec, onClick = onDec),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = IcMinus, contentDescription = "-", tint = if (canDec) BLUE else SUB, modifier = Modifier.size(16.dp))
                }
                Txt(numIsolated(entry.count.toString()), 16, TXT, FontWeight.Medium, modifier = Modifier.width(32.dp), align = TextAlign.Center)
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (canInc) LIGHT_BLUE else LINE)
                        .clickable(enabled = canInc, onClick = onInc),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = IcPlus, contentDescription = "+", tint = if (canInc) BLUE else SUB, modifier = Modifier.size(16.dp))
                }
            }
        }

        if (expanded) {
            Spacer(Modifier.height(10.dp))
            SPEC_LIST.chunked(3).forEach { rowItems ->
                LtrSegment {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        rowItems.forEach { s ->
                            val selected = s.name == entry.spec.name
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) BLUE else LINE)
                                    .clickable { onSpecChange(s) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Txt(specLabel(s.name, lang), 13, if (selected) Color.White else TXT, FontWeight.Medium)
                            }
                        }
                        repeat(3 - rowItems.size) { Box(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

/** 单个格子的高亮蓝框（按预览缩放比换算到屏幕坐标）。 */
@Composable
private fun CellFrame(    r: Int,
    c: Int,
    info: LayoutInfo,
    boxSize: IntSize,
    sheetBmp: Bitmap,
    density: Density
) {
    val gap = PhotoPaper.GAP_PX
    val leftPx = info.startX + c * (info.sw + gap)
    val topPx = info.startY + r * (info.sh + gap)
    val scaleX = boxSize.width.toFloat() / sheetBmp.width
    val scaleY = boxSize.height.toFloat() / sheetBmp.height
    with(density) {
        Box(
            Modifier
                .offset((leftPx * scaleX).toDp(), (topPx * scaleY).toDp())
                .size((info.sw * scaleX).toDp(), (info.sh * scaleY).toDp())
                .border(3.dp, BLUE, RoundedCornerShape(6.dp))
        )
    }
}

/** 混搭单个格子的高亮蓝框（按预览缩放比换算到屏幕坐标）。 */
@Composable
private fun MixedCellFrame(
    cell: MixedCell,
    boxSize: IntSize,
    sheetBmp: Bitmap,
    density: Density
) {
    val scaleX = boxSize.width.toFloat() / sheetBmp.width
    val scaleY = boxSize.height.toFloat() / sheetBmp.height
    with(density) {
        Box(
            Modifier
                .offset((cell.x * scaleX).toDp(), (cell.y * scaleY).toDp())
                .size((cell.sw * scaleX).toDp(), (cell.sh * scaleY).toDp())
                .border(3.dp, BLUE, RoundedCornerShape(6.dp))
        )
    }
}

/** 抽屉/信息行内的小按钮。 */
@Composable
private fun MiniButton(text: String, accent: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (accent) BLUE else LIGHT_BLUE)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Txt(text, 12, if (accent) Color.White else BLUE, FontWeight.Medium)
    }
}

/** 横向等宽分段选择器：顺序固定，不随语言 RTL 翻转，避免布局与触摸命中方向错位。 */
@Composable
private fun LtrSegment(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { content() }
}

@Composable
private fun OptionsSheet(
    spec: IdSpec,
    paper: PaperSize,
    borderOn: Boolean,
    borderMode: String,
    customMode: Boolean,
    mixed: Boolean,
    onSelect: (IdSpec) -> Unit,
    onPaperChange: (PaperSize) -> Unit,
    onBorderChange: (Boolean) -> Unit,
    onBorderModeChange: (String) -> Unit,
    onCustomChange: (Boolean) -> Unit,
    onClose: () -> Unit
) {
    val config = LocalConfiguration.current
    val density = LocalDensity.current
    val lang = LocalLang.current
    val hPx = with(density) { config.screenHeightDp.dp.toPx() }
    val y = remember { Animatable(hPx) }
    var closing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val enterTitle = remember { Animatable(0f) }
    val enterGroup1 = remember { Animatable(0f) }
    val enterGroup2 = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { y.animateTo(0f, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium)) }
        launch { enterTitle.animateTo(1f, tween(260, delayMillis = 60, easing = decel)) }
        launch { enterGroup1.animateTo(1f, tween(260, delayMillis = 170, easing = decel)) }
        launch { enterGroup2.animateTo(1f, tween(260, delayMillis = 280, easing = decel)) }
    }

    val close: () -> Unit = {
        if (!closing) {
            closing = true
            scope.launch {
                y.animateTo(hPx, tween(160))
                onClose()
            }
        }
    }
    BackHandler { close() }

    val progress = (1f - y.value / hPx).coerceIn(0f, 1f)

    Box(Modifier.fillMaxSize()) {
        // 遮罩：随滑入进度淡入，点按关闭
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f * progress))
                .pointerInput(Unit) { detectTapGestures { close() } }
        )
        // 面板：从底部弹簧滑入
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .offset { IntOffset(0, y.value.roundToInt()) }
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(CARD)
                .navigationBarsPadding()
        ) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val sheetMaxH = maxHeight
                Column(Modifier.fillMaxWidth()) {
                    // 托条 + 标题（托条区域可拖拽关闭）
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = enterTitle.value
                                translationY = (1f - enterTitle.value) * 14.dp.toPx()
                            }
                            .pointerInput(Unit) {
                                detectVerticalDragGestures(
                                    onDragEnd = {
                                        if (y.value > hPx * 0.22f) close()
                                        else scope.launch {
                                            y.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
                                        }
                                    },
                                    onDragCancel = {
                                        scope.launch {
                                            y.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
                                        }
                                    }
                                ) { change, drag ->
                                    change.consume()
                                    scope.launch { y.snapTo((y.value + drag).coerceIn(0f, hPx)) }
                                }
                            }
                    ) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Box(Modifier.size(width = 40.dp, height = 4.dp).clip(CircleShape).background(LINE))
                            }
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Txt(tr("sheet_title", lang), 18, TXT, FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                Txt(tr("sheet_done", lang), 14, BLUE, FontWeight.Medium, modifier = Modifier.clickable { close() })
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))

                    // 选项区：超高可滚动，避免内容被挤压塌缩
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = sheetMaxH - 150.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                    ) {
                        // 组1：规格 + 相纸（错峰上浮）
                        Column(
                            Modifier.graphicsLayer {
                                alpha = enterGroup1.value
                                translationY = (1f - enterGroup1.value) * 14.dp.toPx()
                            }
                        ) {
                            if (!mixed) {
                                Txt(tr("sheet_spec", lang), 15, TXT, FontWeight.Medium)
                                Spacer(Modifier.height(6.dp))
                                SheetCard {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Txt(specLabel(spec.name, lang), 16, BLUE, FontWeight.Medium)
                                            Spacer(Modifier.height(2.dp))
                                            LtrSegment {
                                                Txt("${numIsolated(spec.mmLabel)} · ${numIsolated(PhotoRepository.paperCount(spec, paper).toString())} ${tr("count_unit", lang)}", 13, SUB)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    SPEC_LIST.chunked(3).forEach { rowItems ->
                                        LtrSegment {
                                            Row(
                                                Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                rowItems.forEach { s ->
                                                    val selected = s.name == spec.name
                                                    Box(
                                                        Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(if (selected) BLUE else LINE)
                                                            .clickable { onSelect(s) }
                                                            .padding(vertical = 10.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Txt(specLabel(s.name, lang), 13, if (selected) Color.White else TXT, FontWeight.Medium)
                                                    }
                                                }
                                                repeat(3 - rowItems.size) { Box(Modifier.weight(1f)) }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(16.dp))
                            }

                            Txt(tr("sheet_paper", lang), 15, TXT, FontWeight.Medium)
                            Spacer(Modifier.height(6.dp))
                            SheetCard {
                                LtrSegment {
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(LINE)
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        PAPER_LIST.forEach { p ->
                                            val selected = p.name == paper.name
                                            Box(
                                                Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(if (selected) BLUE else Color.Transparent)
                                                    .clickable { onPaperChange(p) }
                                                    .padding(vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Txt(paperLabel(p.name, lang), 13, if (selected) Color.White else TXT, FontWeight.Medium)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // 组2：边框 + 自定义（错峰上浮）
                        Column(
                            Modifier.graphicsLayer {
                                alpha = enterGroup2.value
                                translationY = (1f - enterGroup2.value) * 14.dp.toPx()
                            }
                        ) {
                            Txt(tr("sheet_border", lang), 15, TXT, FontWeight.Medium)
                            Spacer(Modifier.height(6.dp))
                            SheetCard {
                                SettingSwitchRow(
                                    title = tr("sheet_border_title", lang),
                                    checked = borderOn,
                                    onChange = onBorderChange
                                )
                                if (borderOn) {
                                    Spacer(Modifier.fillMaxWidth().height(1.dp).background(LINE))
                                    Spacer(Modifier.height(12.dp))
                                    LtrSegment {
                                        Row(
                                            Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(LINE)
                                                .padding(4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            listOf(SettingsRepository.BORDER_FIXED to tr("sheet_fixed", lang), SettingsRepository.BORDER_SMART to tr("sheet_smart", lang)).forEach { (key, label) ->
                                                val selected = borderMode == key
                                                Box(
                                                    Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (selected) BLUE else Color.Transparent)
                                                        .clickable { onBorderModeChange(key) }
                                                        .padding(vertical = 10.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Txt(label, 13, if (selected) Color.White else TXT, FontWeight.Medium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            SheetCard {
                                SettingSwitchRow(
                                    title = tr("sheet_custom", lang),
                                    checked = customMode,
                                    onChange = onCustomChange
                                )
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

/** 抽屉内自绘白卡：固定填满宽度，避免库内 Card 内部列宽测量塌缩。 */
@Composable
private fun SheetCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, LINE, RoundedCornerShape(16.dp))
            .background(CARD)
            .padding(16.dp),
        content = content
    )
}


// ---------------- 设置页 ----------------

@Composable
private fun SettingsTab(
    format: String,
    lang: Lang,
    onFormatChange: (String) -> Unit,
    onLangChange: (Lang) -> Unit,
    onOpenOss: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)
    ) {
        // 保存格式
        Txt(tr("settings_export", lang), 15, TXT, FontWeight.Medium)
        Spacer(Modifier.height(10.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, LINE, RoundedCornerShape(20.dp)),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(16.dp)
        ) {
            Column {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Txt(tr("settings_format", lang), 15, TXT, FontWeight.Medium)
                    }
                }
                Spacer(Modifier.height(12.dp))
                LtrSegment {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(LINE)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (format == SettingsRepository.FORMAT_IMAGE) BLUE else Color.Transparent)
                                .clickable { onFormatChange(SettingsRepository.FORMAT_IMAGE) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Txt(tr("settings_image", lang), 14, if (format == SettingsRepository.FORMAT_IMAGE) Color.White else TXT, FontWeight.Medium)
                        }
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (format == SettingsRepository.FORMAT_PDF) BLUE else Color.Transparent)
                                .clickable { onFormatChange(SettingsRepository.FORMAT_PDF) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Txt("PDF", 14, if (format == SettingsRepository.FORMAT_PDF) Color.White else TXT, FontWeight.Medium)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // 语言
        Txt(tr("settings_language", lang), 15, TXT, FontWeight.Medium)
        Spacer(Modifier.height(10.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, LINE, RoundedCornerShape(20.dp)),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(16.dp)
        ) {
            Column {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Txt(tr("settings_language", lang), 15, TXT, FontWeight.Medium)
                    }
                }
                Spacer(Modifier.height(12.dp))
                LtrSegment {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(LINE)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Lang.values().forEach { item ->
                            val selected = lang == item
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) BLUE else Color.Transparent)
                                    .clickable { onLangChange(item) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Txt(
                                    item.nativeLabel, 14,
                                    if (selected) Color.White else TXT, FontWeight.Medium,
                                    fontFamily = if (item == Lang.UG) UG_FONT_FAMILY else FontFamily.Default
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, LINE, RoundedCornerShape(20.dp)),
            cornerRadius = 20.dp,
            insideMargin = PaddingValues(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().clickable { onOpenOss() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Txt(tr("settings_oss", lang), 15, TXT, FontWeight.Medium)
                    Spacer(Modifier.height(2.dp))
                    Txt(tr("settings_oss_sub", lang), 12, SUB)
                }
                Icon(imageVector = IcChevronRight, contentDescription = null, tint = SUB, modifier = Modifier.size(20.dp))
            }
        }

        // 署名
        Spacer(Modifier.height(32.dp))
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.osmanli_mark),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(34.dp)
            )
            Spacer(Modifier.height(8.dp))
            Txt("Osmanli", 13, SUB, FontWeight.Medium)
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    subtitle: String? = null
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Txt(title, 15, TXT, FontWeight.Medium)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Txt(subtitle, 12, SUB)
            }
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** 命中某张证件照格子，返回 (行, 列)。 */
private fun hitTest(info: LayoutInfo, sx: Float, sy: Float): Pair<Int, Int>? {
    val gap = PhotoPaper.GAP_PX
    val c = ((sx - info.startX) / (info.sw + gap)).toInt()
    val r = ((sy - info.startY) / (info.sh + gap)).toInt()
    if (c !in 0 until info.cols || r !in 0 until info.rows) return null
    val cx = info.startX + c * (info.sw + gap)
    val cy = info.startY + r * (info.sh + gap)
    if (sx < cx || sx > cx + info.sw || sy < cy || sy > cy + info.sh) return null
    return r to c
}

// ---------------- 通用组件 ----------------

@Composable
private fun PrimaryButton(text: String, icon: ImageVector? = null, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BLUE)
            .clickable(onClick = onClick)
            .padding(horizontal = 28.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (icon != null) Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Txt(text, 15, Color.White, FontWeight.Medium)
        }
    }
}

@Composable
private fun Txt(
    text: String,
    size: Int = 14,
    color: Color = TXT,
    weight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier,
    align: TextAlign? = null,
    fontFamily: FontFamily? = null
) {
    val lang = LocalLang.current
    val display = if (lang == Lang.UG) text.markRlmBeforeDigits() else text
    BasicText(
        text = display,
        modifier = modifier,
        style = TextStyle(
            fontSize = size.sp,
            color = color,
            fontWeight = weight,
            fontFamily = fontFamily ?: if (lang == Lang.UG) UG_FONT_FAMILY else FontFamily.Default,
            textAlign = align ?: TextAlign.Start
        )
    )
}

// ---------------- 图标（Lucide 描边） ----------------
private fun lucide(d: String): ImageVector {
    val b = ImageVector.Builder("lucide", 24.dp, 24.dp, 24f, 24f)
    b.addPath(
        pathData = PathParser().parsePathString(d).toNodes(),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    )
    return b.build()
}

private val EmptyIcon = ImageVector.Builder(
    name = "empty", defaultWidth = 24.dp, defaultHeight = 24.dp,
    viewportWidth = 24f, viewportHeight = 24f
).build()

private val IcHistory: ImageVector by lazy {
    lucide("M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8 M3 3v5h5 M12 7v5l4 2")
}
private val IcLayoutGrid: ImageVector by lazy {
    lucide("M4 3H9A1 1 0 0 1 10 4V9A1 1 0 0 1 9 10H4A1 1 0 0 1 3 9V4A1 1 0 0 1 4 3Z M15 3H20A1 1 0 0 1 21 4V9A1 1 0 0 1 20 10H15A1 1 0 0 1 14 9V4A1 1 0 0 1 15 3Z M15 14H20A1 1 0 0 1 21 15V20A1 1 0 0 1 20 21H15A1 1 0 0 1 14 20V15A1 1 0 0 1 15 14Z M4 14H9A1 1 0 0 1 10 15V20A1 1 0 0 1 9 21H4A1 1 0 0 1 3 20V15A1 1 0 0 1 4 14Z")
}
private val IcGear: ImageVector by lazy {
    lucide("M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0z")
}
private val IcImage: ImageVector by lazy {
    lucide("M21 15l-5-5L5 21 M4 3h16a1 1 0 0 1 1 1v16a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1z M8.5 10a1.5 1.5 0 1 0 0-3 1.5 1.5 0 0 0 0 3z")
}

private val IcChevronRight: ImageVector by lazy {
    lucide("M9 6l6 6-6 6")
}
private val IcChevronDown: ImageVector by lazy {
    lucide("M6 9l6 6 6-6")
}

private val IcDownload: ImageVector by lazy {
    lucide("M12 15V3 M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4 M7 10l5 5 5-5")
}
private val IcImagePlus: ImageVector by lazy {
    lucide("M16 5h6 M19 2v6 M21 11.5V19a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h7.5 M21 15l-3.086-3.086a2 2 0 0 0-2.828 0L6 21 M7 9a2 2 0 1 0 4 0 2 2 0 1 0-4 0z")
}

private val IcMinus: ImageVector by lazy { lucide("M5 12h14") }
private val IcPlus: ImageVector by lazy { lucide("M5 12h14 M12 5v14") }
private val IcTrash: ImageVector by lazy {
    lucide("M3 6h18 M8 6V4a1 1 0 0 1 1-1h6a1 1 0 0 1 1 1v2 M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6 M10 11v6 M14 11v6")
}
private val IcClipPaste: ImageVector by lazy {
    lucide("M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2 M9 2h6v4H9z M8 13h8 M8 17h5")
}

/** 反射把 COUI 主题全部文本样式的字体替换为指定字体（库内部类不对外暴露 Kotlin 符号）。 */
private fun applyUghFontToCouiStyles(styles: Any, family: FontFamily): Any {
    val clazz = styles.javaClass
    val getterSuffixes = listOf(
        "DisplayL", "Display", "DisplayM", "DisplayS", "DisplayXS",
        "HeadlineL", "HeadlineM", "HeadlineS", "HeadlineXS",
        "BodyXL", "BodyL", "BodyM", "BodyS", "BodyXS",
        "ButtonL", "ButtonM", "ButtonS", "Description", "Caption", "Tag"
    )
    val newStyles = getterSuffixes.map { suffix ->
        val getter = clazz.getMethod("get$suffix")
        val ts = getter.invoke(styles) as TextStyle
        ts.copy(fontFamily = family)
    }
    val copy = clazz.getMethod("copy", *Array(20) { TextStyle::class.java })
    return copy.invoke(styles, *newStyles.toTypedArray()) as Any
}
