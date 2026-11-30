package com.osmanjan.idphoto.i18n

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import com.osmanjan.idphoto.R

/**
 * 应用支持的语言。code 用于持久化，nativeLabel 是该语言对自己的称呼（用于切换按钮）。
 */
enum class Lang(val code: String, val nativeLabel: String) {
    ZH("zh", "中文"),
    UG("ug", "ئۇيغۇرچە");

    companion object {
        fun fromCode(code: String?): Lang = if (code == UG.code) UG else ZH
    }
}

/** 当前语言的 CompositionLocal，组件内直接取，不必逐层传参。 */
val LocalLang = compositionLocalOf { Lang.ZH }

/**
 * 维语全局强制使用打包进 APK 的这款 TTF，不依赖系统字体是否覆盖维文。
 * 中文界面仍走系统默认字体。
 */
val UG_FONT_FAMILY: FontFamily = FontFamily(Font(R.font.ukijtor))

/**
 * 文案字典：key → 中文 / 维语。
 * 以后改语言、改翻译只需要改这张表；带占位符的文案在组件内用 {n} / {dest} 拼接。
 */
private val STRINGS: Map<String, Pair<String, String>> = mapOf(
    // 导航 / 顶栏
    "nav_record" to ("记录" to "خاتىرە"),
    "nav_settings" to ("设置" to "تەڭشەكلەر"),
    "title_record" to ("记录" to "خاتىرە"),
    "title_spec" to ("规格" to "ئۆلچەم"),
    "title_settings" to ("设置" to "تەڭشەكلەر"),
    "sub_record" to ("导出过的证件照会显示在这里" to "چىقىرىلغان كىملىك رەسىملىرى بۇ يەردە كۆرۈنىدۇ"),
    "sub_spec" to ("选择照片、规格并排版导出" to "رەسىم، ئۆلچەم تاللاپ رەتلەپ چىقىرىڭ"),
    "sub_settings" to ("偏好、隐私与关于" to "تەڭشەك، شەخسىيەت ۋە قوللىما"),

    // 记录页
    "record_empty_title" to ("暂无导出记录" to "خاتىرە يوق"),
    "record_empty_sub" to ("在规格页选择照片并排版后，导出结果会显示在这里" to "ئۆلچەم بەتتە رەسىم تاللاپ رەتلىگەندىن كېيىن، چىقىرىلغان نەتىجە بۇ يەردە كۆرۈنىدۇ"),
    "record_recent" to ("最近导出" to "يېقىنقى چىقىرىلغانلار"),
    "record_clear" to ("清理" to "تازىلاش"),
    "record_cleared" to ("记录已清空" to "خاتىرە تازىلاندى"),
    "record_resave_pdf" to ("PDF 暂不支持再次保存" to "PDF نى قايتا ساقلاش قوللانمايدۇ"),
    "record_preview" to ("预览" to "كۆرۈش"),
    "record_save_again" to ("保存到相册" to "ئامبارغا ساقلاش"),
    "record_clear_title" to ("清空记录？" to "خاتىرە تازىلانسۇن؟"),
    "record_clear_msg" to ("将删除本地导出记录，相册原图不受影响" to "يەرلىك چىقىرىلغان خاتىرىلەر ئۆچۈرۈلىدۇ، ئالبومدىكى ئەسلى رەسىملەرگە تەسىر يەتمەيدۇ"),
    "count_unit" to ("张" to "دانە"),

    // 规格页
    "spec_empty_title" to ("还没有选择照片" to "رەسىم تاللانمىغان"),
    "spec_empty_sub" to ("从相册选择一张证件照，自动排版到相纸" to "ئالبومدىن بىر كىملىك رەسىم تاللاڭ، ئاپتوماتىك رەتلىنىدۇ"),
    "spec_pick_album" to ("从相册选择" to "ئالبومدىن تاللاش"),
    "spec_hint_select" to ("点选预览中的某一张照片进行单独调整" to "ئالدىن كۆرۈشتىكى بىر رەسىمنى تاللاپ ئايرىم تەڭشەڭ"),
    "spec_hint_selected" to ("已选中第 {n} 张" to "{n}-نچى رەسىم تاللاندى"),
    "spec_hint_multi_pick" to ("勾选要替换的多张照片，再点「替换」选一张图铺到这些位置" to "ئالماشتۇرىدىغان بىر نەچچە رەسىمنى بەلگىلەپ، «ئالماشتۇرۇش»نى بېسىپ بىر رەسىمنى شۇ يەرلەرگە قويۇڭ"),
    "spec_hint_multi_done" to ("已勾选 {n} 张，点「替换」选一张图铺到这些位置" to "{n} رەسىم بەلگىلەندى، «ئالماشتۇرۇش»نى بېسىپ بىر رەسىم قويۇڭ"),
    "spec_selected_count" to ("已选 {n}" to "تاللانغان {n}"),
    "spec_replace" to ("替换" to "ئالماشتۇرۇش"),
    "spec_cancel" to ("取消" to "بىكار قىلىش"),
    "spec_multi" to ("多选" to "كۆپ تاللاش"),
    "spec_save" to ("保存到本地" to "يەرلىككە ساقلاش"),
    "spec_repick" to ("重新选择照片" to "قايتا رەسىم تاللاش"),
    "spec_options" to ("排版选项" to "رەتلەش تاللانمىلىرى"),
    "spec_options_sub" to ("规格 · 相纸 · 边框 · 自定义" to "ئۆلچەم · قەغەز · رامكا · ئىختىيارى"),

    // 混搭排版
    "mode_single" to ("单规格" to "تاق ئۆلچەم"),
    "mode_mixed" to ("混搭" to "ئارىلاش"),
    "mixed_add" to ("添加规格" to "ئۆلچەم قوشۇش"),
    "mixed_delete" to ("删除" to "ئۆچۈرۈش"),
    "mixed_total" to ("共 {n} 张" to "جەمئىي {n} دانە"),
    "mixed_pick_spec" to ("选择规格" to "ئۆلچەم تاللاش"),
    "mixed_overflow" to ("部分照片超出相纸，已省略" to "بىر قىسمى قەغەزدىن ھالقىپ قالدى، قالدۇرۇلدى"),
    "mixed_full" to ("相纸已满" to "قەغەز تولدى"),
    "mixed_empty_entry" to ("先添加一个规格" to "ئاۋۋال ئۆلچەم قوشۇڭ"),
    "mixed_count" to ("张数" to "سانى"),

    // 号码照（隐藏分支）
    "mode_code" to ("号码照" to "نومۇرلۇق رەسىم"),
    "code_number_hint" to ("请输入身份证号码" to "كىملىك نومۇرىنى كىرگۈزۈڭ"),
    "code_spec" to ("照片规格" to "رەسىم ئۆلچىمى"),
    "code_empty_number" to ("请先输入号码" to "ئاۋۋال نومۇر كىرگۈزۈڭ"),
    "code_record_label" to ("号码照" to "نومۇرلۇق رەسىم"),
    "code_paste" to ("粘贴" to "چاپلاش"),

    // 选项抽屉
    "sheet_title" to ("排版选项" to "رەتلەش تاللانمىلىرى"),
    "sheet_done" to ("完成" to "تامام"),
    "sheet_spec" to ("证件照规格" to "كىملىك رەسىم ئۆلچىمى"),
    "sheet_paper" to ("相纸尺寸" to "قەغەز ئۆلچىمى"),
    "sheet_border" to ("边框" to "رامكا"),
    "sheet_border_title" to ("黑色边框" to "قارا رامكا"),
    "sheet_border_sub" to ("每张证件照外围加裁切参考线" to "ھەر رەسىمنىڭ ئەتراپىغا كېسىش سىزىقى قوشۇلىدۇ"),
    "sheet_border_mode" to ("边框模式" to "رامكا ھالىتى"),
    "sheet_border_mode_sub" to ("智能按底色判断，固定始终画框" to "ئەقلىي ئاساسىي رەڭگە قاراپ بەلگىلەيدۇ، مۇقىم ھەمىشە رامكا سىزىلىدۇ"),
    "sheet_fixed" to ("固定" to "مۇقىم"),
    "sheet_smart" to ("智能" to "ئەقلىي"),
    "sheet_custom" to ("自定义模式" to "ئىختىيارى ھالەت"),
    "sheet_custom_sub" to ("单独点选并多选替换排版中的照片" to "رەتلىكىدىكى رەسىملەرنى ئايرىم تاللاپ كۆپ ئالماشتۇرۇش"),

    // 设置页
    "settings_export" to ("导出" to "چىقىرىش"),
    "settings_format" to ("保存格式" to "ساقلاش فورماتى"),
    "settings_format_sub" to ("图片（JPEG）或 PDF" to "رەسىم (JPEG) ياكى PDF"),
    "settings_image" to ("图片" to "رەسىم"),
    "settings_note" to ("相纸尺寸、边框与自定义模式在规格页设置" to "قەغەز ئۆلچىمى، رامكا ۋە ئىختىيارى ھالەت ئۆلچەم بەتتە تەڭشىلىدۇ"),
    "settings_language" to ("语言" to "تىل"),
    "settings_language_sub" to ("选择应用显示语言" to "ئەپنىڭ كۆرۈنۈش تىلىنى تاللاڭ"),
    "settings_oss" to ("开源库" to "ئوچۇق كود كۇتۇبخانىلىرى"),
    "settings_oss_sub" to ("本应用使用的开源组件及许可" to "بۇ ئەپ ئىشلەتكەن ئوچۇق كود كومپونېنتلىرى ۋە ئىجازەتنامىسى"),
    "oss_title" to ("开源库" to "ئوچۇق كود كۇتۇبخانىلىرى"),
    "oss_apache" to ("Apache-2.0" to "Apache-2.0"),
    "oss_mpl" to ("MPL-2.0" to "MPL-2.0"),
    "oss_lgpl" to ("LGPL-2.1+" to "LGPL-2.1+"),
    "oss_note" to ("感谢以下开源项目的贡献" to "تۆۋەندىكى ئوچۇق كود تۈرلىرىگە رەھمەت"),

    // 提示
    "toast_read_fail" to ("图片读取失败" to "رەسىمنى ئوقۇش مەغلۇپ بولدى"),
    "toast_pick_first" to ("请先选择照片" to "ئاۋۋال رەسىم تاللاڭ"),
    "toast_saved" to ("已保存到 {dest}" to "{dest} غا ساقلاندى"),
    "toast_save_fail" to ("保存失败，请重试" to "ساقلاش مەغلۇپ بولدى، قايتا سىناڭ"),

    // 证件照规格名（内部仍以中文 name 作标识，这里只换显示名）
    "name_spec_一寸" to ("一寸" to "1 سۇن"),
    "name_spec_小一寸" to ("小一寸" to "كىچىك 1 سۇن"),
    "name_spec_大一寸" to ("大一寸" to "چوڭ 1 سۇن"),
    "name_spec_二寸" to ("二寸" to "2 سۇن"),
    "name_spec_小二寸" to ("小二寸" to "كىچىك 2 سۇن"),
    "name_spec_签证照" to ("签证照" to "ۋىزا رەسىمى"),

    // 相纸名
    "name_paper_5 寸" to ("5 寸" to "5 سۇن"),
    "name_paper_6 寸" to ("6 寸" to "6 سۇن"),
    "name_paper_7 寸" to ("7 寸" to "7 سۇن"),
    "name_paper_A4" to ("A4" to "A4")
)

/** 规格显示名：中文原样，维语取字典翻译，缺省回退原名。 */
fun specLabel(name: String, lang: Lang): String =
    if (lang == Lang.ZH) name else STRINGS["name_spec_$name"]?.second ?: name

/** 相纸显示名：中文原样，维语取字典翻译，缺省回退原名。 */
fun paperLabel(name: String, lang: Lang): String =
    if (lang == Lang.ZH) name else STRINGS["name_paper_$name"]?.second ?: name

/** 取某条文案；找不到时返回 key 本身，便于排查漏翻。 */
fun tr(key: String, lang: Lang): String =
    STRINGS[key]?.let { if (lang == Lang.ZH) it.first else it.second } ?: key
