package com.osmanjan.idphoto.model

import kotlin.math.roundToInt

/**
 * 证件照规格。尺寸先按毫米记录，输出像素按 300 DPI 换算。
 */
data class IdSpec(
    val name: String,
    val widthMm: Double,
    val heightMm: Double
) {
    val pxWidth: Int = (widthMm * 300.0 / 25.4).roundToInt()
    val pxHeight: Int = (heightMm * 300.0 / 25.4).roundToInt()

    val mmLabel: String get() = "${widthMm.toInt()}×${heightMm.toInt()} mm"
}

/** 常用证件照规格表（竖版）。 */
val SPEC_LIST: List<IdSpec> = listOf(
    IdSpec("一寸", 25.0, 35.0),
    IdSpec("小一寸", 22.0, 32.0),
    IdSpec("大一寸", 33.0, 48.0),
    IdSpec("二寸", 35.0, 49.0),
    IdSpec("小二寸", 35.0, 45.0),
    IdSpec("签证照", 33.0, 48.0)
)

/** 相纸尺寸（毫米，横版为主；A4 为竖版），300 DPI 换算像素。 */
data class PaperSize(
    val name: String,
    val widthMm: Double,
    val heightMm: Double
) {
    val pxWidth: Int = (widthMm * 300.0 / 25.4).roundToInt()
    val pxHeight: Int = (heightMm * 300.0 / 25.4).roundToInt()
    val mmLabel: String get() = "${widthMm.toInt()}×${heightMm.toInt()} mm"
}

/** 可选相纸表，默认 6 寸横版。 */
val PAPER_LIST: List<PaperSize> = listOf(
    PaperSize("5 寸", 127.0, 89.0),
    PaperSize("6 寸", 152.0, 102.0),
    PaperSize("7 寸", 178.0, 127.0),
    PaperSize("A4", 210.0, 297.0)
)

object PhotoPaper {
    const val GAP_PX = 12
}

/** 混搭排版中的一条目：某规格要印的张数（同一张底片裁切）。 */
data class MixedEntry(
    val spec: IdSpec,
    val count: Int
)
