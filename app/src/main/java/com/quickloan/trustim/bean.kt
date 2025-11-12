package com.quickloan.trustim

/**
 * 网络返回的通用结构
 */
open class BaseResponse<T>(
    open val code: Int? = null,
    open val msg: String? = null,
    open val data: T? = null
) {
    //请求成功
    val success: Boolean
        get() = code == 0
}

/**
 * 开始请求响应
 */
class StartResponse<T> : BaseResponse<T>()

/**
 * 请求成功响应
 */
class SuccessResponse<T>(override val data: T?) : BaseResponse<T>(data = data)

/**
 * 请求失败响应
 */
class FailResponse<T>(override val code: Int?, override val msg: String?) :
    BaseResponse<T>(code, msg)

/**
 * 请求结束响应
 */
class CompletionResponse<T> : BaseResponse<T>()

/**
 * 语言列表
 */
data class LangInfo(val lang: MutableList<Lang>)

data class Lang(
    val langeId: Int,
    val langName: String,
    val langCode: String,
    var isSelect: Boolean = false
)

/**
 * 主页导航栏
 */
data class TabBean(
    val selectIcon: Int,
    val unSelectIcon: Int,
    val text : String,
    var isSelect : Boolean = false
)

/**
 * 发现页数据
 */
data class FindBean(val id : Int)

