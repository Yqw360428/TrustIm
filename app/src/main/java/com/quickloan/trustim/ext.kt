package com.quickloan.trustim

import android.annotation.SuppressLint
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Outline
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.util.TypedValue
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.quickloan.trustim.base.App
import com.quickloan.trustim.utils.Help

//控件圆角
@BindingAdapter(value = ["radius"])
fun View.setOutline(radius: Float) {
    outlineProvider = object : ViewOutlineProvider() {
        override fun getOutline(view: View, outline: Outline) {
            outline.setRoundRect(0, 0, view.width, view.height, TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                radius,
                view.resources.displayMetrics
            ))
        }
    }
    clipToOutline = true
}

/**
 * 显示图片
 */
@BindingAdapter(value = ["imageUrl","error"], requireAll = false)
fun ImageView.loadImage(imageUrl: String?,error : Drawable) {
    Glide.with(context)
        .load(imageUrl)
        .placeholder(error)
        .error(error)
        .diskCacheStrategy(DiskCacheStrategy.ALL)
        .into(this)
}

/**
 * 显示国家小图
 */
@BindingAdapter("code")
fun ImageView.setLangBitmap(code : String){
    try {
        val fileName = "lang_${code.lowercase()}.png"
        val bitmap = context.assets.open(fileName).use { input ->
            BitmapFactory.decodeStream(input)
        }
        if (bitmap != null){
            setImageBitmap(bitmap)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

/**
 * 在rtl模式下镜像
 * 0-image 1-drawableStart 2-drawableEnd 3-background 4-drawableStart和drawableEnd 5-background和drawableEnd
 */
@BindingAdapter(value = ["rtl"])
fun View.setRtl(rtl : Int){
    if (!Help.isRtl()) return
    when(rtl){
        0->{
            scaleX = -1f
        }
        1->{
            if (this !is TextView) return
            val drawables = compoundDrawables
            val drawable = drawables[2] ?: return
            setCompoundDrawablesWithIntrinsicBounds(drawables[0],drawables[1],mirrorDrawable(drawable),drawables[3])
        }
        2->{
            if (this !is TextView) return
            val drawables = compoundDrawables
            val drawable = drawables[0] ?: return
            setCompoundDrawablesWithIntrinsicBounds(mirrorDrawable(drawable),drawables[1],drawables[2],drawables[3])
        }
        3->{
            val drawable = background
            background = mirrorDrawable(drawable)
        }
        4->{
            if (this !is TextView) return
            val drawables = compoundDrawables
            val drawable1 = drawables[2] ?: return
            val drawable2 = drawables[0] ?: return
            setCompoundDrawablesWithIntrinsicBounds(mirrorDrawable(drawable2),drawables[1],mirrorDrawable(drawable1),drawables[3])
        }
        5->{
            setRtl(2)
            setRtl(3)
        }
    }
}

/**
 * 镜像 Drawable 用于 RTL（右到左）布局
 *
 * 支持：
 * 1. BitmapDrawable → 水平翻转
 * 2. GradientDrawable → 翻转角和线性渐变方向
 * 3. LayerDrawable / layer-list → 遍历每一层递归镜像
 *
 * @param drawable 待镜像的 Drawable
 * @return 镜像后的 Drawable
 */
fun mirrorDrawable(drawable: Drawable): Drawable {
    return when (drawable) {
        is BitmapDrawable -> {
            // 镜像 Bitmap
            val bitmap = drawable.bitmap
            val matrix = Matrix().apply { preScale(-1f, 1f) } // 水平翻转
            val mirroredBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            BitmapDrawable(Resources.getSystem(), mirroredBitmap)
        }

        is GradientDrawable -> mirrorGradientDrawable(drawable)

        is LayerDrawable -> {
            // 创建独立副本，避免修改原 drawable
            val newLayer = drawable.constantState?.newDrawable()?.mutate() as LayerDrawable
            for (i in 0 until newLayer.numberOfLayers) {
                val child = newLayer.getDrawable(i)
                // 递归镜像每一层
                newLayer.setDrawableByLayerId(newLayer.getId(i), mirrorDrawable(child))
            }
            newLayer
        }

        else -> drawable // 其他类型不处理
    }
}

/**
 * 镜像 GradientDrawable
 *
 * 1. 翻转 cornerRadii（圆角）
 * 2. 翻转线性渐变方向
 *
 * @param drawable 待镜像的 GradientDrawable
 * @return 镜像后的 GradientDrawable
 */
@SuppressLint("NewApi")
private fun mirrorGradientDrawable(drawable: GradientDrawable): GradientDrawable {
    // 创建独立副本，避免修改原 drawable
    val newDrawable = drawable.constantState?.newDrawable()?.mutate() as? GradientDrawable
        ?: drawable.mutate() as GradientDrawable

    // 处理圆角
    val originalRadii = drawable.cornerRadii
    if (originalRadii != null && originalRadii.size == 8) {
        // 按照顺序 [LT, RT, RB, LB] 翻转到 [RT, LT, LB, RB]
        val mirroredRadii = floatArrayOf(
            originalRadii[2], originalRadii[3], // 原右上 -> 新左上
            originalRadii[0], originalRadii[1], // 原左上 -> 新右上
            originalRadii[6], originalRadii[7], // 原左下 -> 新右下
            originalRadii[4], originalRadii[5]  // 原右下 -> 新左下
        )
        newDrawable.cornerRadii = mirroredRadii
    } else {
        // 如果是单一圆角，直接保留
        newDrawable.cornerRadius = drawable.cornerRadius
    }

    // 处理线性渐变方向
    val orientation = drawable.orientation
    newDrawable.orientation = when (orientation) {
        GradientDrawable.Orientation.LEFT_RIGHT -> GradientDrawable.Orientation.RIGHT_LEFT
        GradientDrawable.Orientation.RIGHT_LEFT -> GradientDrawable.Orientation.LEFT_RIGHT
        GradientDrawable.Orientation.BL_TR -> GradientDrawable.Orientation.TR_BL
        GradientDrawable.Orientation.TL_BR -> GradientDrawable.Orientation.BR_TL
        GradientDrawable.Orientation.BOTTOM_TOP -> GradientDrawable.Orientation.TOP_BOTTOM
        GradientDrawable.Orientation.TOP_BOTTOM -> GradientDrawable.Orientation.BOTTOM_TOP
        GradientDrawable.Orientation.BR_TL -> GradientDrawable.Orientation.TL_BR
        GradientDrawable.Orientation.TR_BL -> GradientDrawable.Orientation.BL_TR
        else -> orientation // 其他保持不变
    }

    return newDrawable
}

/**
 * 设置select
 */
@BindingAdapter("select")
fun View.setSelect(select : Boolean){
    isSelected = select
}

var lastClickTime = 0L
const val internalTime = 500L

/**
 * kotlin代码调用的点击
 */
fun View.setOnSingleClick(onClick: (View) -> Unit) {
    this.setOnClickListener {
        if (lastClickTime == 0L || (System.currentTimeMillis()- lastClickTime)>= internalTime) {
            runCatching {
                onClick.invoke(it)
            }
        }
        lastClickTime = System.currentTimeMillis()
    }
}

fun Int.getColor(): Int {
    return ContextCompat.getColor(App.instance, this)
}

fun Int.getDrawable(): Drawable {
    return ContextCompat.getDrawable(App.instance, this)!!
}