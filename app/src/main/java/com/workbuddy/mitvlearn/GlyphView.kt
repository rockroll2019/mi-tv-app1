package com.workbuddy.mitvlearn

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.floor
import kotlin.math.min

/**
 * 大字展示视图：
 *  - 米字格卡片 + 标准字形轮廓（学习模式）
 *  - 逐笔书写动画（闯关模式 / 「看笔顺」）：按标准笔顺在米字格内一笔一笔写出
 *
 * 字形与笔顺来自 hanzi-writer-data（Make Me a Hanzi）标准数据，
 * 轮廓与中线完全对齐，避免手写坐标造成的笔画失真。
 */
class GlyphView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var char = "天"
    private var writing = false
    private var animValue = 0f
    private var animator: ValueAnimator? = null
    private var onAnimEnd: (() -> Unit)? = null
    /** 视图尚未完成首次布局时（tileRect 为空）挂起的书写请求。 */
    private var pendingPlay = false
    private var pendingMs = 460L
    private var pendingEnd: (() -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val tileRect = RectF()
    private var glyph: HanziGlyph? = null
    private var outlinePaths: List<Path> = emptyList()
    private var strokePaths: List<Path> = emptyList()
    private val measure = PathMeasure()
    private val segment = Path()
    private val tipPoint = FloatArray(2)

    private val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFFDF8")
        style = Paint.Style.FILL
    }
    private val tileStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EFE6D5")
        style = Paint.Style.STROKE
        strokeWidth = 1.6f * density
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EADDC6")
        style = Paint.Style.STROKE
        strokeWidth = 1.3f * density
    }
    private val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F1E7D4")
        style = Paint.Style.STROKE
        strokeWidth = 1.1f * density
        pathEffect = DashPathEffect(floatArrayOf(5f * density, 6f * density), 0f)
    }
    private val charPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Palette.ink
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    /** 印刷态字形填充（标准轮廓）。 */
    private val glyphFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Palette.ink
        style = Paint.Style.FILL
    }
    /** 书写态的淡色参照轮廓。 */
    private val guideFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(30, 31, 36, 48)
        style = Paint.Style.FILL
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Palette.ink
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val tipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Palette.brand
        style = Paint.Style.FILL
    }
    private val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1F1F2430")
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    fun setLesson(lesson: Lesson) {
        char = lesson.char
        cancelAnim()
        glyph = HanziData.load(context, lesson.char)
        rebuildStrokes()
        invalidate()
    }

    /** 展示印刷体大字。 */
    fun showChar() {
        cancelAnim()
        writing = false
        animValue = 1f
        invalidate()
    }

    /** 准备书写：清空笔画，等待 playStrokes 开写。 */
    fun prepareWrite() {
        cancelAnim()
        writing = true
        animValue = 0f
        invalidate()
    }

    /** 逐笔书写动画；写完后保留完整笔画。尚未布局时会挂起，待 onSizeChanged 后自动开播。 */
    fun playStrokes(perStrokeMs: Long = 460, onEnd: (() -> Unit)? = null) {
        cancelAnim()
        val n = strokePaths.size
        if (n == 0) {
            if (tileRect.width() <= 0f) {
                pendingPlay = true
                pendingMs = perStrokeMs
                pendingEnd = onEnd
                writing = true
                animValue = 0f
                invalidate()
                return
            }
            showChar(); onEnd?.invoke(); return
        }
        writing = true
        animValue = 0f
        onAnimEnd = onEnd
        invalidate()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = perStrokeMs * n
            interpolator = LinearInterpolator()
            addUpdateListener {
                animValue = it.animatedValue as Float
                invalidate()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    animValue = 1f
                    invalidate()
                    val cb = onAnimEnd
                    onAnimEnd = null
                    cb?.invoke()
                }
            })
            start()
        }
    }

    fun isWriting(): Boolean = writing

    private fun cancelAnim() {
        onAnimEnd = null
        animator?.cancel()
        animator = null
        pendingPlay = false
        pendingEnd = null
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val m = 6f * density
        val side = min(w.toFloat(), h.toFloat()) - m * 2f
        val left = (w - side) / 2f
        val top = (h - side) / 2f
        tileRect.set(left, top, left + side, top + side)
        rebuildStrokes()
        if (pendingPlay) {
            pendingPlay = false
            val ms = pendingMs
            val cb = pendingEnd
            pendingEnd = null
            if (strokePaths.isEmpty()) {
                showChar()
                cb?.invoke()
            } else {
                playStrokes(ms, cb)
            }
        }
    }

    private fun rebuildStrokes() {
        if (tileRect.width() <= 0f) return
        val g = glyph
        if (g == null) {
            outlinePaths = emptyList()
            strokePaths = emptyList()
            return
        }
        outlinePaths = g.strokeDefs.map { HanziData.buildOutline(it, tileRect) }
        strokePaths = g.medians.map { HanziData.buildMedian(it, tileRect) }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (tileRect.width() <= 0f) return
        val r = 20f * density

        // 卡片底
        canvas.drawRoundRect(tileRect, r, r, tilePaint)
        canvas.drawRoundRect(tileRect, r, r, tileStroke)

        // 米字格：实线十字 + 虚线对角
        val cx = tileRect.centerX(); val cy = tileRect.centerY()
        canvas.drawLine(cx, tileRect.top, cx, tileRect.bottom, gridPaint)
        canvas.drawLine(tileRect.left, cy, tileRect.right, cy, gridPaint)
        canvas.drawLine(tileRect.left, tileRect.top, tileRect.right, tileRect.bottom, dashPaint)
        canvas.drawLine(tileRect.right, tileRect.top, tileRect.left, tileRect.bottom, dashPaint)

        val side = tileRect.width()
        val textSize = side * 0.76f
        val baseline = cy - (charPaint.ascent() + charPaint.descent()) / 2f

        if (!writing) {
            if (outlinePaths.isNotEmpty()) {
                for (p in outlinePaths) canvas.drawPath(p, glyphFillPaint)
            } else {
                charPaint.textSize = textSize
                canvas.drawText(char, cx, baseline, charPaint)
            }
            return
        }

        // 书写态：淡色标准轮廓作参照 + 逐笔中线 + 笔尖
        if (outlinePaths.isNotEmpty()) {
            for (p in outlinePaths) canvas.drawPath(p, guideFillPaint)
        } else {
            guidePaint.textSize = textSize
            canvas.drawText(char, cx, baseline, guidePaint)
        }

        strokePaint.strokeWidth = side * 0.056f
        val n = strokePaths.size
        if (n == 0) return
        val pos = animValue * n
        val idx = floor(pos).toInt().coerceIn(0, n - 1)
        val frac = (pos - idx).coerceIn(0f, 1f)

        for (i in 0 until idx) canvas.drawPath(strokePaths[i], strokePaint)

        if (animValue >= 1f) {
            canvas.drawPath(strokePaths[n - 1], strokePaint)
            return
        }
        measure.setPath(strokePaths[idx], false)
        segment.reset()
        val len = measure.length * frac
        measure.getSegment(0f, len, segment, true)
        canvas.drawPath(segment, strokePaint)
        if (frac > 0f) {
            measure.getPosTan(len, tipPoint, null)
            canvas.drawCircle(tipPoint[0], tipPoint[1], side * 0.045f, tipPaint)
        }
    }
}
