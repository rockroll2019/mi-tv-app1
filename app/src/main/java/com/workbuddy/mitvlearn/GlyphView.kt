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
import android.graphics.PointF
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.floor
import kotlin.math.min

/**
 * 大字展示视图：
 *  - 米字格卡片 + 印刷体大字（学习模式）
 *  - 逐笔书写动画（闯关模式 / 「看笔顺」）：按真实笔画顺序在米字格内一笔一笔写出
 */
class GlyphView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var char = "天"
    private var writing = false
    private var animValue = 0f
    private var animator: ValueAnimator? = null
    private var onAnimEnd: (() -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val tileRect = RectF()
    private val glyphRect = RectF()
    private var strokes: List<Path> = emptyList()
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

    /** 逐笔书写动画；写完后保留完整笔画。 */
    fun playStrokes(perStrokeMs: Long = 460, onEnd: (() -> Unit)? = null) {
        cancelAnim()
        val n = strokes.size
        if (n == 0) { showChar(); onEnd?.invoke(); return }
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
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val m = 6f * density
        val side = min(w.toFloat(), h.toFloat()) - m * 2f
        val left = (w - side) / 2f
        val top = (h - side) / 2f
        tileRect.set(left, top, left + side, top + side)
        rebuildStrokes()
    }

    private fun rebuildStrokes() {
        if (tileRect.width() <= 0f) return
        strokes = Glyphs.strokesOf(char).map { buildPath(it, tileRect) }
    }

    private fun buildPath(points: List<PointF>, rect: RectF): Path {
        val path = Path()
        if (points.isEmpty()) return path
        val mapped = points.map { PointF(rect.left + it.x * rect.width(), rect.top + it.y * rect.height()) }
        path.moveTo(mapped[0].x, mapped[0].y)
        if (mapped.size == 2) {
            path.lineTo(mapped[1].x, mapped[1].y)
            return path
        }
        for (i in 1 until mapped.size - 1) {
            val mx = (mapped[i].x + mapped[i + 1].x) / 2f
            val my = (mapped[i].y + mapped[i + 1].y) / 2f
            path.quadTo(mapped[i].x, mapped[i].y, mx, my)
        }
        val last = mapped.last()
        path.lineTo(last.x, last.y)
        return path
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
            charPaint.textSize = textSize
            canvas.drawText(char, cx, baseline, charPaint)
            return
        }

        // 书写态：极淡印刷体作参照 + 已写笔画 + 当前笔画 + 笔尖
        guidePaint.textSize = textSize
        canvas.drawText(char, cx, baseline, guidePaint)

        strokePaint.strokeWidth = side * 0.062f
        val n = strokes.size
        if (n == 0) return
        val pos = animValue * n
        val idx = floor(pos).toInt().coerceIn(0, n - 1)
        val frac = (pos - idx).coerceIn(0f, 1f)

        for (i in 0 until idx) canvas.drawPath(strokes[i], strokePaint)

        if (animValue >= 1f) {
            canvas.drawPath(strokes[n - 1], strokePaint)
            return
        }
        measure.setPath(strokes[idx], false)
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

/** 三个字的真实笔画顺序坐标（归一化 0..1）。 */
object Glyphs {

    fun strokesOf(char: String): List<List<PointF>> = when (char) {
        "天" -> listOf(
            pts(0.30f to 0.255f, 0.51f to 0.248f, 0.73f to 0.238f),
            pts(0.14f to 0.445f, 0.50f to 0.438f, 0.86f to 0.428f),
            pts(0.50f to 0.445f, 0.47f to 0.56f, 0.41f to 0.70f, 0.32f to 0.82f, 0.21f to 0.915f),
            pts(0.495f to 0.54f, 0.55f to 0.66f, 0.65f to 0.79f, 0.79f to 0.90f, 0.855f to 0.925f)
        )
        "地" -> listOf(
            pts(0.115f to 0.355f, 0.265f to 0.348f, 0.415f to 0.338f),
            pts(0.27f to 0.15f, 0.27f to 0.46f, 0.27f to 0.72f),
            pts(0.095f to 0.815f, 0.26f to 0.755f, 0.44f to 0.675f),
            pts(0.515f to 0.36f, 0.70f to 0.352f, 0.868f to 0.342f, 0.862f to 0.50f, 0.842f to 0.618f, 0.785f to 0.575f),
            pts(0.645f to 0.165f, 0.645f to 0.42f, 0.645f to 0.635f),
            pts(0.50f to 0.23f, 0.50f to 0.55f, 0.51f to 0.74f, 0.56f to 0.84f, 0.68f to 0.888f, 0.83f to 0.885f, 0.905f to 0.865f, 0.93f to 0.76f)
        )
        "人" -> listOf(
            pts(0.525f to 0.13f, 0.50f to 0.30f, 0.42f to 0.52f, 0.30f to 0.73f, 0.14f to 0.90f),
            pts(0.50f to 0.27f, 0.56f to 0.44f, 0.66f to 0.64f, 0.79f to 0.82f, 0.895f to 0.92f)
        )
        else -> emptyList()
    }

    private fun pts(vararg p: Pair<Float, Float>): List<PointF> = p.map { PointF(it.first, it.second) }
}
