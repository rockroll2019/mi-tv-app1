package com.workbuddy.mitvlearn

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.View

/**
 * 遥控器步进滑条：获得焦点后按 ← / → 逐级调节。
 * 聚焦态沿用全局蓝色（靛蓝）实心规则，与首页卡片/按钮一致。
 */
class LevelSlider @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var max: Int = 10
        set(v) {
            field = v.coerceAtLeast(1)
            value = value
            invalidate()
        }

    var value: Int = 0
        set(v) {
            field = v.coerceIn(0, max)
            invalidate()
        }

    /** 非聚焦时的主题色（聚焦统一为靛蓝）。 */
    var tone: Tone = Tones.indigo

    /** 值变化回调（仅用户操作触发）。 */
    var onChange: ((Int) -> Unit)? = null

    private val d = resources.displayMetrics.density
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val knobPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val knobRing = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    init {
        isFocusable = true
        isClickable = true
    }

    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: android.graphics.Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        invalidate()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                step(-1)
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                step(1)
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun step(delta: Int) {
        val next = (value + delta).coerceIn(0, max)
        if (next != value) {
            value = next
            onChange?.invoke(next)
        }
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val focused = isFocused
        val accent = if (focused) Palette.indigo else tone.main

        // 聚焦外框：淡靛蓝底 + 靛蓝描边圆角胶囊
        if (focused) {
            val r = 16f * d
            rect.set(1.5f * d, 1.5f * d, w - 1.5f * d, h - 1.5f * d)
            bgPaint.color = Palette.indigoSoft
            canvas.drawRoundRect(rect, r, r, bgPaint)
            ringPaint.color = Palette.indigo
            ringPaint.strokeWidth = 2.5f * d
            canvas.drawRoundRect(rect, r, r, ringPaint)
        }

        val padH = if (focused) 26f * d else 20f * d
        val trackH = 12f * d
        val cy = h / 2f
        val left = padH
        val right = w - padH
        val frac = value.toFloat() / max.coerceAtLeast(1)

        // 轨道
        rect.set(left, cy - trackH / 2f, right, cy + trackH / 2f)
        trackPaint.color = if (focused) withAlpha(accent, 38) else Palette.line
        canvas.drawRoundRect(rect, trackH / 2f, trackH / 2f, trackPaint)

        // 已选进度
        val knobX = left + (right - left) * frac
        if (knobX > left + 0.5f) {
            rect.set(left, cy - trackH / 2f, knobX, cy + trackH / 2f)
            fillPaint.color = accent
            canvas.drawRoundRect(rect, trackH / 2f, trackH / 2f, fillPaint)
        }

        // 刻度点（每级一点，已选部分为白色小点）
        val steps = max
        if (steps in 2..14) {
            val dot = 1.4f * d
            for (i in 0..steps) {
                val x = left + (right - left) * i / steps.toFloat()
                if (x > knobX - 9f * d && x < knobX + 9f * d) continue
                dotPaint.color = if (i <= value) Palette.white else Palette.ink3
                canvas.drawCircle(x, cy, dot, dotPaint)
            }
        }

        // 滑块
        val knobR = (if (focused) 15f else 13f) * d
        knobPaint.color = Palette.white
        canvas.drawCircle(knobX, cy, knobR, knobPaint)
        knobRing.color = accent
        knobRing.strokeWidth = 3.5f * d
        canvas.drawCircle(knobX, cy, knobR - knobRing.strokeWidth / 2f, knobRing)
        // 聚焦时中心再点一颗小圆，增强「可左右拨动」的提示
        if (focused) {
            knobPaint.color = accent
            canvas.drawCircle(knobX, cy, 3.2f * d, knobPaint)
        }
    }
}
