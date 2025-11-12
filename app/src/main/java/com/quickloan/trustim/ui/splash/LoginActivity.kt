package com.quickloan.trustim.ui.splash

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.view.animation.LinearInterpolator
import androidx.core.animation.addListener
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import com.quickloan.trustim.base.BaseActivity
import com.quickloan.trustim.databinding.ActivityLoginBinding
import com.quickloan.trustim.ui.main.MainActivity
import com.quickloan.trustim.ui.set.LanguageActivity
import com.quickloan.trustim.utils.Help
import kotlinx.coroutines.delay

/**
 * 登录页
 */
class LoginActivity : BaseActivity<ActivityLoginBinding>() {

    override fun initView() {
        lightSystemBar(hide = true)
        scope {
            load()
            delay(500)
            binding.lLoading.isVisible = false
            binding.progressView.isVisible = true
            loadAd()
        }

    }

    /**
     * 获取配置显示加载圈
     */
    private fun load(){
        ObjectAnimator.ofFloat(binding.lLoading, "rotation", 0f, 360f).apply {
            duration = 1500
            interpolator = LinearInterpolator()
            repeatCount = -1
            start()
        }
    }

    /**
     * 加载广告显示进度条
     */
    @SuppressLint("SetTextI18n")
    private fun loadAd(){
        binding.loadingContainer.post {
            // 让小条从左往右滑，再循环回来
            val animator = ValueAnimator.ofFloat(-binding.movingBar.width.toFloat(), binding.loadingContainer.width.toFloat()).apply {
                duration = 1500
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener {
                    val value = it.animatedValue as Float
                    binding.movingBar.translationX = value
                    // 用系统时间计算百分比
                    val percent = ((it.currentPlayTime.coerceAtMost(1000).toFloat() / 1000) * 100).toInt()
                    binding.lPercent.text = "$percent%"
                }
                addListener(
                    onEnd = {
                        launch(if (Help.isLogin) MainActivity::class.java else LanguageActivity::class.java,
                            bundleOf(
                                "isFirst" to true
                            )
                        )
                        finish()
                    }
                )
                start()
            }

            scope {
                delay(1000)
                animator.end()
            }
        }
    }
}