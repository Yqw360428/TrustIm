package com.quickloan.trustim.ui.main

import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.blankj.utilcode.util.BarUtils
import com.quickloan.trustim.R
import com.quickloan.trustim.TabBean
import com.quickloan.trustim.adapter.TabAdapter
import com.quickloan.trustim.base.BaseActivity
import com.quickloan.trustim.databinding.ActivityMainBinding

/**
 * 主页
 */
class MainActivity : BaseActivity<ActivityMainBinding>() {
    private val fragments = mutableListOf<Fragment>()
    private val tabAdapter by lazy {
        TabAdapter().apply {
            animationEnable = false
            setHasStableIds(true)
            setOnItemClickListener{_,_,position->
                nowItem(position)
            }
        }
    }

    override fun initView() {
        binding.mainVp.apply {
            fragments.add(FindFragment())
            fragments.add(GalleryFragment())
            fragments.add(StoryFragment())
            fragments.add(ChatsFragment())
            fragments.add(SettingFragment())
            adapter = object : FragmentStateAdapter(this@MainActivity){
                override fun getItemCount() = fragments.size

                override fun createFragment(position: Int) = fragments[position]

            }
            isUserInputEnabled = false
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback(){
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    nowItem(position)
                }
            })
        }
        binding.rvTab.apply {
            setPadding(0,0,0,BarUtils.getNavBarHeight())
            val tabList = mutableListOf<TabBean>().apply {
                add(TabBean(R.mipmap.p1_s,R.mipmap.p1_u,"Find",true))
                add(TabBean(R.mipmap.p2_s,R.mipmap.p2_u,"Gallery",false))
                add(TabBean(R.mipmap.p3_s,R.mipmap.p3_u,"",false))
                add(TabBean(R.mipmap.p4_s,R.mipmap.p4_u,"Chats",false))
                add(TabBean(R.mipmap.p5_s,R.mipmap.p5_u,"Settings",false))
            }
            layoutManager = GridLayoutManager(this@MainActivity,5)
            adapter = tabAdapter.apply {
                submitList(tabList)
            }
        }
    }

    private fun nowItem(position: Int) {
        if (position == binding.mainVp.currentItem) return

        val oldPos = tabAdapter.items.indexOfFirst { it.isSelect }
        if (oldPos == position) return

        // 更新新旧状态
        tabAdapter.items.getOrNull(oldPos)?.isSelect = false
        tabAdapter.items.getOrNull(position)?.isSelect = true

        // 通知局部刷新
        if (oldPos != -1) tabAdapter.notifyItemChanged(oldPos)
        tabAdapter.notifyItemChanged(position)
        binding.mainVp.setCurrentItem(position,false)
    }
}