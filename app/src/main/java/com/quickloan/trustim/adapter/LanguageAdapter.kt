package com.quickloan.trustim.adapter

import com.quickloan.trustim.Lang
import com.quickloan.trustim.base.BaseAdapter
import com.quickloan.trustim.databinding.ItemLanguageBinding

/**
 * 语言适配器
 */
class LanguageAdapter : BaseAdapter<ItemLanguageBinding, Lang>() {
    override fun convert(binding: ItemLanguageBinding, item: Lang,position : Int) {
        binding.lang = item
        binding.executePendingBindings()
    }

}