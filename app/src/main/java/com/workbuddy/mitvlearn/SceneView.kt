package com.workbuddy.mitvlearn

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.OvershootInterpolator
import kotlin.math.min

/**
 * 文字形象化场景：纸艺质感的情境插画（天=天空 / 地=大地小苗 / 人=纸偶小人）。
 * 纯 Canvas 分层绘制 + 弹性「弹起」动画，兼容 Android 6.0。
 */
class SceneView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var scene = CharShape.SKY
    private var progress = 1f
    private var animator: ValueAnimator? = null
    private var onEnd: (() -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val clipPath = Path()
    private val rr = RectF()

    fun setScene(s: CharShape) { scene = s; invalidate() }

    fun showImmediately() {
        cancelAnim()
        progress = 1f
        invalidate()
    }

    /** 弹起动画：带回弹过冲。 */
    fun popUp(onEnd: (() -> Unit)? = null) {
        cancelAnim()
        progress = 0f
        this.onEnd = onEnd
        invalidate()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 920
            interpolator = OvershootInterpolator(1.15f)
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    progress = 1f
                    invalidate()
                    val cb = this@SceneView.onEnd
                    this@SceneView.onEnd = null
                    cb?.invoke()
                }
            })
            start()
        }
    }

    private fun cancelAnim() {
        onEnd = null
        animator?.cancel()
        animator = null
    }

    /** 分元素进度：延迟 delay 后开始，允许回弹过冲。 */
    private fun ep(delay: Float): Float {
        val span = 1f - delay
        return ((progress - delay) / span).coerceIn(0f, 1.16f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val r = 22f * density
        rr.set(0f, 0f, w, h)
        clipPath.reset()
        clipPath.addRoundRect(rr, r, r, Path.Direction.CW)
        canvas.save()
        canvas.clipPath(clipPath)

        when (scene) {
            CharShape.SKY -> drawSky(canvas, w, h)
            CharShape.EARTH -> drawEarth(canvas, w, h)
            CharShape.PERSON -> drawPerson(canvas, w, h)
        }
        canvas.restore()

        line.strokeWidth = 1.4f * density
        line.color = 0x14000000
        canvas.drawRoundRect(rr, r, r, line)
    }

    // ---------------- 天：天空 ----------------

    private fun drawSky(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        fill.style = Paint.Style.FILL
        fill.shader = LinearGradient(0f, 0f, 0f, h, 0xFFE6F2FF.toInt(), 0xFFFFFCF6.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, fill)
        fill.shader = null

        // 太阳
        val sunX = w * 0.72f
        val sunY = h * 0.30f
        val sunR = u * 0.115f
        val pSun = ep(0.05f)
        val rise = (1f - pSun) * h * 0.34f
        val aSun = (pSun.coerceIn(0f, 1f) * 255).toInt()
        fill.color = withAlpha(0xFFFFC24D.toInt(), (aSun * 0.22f).toInt())
        c.drawCircle(sunX, sunY + rise, sunR * 1.78f, fill)
        fill.color = withAlpha(0xFFFFC24D.toInt(), aSun)
        c.drawCircle(sunX, sunY + rise, sunR, fill)
        fill.color = withAlpha(0xFFFFD983.toInt(), aSun)
        c.drawCircle(sunX - sunR * 0.20f, sunY + rise - sunR * 0.16f, sunR * 0.54f, fill)

        // 云
        drawCloud(c, w * 0.27f, h * 0.30f, u * 0.125f, ep(0.16f), h)
        drawCloud(c, w * 0.54f, h * 0.50f, u * 0.090f, ep(0.30f), h)

        // 远山
        val pFar = ep(0.0f).coerceAtMost(1f)
        fill.color = withAlpha(0xFFBFE3D0.toInt(), (pFar * 255).toInt())
        val far = Path().apply {
            moveTo(0f, h * 0.80f)
            quadTo(w * 0.22f, h * 0.62f, w * 0.46f, h * 0.78f)
            quadTo(w * 0.70f, h * 0.90f, w, h * 0.72f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        c.drawPath(far, fill)

        // 近处草地
        val front = Path().apply {
            moveTo(0f, h * 0.88f)
            quadTo(w * 0.30f, h * 0.80f, w * 0.62f, h * 0.90f)
            quadTo(w * 0.85f, h * 0.97f, w, h * 0.88f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        fill.color = 0xFF9FD7B5.toInt()
        c.drawPath(front, fill)
        // 草地折纸折面：右侧略深
        val fold = Path().apply {
            moveTo(w * 0.62f, h * 0.90f)
            quadTo(w * 0.85f, h * 0.97f, w, h * 0.88f)
            lineTo(w, h); lineTo(w * 0.55f, h); close()
        }
        fill.color = 0xFF8ACBA5.toInt()
        c.drawPath(fold, fill)
    }

    private fun drawCloud(c: Canvas, cx: Float, cy: Float, r: Float, p: Float, h: Float) {
        if (p <= 0f) return
        val a = (p.coerceIn(0f, 1f) * 255).toInt()
        val rise = (1f - p) * h * 0.30f
        val y = cy + rise
        fill.color = withAlpha(0xFF7FA3C8.toInt(), (a * 0.16f).toInt())
        cloudShape(c, cx, y + r * 0.16f, r)
        fill.color = withAlpha(0xFFFFFFFF.toInt(), a)
        cloudShape(c, cx, y, r)
    }

    private fun cloudShape(c: Canvas, cx: Float, cy: Float, r: Float) {
        fill.color = fill.color
        c.drawCircle(cx - r * 0.85f, cy + r * 0.10f, r * 0.60f, fill)
        c.drawCircle(cx - r * 0.22f, cy - r * 0.26f, r * 0.80f, fill)
        c.drawCircle(cx + r * 0.50f, cy - r * 0.02f, r * 0.64f, fill)
        c.drawRoundRect(RectF(cx - r * 1.32f, cy + r * 0.02f, cx + r * 1.10f, cy + r * 0.62f), r * 0.3f, r * 0.3f, fill)
    }

    // ---------------- 地：大地与小苗 ----------------

    private fun drawEarth(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        fill.style = Paint.Style.FILL
        fill.shader = LinearGradient(0f, 0f, 0f, h, 0xFFEDF8E9.toInt(), 0xFFFFFDF8.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, fill)
        fill.shader = null

        // 暖阳
        fill.color = 0x33FFD98A.toInt()
        c.drawCircle(w * 0.80f, h * 0.24f, u * 0.13f, fill)
        fill.color = 0xFFFFE3A8.toInt()
        c.drawCircle(w * 0.80f, h * 0.24f, u * 0.075f, fill)

        // 远处青丘
        val hill = Path().apply {
            moveTo(0f, h * 0.64f)
            quadTo(w * 0.18f, h * 0.48f, w * 0.38f, h * 0.62f)
            quadTo(w * 0.52f, h * 0.70f, w * 0.68f, h * 0.56f)
            quadTo(w * 0.84f, h * 0.44f, w, h * 0.62f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        fill.color = 0xFFCBE7B6.toInt()
        c.drawPath(hill, fill)

        // 草地
        val grass = Path().apply {
            moveTo(0f, h * 0.74f)
            quadTo(w * 0.25f, h * 0.68f, w * 0.52f, h * 0.73f)
            quadTo(w * 0.80f, h * 0.78f, w, h * 0.70f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        fill.color = 0xFF9AD68A.toInt()
        c.drawPath(grass, fill)

        // 泥土层
        val soil = Path().apply {
            moveTo(0f, h * 0.80f)
            quadTo(w * 0.28f, h * 0.76f, w * 0.55f, h * 0.80f)
            quadTo(w * 0.82f, h * 0.84f, w, h * 0.78f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        fill.color = 0xFFD3AC7C.toInt()
        c.drawPath(soil, fill)
        // 土层右侧折面
        val soilFold = Path().apply {
            moveTo(w * 0.62f, h * 0.806f)
            lineTo(w, h * 0.78f)
            lineTo(w, h); lineTo(w * 0.55f, h); close()
        }
        fill.color = 0xFFC69C6B.toInt()
        c.drawPath(soilFold, fill)

        // 土粒
        fill.color = 0x40FFFFFF.toInt()
        c.drawCircle(w * 0.16f, h * 0.90f, u * 0.018f, fill)
        c.drawCircle(w * 0.34f, h * 0.95f, u * 0.014f, fill)
        c.drawCircle(w * 0.78f, h * 0.92f, u * 0.016f, fill)

        // 小苗（弹起）
        val p = ep(0.08f)
        if (p <= 0f) return
        val s = 0.2f + 0.8f * p
        c.save()
        c.translate(w * 0.50f, h * 0.775f)
        c.scale(s, s)
        line.strokeWidth = u * 0.032f
        line.color = 0xFF3F8F58.toInt()
        val stem = Path().apply {
            moveTo(0f, 0f)
            cubicTo(-u * 0.02f, -u * 0.10f, u * 0.015f, -u * 0.18f, u * 0.01f, -u * 0.265f)
        }
        c.drawPath(stem, line)
        drawLeaf(c, -u * 0.012f, -u * 0.165f, u * 0.150f, u * 0.072f, 205f, 0xFF5DB673.toInt(), 0xFF4AA562.toInt())
        drawLeaf(c, u * 0.012f, -u * 0.235f, u * 0.125f, u * 0.060f, -24f, 0xFF6FC685.toInt(), 0xFF58B471.toInt())
        c.restore()
    }

    private fun drawLeaf(c: Canvas, x: Float, y: Float, len: Float, wid: Float, angleDeg: Float, colA: Int, colB: Int) {
        c.save()
        c.translate(x, y)
        c.rotate(angleDeg)
        fill.color = colA
        val half = Path().apply {
            moveTo(0f, 0f)
            cubicTo(len * 0.25f, -wid, len * 0.75f, -wid * 0.9f, len, 0f)
            cubicTo(len * 0.72f, wid * 0.25f, len * 0.30f, wid * 0.28f, 0f, 0f)
            close()
        }
        c.drawPath(half, fill)
        fill.color = colB
        val under = Path().apply {
            moveTo(0f, 0f)
            cubicTo(len * 0.30f, wid * 0.20f, len * 0.72f, wid * 0.22f, len, 0f)
            close()
        }
        c.drawPath(under, fill)
        line.strokeWidth = wid * 0.09f
        line.color = withAlpha(0xFF2F7E4A.toInt(), 110)
        c.drawLine(0f, 0f, len * 0.82f, 0f, line)
        c.restore()
    }

    // ---------------- 人：纸偶小人 ----------------

    private fun drawPerson(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        fill.style = Paint.Style.FILL
        fill.shader = LinearGradient(0f, 0f, 0f, h, 0xFFFFF1E0.toInt(), 0xFFFFFCF6.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, fill)
        fill.shader = null

        // 背景装饰圆
        fill.color = 0x22E8563A.toInt()
        c.drawCircle(w * 0.50f, h * 0.47f, u * 0.34f, fill)
        fill.color = 0x18E8A33D.toInt()
        c.drawCircle(w * 0.82f, h * 0.24f, u * 0.10f, fill)
        c.drawCircle(w * 0.15f, h * 0.30f, u * 0.06f, fill)

        // 地面阴影
        fill.color = 0xFFEBD8C2.toInt()
        c.drawOval(RectF(w * 0.50f - u * 0.26f, h * 0.845f, w * 0.50f + u * 0.26f, h * 0.90f), fill)

        val p = ep(0.02f)
        if (p <= 0f) return
        val s = 0.55f + 0.45f * p.coerceAtLeast(0f)
        val rise = (1f - p) * u * 0.30f
        val a = (p.coerceIn(0f, 1f) * 255).toInt()

        c.save()
        c.translate(w * 0.50f, h * 0.855f + rise)
        c.scale(s, s)

        // 腿
        fill.color = withAlpha(0xFF3F4D70.toInt(), a)
        val legW = u * 0.070f
        val legH = u * 0.17f
        c.drawRoundRect(RectF(-u * 0.085f, -legH, -u * 0.085f + legW, 0f), legW / 2, legW / 2, fill)
        c.drawRoundRect(RectF(u * 0.015f, -legH, u * 0.015f + legW, 0f), legW / 2, legW / 2, fill)
        // 鞋
        fill.color = withAlpha(0xFF2F3A57.toInt(), a)
        c.drawRoundRect(RectF(-u * 0.105f, -u * 0.038f, u * 0.008f, u * 0.006f), u * 0.03f, u * 0.03f, fill)
        c.drawRoundRect(RectF(-u * 0.002f, -u * 0.038f, u * 0.110f, u * 0.006f), u * 0.03f, u * 0.03f, fill)

        // 手臂
        line.strokeWidth = u * 0.058f
        line.color = withAlpha(0xFFE8664A.toInt(), a)
        c.drawLine(-u * 0.110f, -u * 0.40f, -u * 0.235f, -u * 0.235f, line)
        line.color = withAlpha(0xFFD4553B.toInt(), a)
        c.drawLine(u * 0.110f, -u * 0.40f, u * 0.235f, -u * 0.235f, line)

        // 衣身
        val body = Path().apply {
            moveTo(-u * 0.095f, -u * 0.445f)
            lineTo(u * 0.095f, -u * 0.445f)
            lineTo(u * 0.145f, -u * 0.155f)
            lineTo(-u * 0.145f, -u * 0.155f)
            close()
        }
        fill.color = withAlpha(0xFFE8664A.toInt(), a)
        c.drawPath(body, fill)
        val bodyFold = Path().apply {
            moveTo(u * 0.012f, -u * 0.445f)
            lineTo(u * 0.095f, -u * 0.445f)
            lineTo(u * 0.145f, -u * 0.155f)
            lineTo(u * 0.020f, -u * 0.155f)
            close()
        }
        fill.color = withAlpha(0xFFD4553B.toInt(), a)
        c.drawPath(bodyFold, fill)

        // 头
        val headY = -u * 0.585f
        val headR = u * 0.112f
        fill.color = withAlpha(0xFF3D4660.toInt(), a)
        c.drawCircle(0f, headY - headR * 0.06f, headR * 1.06f, fill)
        fill.color = withAlpha(0xFFFFD9B8.toInt(), a)
        c.drawCircle(0f, headY + headR * 0.16f, headR * 0.86f, fill)
        // 刘海
        val fringe = Path().apply {
            moveTo(-headR * 0.86f, headY + headR * 0.12f)
            quadTo(-headR * 0.70f, headY - headR * 0.32f, 0f, headY - headR * 0.30f)
            quadTo(headR * 0.62f, headY - headR * 0.34f, headR * 0.86f, headY + headR * 0.10f)
            quadTo(headR * 0.30f, headY - headR * 0.05f, -headR * 0.86f, headY + headR * 0.12f)
            close()
        }
        fill.color = withAlpha(0xFF3D4660.toInt(), a)
        c.drawPath(fringe, fill)
        // 眼睛
        fill.color = withAlpha(0xFF2B3348.toInt(), a)
        c.drawCircle(-headR * 0.32f, headY + headR * 0.16f, headR * 0.085f, fill)
        c.drawCircle(headR * 0.32f, headY + headR * 0.16f, headR * 0.085f, fill)
        // 腮红
        fill.color = withAlpha(0xFFF4A08F.toInt(), (a * 0.55f).toInt())
        c.drawCircle(-headR * 0.55f, headY + headR * 0.34f, headR * 0.13f, fill)
        c.drawCircle(headR * 0.55f, headY + headR * 0.34f, headR * 0.13f, fill)
        // 微笑
        line.strokeWidth = headR * 0.09f
        line.color = withAlpha(0xFF8A4A36.toInt(), a)
        val smile = Path().apply {
            moveTo(-headR * 0.16f, headY + headR * 0.38f)
            quadTo(0f, headY + headR * 0.52f, headR * 0.16f, headY + headR * 0.38f)
        }
        c.drawPath(smile, line)

        c.restore()
    }
}
