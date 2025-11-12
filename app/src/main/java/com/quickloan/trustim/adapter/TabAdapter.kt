package com.quickloan.trustim.adapter

import androidx.core.view.isVisible
import com.quickloan.trustim.R
import com.quickloan.trustim.TabBean
import com.quickloan.trustim.base.BaseAdapter
import com.quickloan.trustim.databinding.ItemTabBinding
import com.quickloan.trustim.getColor

/**
 * 主页导航栏适配器
 */
class TabAdapter : BaseAdapter<ItemTabBinding,TabBean>() {
    override fun convert(binding: ItemTabBinding, item: TabBean, position: Int) {
        binding.tabIcon.setImageResource(if (item.isSelect) item.selectIcon else item.unSelectIcon)
        binding.tabText.run {
            text = item.text
            setTextColor(if (item.isSelect) R.color.ffbeb9fc.getColor() else R.color.ff9399ad.getColor())
            isVisible = position != 2
        }
    }
}