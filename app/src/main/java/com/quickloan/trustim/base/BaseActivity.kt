package com.quickloan.trustim.base

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.SystemBarStyle
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import com.quickloan.trustim.BaseResponse
import com.quickloan.trustim.CompletionResponse
import com.quickloan.trustim.FailResponse
import com.quickloan.trustim.R
import com.quickloan.trustim.StartResponse
import com.quickloan.trustim.SuccessResponse
import com.quickloan.trustim.setOnSingleClick
import com.quickloan.trustim.setRtl
import com.quickloan.trustim.ui.main.MainActivity
import com.quickloan.trustim.utils.Help
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.lang.reflect.ParameterizedType

/**
 * activity基类
 */
abstract class BaseActivity<B : ViewBinding> : AppCompatActivity() {
    protected lateinit var binding: B
    protected lateinit var barHeight: Pair<Int, Int>//导航栏和状态栏高度

    protected abstract fun initView()

    /**
     * 返回操作
     */
    open fun onBack() {
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //沉浸式布局
        enableEdgeToEdge(
            navigationBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )
        //反射获取viewBinding
        val viewBindingClass =
            ((javaClass.genericSuperclass as ParameterizedType)).actualTypeArguments[0] as Class<*>
        binding = viewBindingClass.getMethod("inflate", LayoutInflater::class.java)
            .invoke(null, LayoutInflater.from(this)) as B
        //设置布局
        setContentView(binding.root)
        //设置导航栏和状态栏安全距离
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val statusBar = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            val navaBar = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            v.setPadding(0, statusBar.top, 0,if (this !is MainActivity) navaBar.bottom else 0)
            insets
        }
        lightSystemBar()
        //业务处理方法
        initView()

        binding.root.findViewById<AppCompatImageView>(R.id.back)?.run {
            if (Help.isRtl()){
                setRtl(0)
            }
            setOnSingleClick {
                onBack()
            }
        }

        onBackPressedDispatcher.addCallback(this) {
            onBack()
        }
    }

    /**
     * 默认为true
     * 改变状态栏和导航栏颜色，true 黑色 false 白色
     */
    protected fun lightSystemBar(light: Boolean = false, hide: Boolean = false) {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = light //状态栏
            isAppearanceLightNavigationBars = light //导航栏
            if (hide) {
                hide(WindowInsetsCompat.Type.statusBars())
                hide(WindowInsetsCompat.Type.navigationBars())
            }
        }
    }

    /**
     * 普通跳转页面
     **/
    protected fun launch(activity: Class<*>) {
        startActivity(Intent(this, activity))
    }

    /**
     * 带参数跳转页面
     **/
    protected fun launch(activity: Class<*>, bundle: Bundle) {
        startActivity(Intent(this, activity).putExtras(bundle))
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