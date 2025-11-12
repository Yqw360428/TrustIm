package com.quickloan.trustim.widgets

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import com.quickloan.trustim.R

/**
 * 长图循环滚动
 */
class MarqueeImageView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val bitmap = BitmapFactory.decodeResource(resources, R.mipmap.scroll_img)
    private var offset = 0f
    private val speed = 2f // 每帧平移像素

    private val handler = Handler(Looper.getMainLooper())

    private val runnable = object : Runnable {
        override fun run() {
            offset += speed
            if (offset >= bitmap.width) offset = 0f
            invalidate()
            handler.postDelayed(this, 15)
        }
    }

    init {
        handler.post(runnable)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val width = bitmap.width.toFloat()
        // 绘制两次实现无缝滚动
        canvas.drawBitmap(bitmap, -offset, 0f, null)
        canvas.drawBitmap(bitmap, width - offset, 0f, null)
    }
}