package com.quickloan.trustim.utils

import android.content.Context
import com.tencent.mmkv.MMKV

object Help {
    private lateinit var kv: MMKV

    fun initMMKV(context: Context) {
        MMKV.initialize(context)
        kv = MMKV.defaultMMKV()
    }

    /**
     * 存储，自动识别
     */
    private fun <T> save(code: String, content: T) {
        when (content) {
            is String  -> kv.encode(code, content as String)
            is Int     -> kv.encode(code, content as Int)
            is Double  -> kv.encode(code, content as Double)
            is Float   -> kv.encode(code, content as Float)
            is Boolean -> kv.encode(code, content as Boolean)
            is Long    -> kv.encode(code, content as Long)
        }
    }

    /**
     * 获取，需要指定类型
     * **/
    private fun getString(code: String, defaultValue: String? = "") = kv.decodeString(code, defaultValue!!).toString()

    private fun getInt(code: String, defaultValue: Int? = 0) = kv.decodeInt(code, defaultValue!!)

    private fun getDouble(code: String, defaultValue: Double? = "0".toDouble()) = kv.decodeDouble(code, defaultValue!!)

    private fun getFloat(code: String, defaultValue: Float? = 0F) = kv.decodeFloat(code, defaultValue!!)

    private fun getBoolean(code: String, defaultValue: Boolean? = false) = kv.decodeBool(code, defaultValue!!)

    private fun getLong(code: String, defaultValue: Long? = 0L)= kv.decodeLong(code, defaultValue!!)

    var isLogin : Boolean
        set(value) = save("isLogin",value)
        get() = getBoolean("isLogin")

    var lang : String
        set(value) = save("lang",value)
        get() = getString("lang")

    fun isRtl() = lang == "ar" || lang == "ur" || lang == "fa" || lang == "he"
}