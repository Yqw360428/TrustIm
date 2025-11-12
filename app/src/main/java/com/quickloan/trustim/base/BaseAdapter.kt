package com.quickloan.trustim.base

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.chad.library.adapter4.BaseQuickAdapter
import java.lang.reflect.ParameterizedType

@Suppress("UNCHECKED_CAST")
abstract class BaseAdapter<B : ViewBinding,T : Any>(data : MutableList<T> = mutableListOf()) : BaseQuickAdapter<T, BaseAdapter<B, T>.ViewHolder>(data){

    inner class ViewHolder(val binding: B) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val viewBindingClass = ((javaClass.genericSuperclass as ParameterizedType)).actualTypeArguments[0] as Class<*>
        val binding = viewBindingClass.getMethod("inflate", LayoutInflater::class.java,ViewGroup::class.java,
            Boolean::class.java
        ).invoke(null,LayoutInflater.from(context),parent,false) as B
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int, item: T?) {
        convert(holder.binding,items[position % items.size],position)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int,
        item: T?,
        payloads: List<Any>
    ) {
        covert(holder.binding,items[position % items.size],payloads)
    }

    abstract fun convert(binding : B,item : T,position : Int)

    open fun covert(binding: B,item: T,payloads: List<Any>){}

}