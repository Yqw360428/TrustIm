package com.quickloan.trustim.base

import android.app.Application
import com.quickloan.trustim.utils.Help
import kotlin.properties.Delegates

class App : Application() {
    companion object{
        var instance by Delegates.notNull<App>()
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        Help.initMMKV(this)
    }
}