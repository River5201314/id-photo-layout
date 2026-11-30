package com.osmanjan.idphoto.repo

import android.content.Context

/**
 * 用户偏好设置持久化（SharedPreferences）。
 * - format：保存格式，"image"（JPEG）或 "pdf"
 * - border：是否给每张证件照加黑色细边框（裁切参考线）
 * - customMode：自定义模式，开启后可单独点选排版中的某一张
 */
object SettingsRepository {

    private const val PREF = "idphoto_settings"
    private const val KEY_FORMAT = "format"
    private const val KEY_BORDER = "border"
    private const val KEY_CUSTOM = "custom_mode"
    private const val KEY_PAPER = "paper"
    private const val KEY_BORDER_MODE = "border_mode"
    private const val KEY_LANG = "language"

    const val FORMAT_IMAGE = "image"
    const val FORMAT_PDF = "pdf"
    const val DEFAULT_PAPER = "6 寸"
    const val BORDER_FIXED = "fixed"
    const val BORDER_SMART = "smart"
    const val LANG_ZH = "zh"
    const val LANG_UG = "ug"

    fun loadBorderMode(context: Context): String =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getString(KEY_BORDER_MODE, BORDER_FIXED) ?: BORDER_FIXED

    fun saveBorderMode(context: Context, mode: String) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().putString(KEY_BORDER_MODE, mode).apply()
    }

    fun loadFormat(context: Context): String =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getString(KEY_FORMAT, FORMAT_IMAGE) ?: FORMAT_IMAGE

    fun saveFormat(context: Context, format: String) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().putString(KEY_FORMAT, format).apply()
    }

    fun loadBorder(context: Context): Boolean =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getBoolean(KEY_BORDER, true)

    fun saveBorder(context: Context, on: Boolean) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_BORDER, on).apply()
    }

    fun loadCustomMode(context: Context): Boolean =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getBoolean(KEY_CUSTOM, false)

    fun saveCustomMode(context: Context, on: Boolean) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_CUSTOM, on).apply()
    }

    fun loadPaperName(context: Context): String =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getString(KEY_PAPER, DEFAULT_PAPER) ?: DEFAULT_PAPER

    fun savePaperName(context: Context, name: String) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().putString(KEY_PAPER, name).apply()
    }

    fun loadLang(context: Context): String =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getString(KEY_LANG, LANG_ZH) ?: LANG_ZH

    fun saveLang(context: Context, code: String) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().putString(KEY_LANG, code).apply()
    }
}
