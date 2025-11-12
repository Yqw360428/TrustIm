package com.quickloan.trustim.utils

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.quickloan.trustim.base.App

/**
 * 语言工具类
 */
object LanguageUtil {

    /**
     * 当前语言
     */
    fun currentLanguage(): Pair<String, String> {
        val locale = App.instance.resources.configuration.locales[0]
        return Pair(locale.language, locale.country)
    }

    /**
     * 更换语言
     */
    fun changeLanguage(code: String, myCode: String) {
        Help.lang = myCode
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
    }

}