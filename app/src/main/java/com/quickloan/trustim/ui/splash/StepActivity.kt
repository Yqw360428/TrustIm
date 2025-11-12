package com.quickloan.trustim.ui.splash

import android.annotation.SuppressLint
import androidx.viewpager2.widget.ViewPager2
import com.quickloan.trustim.R
import com.quickloan.trustim.adapter.StepAdapter
import com.quickloan.trustim.base.BaseActivity
import com.quickloan.trustim.databinding.ActivityStepBinding
import com.quickloan.trustim.setOnSingleClick
import com.quickloan.trustim.ui.main.MainActivity

/**
 * 引导页
 */
@SuppressLint("ClickableViewAccessibility")
class StepActivity : BaseActivity<ActivityStepBinding>() {
    private var nowPosition = 0//当前索引
    override fun initView() {

        binding.vpImg.apply {
            adapter = StepAdapter().apply {
                submitList(listOf(R.mipmap.lbg,R.mipmap.lbg2,R.mipmap.lbg3))
            }

            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback(){
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    nowPosition = position
                    binding.index = position
                }
            })
        }

        binding.stepPrivacy.setOnSingleClick {
            //点击隐私政策
        }

        binding.stepBtn.setOnSingleClick {
            if (nowPosition == 2){
                launch(MainActivity::class.java)
            }else{
                binding.vpImg.currentItem = nowPosition+1
            }
        }
    }
}