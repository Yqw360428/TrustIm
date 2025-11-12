package com.quickloan.trustim.adapter

import androidx.core.view.isVisible
import com.quickloan.trustim.base.BaseAdapter
import com.quickloan.trustim.databinding.ItemStepBinding
import com.quickloan.trustim.getDrawable

/**
 * 引导页适配器
 */
class StepAdapter : BaseAdapter<ItemStepBinding,Int>() {
    override fun convert(binding: ItemStepBinding, item: Int,position : Int) {
        binding.stepBg.background = item.getDrawable()
        binding.stepImg.isVisible = position == 0
    }
}