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
            CharShape.YOU -> drawYou(canvas, w, h)
            CharShape.ME -> drawMe(canvas, w, h)
            CharShape.OTHER -> drawOther(canvas, w, h)
            CharShape.ONE -> drawOne(canvas, w, h)
            CharShape.TWO -> drawTwo(canvas, w, h)
            CharShape.THREE -> drawThree(canvas, w, h)
            CharShape.FOUR -> drawFour(canvas, w, h)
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

    // ================= 新增 7 关纸艺场景 =================

    private fun bg(c: Canvas, w: Float, h: Float, top: Int, bottom: Int) {
        fill.style = Paint.Style.FILL
        fill.shader = LinearGradient(0f, 0f, 0f, h, top, bottom, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, fill)
        fill.shader = null
    }

    private fun popAlpha(p: Float): Int = (p.coerceIn(0f, 1f) * 255).toInt()
    private fun popScale(p: Float): Float = 0.55f + 0.45f * p.coerceAtLeast(0f)

    /** 通用纸偶小朋友：body 衣身主色，bodyFold 衣身折面/袖色，hair 发色，pose 手臂姿势。 */
    private fun drawKid(
        c: Canvas, cx: Float, footY: Float, k: Float,
        body: Int, bodyFold: Int, hair: Int,
        skin: Int = 0xFFFFD9B8.toInt(),
        pose: Int, girl: Boolean, alpha: Int
    ) {
        if (alpha <= 0) return
        val a = alpha.coerceIn(0, 255)
        c.save()
        c.translate(cx, footY)

        // 腿
        fill.style = Paint.Style.FILL
        fill.color = withAlpha(0xFF3F4D70.toInt(), a)
        val legW = k * 0.070f
        val legH = k * 0.17f
        c.drawRoundRect(RectF(-k * 0.085f, -legH, -k * 0.085f + legW, 0f), legW / 2, legW / 2, fill)
        c.drawRoundRect(RectF(k * 0.015f, -legH, k * 0.015f + legW, 0f), legW / 2, legW / 2, fill)
        // 鞋
        fill.color = withAlpha(0xFF2F3A57.toInt(), a)
        c.drawRoundRect(RectF(-k * 0.105f, -k * 0.038f, k * 0.008f, k * 0.006f), k * 0.03f, k * 0.03f, fill)
        c.drawRoundRect(RectF(-k * 0.002f, -k * 0.038f, k * 0.110f, k * 0.006f), k * 0.03f, k * 0.03f, fill)

        // 衣身
        val bodyPath = Path().apply {
            moveTo(-k * 0.095f, -k * 0.445f)
            lineTo(k * 0.095f, -k * 0.445f)
            lineTo(k * 0.145f, -k * 0.155f)
            lineTo(-k * 0.145f, -k * 0.155f)
            close()
        }
        fill.color = withAlpha(body, a)
        c.drawPath(bodyPath, fill)
        val foldPath = Path().apply {
            moveTo(k * 0.012f, -k * 0.445f)
            lineTo(k * 0.095f, -k * 0.445f)
            lineTo(k * 0.145f, -k * 0.155f)
            lineTo(k * 0.020f, -k * 0.155f)
            close()
        }
        fill.color = withAlpha(bodyFold, a)
        c.drawPath(foldPath, fill)

        // 手臂姿势：0 自然下垂 / 1 右手挥 / 2 左手挥 / 3 手放胸口 / 4 伸手指向右方 / 5 双手举起
        var axL = -k * 0.110f; var ayL = -k * 0.40f; var exL = -k * 0.205f; var eyL = -k * 0.235f
        var axR = k * 0.110f; var ayR = -k * 0.40f; var exR = k * 0.205f; var eyR = -k * 0.235f
        when (pose) {
            1 -> { exR = k * 0.265f; eyR = -k * 0.545f }
            2 -> { exL = -k * 0.265f; eyL = -k * 0.545f }
            3 -> { exR = k * 0.025f; eyR = -k * 0.305f }
            4 -> { ayR = -k * 0.41f; exR = k * 0.325f; eyR = -k * 0.365f }
            5 -> {
                exL = -k * 0.250f; eyL = -k * 0.560f
                exR = k * 0.250f; eyR = -k * 0.560f
            }
        }
        line.strokeWidth = k * 0.058f
        line.color = withAlpha(bodyFold, a)
        c.drawLine(axL, ayL, exL, eyL, line)
        c.drawLine(axR, ayR, exR, eyR, line)
        fill.color = withAlpha(skin, a)
        c.drawCircle(exL, eyL, k * 0.040f, fill)
        c.drawCircle(exR, eyR, k * 0.040f, fill)

        // 头
        val headY = -k * 0.585f
        val headR = k * 0.112f
        fill.color = withAlpha(hair, a)
        if (girl) {
            c.drawCircle(-headR * 1.02f, headY + headR * 0.20f, headR * 0.34f, fill)
            c.drawCircle(headR * 1.02f, headY + headR * 0.20f, headR * 0.34f, fill)
        }
        c.drawCircle(0f, headY - headR * 0.06f, headR * 1.06f, fill)
        fill.color = withAlpha(skin, a)
        c.drawCircle(0f, headY + headR * 0.16f, headR * 0.86f, fill)
        fill.color = withAlpha(hair, a)
        val fringe = Path().apply {
            moveTo(-headR * 0.86f, headY + headR * 0.12f)
            quadTo(-headR * 0.70f, headY - headR * 0.32f, 0f, headY - headR * 0.30f)
            quadTo(headR * 0.62f, headY - headR * 0.34f, headR * 0.86f, headY + headR * 0.10f)
            quadTo(headR * 0.30f, headY - headR * 0.05f, -headR * 0.86f, headY + headR * 0.12f)
            close()
        }
        c.drawPath(fringe, fill)
        fill.color = withAlpha(0xFF2B3348.toInt(), a)
        c.drawCircle(-headR * 0.32f, headY + headR * 0.16f, headR * 0.085f, fill)
        c.drawCircle(headR * 0.32f, headY + headR * 0.16f, headR * 0.085f, fill)
        fill.color = withAlpha(0xFFF4A08F.toInt(), (a * 0.55f).toInt())
        c.drawCircle(-headR * 0.55f, headY + headR * 0.34f, headR * 0.13f, fill)
        c.drawCircle(headR * 0.55f, headY + headR * 0.34f, headR * 0.13f, fill)
        line.strokeWidth = headR * 0.09f
        line.color = withAlpha(0xFF8A4A36.toInt(), a)
        val smile = Path().apply {
            moveTo(-headR * 0.16f, headY + headR * 0.38f)
            quadTo(0f, headY + headR * 0.52f, headR * 0.16f, headY + headR * 0.38f)
        }
        c.drawPath(smile, line)

        c.restore()
    }

    private fun drawStar(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        if (r <= 0f) return
        fill.style = Paint.Style.FILL
        fill.color = color
        val path = Path()
        for (i in 0 until 10) {
            val ang = Math.toRadians((-90 + i * 36).toDouble())
            val rad = if (i % 2 == 0) r else r * 0.45f
            val x = cx + (kotlin.math.cos(ang) * rad).toFloat()
            val y = cy + (kotlin.math.sin(ang) * rad).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        c.drawPath(path, fill)
    }

    private fun drawHeart(c: Canvas, cx: Float, cy: Float, s: Float, color: Int) {
        fill.style = Paint.Style.FILL
        fill.color = color
        val path = Path().apply {
            moveTo(cx, cy + s * 0.62f)
            cubicTo(cx - s * 1.15f, cy - s * 0.10f, cx - s * 0.62f, cy - s * 0.95f, cx, cy - s * 0.38f)
            cubicTo(cx + s * 0.62f, cy - s * 0.95f, cx + s * 1.15f, cy - s * 0.10f, cx, cy + s * 0.62f)
            close()
        }
        c.drawPath(path, fill)
    }

    // ---------------- 你：两个小朋友面对面打招呼 ----------------

    private fun drawYou(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        bg(c, w, h, 0xFFE8F0FF.toInt(), 0xFFFFFCF6.toInt())
        fill.style = Paint.Style.FILL
        fill.color = 0x1F5B7BE8.toInt()
        c.drawCircle(w * 0.50f, h * 0.50f, u * 0.40f, fill)
        fill.color = 0x1FE8A33D.toInt()
        c.drawCircle(w * 0.86f, h * 0.16f, u * 0.10f, fill)
        c.drawCircle(w * 0.12f, h * 0.26f, u * 0.055f, fill)

        val p = ep(0.02f)
        if (p <= 0f) return
        val s = popScale(p)
        val a = popAlpha(p)
        val rise = (1f - p.coerceAtLeast(0f)) * u * 0.26f
        fill.color = 0xFFEBD8C2.toInt()
        c.drawOval(RectF(w * 0.50f - u * 0.32f, h * 0.845f, w * 0.50f + u * 0.32f, h * 0.90f), fill)
        drawKid(
            c, w * 0.33f, h * 0.86f + rise, u * 0.84f * s,
            0xFF5B7BE8.toInt(), 0xFF4668D4.toInt(), 0xFF3D4660.toInt(),
            pose = 1, girl = false, alpha = a
        )
        drawKid(
            c, w * 0.67f, h * 0.86f + rise, u * 0.80f * s,
            0xFFE8664A.toInt(), 0xFFD4553B.toInt(), 0xFF6B4A3A.toInt(),
            pose = 2, girl = true, alpha = a
        )

        // 对话气泡 + 爱心
        val p2 = ep(0.20f)
        if (p2 <= 0f) return
        val s2 = popScale(p2)
        val a2 = popAlpha(p2)
        c.save()
        c.translate(w * 0.50f, h * 0.275f)
        c.scale(s2, s2)
        fill.style = Paint.Style.FILL
        fill.color = withAlpha(0xFF5B7BE8.toInt(), a2)
        val tail = Path().apply {
            moveTo(-u * 0.038f, u * 0.060f); lineTo(0f, u * 0.132f); lineTo(u * 0.040f, u * 0.060f); close()
        }
        c.drawPath(tail, fill)
        fill.color = withAlpha(0xFFFFFFFF.toInt(), a2)
        c.drawRoundRect(RectF(-u * 0.145f, -u * 0.088f, u * 0.145f, u * 0.076f), u * 0.075f, u * 0.075f, fill)
        drawHeart(c, 0f, -u * 0.006f, u * 0.066f, withAlpha(0xFFE8563A.toInt(), a2))
        c.restore()
    }

    // ---------------- 我：小朋友指着自己胸口 ----------------

    private fun drawMe(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        bg(c, w, h, 0xFFFDF1E0.toInt(), 0xFFFFFCF6.toInt())
        fill.style = Paint.Style.FILL
        fill.color = 0x24E8A33D.toInt()
        c.drawCircle(w * 0.50f, h * 0.48f, u * 0.40f, fill)
        fill.color = 0x20E8563A.toInt()
        c.drawCircle(w * 0.14f, h * 0.22f, u * 0.085f, fill)
        c.drawCircle(w * 0.86f, h * 0.32f, u * 0.060f, fill)

        val p = ep(0.02f)
        if (p <= 0f) return
        val s = popScale(p)
        val a = popAlpha(p)
        val rise = (1f - p.coerceAtLeast(0f)) * u * 0.26f
        fill.color = 0xFFEBD8C2.toInt()
        c.drawOval(RectF(w * 0.50f - u * 0.30f, h * 0.85f, w * 0.50f + u * 0.30f, h * 0.90f), fill)
        drawKid(
            c, w * 0.50f, h * 0.865f + rise, u * 1.00f * s,
            0xFF1FA37E.toInt(), 0xFF178665.toInt(), 0xFF3D4660.toInt(),
            pose = 3, girl = false, alpha = a
        )

        val p2 = ep(0.24f)
        if (p2 <= 0f) return
        val a2 = popAlpha(p2)
        val sr = u * 0.036f * popScale(p2)
        drawStar(c, w * 0.24f, h * 0.22f, sr, withAlpha(0xFFE8A33D.toInt(), a2))
        drawStar(c, w * 0.78f, h * 0.29f, sr * 0.72f, withAlpha(0xFFE8A33D.toInt(), a2))
        drawStar(c, w * 0.81f, h * 0.66f, sr * 0.55f, withAlpha(0xFFE8563A.toInt(), a2))
        drawStar(c, w * 0.19f, h * 0.60f, sr * 0.48f, withAlpha(0xFF1FA37E.toInt(), a2))
    }

    // ---------------- 他：一个小朋友指给另一个小朋友 ----------------

    private fun drawOther(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        bg(c, w, h, 0xFFF1ECFC.toInt(), 0xFFFFFCF6.toInt())
        fill.style = Paint.Style.FILL
        fill.color = 0x228B6FD6.toInt()
        c.drawCircle(w * 0.50f, h * 0.50f, u * 0.40f, fill)
        fill.color = 0x1FE8A33D.toInt()
        c.drawCircle(w * 0.86f, h * 0.18f, u * 0.090f, fill)

        val p = ep(0.02f)
        if (p <= 0f) return
        val s = popScale(p)
        val a = popAlpha(p)
        val rise = (1f - p.coerceAtLeast(0f)) * u * 0.26f
        fill.color = 0xFFEBD8C2.toInt()
        c.drawOval(RectF(w * 0.50f - u * 0.32f, h * 0.85f, w * 0.50f + u * 0.32f, h * 0.90f), fill)
        drawKid(
            c, w * 0.75f, h * 0.86f + rise, u * 0.78f * s,
            0xFF8B6FD6.toInt(), 0xFF6F52BC.toInt(), 0xFF5A4038.toInt(),
            pose = 2, girl = true, alpha = a
        )
        drawKid(
            c, w * 0.30f, h * 0.865f + rise, u * 0.88f * s,
            0xFFE8A33D.toInt(), 0xFFC98524.toInt(), 0xFF3D4660.toInt(),
            pose = 4, girl = false, alpha = a
        )

        val p2 = ep(0.26f)
        if (p2 <= 0f) return
        val a2 = popAlpha(p2)
        val r = u * 0.050f * popScale(p2)
        val bx = w * 0.52f
        val by = h * 0.815f - (1f - p2.coerceIn(0f, 1f)) * u * 0.12f
        fill.color = withAlpha(0xFFE8563A.toInt(), a2)
        c.drawCircle(bx, by, r, fill)
        fill.color = withAlpha(0xFFFFFFFF.toInt(), (a2 * 0.5f).toInt())
        c.drawCircle(bx - r * 0.30f, by - r * 0.30f, r * 0.28f, fill)
    }

    // ---------------- 一 / 二：苹果 ----------------

    private fun drawApple(c: Canvas, cx: Float, cy: Float, r: Float, alpha: Int, tilt: Float = 0f) {
        val a = alpha.coerceIn(0, 255)
        c.save()
        c.translate(cx, cy)
        c.rotate(tilt)
        // 果柄
        line.strokeWidth = r * 0.11f
        line.color = withAlpha(0xFF8A5A3A.toInt(), a)
        val stem = Path().apply { moveTo(0f, -r * 0.52f); quadTo(r * 0.05f, -r * 0.80f, r * 0.20f, -r * 0.98f) }
        c.drawPath(stem, line)
        // 叶子
        c.save()
        c.translate(r * 0.20f, -r * 0.86f)
        c.rotate(-28f)
        fill.style = Paint.Style.FILL
        fill.color = withAlpha(0xFF4EAF6B.toInt(), a)
        val leaf = Path().apply {
            moveTo(0f, 0f)
            cubicTo(r * 0.30f, -r * 0.34f, r * 0.72f, -r * 0.30f, r * 0.86f, 0f)
            cubicTo(r * 0.62f, r * 0.26f, r * 0.28f, r * 0.22f, 0f, 0f)
            close()
        }
        c.drawPath(leaf, fill)
        line.strokeWidth = r * 0.045f
        line.color = withAlpha(0xFF2F7E4A.toInt(), (a * 0.7f).toInt())
        c.drawLine(r * 0.08f, 0f, r * 0.72f, 0f, line)
        c.restore()
        // 果身（三圆拼成）
        fill.color = withAlpha(0xFFE8563A.toInt(), a)
        c.drawCircle(-r * 0.32f, -r * 0.06f, r * 0.64f, fill)
        c.drawCircle(r * 0.32f, -r * 0.06f, r * 0.64f, fill)
        c.drawCircle(0f, r * 0.20f, r * 0.66f, fill)
        // 右侧折面（轻叠色，避免出现明显圆斑）
        fill.color = withAlpha(0xFFC93E28.toInt(), (a * 0.42f).toInt())
        c.drawCircle(r * 0.34f, r * 0.16f, r * 0.54f, fill)
        // 高光
        fill.color = withAlpha(0xFFFFFFFF.toInt(), (a * 0.45f).toInt())
        c.save()
        c.translate(-r * 0.42f, -r * 0.22f)
        c.rotate(-32f)
        c.drawOval(RectF(-r * 0.10f, -r * 0.24f, r * 0.12f, r * 0.24f), fill)
        c.restore()
        c.restore()
    }

    private fun drawOne(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        bg(c, w, h, 0xFFE7F6F2.toInt(), 0xFFFFFCF6.toInt())
        fill.style = Paint.Style.FILL
        fill.color = 0x242FA39A.toInt()
        c.drawCircle(w * 0.50f, h * 0.48f, u * 0.40f, fill)
        fill.color = 0x22C79A2B.toInt()
        c.drawCircle(w * 0.82f, h * 0.20f, u * 0.085f, fill)
        fill.color = 0xFFE7DFCB.toInt()
        c.drawOval(RectF(w * 0.50f - u * 0.26f, h * 0.775f, w * 0.50f + u * 0.26f, h * 0.83f), fill)
        val p = ep(0.04f)
        if (p <= 0f) return
        val s = popScale(p)
        val a = popAlpha(p)
        val rise = (1f - p.coerceAtLeast(0f)) * u * 0.22f
        drawApple(c, w * 0.50f, h * 0.555f + rise, u * 0.235f * s, a, tilt = -4f)
    }

    private fun drawTwo(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        bg(c, w, h, 0xFFFDECEF.toInt(), 0xFFFFFCF6.toInt())
        fill.style = Paint.Style.FILL
        fill.color = 0x22D9607E.toInt()
        c.drawCircle(w * 0.50f, h * 0.48f, u * 0.40f, fill)
        fill.color = 0x1FE8A33D.toInt()
        c.drawCircle(w * 0.86f, h * 0.18f, u * 0.085f, fill)
        fill.color = 0xFFE7DFCB.toInt()
        c.drawOval(RectF(w * 0.50f - u * 0.34f, h * 0.785f, w * 0.50f + u * 0.34f, h * 0.84f), fill)

        val r = u * 0.180f
        val p1 = ep(0.03f)
        if (p1 > 0f) {
            val rise = (1f - p1.coerceAtLeast(0f)) * u * 0.22f
            drawApple(c, w * 0.32f, h * 0.565f + rise, r * popScale(p1), popAlpha(p1), tilt = -6f)
        }
        val p2 = ep(0.17f)
        if (p2 > 0f) {
            val rise = (1f - p2.coerceAtLeast(0f)) * u * 0.22f
            drawApple(c, w * 0.68f, h * 0.565f + rise, r * popScale(p2), popAlpha(p2), tilt = 5f)
        }
    }

    // ---------------- 三：三只气球 ----------------

    private fun drawThree(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        bg(c, w, h, 0xFFFDF5DD.toInt(), 0xFFFFFCF6.toInt())
        fill.style = Paint.Style.FILL
        fill.color = 0x22C79A2B.toInt()
        c.drawCircle(w * 0.50f, h * 0.46f, u * 0.42f, fill)
        fill.color = 0x1FE8563A.toInt()
        c.drawCircle(w * 0.14f, h * 0.20f, u * 0.08f, fill)
        fill.color = 0x1F4868E0.toInt()
        c.drawCircle(w * 0.86f, h * 0.18f, u * 0.06f, fill)

        val xs = floatArrayOf(0.29f, 0.52f, 0.73f)
        val ys = floatArrayOf(0.39f, 0.27f, 0.41f)
        val cols = intArrayOf(0xFFE8563A.toInt(), 0xFFE8A33D.toInt(), 0xFF4868E0.toInt())
        val folds = intArrayOf(0xFFD4462D.toInt(), 0xFFC98524.toInt(), 0xFF3A56C4.toInt())
        val r = u * 0.100f
        val tieX = w * 0.52f
        val tieY = h * 0.885f

        for (i in 0..2) {
            val p = ep(0.02f + i * 0.12f)
            if (p <= 0f) continue
            val s = popScale(p)
            val a = popAlpha(p)
            val rise = (1f - p.coerceAtLeast(0f)) * u * 0.24f
            val cx = xs[i] * w
            val cy = ys[i] * h + rise
            line.strokeWidth = u * 0.010f
            line.color = withAlpha(0xFFB9A98C.toInt(), (a * 0.85f).toInt())
            val str = Path().apply {
                moveTo(cx, cy + r * s * 1.12f)
                cubicTo(cx, cy + (tieY - cy) * 0.45f, tieX, tieY - (tieY - cy) * 0.35f, tieX, tieY)
            }
            c.drawPath(str, line)
            c.save()
            c.translate(cx, cy)
            c.scale(s, s)
            fill.style = Paint.Style.FILL
            fill.color = withAlpha(cols[i], a)
            c.drawOval(RectF(-r * 0.88f, -r, r * 0.88f, r), fill)
            fill.color = withAlpha(folds[i], (a * 0.42f).toInt())
            c.drawOval(RectF(r * 0.05f, -r * 0.95f, r * 0.88f, r * 0.95f), fill)
            fill.color = withAlpha(0xFFFFFFFF.toInt(), (a * 0.5f).toInt())
            c.save()
            c.rotate(-30f)
            c.drawOval(RectF(-r * 0.52f, -r * 0.55f, -r * 0.28f, -r * 0.10f), fill)
            c.restore()
            fill.color = withAlpha(folds[i], a)
            val knot = Path().apply {
                moveTo(-r * 0.14f, r * 0.94f); lineTo(0f, r * 1.14f); lineTo(r * 0.14f, r * 0.94f); close()
            }
            c.drawPath(knot, fill)
            c.restore()
        }
    }

    // ---------------- 四：一扇四格窗 ----------------

    private fun drawFour(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        bg(c, w, h, 0xFFFFF2DE.toInt(), 0xFFFFFCF6.toInt())
        fill.style = Paint.Style.FILL
        // 墙面竖条纹
        fill.color = 0x10C79A2B.toInt()
        var sx = w * 0.06f
        while (sx < w) {
            c.drawRoundRect(RectF(sx, 0f, sx + u * 0.018f, h), u * 0.009f, u * 0.009f, fill)
            sx += u * 0.11f
        }

        val p = ep(0.03f)
        if (p <= 0f) return
        val s = popScale(p)
        val a = popAlpha(p)
        val rise = (1f - p.coerceAtLeast(0f)) * u * 0.16f
        c.save()
        c.translate(w * 0.50f, h * 0.44f + rise)
        c.scale(s, s)

        val ww = w * 0.70f
        val wh = w * 0.62f
        val l = -ww / 2
        val t = -wh / 2
        val r = ww / 2
        val b = wh / 2
        val frame = u * 0.045f

        // 外框投影
        fill.color = withAlpha(0xFF8A5A3A.toInt(), (a * 0.16f).toInt())
        c.drawRoundRect(RectF(l - frame, t - frame + u * 0.025f, r + frame, b + frame + u * 0.025f), frame * 1.6f, frame * 1.6f, fill)

        // 窗外风景（裁剪到窗内）
        val inner = RectF(l + frame * 0.4f, t + frame * 0.4f, r - frame * 0.4f, b - frame * 0.4f)
        val clip = Path().apply { addRoundRect(inner, frame * 0.8f, frame * 0.8f, Path.Direction.CW) }
        c.save()
        c.clipPath(clip)
        fill.shader = LinearGradient(0f, inner.top, 0f, inner.bottom, 0xFFBFE3FF.toInt(), 0xFFF3FBFF.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(inner, fill)
        fill.shader = null
        // 太阳（右上格）
        val sunX = inner.left + inner.width() * 0.76f
        val sunY = inner.top + inner.height() * 0.30f
        fill.color = withAlpha(0xFFFFD066.toInt(), a)
        c.drawCircle(sunX, sunY, inner.width() * 0.085f, fill)
        fill.color = withAlpha(0xFFFFE49C.toInt(), a)
        c.drawCircle(sunX - inner.width() * 0.02f, sunY - inner.width() * 0.02f, inner.width() * 0.045f, fill)
        // 云（左上格）
        fill.color = withAlpha(0xFFFFFFFF.toInt(), a)
        cloudShape(c, inner.left + inner.width() * 0.25f, inner.top + inner.height() * 0.30f, inner.width() * 0.085f)
        // 远山与草地（下面两格）
        fill.color = withAlpha(0xFFBFE3D0.toInt(), a)
        val hill = Path().apply {
            moveTo(inner.left, inner.bottom)
            lineTo(inner.left, inner.top + inner.height() * 0.74f)
            quadTo(inner.left + inner.width() * 0.25f, inner.top + inner.height() * 0.58f, inner.left + inner.width() * 0.50f, inner.top + inner.height() * 0.74f)
            quadTo(inner.left + inner.width() * 0.76f, inner.top + inner.height() * 0.86f, inner.right, inner.top + inner.height() * 0.66f)
            lineTo(inner.right, inner.bottom)
            close()
        }
        c.drawPath(hill, fill)
        fill.color = withAlpha(0xFF9FD7B5.toInt(), a)
        val grass = Path().apply {
            moveTo(inner.left, inner.bottom)
            lineTo(inner.left, inner.top + inner.height() * 0.88f)
            quadTo(inner.left + inner.width() * 0.30f, inner.top + inner.height() * 0.80f, inner.left + inner.width() * 0.62f, inner.top + inner.height() * 0.90f)
            quadTo(inner.left + inner.width() * 0.86f, inner.top + inner.height() * 0.96f, inner.right, inner.top + inner.height() * 0.86f)
            lineTo(inner.right, inner.bottom)
            close()
        }
        c.drawPath(grass, fill)
        c.restore()

        // 白色窗框
        line.strokeWidth = frame * 1.5f
        line.color = withAlpha(0xFFFFFBF2.toInt(), a)
        c.drawRoundRect(RectF(inner.left, inner.top, inner.right, inner.bottom), frame, frame, line)
        // 十字窗棂：把窗分成四格
        val bar = u * 0.036f
        fill.color = withAlpha(0xFFFFFBF2.toInt(), a)
        c.drawRoundRect(RectF(-bar / 2, inner.top, bar / 2, inner.bottom), bar * 0.3f, bar * 0.3f, fill)
        c.drawRoundRect(RectF(inner.left, -bar / 2, inner.right, bar / 2), bar * 0.3f, bar * 0.3f, fill)
        // 窗棂细阴影
        line.strokeWidth = u * 0.006f
        line.color = withAlpha(0xFFB9A27E.toInt(), (a * 0.45f).toInt())
        c.drawLine(bar / 2, inner.top, bar / 2, inner.bottom, line)
        c.drawLine(inner.left, bar / 2, inner.right, bar / 2, line)
        // 窗台
        fill.color = withAlpha(0xFFF3E1C2.toInt(), a)
        c.drawRoundRect(RectF(l - frame * 1.5f, b + frame * 0.7f, r + frame * 1.5f, b + frame * 0.7f + u * 0.055f), u * 0.025f, u * 0.025f, fill)
        fill.color = withAlpha(0xFFD9C29A.toInt(), a)
        c.drawRoundRect(RectF(l - frame * 1.5f, b + frame * 0.7f + u * 0.040f, r + frame * 1.5f, b + frame * 0.7f + u * 0.055f), u * 0.02f, u * 0.02f, fill)
        c.restore()
    }
}
