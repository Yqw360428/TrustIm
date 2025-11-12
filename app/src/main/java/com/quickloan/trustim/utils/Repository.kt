package com.quickloan.trustim.utils

import com.quickloan.trustim.BaseResponse
import com.quickloan.trustim.CompletionResponse
import com.quickloan.trustim.FailResponse
import com.quickloan.trustim.StartResponse
import com.quickloan.trustim.SuccessResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart

object Repository {
    private val api = RetrofitClient.create(ApiService::class.java)

    private fun <T> water(
        block : suspend ()->BaseResponse<T>
    ) : Flow<BaseResponse<T>> = flow {
        val result = block()
        emit(
            if (result.success && result.data != null){
                SuccessResponse(result.data)
            }else{
                FailResponse(result.code,result.msg)
            }
        )
    }.onStart {
        emit(StartResponse())
    }.onCompletion {
        emit(CompletionResponse())
    }.catch {
        emit(FailResponse(-1,"error"))
    }

}