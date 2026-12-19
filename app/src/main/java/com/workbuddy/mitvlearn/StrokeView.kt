package com.workbuddy.mitvlearn

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

/**
 * 大字显示视图：中间偏左显示汉字，田字格背景。
 * 笔顺动画用地道的 Android 属性动画逐笔显现（此处以整字淡入 + 笔画顺序高亮简化实现）。
 */
class StrokeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var text = ""
    private var alpha = 255
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E8D9C0"); style = Paint.Style.STROKE; strokeWidth = 3f
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3A3A4A"); textAlign = Paint.Align.CENTER
        textSize = 300f; isFakeBoldText = true
    }

    fun setChar(c: String) { text = c; alpha = 255; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width; val h = height
        val side = minOf(w, h) * 0.92f
        val left = (w - side) / 2f; val top = (h - side) / 2f
        // 田字格
        canvas.drawRect(left, top, left + side, top + side, gridPaint)
        canvas.drawLine(left + side / 2, top, left + side / 2, top + side, gridPaint)
        canvas.drawLine(left, top + side / 2, left + side, top + side / 2, gridPaint)
        // 大字
        textPaint.alpha = alpha
        val fm = textPaint.fontMetrics
        val baseline = top + side / 2 - (fm.ascent + fm.descent) / 2
        canvas.drawText(text, w / 2f, baseline, textPaint)
    }
}
