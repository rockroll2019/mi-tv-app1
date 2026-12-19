package com.workbuddy.mitvlearn

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.OvershootInterpolator
import kotlin.math.min

/**
 * 折纸弹起视图：在固定方形地面上，绘制汉字的简笔图形，讲解时从地面弹起。
 * 纯 Canvas 绘制，无 WebGL 依赖，兼容 Android 6.0。
 */
class PopupView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var shape = CharShape.SKY
    private var progress = 0f
    private var animator: ValueAnimator? = null

    private val groundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D9C9A8") }
    private val paperPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4A4A5A"); style = Paint.Style.STROKE; strokeWidth = 6f
    }

    fun setShape(s: CharShape) { shape = s; invalidate() }

    /** 弹起动画：回弹过冲，约 1 秒。 */
    fun popUp() {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1000
            interpolator = OvershootInterpolator(1.4f)
            addUpdateListener { progress = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    fun reset() { animator?.cancel(); progress = 0f; invalidate() }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width; val h = height
        val cx = w / 2f
        val groundY = h * 0.78f
        val size = min(w, h) * 0.55f

        // 固定方形地面（俯视透视的梯形）
        val half = size * 0.75f
        c.drawRect(cx - half, groundY, cx + half, groundY + size * 0.18f, groundPaint)

        // 弹起位移
        val lift = (1f - progress) * size * 0.9f
        c.save()
        c.translate(0f, lift)

        when (shape) {
            CharShape.SKY -> drawMountains(c, cx, groundY, size)
            CharShape.EARTH -> drawEarth(c, cx, groundY, size)
            CharShape.PERSON -> drawPerson(c, cx, groundY, size)
        }
        c.restore()
    }

    private fun drawMountains(c: Canvas, cx: Float, base: Float, s: Float) {
        paperPaint.color = Color.parseColor("#8FB8E8")
        val path = android.graphics.Path().apply {
            moveTo(cx - s, base)
            lineTo(cx - s * 0.4f, base - s * 0.7f)
            lineTo(cx - s * 0.05f, base - s * 0.3f)
            lineTo(cx + s * 0.35f, base - s)
            lineTo(cx + s, base)
            close()
        }
        c.drawPath(path, paperPaint)
        c.drawPath(path, inkPaint)
    }

    private fun drawEarth(c: Canvas, cx: Float, base: Float, s: Float) {
        paperPaint.color = Color.parseColor("#B7D89A")
        c.drawRect(cx - s, base - s * 0.35f, cx + s, base, paperPaint)
        c.drawRect(cx - s, base - s * 0.35f, cx + s, base, inkPaint)
        paperPaint.color = Color.parseColor("#C9A97A")
        c.drawCircle(cx, base - s * 0.1f, s * 0.25f, paperPaint)
    }

    private fun drawPerson(c: Canvas, cx: Float, base: Float, s: Float) {
        paperPaint.color = Color.parseColor("#F2A0B8")
        c.drawCircle(cx, base - s * 0.85f, s * 0.18f, paperPaint)
        val body = android.graphics.Path().apply {
            moveTo(cx, base - s * 0.68f)
            lineTo(cx - s * 0.45f, base)
            moveTo(cx, base - s * 0.68f)
            lineTo(cx + s * 0.45f, base)
        }
        c.drawPath(body, inkPaint)
    }
}
