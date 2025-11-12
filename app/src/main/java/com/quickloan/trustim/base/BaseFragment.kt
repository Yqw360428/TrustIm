package com.quickloan.trustim.base

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import com.quickloan.trustim.BaseResponse
import com.quickloan.trustim.CompletionResponse
import com.quickloan.trustim.FailResponse
import com.quickloan.trustim.StartResponse
import com.quickloan.trustim.SuccessResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.lang.reflect.ParameterizedType

abstract class BaseFragment<B : ViewBinding> : Fragment() {
    protected lateinit var binding: B

    protected abstract fun initView()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        //反射获取viewBinding
        val viewBindingClass = ((javaClass.genericSuperclass as ParameterizedType)).actualTypeArguments[0] as Class<*>
        binding = viewBindingClass.getMethod("inflate", LayoutInflater::class.java,ViewGroup::class.java,
            Boolean::class.java
        ).invoke(null,LayoutInflater.from(context),container,false) as B
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
    }

    /**
     * 普通跳转页面
     **/
    protected fun launch(activity: Class<*>) {
        startActivity(Intent(requireContext(), activity))
    }

    /**
     * 带参数跳转页面
     **/
    protected fun launch(activity: Class<*>, bundle: Bundle) {
        startActivity(Intent(requireContext(), activity).putExtras(bundle))
    }

    /**
     * 协程封装
     */
    protected fun scope(block: suspend () -> Unit) {
        lifecycleScope.launch {
            block.invoke()
        }
    }

    /**
     * flow接收封装
     */
    protected suspend fun <T> Flow<BaseResponse<T>>.observeResponse(
        isShowLoading: Boolean = true,
        isShowErrorToast: Boolean = true,
        onStart: () -> Unit = {},
        onCompletion: () -> Unit = {},
        onFail: () -> Unit = {},
        onSuccess: (T) -> Unit = {},
    ) {
        collect {
            when (it) {
                is StartResponse -> {
                    if (isShowLoading) {

                    }
                    onStart()
                }

                is SuccessResponse -> {
                    onSuccess(it.data!!)
                }

                is FailResponse -> {
                    if (isShowErrorToast) {

                    }
                    onFail()
                }

                is CompletionResponse -> {
                    onCompletion()
                }
            }
        }
    }
}