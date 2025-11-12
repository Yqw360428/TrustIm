package com.quickloan.trustim.ui.set

import androidx.recyclerview.widget.LinearLayoutManager
import com.quickloan.trustim.Lang
import com.quickloan.trustim.adapter.LanguageAdapter
import com.quickloan.trustim.base.BaseActivity
import com.quickloan.trustim.databinding.ActivityLanguageBinding
import com.quickloan.trustim.setOnSingleClick
import com.quickloan.trustim.ui.splash.StepActivity
import com.quickloan.trustim.utils.Help
import com.quickloan.trustim.utils.LanguageUtil

/**
 * 选择语言页
 */
class LanguageActivity : BaseActivity<ActivityLanguageBinding>() {
    private var isFirst = false//是否是首次登录
    private val languageAdapter by lazy {
        LanguageAdapter().apply {
            setHasStableIds(true)
            setOnItemClickListener{_,_,position->
                items.indexOfFirst { it.isSelect }.let {
                    if (it == position) return@setOnItemClickListener
                    items[it].isSelect = false
                    notifyItemChanged(it)
                }
                items[position].isSelect = true
                notifyItemChanged(position)

                binding.lanBtn.isSelected = items[position].langCode != Help.lang
            }
        }
    }
    override fun initView() {
        intent.extras?.getBoolean("isFirst")?.let {
            isFirst = it
        }
        val list = mutableListOf<Lang>().apply {
            add(Lang(1,"aaa","ar",false))
            add(Lang(2,"bbb","bn",false))
            add(Lang(3,"ccc","cn",false))
        }

        binding.rvLanguage.layoutManager = LinearLayoutManager(this)
        binding.rvLanguage.adapter = languageAdapter
        languageAdapter.submitList(list)

        binding.lanBtn.isSelected = false

        firstChangeLanguage(list)

        binding.lanBtn.setOnSingleClick {
            launch(StepActivity::class.java)
            Help.isLogin = true
            finish()
        }
    }

    //判断本地语言和系统语言
    private fun firstChangeLanguage(list : MutableList<Lang>){
        var nowLan = "en"
        var code = "en"
        if (isFirst){
            //第一次登录，切换系统语言
            val pair = LanguageUtil.currentLanguage()
            if (list.find { it.langCode == pair.first } != null){
                //语言列表包含系统语言
                nowLan = when(pair.first){
                    "zh"->{
                        //如果是中文就需要判断简体或者繁体
                        if (pair.second == "CN") {
                            code = "cn"
                            "zh-CN"
                        } else {
                            code = "tw"
                            "zh-TW"
                        }
                    }
                    "pt"->{
                        //如果是葡萄牙语就需要判断巴西或者欧洲
                        if (pair.second == "BR"){
                            code = "br"
                            "pt-BR"
                        }else{
                            code = "pt"
                            "pt"
                        }
                    }
                    else->{
                        code = pair.first
                        pair.first
                    }
                }
            }
            LanguageUtil.changeLanguage(nowLan,code)
        }else{
            nowLan = Help.lang
        }
        list.find { it.langCode == nowLan }?.isSelect = true
        languageAdapter.submitList(list)
    }
}