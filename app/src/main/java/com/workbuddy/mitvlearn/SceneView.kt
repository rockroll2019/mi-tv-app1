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
            // 数字 5-10
            CharShape.FIVE -> drawCount(canvas, w, h, 5)
            CharShape.SIX -> drawCount(canvas, w, h, 6)
            CharShape.SEVEN -> drawCount(canvas, w, h, 7)
            CharShape.EIGHT -> drawCount(canvas, w, h, 8)
            CharShape.NINE -> drawCount(canvas, w, h, 9)
            CharShape.TEN -> drawCount(canvas, w, h, 10)
            // 方位
            CharShape.UP -> drawArrow(canvas, w, h, true)
            CharShape.DOWN -> drawArrow(canvas, w, h, false)
            CharShape.EAST -> drawCompass(canvas, w, h, 0)
            CharShape.WEST -> drawCompass(canvas, w, h, 1)
            CharShape.SOUTH -> drawCompass(canvas, w, h, 2)
            CharShape.NORTH -> drawCompass(canvas, w, h, 3)
            // 身体与感官
            CharShape.MOUTH, CharShape.EAR, CharShape.EYES, CharShape.HAND, CharShape.FOOT,
            CharShape.LOOK, CharShape.SEE, CharShape.LISTEN, CharShape.SPEAK ->
                drawBodyScene(canvas, w, h, scene)
            // 人物动作
            CharShape.STAND, CharShape.SIT, CharShape.DONE, CharShape.CAN, CharShape.HEAD,
            CharShape.GO, CharShape.COMING, CharShape.HAS, CharShape.WORK, CharShape.BIG ->
                drawKidScene(canvas, w, h, scene)
            // 自然
            CharShape.SUN -> drawSun(canvas, w, h)
            CharShape.MOON -> drawMoon(canvas, w, h)
            CharShape.WATER -> drawWaterScene(canvas, w, h, true)
            CharShape.RIVER -> drawWaterScene(canvas, w, h, false)
            CharShape.FIRE -> drawFire(canvas, w, h)
            CharShape.MOUNTAIN -> drawMountain(canvas, w, h)
            CharShape.STONE -> drawStone(canvas, w, h)
            CharShape.FIELD -> drawField(canvas, w, h)
            CharShape.GRAIN -> drawGrain(canvas, w, h)
            CharShape.CLOUD -> drawCloudScene(canvas, w, h)
            CharShape.RAIN -> drawRain(canvas, w, h)
            CharShape.WIND -> drawWind(canvas, w, h)
            CharShape.STAR, CharShape.FLASH -> drawStarScene(canvas, w, h, scene == CharShape.STAR)
            CharShape.WINTER -> drawWinter(canvas, w, h)
            CharShape.CURVE -> drawCurve(canvas, w, h)
            // 植物
            CharShape.FLOWER, CharShape.SPRING, CharShape.NEAR -> drawFlowerScene(canvas, w, h, scene)
            CharShape.TREE, CharShape.AUTUMN -> drawTreeScene(canvas, w, h, scene == CharShape.TREE)
            CharShape.LEAF, CharShape.PIECE -> drawLeafScene(canvas, w, h, scene == CharShape.LEAF)
            // 动物
            CharShape.BIRD, CharShape.INSECT, CharShape.FISH, CharShape.COW, CharShape.CAT,
            CharShape.DUCK, CharShape.FROG -> drawAnimal(canvas, w, h, scene)
            // 物品与其他
            CharShape.BALLOON -> drawBalloon(canvas, w, h)
            CharShape.BOAT -> drawBoat(canvas, w, h)
            CharShape.BAG -> drawBag(canvas, w, h)
            CharShape.RULER -> drawRuler(canvas, w, h)
            CharShape.THUMB -> drawThumb(canvas, w, h)
            CharShape.SOUND -> drawSound(canvas, w, h)
            CharShape.SHARP -> drawSharp(canvas, w, h)
            CharShape.PLANE -> drawPlane(canvas, w, h)
            CharShape.COLOR -> drawColor(canvas, w, h)
            CharShape.AT, CharShape.IN, CharShape.NONE -> drawBoxScene(canvas, w, h, scene)
            CharShape.APPLE, CharShape.APRICOT, CharShape.PEACH, CharShape.BASKET ->
                drawFruitScene(canvas, w, h, scene)
            CharShape.BOOK, CharShape.NOTEBOOK, CharShape.HOMEWORK -> drawBookScene(canvas, w, h, scene)
            CharShape.MANY -> drawManyFew(canvas, w, h, true)
            CharShape.FEW -> drawManyFew(canvas, w, h, false)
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

    // ================= 扩充到 100 字的新场景 =================

    private fun sceneBg(c: Canvas, w: Float, h: Float, top: Int, bottom: Int, glow: Int = 0) {
        bg(c, w, h, top, bottom)
        if (glow != 0) {
            fill.style = Paint.Style.FILL
            fill.color = withAlpha(glow, 0x20)
            c.drawCircle(w * 0.50f, h * 0.58f, min(w, h) * 0.40f, fill)
        }
    }

    /** 主体居中弹起 + 淡入，块内按绝对坐标绘制。 */
    private fun popCenter(c: Canvas, w: Float, h: Float, delay: Float = 0.02f, block: (Int, Float) -> Unit) {
        val p = ep(delay)
        if (p <= 0f) return
        val s = popScale(p)
        val a = popAlpha(p)
        c.save()
        c.translate(w * 0.50f, h * 0.52f)
        c.scale(s, s)
        c.translate(-w * 0.50f, -h * 0.52f)
        block(a, s)
        c.restore()
    }

    private fun rect(c: Canvas, l: Float, t: Float, r: Float, b: Float, rad: Float, color: Int) {
        fill.style = Paint.Style.FILL
        fill.color = color
        c.drawRoundRect(RectF(l, t, r, b), rad, rad, fill)
    }

    private fun oval(c: Canvas, cx: Float, cy: Float, rx: Float, ry: Float, color: Int) {
        fill.style = Paint.Style.FILL
        fill.color = color
        c.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), fill)
    }

    private fun circ(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        fill.style = Paint.Style.FILL
        fill.color = color
        c.drawCircle(cx, cy, r, fill)
    }

    private fun stroke(c: Canvas, color: Int, width: Float) {
        line.color = color
        line.strokeWidth = width
        line.strokeCap = Paint.Cap.ROUND
        line.strokeJoin = Paint.Join.ROUND
    }

    private fun triangle(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float, color: Int) {
        fill.style = Paint.Style.FILL
        fill.color = color
        c.drawPath(Path().apply { moveTo(x1, y1); lineTo(x2, y2); lineTo(x3, y3); close() }, fill)
    }

    // ---------------- 数字 5-10：数量小球 ----------------

    private fun drawCount(c: Canvas, w: Float, h: Float, n: Int) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFFFF6E3.toInt(), 0xFFFFFCF6.toInt())
        fill.style = Paint.Style.FILL
        fill.color = 0x1FD99A2B.toInt()
        c.drawCircle(w * 0.50f, h * 0.32f, u * 0.34f, fill)
        oval(c, w * 0.50f, h * 0.81f, u * 0.36f, u * 0.055f, 0xFFEBDCC2.toInt())

        val top = (n + 1) / 2
        val bottom = n - top
        val colors = intArrayOf(
            0xFFE8563A.toInt(), 0xFFE8A33D.toInt(), 0xFFE8C93D.toInt(),
            0xFF4E9E5B.toInt(), 0xFF4A90D9.toInt(), 0xFF8B6FD6.toInt(), 0xFFD9607E.toInt()
        )
        val r = min(w / (top + 1) * 0.33f, h * 0.100f)
        var idx = 0
        for (row in 0..1) {
            val cnt = if (row == 0) top else bottom
            if (cnt <= 0) continue
            val spacing = w / (cnt + 1)
            val cy = if (row == 0) h * 0.35f else h * 0.64f
            for (col in 0 until cnt) {
                val cx = spacing * (col + 1)
                val p = ep(0.02f + idx * 0.035f)
                idx++
                if (p <= 0f) continue
                val s = popScale(p)
                val a = popAlpha(p)
                val rr = r * s
                val col = colors[(idx - 1) % colors.size]
                circ(c, cx, cy, rr, withAlpha(col, a))
                oval(c, cx - rr * 0.32f, cy - rr * 0.34f, rr * 0.22f, rr * 0.14f, withAlpha(0xFFFFFFFF.toInt(), (a * 0.55f).toInt()))
                // 小叶子
                oval(c, cx + rr * 0.12f, cy - rr * 0.86f, rr * 0.24f, rr * 0.13f, withAlpha(0xFF4E9E5B.toInt(), a))
            }
        }
    }

    // ---------------- 上 / 下：方向箭头 ----------------

    private fun drawArrow(c: Canvas, w: Float, h: Float, up: Boolean) {
        val u = min(w, h)
        sceneBg(c, w, h, if (up) 0xFFE8F1FF.toInt() else 0xFFF3EEFF.toInt(), 0xFFFFFCF6.toInt())
        fill.style = Paint.Style.FILL
        fill.color = 0x1F4868E0.toInt(); c.drawCircle(w * 0.22f, h * 0.26f, u * 0.09f, fill)
        fill.color = 0x1FE8A33D.toInt(); c.drawCircle(w * 0.80f, h * 0.24f, u * 0.07f, fill)
        fill.color = 0x1FE8C93D.toInt(); c.drawCircle(w * 0.78f, h * 0.72f, u * 0.055f, fill)
        popCenter(c, w, h) { a, _ ->
            val cx = w * 0.50f
            val col = if (up) 0xFF4868E0.toInt() else 0xFF8B6FD6.toInt()
            val dark = if (up) 0xFF3A56C4.toInt() else 0xFF6F52BC.toInt()
            if (up) {
                rect(c, cx - u * 0.075f, h * 0.36f, cx + u * 0.075f, h * 0.76f, u * 0.04f, withAlpha(col, a))
                triangle(c, cx - u * 0.20f, h * 0.37f, cx + u * 0.20f, h * 0.37f, cx, h * 0.13f, withAlpha(col, a))
                rect(c, cx - u * 0.045f, h * 0.44f, cx - u * 0.018f, h * 0.72f, u * 0.014f, withAlpha(0xFFFFFFFF.toInt(), (a * 0.32f).toInt()))
            } else {
                rect(c, cx - u * 0.075f, h * 0.24f, cx + u * 0.075f, h * 0.63f, u * 0.04f, withAlpha(col, a))
                triangle(c, cx - u * 0.20f, h * 0.62f, cx + u * 0.20f, h * 0.62f, cx, h * 0.87f, withAlpha(col, a))
                rect(c, cx - u * 0.045f, h * 0.27f, cx - u * 0.018f, h * 0.58f, u * 0.014f, withAlpha(0xFFFFFFFF.toInt(), (a * 0.32f).toInt()))
            }
            drawStar(c, w * 0.24f, h * 0.62f, u * 0.040f, withAlpha(dark, (a * 0.55f).toInt()))
            drawStar(c, w * 0.77f, h * 0.42f, u * 0.032f, withAlpha(dark, (a * 0.45f).toInt()))
        }
    }

    // ---------------- 五官与感官：口 耳 目 手 足 看 见 听 说 ----------------

    private fun drawFace(c: Canvas, cx: Float, cy: Float, r: Float, a: Int, eyes: Boolean = true) {
        val hair = 0xFF3D4660.toInt()
        val skin = 0xFFFFD9B8.toInt()
        circ(c, cx, cy - r * 0.10f, r * 1.06f, withAlpha(hair, a))
        circ(c, cx, cy + r * 0.10f, r * 0.92f, withAlpha(skin, a))
        fill.style = Paint.Style.FILL
        fill.color = withAlpha(hair, a)
        val fringe = Path().apply {
            moveTo(cx - r * 0.86f, cy + r * 0.02f)
            quadTo(cx - r * 0.56f, cy - r * 0.64f, cx + r * 0.04f, cy - r * 0.56f)
            quadTo(cx + r * 0.68f, cy - r * 0.52f, cx + r * 0.86f, cy + r * 0.04f)
            quadTo(cx + r * 0.40f, cy - r * 0.24f, cx - r * 0.10f, cy - r * 0.16f)
            quadTo(cx - r * 0.52f, cy - r * 0.12f, cx - r * 0.86f, cy + r * 0.02f)
            close()
        }
        c.drawPath(fringe, fill)
        circ(c, cx - r * 0.52f, cy + r * 0.36f, r * 0.14f, withAlpha(0xFFF4A08F.toInt(), (a * 0.55f).toInt()))
        circ(c, cx + r * 0.52f, cy + r * 0.36f, r * 0.14f, withAlpha(0xFFF4A08F.toInt(), (a * 0.55f).toInt()))
        if (eyes) {
            circ(c, cx - r * 0.32f, cy + r * 0.12f, r * 0.085f, withAlpha(0xFF2B3348.toInt(), a))
            circ(c, cx + r * 0.32f, cy + r * 0.12f, r * 0.085f, withAlpha(0xFF2B3348.toInt(), a))
            circ(c, cx - r * 0.35f, cy + r * 0.09f, r * 0.030f, withAlpha(0xFFFFFFFF.toInt(), a))
            circ(c, cx + r * 0.29f, cy + r * 0.09f, r * 0.030f, withAlpha(0xFFFFFFFF.toInt(), a))
        }
    }

    private fun drawBodyScene(c: Canvas, w: Float, h: Float, kind: CharShape) {
        val u = min(w, h)
        when (kind) {
            CharShape.MOUTH -> {
                sceneBg(c, w, h, 0xFFFDECEC.toInt(), 0xFFFFFCF6.toInt(), 0xFFE8563A.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.50f; val cy = h * 0.44f; val r = u * 0.29f
                    drawFace(c, cx, cy, r, a)
                    oval(c, cx, cy + r * 0.42f, r * 0.34f, r * 0.24f, withAlpha(0xFF8A3B34.toInt(), a))
                    oval(c, cx, cy + r * 0.52f, r * 0.22f, r * 0.12f, withAlpha(0xFFF08A8A.toInt(), a))
                    rect(c, cx - r * 0.25f, cy + r * 0.23f, cx + r * 0.25f, cy + r * 0.31f, r * 0.03f, withAlpha(0xFFFFFFFF.toInt(), a))
                }
            }
            CharShape.EAR -> {
                sceneBg(c, w, h, 0xFFFDF3E0.toInt(), 0xFFFFFCF6.toInt(), 0xFFE08A34.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.50f; val cy = h * 0.48f; val r = u * 0.25f
                    drawFace(c, cx, cy, r, a)
                    val skin = 0xFFFFD9B8.toInt()
                    oval(c, cx - r * 1.02f, cy + r * 0.10f, r * 0.30f, r * 0.40f, withAlpha(skin, a))
                    oval(c, cx + r * 1.02f, cy + r * 0.10f, r * 0.30f, r * 0.40f, withAlpha(skin, a))
                    stroke(c, withAlpha(0xFFD89A76.toInt(), a), r * 0.055f)
                    c.drawArc(RectF(cx - r * 1.14f, cy - r * 0.14f, cx - r * 0.80f, cy + r * 0.30f), 110f, 140f, false, line)
                    c.drawArc(RectF(cx + r * 0.80f, cy - r * 0.14f, cx + r * 1.14f, cy + r * 0.30f), -70f, 140f, false, line)
                    for (i in 1..3) {
                        stroke(c, withAlpha(0xFFE0A030.toInt(), (a * (0.75f - i * 0.16f)).toInt()), r * 0.05f)
                        val rr = r * (1.34f + i * 0.26f)
                        c.drawArc(RectF(cx - rr, cy - rr, cx + rr, cy + rr), -34f, 68f, false, line)
                    }
                }
            }
            CharShape.EYES -> {
                sceneBg(c, w, h, 0xFFEAF0FF.toInt(), 0xFFFFFCF6.toInt(), 0xFF5B7BE8.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.50f; val cy = h * 0.44f; val r = u * 0.29f
                    drawFace(c, cx, cy, r, a, eyes = false)
                    val ex = r * 0.42f
                    oval(c, cx - ex, cy + r * 0.14f, r * 0.24f, r * 0.28f, withAlpha(0xFFFFFFFF.toInt(), a))
                    oval(c, cx + ex, cy + r * 0.14f, r * 0.24f, r * 0.28f, withAlpha(0xFFFFFFFF.toInt(), a))
                    stroke(c, withAlpha(0xFF3D4660.toInt(), a), r * 0.055f)
                    c.drawOval(RectF(cx - ex - r * 0.24f, cy + r * 0.14f - r * 0.28f, cx - ex + r * 0.24f, cy + r * 0.14f + r * 0.28f), line)
                    c.drawOval(RectF(cx + ex - r * 0.24f, cy + r * 0.14f - r * 0.28f, cx + ex + r * 0.24f, cy + r * 0.14f + r * 0.28f), line)
                    circ(c, cx - ex, cy + r * 0.14f, r * 0.17f, withAlpha(0xFF5B7BE8.toInt(), a))
                    circ(c, cx + ex, cy + r * 0.14f, r * 0.17f, withAlpha(0xFF5B7BE8.toInt(), a))
                    circ(c, cx - ex, cy + r * 0.14f, r * 0.085f, withAlpha(0xFF1F2430.toInt(), a))
                    circ(c, cx + ex, cy + r * 0.14f, r * 0.085f, withAlpha(0xFF1F2430.toInt(), a))
                    circ(c, cx - ex - r * 0.07f, cy + r * 0.06f, r * 0.045f, withAlpha(0xFFFFFFFF.toInt(), a))
                    circ(c, cx + ex - r * 0.07f, cy + r * 0.06f, r * 0.045f, withAlpha(0xFFFFFFFF.toInt(), a))
                }
            }
            CharShape.HAND -> {
                sceneBg(c, w, h, 0xFFE8F6F3.toInt(), 0xFFFFFCF6.toInt(), 0xFF2FA39A.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.50f; val cy = h * 0.56f; val k = u
                    val skin = 0xFFFFD9B8.toInt(); val skinD = 0xFFE6AE86.toInt()
                    rect(c, cx - k * 0.165f, cy - k * 0.06f, cx + k * 0.165f, cy + k * 0.28f, k * 0.10f, withAlpha(skin, a))
                    val fx = floatArrayOf(-0.125f, -0.043f, 0.040f, 0.120f)
                    val fh = floatArrayOf(0.20f, 0.26f, 0.25f, 0.19f)
                    for (i in 0..3) {
                        rect(c, cx + k * (fx[i] - 0.036f), cy - k * (0.02f + fh[i]), cx + k * (fx[i] + 0.036f), cy + k * 0.04f, k * 0.036f, withAlpha(skin, a))
                    }
                    c.save()
                    c.rotate(-42f, cx - k * 0.16f, cy + k * 0.12f)
                    rect(c, cx - k * 0.34f, cy + k * 0.075f, cx - k * 0.10f, cy + k * 0.165f, k * 0.045f, withAlpha(skin, a))
                    c.restore()
                    stroke(c, withAlpha(skinD, a), k * 0.022f)
                    c.drawArc(RectF(cx - k * 0.09f, cy + k * 0.02f, cx + k * 0.09f, cy + k * 0.18f), 20f, 120f, false, line)
                    drawStar(c, w * 0.80f, h * 0.22f, u * 0.045f, withAlpha(0xFFE8A33D.toInt(), a))
                    drawStar(c, w * 0.19f, h * 0.30f, u * 0.032f, withAlpha(0xFF2FA39A.toInt(), a))
                }
            }
            CharShape.FOOT -> {
                sceneBg(c, w, h, 0xFFEAF5E6.toInt(), 0xFFFFFCF6.toInt(), 0xFF4E9E5B.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.50f; val cy = h * 0.58f; val k = u
                    val skin = 0xFFFFD9B8.toInt()
                    oval(c, cx, cy + k * 0.05f, k * 0.17f, k * 0.24f, withAlpha(skin, a))
                    circ(c, cx - k * 0.16f, cy - k * 0.15f, k * 0.050f, withAlpha(skin, a))
                    circ(c, cx - k * 0.08f, cy - k * 0.20f, k * 0.060f, withAlpha(skin, a))
                    circ(c, cx + k * 0.015f, cy - k * 0.225f, k * 0.066f, withAlpha(skin, a))
                    circ(c, cx + k * 0.105f, cy - k * 0.20f, k * 0.060f, withAlpha(skin, a))
                    circ(c, cx + k * 0.18f, cy - k * 0.15f, k * 0.048f, withAlpha(skin, a))
                    stroke(c, withAlpha(0xFFE6AE86.toInt(), a), k * 0.025f)
                    c.drawArc(RectF(cx - k * 0.10f, cy - k * 0.01f, cx + k * 0.10f, cy + k * 0.16f), 30f, 120f, false, line)
                    oval(c, w * 0.20f, h * 0.74f, u * 0.052f, u * 0.072f, withAlpha(0xFFB9D7A8.toInt(), (a * 0.8f).toInt()))
                    oval(c, w * 0.82f, h * 0.24f, u * 0.038f, u * 0.052f, withAlpha(0xFFB9D7A8.toInt(), (a * 0.6f).toInt()))
                }
            }
            CharShape.LOOK -> {
                sceneBg(c, w, h, 0xFFEAF0FF.toInt(), 0xFFFFFCF6.toInt(), 0xFF5B7BE8.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.42f; val cy = h * 0.56f; val r = u * 0.25f
                    drawFace(c, cx, cy, r, a)
                    c.save()
                    c.rotate(-14f, cx, cy - r * 0.40f)
                    rect(c, cx - r * 0.55f, cy - r * 0.64f, cx + r * 0.72f, cy - r * 0.46f, r * 0.09f, withAlpha(0xFFFFD9B8.toInt(), a))
                    c.restore()
                    val sx = w * 0.78f; val sy = h * 0.25f
                    stroke(c, withAlpha(0xFF5B7BE8.toInt(), (a * 0.55f).toInt()), u * 0.018f)
                    for (i in 0..3) {
                        val t0 = 0.15f + i * 0.22f
                        c.drawLine(cx + r * 0.9f + (sx - cx) * t0, cy - r * 0.1f + (sy - cy) * t0,
                            cx + r * 0.9f + (sx - cx) * (t0 + 0.11f), cy - r * 0.1f + (sy - cy) * (t0 + 0.11f), line)
                    }
                    drawStar(c, sx, sy, u * 0.085f, withAlpha(0xFFE8A33D.toInt(), a))
                    drawStar(c, w * 0.82f, h * 0.48f, u * 0.036f, withAlpha(0xFFE8C93D.toInt(), a))
                }
            }
            CharShape.SEE -> {
                sceneBg(c, w, h, 0xFFE8F6F3.toInt(), 0xFFFFFCF6.toInt(), 0xFF2FA39A.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.40f; val cy = h * 0.55f; val r = u * 0.25f
                    drawFace(c, cx, cy, r, a)
                    drawHeart(c, w * 0.75f, h * 0.40f, u * 0.11f, withAlpha(0xFFE8563A.toInt(), a))
                    drawStar(c, w * 0.84f, h * 0.18f, u * 0.036f, withAlpha(0xFFE8C93D.toInt(), a))
                    drawStar(c, w * 0.83f, h * 0.62f, u * 0.030f, withAlpha(0xFFE8A33D.toInt(), a))
                    stroke(c, withAlpha(0xFF2FA39A.toInt(), (a * 0.6f).toInt()), u * 0.020f)
                    c.drawLine(cx + r * 1.15f, cy - r * 0.10f, w * 0.63f, h * 0.42f, line)
                }
            }
            CharShape.LISTEN -> {
                sceneBg(c, w, h, 0xFFEAF0FF.toInt(), 0xFFFFFCF6.toInt(), 0xFF5B7BE8.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.38f; val cy = h * 0.54f; val r = u * 0.25f
                    drawFace(c, cx, cy, r, a)
                    oval(c, cx + r * 1.04f, cy + r * 0.12f, r * 0.26f, r * 0.34f, withAlpha(0xFFFFD9B8.toInt(), a))
                    stroke(c, withAlpha(0xFFD89A76.toInt(), a), r * 0.05f)
                    c.drawArc(RectF(cx + r * 0.86f, cy - r * 0.08f, cx + r * 1.14f, cy + r * 0.30f), -70f, 140f, false, line)
                    for (i in 1..3) {
                        stroke(c, withAlpha(0xFF4868E0.toInt(), (a * (0.62f - i * 0.13f)).toInt()), u * 0.022f)
                        val rr = r * (1.35f + i * 0.24f)
                        c.drawArc(RectF(cx + r * 0.9f - rr, cy + r * 0.12f - rr, cx + r * 0.9f + rr, cy + r * 0.12f + rr), -34f, 68f, false, line)
                    }
                    val nx = w * 0.78f; val ny = h * 0.30f
                    oval(c, nx, ny, u * 0.045f, u * 0.036f, withAlpha(0xFFE8A33D.toInt(), a))
                    stroke(c, withAlpha(0xFFE8A33D.toInt(), a), u * 0.020f)
                    c.drawLine(nx + u * 0.042f, ny, nx + u * 0.042f, ny - u * 0.13f, line)
                    c.drawLine(nx + u * 0.042f, ny - u * 0.13f, nx + u * 0.10f, ny - u * 0.10f, line)
                }
            }
            CharShape.SPEAK -> {
                sceneBg(c, w, h, 0xFFF3EDFB.toInt(), 0xFFFFFCF6.toInt(), 0xFF8B6FD6.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.38f; val cy = h * 0.56f; val r = u * 0.25f
                    drawFace(c, cx, cy, r, a)
                    oval(c, cx, cy + r * 0.42f, r * 0.17f, r * 0.13f, withAlpha(0xFF8A3B34.toInt(), a))
                    oval(c, cx, cy + r * 0.47f, r * 0.10f, r * 0.06f, withAlpha(0xFFF08A8A.toInt(), a))
                    rect(c, w * 0.60f, h * 0.18f, w * 0.90f, h * 0.43f, u * 0.08f, withAlpha(0xFFFFFFFF.toInt(), a))
                    triangle(c, w * 0.64f, h * 0.40f, w * 0.58f, h * 0.50f, w * 0.72f, h * 0.42f, withAlpha(0xFFFFFFFF.toInt(), a))
                    circ(c, w * 0.68f, h * 0.305f, u * 0.028f, withAlpha(0xFF8B6FD6.toInt(), a))
                    circ(c, w * 0.75f, h * 0.305f, u * 0.028f, withAlpha(0xFF8B6FD6.toInt(), a))
                    circ(c, w * 0.82f, h * 0.305f, u * 0.028f, withAlpha(0xFF8B6FD6.toInt(), a))
                }
            }
            else -> {}
        }
    }

    // ---------------- 人物动作：站 坐 了 会 头 去 来 有 作 大 ----------------

    private fun drawKidScene(c: Canvas, w: Float, h: Float, kind: CharShape) {
        val u = min(w, h)
        when (kind) {
            CharShape.STAND -> {
                sceneBg(c, w, h, 0xFFEAF0FF.toInt(), 0xFFFFFCF6.toInt(), 0xFF5B7BE8.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.50f, h * 0.875f, u * 0.26f, u * 0.05f, 0xFFEBD8C2.toInt())
                    drawKid(c, w * 0.50f, h * 0.865f, u * 0.94f, 0xFF5B7BE8.toInt(), 0xFF4668D4.toInt(), 0xFF3D4660.toInt(), pose = 0, girl = false, alpha = a)
                    stroke(c, withAlpha(0xFF8FB0F0.toInt(), a), u * 0.014f)
                    c.drawLine(w * 0.24f, h * 0.30f, w * 0.24f, h * 0.78f, line)
                    c.drawLine(w * 0.76f, h * 0.30f, w * 0.76f, h * 0.78f, line)
                    drawStar(c, w * 0.24f, h * 0.24f, u * 0.045f, withAlpha(0xFFE8A33D.toInt(), a))
                    drawStar(c, w * 0.76f, h * 0.24f, u * 0.045f, withAlpha(0xFFE8A33D.toInt(), a))
                }
            }
            CharShape.SIT -> {
                sceneBg(c, w, h, 0xFFFDF1E0.toInt(), 0xFFFFFCF6.toInt(), 0xFFE08A34.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.50f; val cy = h * 0.60f; val k = u
                    val skin = 0xFFFFD9B8.toInt(); val hair = 0xFF3D4660.toInt()
                    oval(c, cx, cy + k * 0.26f, k * 0.32f, k * 0.085f, withAlpha(0xFFE8A33D.toInt(), a))
                    oval(c, cx - k * 0.12f, cy + k * 0.19f, k * 0.16f, k * 0.070f, withAlpha(0xFF3F4D70.toInt(), a))
                    oval(c, cx + k * 0.12f, cy + k * 0.19f, k * 0.16f, k * 0.070f, withAlpha(0xFF3F4D70.toInt(), a))
                    rect(c, cx - k * 0.145f, cy - k * 0.10f, cx + k * 0.145f, cy + k * 0.20f, k * 0.09f, withAlpha(0xFF1FA37E.toInt(), a))
                    circ(c, cx - k * 0.19f, cy + k * 0.14f, k * 0.045f, withAlpha(skin, a))
                    circ(c, cx + k * 0.19f, cy + k * 0.14f, k * 0.045f, withAlpha(skin, a))
                    circ(c, cx, cy - k * 0.215f, k * 0.135f, withAlpha(hair, a))
                    circ(c, cx, cy - k * 0.195f, k * 0.118f, withAlpha(skin, a))
                    fill.style = Paint.Style.FILL
                    fill.color = withAlpha(hair, a)
                    c.drawPath(Path().apply {
                        moveTo(cx - k * 0.115f, cy - k * 0.215f)
                        quadTo(cx, cy - k * 0.34f, cx + k * 0.115f, cy - k * 0.215f)
                        quadTo(cx, cy - k * 0.265f, cx - k * 0.115f, cy - k * 0.215f)
                        close()
                    }, fill)
                    circ(c, cx - k * 0.042f, cy - k * 0.195f, k * 0.014f, withAlpha(0xFF2B3348.toInt(), a))
                    circ(c, cx + k * 0.042f, cy - k * 0.195f, k * 0.014f, withAlpha(0xFF2B3348.toInt(), a))
                    stroke(c, withAlpha(0xFF8A4A36.toInt(), a), k * 0.015f)
                    c.drawArc(RectF(cx - k * 0.035f, cy - k * 0.185f, cx + k * 0.035f, cy - k * 0.135f), 20f, 140f, false, line)
                }
            }
            CharShape.DONE -> {
                sceneBg(c, w, h, 0xFFE6F6EE.toInt(), 0xFFFFFCF6.toInt(), 0xFF1FA37E.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.50f, h * 0.875f, u * 0.24f, u * 0.05f, 0xFFEBD8C2.toInt())
                    drawKid(c, w * 0.50f, h * 0.865f, u * 0.86f, 0xFF1FA37E.toInt(), 0xFF178665.toInt(), 0xFF3D4660.toInt(), pose = 5, girl = true, alpha = a)
                    val bx = w * 0.76f; val by = h * 0.26f; val br = u * 0.075f
                    circ(c, bx, by, br, withAlpha(0xFF1FA37E.toInt(), a))
                    stroke(c, withAlpha(0xFFFFFFFF.toInt(), a), br * 0.26f)
                    val chk = Path().apply {
                        moveTo(bx - br * 0.45f, by + br * 0.02f); lineTo(bx - br * 0.10f, by + br * 0.38f); lineTo(bx + br * 0.50f, by - br * 0.34f)
                    }
                    c.drawPath(chk, line)
                    drawStar(c, w * 0.22f, h * 0.28f, u * 0.045f, withAlpha(0xFFE8A33D.toInt(), a))
                    drawStar(c, w * 0.18f, h * 0.62f, u * 0.030f, withAlpha(0xFFE8563A.toInt(), a))
                }
            }
            CharShape.CAN -> {
                sceneBg(c, w, h, 0xFFFDECEF.toInt(), 0xFFFFFCF6.toInt(), 0xFFD9607E.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.50f, h * 0.875f, u * 0.24f, u * 0.05f, 0xFFEBD8C2.toInt())
                    drawKid(c, w * 0.50f, h * 0.865f, u * 0.84f, 0xFFD9607E.toInt(), 0xFFBC4764.toInt(), 0xFF3D4660.toInt(), pose = 5, girl = false, alpha = a)
                    val bx = w * 0.76f; val by = h * 0.25f; val br = u * 0.085f
                    circ(c, bx, by, br, withAlpha(0xFFF5C842.toInt(), a))
                    rect(c, bx - br * 0.40f, by + br * 0.72f, bx + br * 0.40f, by + br * 1.15f, br * 0.15f, withAlpha(0xFF9AA1B2.toInt(), a))
                    oval(c, bx - br * 0.30f, by - br * 0.25f, br * 0.16f, br * 0.24f, withAlpha(0xFFFFFFFF.toInt(), (a * 0.6f).toInt()))
                    stroke(c, withAlpha(0xFFE0A030.toInt(), a), u * 0.018f)
                    for (i in 0..4) {
                        val ang = Math.toRadians((-90 + (i - 2) * 32).toDouble())
                        val c0 = Math.cos(ang).toFloat(); val s0 = Math.sin(ang).toFloat()
                        c.drawLine(bx + c0 * br * 1.30f, by + s0 * br * 1.30f, bx + c0 * br * 1.62f, by + s0 * br * 1.62f, line)
                    }
                }
            }
            CharShape.HEAD -> {
                sceneBg(c, w, h, 0xFFFDF1E0.toInt(), 0xFFFFFCF6.toInt(), 0xFFE08A34.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.50f, h * 0.875f, u * 0.24f, u * 0.05f, 0xFFEBD8C2.toInt())
                    drawKid(c, w * 0.50f, h * 0.865f, u * 0.92f, 0xFFE08A34.toInt(), 0xFFBF6C1D.toInt(), 0xFF3D4660.toInt(), pose = 0, girl = false, alpha = a)
                    drawHeart(c, w * 0.50f, h * 0.14f, u * 0.058f, withAlpha(0xFFE8563A.toInt(), a))
                    stroke(c, withAlpha(0xFFE08A34.toInt(), (a * 0.6f).toInt()), u * 0.016f)
                    c.drawArc(RectF(w * 0.50f - u * 0.15f, h * 0.255f - u * 0.05f, w * 0.50f + u * 0.15f, h * 0.255f + u * 0.05f), 200f, 140f, false, line)
                    drawStar(c, w * 0.74f, h * 0.22f, u * 0.040f, withAlpha(0xFFE8A33D.toInt(), a))
                    drawStar(c, w * 0.24f, h * 0.30f, u * 0.030f, withAlpha(0xFFE8C93D.toInt(), a))
                }
            }
            CharShape.GO -> {
                sceneBg(c, w, h, 0xFFFDECE7.toInt(), 0xFFFFFCF6.toInt(), 0xFFE8563A.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.42f, h * 0.875f, u * 0.22f, u * 0.05f, 0xFFEBD8C2.toInt())
                    drawKid(c, w * 0.42f, h * 0.865f, u * 0.86f, 0xFFE8563A.toInt(), 0xFFC9452A.toInt(), 0xFF3D4660.toInt(), pose = 1, girl = false, alpha = a)
                    stroke(c, withAlpha(0xFFE8563A.toInt(), a), u * 0.050f)
                    c.drawLine(w * 0.60f, h * 0.50f, w * 0.82f, h * 0.50f, line)
                    c.drawPath(Path().apply { moveTo(w * 0.73f, h * 0.42f); lineTo(w * 0.86f, h * 0.50f); lineTo(w * 0.73f, h * 0.58f) }, line)
                    drawStar(c, w * 0.80f, h * 0.26f, u * 0.040f, withAlpha(0xFFE8A33D.toInt(), a))
                }
            }
            CharShape.COMING -> {
                sceneBg(c, w, h, 0xFFE8F6F3.toInt(), 0xFFFFFCF6.toInt(), 0xFF2FA39A.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.58f, h * 0.875f, u * 0.22f, u * 0.05f, 0xFFEBD8C2.toInt())
                    drawKid(c, w * 0.58f, h * 0.865f, u * 0.86f, 0xFF2FA39A.toInt(), 0xFF1E837B.toInt(), 0xFF5A4038.toInt(), pose = 5, girl = true, alpha = a)
                    stroke(c, withAlpha(0xFF2FA39A.toInt(), a), u * 0.050f)
                    c.drawLine(w * 0.14f, h * 0.50f, w * 0.36f, h * 0.50f, line)
                    c.drawPath(Path().apply { moveTo(w * 0.23f, h * 0.42f); lineTo(w * 0.10f, h * 0.50f); lineTo(w * 0.23f, h * 0.58f) }, line)
                    drawStar(c, w * 0.16f, h * 0.28f, u * 0.040f, withAlpha(0xFFE8A33D.toInt(), a))
                }
            }
            CharShape.HAS -> {
                sceneBg(c, w, h, 0xFFFDF1E0.toInt(), 0xFFFFFCF6.toInt(), 0xFFE08A34.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.50f, h * 0.875f, u * 0.24f, u * 0.05f, 0xFFEBD8C2.toInt())
                    drawKid(c, w * 0.50f, h * 0.865f, u * 0.92f, 0xFFE08A34.toInt(), 0xFFBF6C1D.toInt(), 0xFF3D4660.toInt(), pose = 3, girl = false, alpha = a)
                    drawApple(c, w * 0.53f, h * 0.60f, u * 0.095f, a, -6f)
                    drawHeart(c, w * 0.79f, h * 0.25f, u * 0.055f, withAlpha(0xFFE8563A.toInt(), a))
                    drawStar(c, w * 0.21f, h * 0.30f, u * 0.040f, withAlpha(0xFFE8A33D.toInt(), a))
                }
            }
            CharShape.WORK -> {
                sceneBg(c, w, h, 0xFFFDF3E0.toInt(), 0xFFFFFCF6.toInt(), 0xFFE08A34.toInt())
                popCenter(c, w, h) { a, _ ->
                    drawKid(c, w * 0.50f, h * 0.82f, u * 0.78f, 0xFFE8A33D.toInt(), 0xFFC98524.toInt(), 0xFF3D4660.toInt(), pose = 0, girl = false, alpha = a)
                    rect(c, w * 0.20f, h * 0.615f, w * 0.80f, h * 0.665f, u * 0.022f, withAlpha(0xFFB98A5C.toInt(), a))
                    rect(c, w * 0.25f, h * 0.665f, w * 0.29f, h * 0.85f, u * 0.015f, withAlpha(0xFFA37546.toInt(), a))
                    rect(c, w * 0.71f, h * 0.665f, w * 0.75f, h * 0.85f, u * 0.015f, withAlpha(0xFFA37546.toInt(), a))
                    rect(c, w * 0.33f, h * 0.555f, w * 0.60f, h * 0.625f, u * 0.015f, withAlpha(0xFFFFFFFF.toInt(), a))
                    stroke(c, withAlpha(0xFFC5CCD8.toInt(), a), u * 0.012f)
                    c.drawLine(w * 0.37f, h * 0.585f, w * 0.55f, h * 0.585f, line)
                    c.drawLine(w * 0.37f, h * 0.605f, w * 0.50f, h * 0.605f, line)
                    stroke(c, withAlpha(0xFFE8563A.toInt(), a), u * 0.026f)
                    c.drawLine(w * 0.62f, h * 0.61f, w * 0.74f, h * 0.545f, line)
                }
            }
            CharShape.BIG -> {
                sceneBg(c, w, h, 0xFFFDECE7.toInt(), 0xFFFFFCF6.toInt(), 0xFFE8563A.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.36f, h * 0.86f, u * 0.25f, u * 0.05f, 0xFFEBD8C2.toInt())
                    oval(c, w * 0.80f, h * 0.86f, u * 0.11f, u * 0.03f, 0xFFEBD8C2.toInt())
                    drawKid(c, w * 0.36f, h * 0.855f, u * 1.08f, 0xFFE8563A.toInt(), 0xFFC9452A.toInt(), 0xFF3D4660.toInt(), pose = 5, girl = false, alpha = a)
                    drawKid(c, w * 0.80f, h * 0.855f, u * 0.46f, 0xFF4868E0.toInt(), 0xFF3A56C4.toInt(), 0xFF6B4A3A.toInt(), pose = 0, girl = false, alpha = a)
                }
            }
            else -> {}
        }
    }

    // ---------------- 自然：日 月 水 江 火 山 石 田 禾 云 雨 风 星 闪 冬 弯 ----------------

    private fun drawSun(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFDDEBFF.toInt(), 0xFFFFF8E8.toInt())
        popCenter(c, w, h) { a, _ ->
            val cx = w * 0.50f; val cy = h * 0.44f; val r = u * 0.20f
            stroke(c, withAlpha(0xFFF5B83D.toInt(), a), u * 0.032f)
            for (i in 0 until 12) {
                val ang = Math.toRadians((i * 30 + 15).toDouble())
                val c0 = Math.cos(ang).toFloat(); val s0 = Math.sin(ang).toFloat()
                c.drawLine(cx + c0 * r * 1.32f, cy + s0 * r * 1.32f, cx + c0 * r * 1.70f, cy + s0 * r * 1.70f, line)
            }
            circ(c, cx, cy, r, withAlpha(0xFFF7C24A.toInt(), a))
            circ(c, cx - r * 0.06f, cy - r * 0.06f, r * 0.86f, withAlpha(0xFFFCD869.toInt(), a))
            circ(c, cx - r * 0.32f, cy - r * 0.10f, r * 0.095f, withAlpha(0xFF7A4A16.toInt(), a))
            circ(c, cx + r * 0.32f, cy - r * 0.10f, r * 0.095f, withAlpha(0xFF7A4A16.toInt(), a))
            stroke(c, withAlpha(0xFF7A4A16.toInt(), a), r * 0.075f)
            c.drawArc(RectF(cx - r * 0.34f, cy - r * 0.14f, cx + r * 0.34f, cy + r * 0.44f), 20f, 140f, false, line)
            circ(c, cx - r * 0.58f, cy + r * 0.20f, r * 0.12f, withAlpha(0xFFF49A7A.toInt(), (a * 0.6f).toInt()))
            circ(c, cx + r * 0.58f, cy + r * 0.20f, r * 0.12f, withAlpha(0xFFF49A7A.toInt(), (a * 0.6f).toInt()))
            fill.style = Paint.Style.FILL
            fill.color = withAlpha(0xFFFFFFFF.toInt(), (a * 0.9f).toInt())
            cloudShape(c, w * 0.20f, h * 0.74f, u * 0.075f)
            cloudShape(c, w * 0.82f, h * 0.24f, u * 0.060f)
        }
    }

    private fun drawMoon(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFF2E3D6B.toInt(), 0xFF56689E.toInt())
        fill.style = Paint.Style.FILL
        fill.color = 0x55FFFFFF
        val pts = floatArrayOf(0.12f, 0.16f, 0.24f, 0.34f, 0.80f, 0.14f, 0.88f, 0.30f, 0.70f, 0.24f, 0.16f, 0.62f, 0.90f, 0.68f, 0.76f, 0.80f)
        for (i in 0 until pts.size step 2) c.drawCircle(w * pts[i], h * pts[i + 1], u * 0.010f, fill)
        popCenter(c, w, h) { a, _ ->
            val cx = w * 0.50f; val cy = h * 0.46f; val r = u * 0.24f
            fill.style = Paint.Style.FILL
            fill.color = withAlpha(0xFFFCE38A.toInt(), a)
            val moon = Path().apply {
                moveTo(cx, cy - r)
                cubicTo(cx - r * 0.80f, cy - r * 0.72f, cx - r * 0.80f, cy + r * 0.72f, cx, cy + r)
                cubicTo(cx - r * 0.30f, cy + r * 0.48f, cx - r * 0.30f, cy - r * 0.48f, cx, cy - r)
                close()
            }
            c.drawPath(moon, fill)
            // 月牙上的闭眼笑脸
            circ(c, cx - r * 0.46f, cy + r * 0.06f, r * 0.045f, withAlpha(0xFF8A6A1E.toInt(), a))
            stroke(c, withAlpha(0xFF8A6A1E.toInt(), a), r * 0.050f)
            c.drawArc(RectF(cx - r * 0.58f, cy + r * 0.06f, cx - r * 0.34f, cy + r * 0.30f), 20f, 120f, false, line)
            drawStar(c, w * 0.24f, h * 0.26f, u * 0.055f, withAlpha(0xFFFCE38A.toInt(), a))
            drawStar(c, w * 0.78f, h * 0.24f, u * 0.075f, withAlpha(0xFFFCE38A.toInt(), a))
            drawStar(c, w * 0.82f, h * 0.56f, u * 0.045f, withAlpha(0xFFFFF3B0.toInt(), a))
            drawStar(c, w * 0.20f, h * 0.62f, u * 0.038f, withAlpha(0xFFFFF3B0.toInt(), a))
        }
    }

    private fun drawWaterScene(c: Canvas, w: Float, h: Float, drop: Boolean) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFE3F2FD.toInt(), 0xFFFFFCF6.toInt(), 0xFF3F8FD0.toInt())
        popCenter(c, w, h) { a, _ ->
            if (drop) {
                val cx = w * 0.50f; val cy = h * 0.42f; val r = u * 0.15f
                fill.style = Paint.Style.FILL
                fill.color = withAlpha(0xFF4A9FE0.toInt(), a)
                val d = Path().apply {
                    moveTo(cx, cy - r * 1.65f)
                    cubicTo(cx + r * 0.25f, cy - r * 1.05f, cx + r * 1.0f, cy - r * 0.55f, cx + r * 1.0f, cy + r * 0.05f)
                    cubicTo(cx + r * 1.0f, cy + r * 0.72f, cx + r * 0.50f, cy + r * 1.05f, cx, cy + r * 1.05f)
                    cubicTo(cx - r * 0.50f, cy + r * 1.05f, cx - r * 1.0f, cy + r * 0.72f, cx - r * 1.0f, cy + r * 0.05f)
                    cubicTo(cx - r * 1.0f, cy - r * 0.55f, cx - r * 0.25f, cy - r * 1.05f, cx, cy - r * 1.65f)
                    close()
                }
                c.drawPath(d, fill)
                oval(c, cx - r * 0.34f, cy + r * 0.05f, r * 0.20f, r * 0.32f, withAlpha(0xFFFFFFFF.toInt(), (a * 0.55f).toInt()))
                // 水波
                stroke(c, withAlpha(0xFF7FC0EE.toInt(), a), u * 0.022f)
                c.drawPath(Path().apply { moveTo(w * 0.16f, h * 0.80f); quadTo(w * 0.30f, h * 0.74f, w * 0.44f, h * 0.80f); quadTo(w * 0.58f, h * 0.86f, w * 0.72f, h * 0.80f); quadTo(w * 0.80f, h * 0.77f, w * 0.86f, h * 0.80f) }, line)
                circ(c, w * 0.24f, h * 0.30f, u * 0.035f, withAlpha(0xFF7FC0EE.toInt(), a))
                circ(c, w * 0.80f, h * 0.24f, u * 0.025f, withAlpha(0xFF7FC0EE.toInt(), a))
            } else {
                fill.style = Paint.Style.FILL
                fill.color = withAlpha(0xFFC7E0EE.toInt(), a)
                c.drawPath(Path().apply {
                    moveTo(0f, h * 0.50f); quadTo(w * 0.20f, h * 0.32f, w * 0.42f, h * 0.48f)
                    quadTo(w * 0.62f, h * 0.36f, w * 0.84f, h * 0.50f); lineTo(w, h * 0.50f); lineTo(w, h); lineTo(0f, h); close()
                }, fill)
                fill.color = withAlpha(0xFF5BA8E0.toInt(), a)
                c.drawRect(0f, h * 0.52f, w, h, fill)
                fill.color = withAlpha(0xFF4596D2.toInt(), a)
                c.drawRect(0f, h * 0.74f, w, h, fill)
                // 帆船
                val bx = w * 0.50f; val by = h * 0.60f
                triangle(c, bx, by - u * 0.20f, bx, by, bx + u * 0.14f, by, withAlpha(0xFFFFFFFF.toInt(), a))
                triangle(c, bx - u * 0.012f, by - u * 0.17f, bx - u * 0.012f, by, bx - u * 0.12f, by, withAlpha(0xFFE8F1FB.toInt(), a))
                fill.style = Paint.Style.FILL
                fill.color = withAlpha(0xFFB5703C.toInt(), a)
                c.drawPath(Path().apply {
                    moveTo(bx - u * 0.18f, by); lineTo(bx + u * 0.18f, by); lineTo(bx + u * 0.12f, by + u * 0.07f); lineTo(bx - u * 0.12f, by + u * 0.07f); close()
                }, fill)
                stroke(c, withAlpha(0xFFFFFFFF.toInt(), (a * 0.55f).toInt()), u * 0.016f)
                for (i in 0..2) {
                    val yy = h * (0.70f + i * 0.08f)
                    c.drawPath(Path().apply {
                        moveTo(w * 0.10f, yy)
                        quadTo(w * 0.22f, yy - u * 0.03f, w * 0.34f, yy)
                        quadTo(w * 0.46f, yy + u * 0.03f, w * 0.58f, yy)
                    }, line)
                    c.drawPath(Path().apply {
                        moveTo(w * 0.56f, yy + u * 0.02f)
                        quadTo(w * 0.68f, yy - u * 0.025f, w * 0.80f, yy + u * 0.02f)
                        quadTo(w * 0.86f, yy + u * 0.03f, w * 0.92f, yy + u * 0.015f)
                    }, line)
                }
            }
        }
    }

    private fun drawFire(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFF2F2A3A.toInt(), 0xFF5A3B35.toInt(), 0xFFE8683E.toInt())
        oval(c, w * 0.50f, h * 0.82f, u * 0.40f, u * 0.07f, 0x66000000)
        popCenter(c, w, h) { a, _ ->
            val cx = w * 0.50f; val by = h * 0.80f
            stroke(c, withAlpha(0xFF8A5A3A.toInt(), a), u * 0.075f)
            c.drawLine(cx - u * 0.21f, by + u * 0.02f, cx + u * 0.16f, by - u * 0.07f, line)
            c.drawLine(cx + u * 0.21f, by + u * 0.02f, cx - u * 0.16f, by - u * 0.07f, line)
            fun flame(sc: Float, col: Int, top: Float) {
                fill.style = Paint.Style.FILL
                fill.color = col
                val p = Path().apply {
                    moveTo(cx, by - top * u)
                    cubicTo(cx + u * 0.075f * sc, by - top * u * 0.62f, cx + u * 0.15f * sc, by - u * 0.18f * sc, cx + u * 0.105f * sc, by - u * 0.045f * sc)
                    cubicTo(cx + u * 0.07f * sc, by + u * 0.005f, cx - u * 0.07f * sc, by + u * 0.005f, cx - u * 0.105f * sc, by - u * 0.045f * sc)
                    cubicTo(cx - u * 0.15f * sc, by - u * 0.18f * sc, cx - u * 0.075f * sc, by - top * u * 0.62f, cx, by - top * u)
                    close()
                }
                c.drawPath(p, fill)
            }
            flame(1.0f, withAlpha(0xFFE8563A.toInt(), a), 0.42f)
            flame(0.70f, withAlpha(0xFFF59A3D.toInt(), a), 0.34f)
            flame(0.42f, withAlpha(0xFFFCE38A.toInt(), a), 0.24f)
            drawStar(c, w * 0.26f, h * 0.34f, u * 0.030f, withAlpha(0xFFFCE38A.toInt(), a))
            drawStar(c, w * 0.76f, h * 0.26f, u * 0.024f, withAlpha(0xFFF59A3D.toInt(), a))
            circ(c, w * 0.22f, h * 0.52f, u * 0.014f, withAlpha(0xFFFCE38A.toInt(), a))
            circ(c, w * 0.80f, h * 0.44f, u * 0.018f, withAlpha(0xFFF59A3D.toInt(), a))
        }
    }

    private fun drawMountain(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFDCEBFF.toInt(), 0xFFFFF8EA.toInt())
        popCenter(c, w, h) { a, _ ->
            circ(c, w * 0.78f, h * 0.22f, u * 0.085f, withAlpha(0xFFF7C24A.toInt(), a))
            triangle(c, w * 0.06f, h * 0.76f, w * 0.30f, h * 0.34f, w * 0.54f, h * 0.76f, withAlpha(0xFF9BC4B0.toInt(), a))
            triangle(c, w * 0.52f, h * 0.76f, w * 0.78f, h * 0.28f, w * 0.98f, h * 0.76f, withAlpha(0xFF7DB6A0.toInt(), a))
            triangle(c, w * 0.20f, h * 0.82f, w * 0.50f, h * 0.22f, w * 0.80f, h * 0.82f, withAlpha(0xFF4E9E7A.toInt(), a))
            triangle(c, w * 0.50f, h * 0.22f, w * 0.62f, h * 0.46f, w * 0.38f, h * 0.46f, withAlpha(0xFF3F8666.toInt(), a))
            triangle(c, w * 0.50f, h * 0.22f, w * 0.57f, h * 0.36f, w * 0.43f, h * 0.36f, withAlpha(0xFFFFFFFF.toInt(), a))
            fill.style = Paint.Style.FILL
            fill.color = withAlpha(0xFF9AD68A.toInt(), a)
            c.drawPath(Path().apply {
                moveTo(0f, h * 0.80f); quadTo(w * 0.30f, h * 0.74f, w * 0.58f, h * 0.80f)
                quadTo(w * 0.82f, h * 0.85f, w, h * 0.78f); lineTo(w, h); lineTo(0f, h); close()
            }, fill)
        }
    }

    private fun drawStone(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFEAF3F5.toInt(), 0xFFFFFCF6.toInt(), 0xFF7C99AD.toInt())
        popCenter(c, w, h) { a, _ ->
            oval(c, w * 0.50f, h * 0.80f, u * 0.40f, u * 0.065f, withAlpha(0xFFCFE6C2.toInt(), a))
            oval(c, w * 0.42f, h * 0.62f, u * 0.19f, u * 0.145f, withAlpha(0xFFB7C3CC.toInt(), a))
            oval(c, w * 0.38f, h * 0.59f, u * 0.10f, u * 0.065f, withAlpha(0xFFD5DEE4.toInt(), a))
            oval(c, w * 0.70f, h * 0.74f, u * 0.105f, u * 0.075f, withAlpha(0xFF95A6B3.toInt(), a))
            oval(c, w * 0.685f, h * 0.725f, u * 0.045f, u * 0.026f, withAlpha(0xFFB7C3CC.toInt(), a))
            stroke(c, withAlpha(0xFF7E909E.toInt(), (a * 0.7f).toInt()), u * 0.013f)
            c.drawPath(Path().apply { moveTo(w * 0.44f, h * 0.54f); lineTo(w * 0.48f, h * 0.60f); lineTo(w * 0.46f, h * 0.66f) }, line)
            drawStar(c, w * 0.20f, h * 0.26f, u * 0.035f, withAlpha(0xFFE8A33D.toInt(), a))
            drawStar(c, w * 0.80f, h * 0.32f, u * 0.028f, withAlpha(0xFF7FA3C8.toInt(), a))
        }
    }

    private fun drawField(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFEAF6E4.toInt(), 0xFFFFFCF6.toInt(), 0xFF4E9E5B.toInt())
        popCenter(c, w, h) { a, _ ->
            val l = w * 0.18f; val t = h * 0.20f; val r = w * 0.82f; val b = h * 0.80f
            rect(c, l - u * 0.02f, t - u * 0.02f, r + u * 0.02f, b + u * 0.02f, u * 0.05f, withAlpha(0xFF9CCB86.toInt(), a))
            val gap = u * 0.025f
            val mx = (l + r) / 2; val my = (t + b) / 2
            val cols = intArrayOf(0xFF7CC46B.toInt(), 0xFF6DB85E.toInt(), 0xFF86CE74.toInt(), 0xFF74BE65.toInt())
            rect(c, l, t, mx - gap, my - gap, u * 0.02f, withAlpha(cols[0], a))
            rect(c, mx + gap, t, r, my - gap, u * 0.02f, withAlpha(cols[1], a))
            rect(c, l, my + gap, mx - gap, b, u * 0.02f, withAlpha(cols[2], a))
            rect(c, mx + gap, my + gap, r, b, u * 0.02f, withAlpha(cols[3], a))
            val quads = arrayOf(
                floatArrayOf(l, t, mx - gap, my - gap), floatArrayOf(mx + gap, t, r, my - gap),
                floatArrayOf(l, my + gap, mx - gap, b), floatArrayOf(mx + gap, my + gap, r, b)
            )
            for (q in quads) {
                val qx = (q[0] + q[2]) / 2; val qy = (q[1] + q[3]) / 2
                stroke(c, withAlpha(0xFF2F7E42.toInt(), a), u * 0.016f)
                c.drawLine(qx, qy + u * 0.045f, qx, qy - u * 0.02f, line)
                drawLeaf(c, qx, qy - u * 0.01f, u * 0.055f, u * 0.024f, -52f, withAlpha(0xFF3F9452.toInt(), a), withAlpha(0xFF2F7E42.toInt(), a))
                drawLeaf(c, qx, qy - u * 0.01f, u * 0.055f, u * 0.024f, -128f, withAlpha(0xFF3F9452.toInt(), a), withAlpha(0xFF2F7E42.toInt(), a))
            }
            circ(c, w * 0.86f, h * 0.13f, u * 0.065f, withAlpha(0xFFF7C24A.toInt(), a))
        }
    }

    private fun drawGrain(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFE8F3FF.toInt(), 0xFFFFF8E6.toInt(), 0xFFE0A030.toInt())
        popCenter(c, w, h) { a, _ ->
            oval(c, w * 0.50f, h * 0.82f, u * 0.42f, u * 0.075f, withAlpha(0xFF9AD68A.toInt(), a))
            val cx = w * 0.50f; val base = h * 0.80f; val top = h * 0.24f
            stroke(c, withAlpha(0xFF4E9E5B.toInt(), a), u * 0.035f)
            c.drawPath(Path().apply { moveTo(cx - u * 0.02f, base); quadTo(cx + u * 0.02f, h * 0.52f, cx + u * 0.01f, top) }, line)
            drawLeaf(c, cx - u * 0.015f, h * 0.60f, u * 0.19f, u * 0.075f, -160f, withAlpha(0xFF5DB673.toInt(), a), withAlpha(0xFF4AA562.toInt(), a))
            drawLeaf(c, cx + u * 0.015f, h * 0.44f, u * 0.17f, u * 0.070f, -22f, withAlpha(0xFF6FC685.toInt(), a), withAlpha(0xFF58B471.toInt(), a))
            val grains = 7
            for (i in 0 until grains) {
                val yy = top + u * 0.03f + (h * 0.50f - top) * i / (grains - 1)
                val side = if (i % 2 == 0) -1f else 1f
                val gx = cx + side * u * 0.045f
                stroke(c, withAlpha(0xFFC99A2B.toInt(), a), u * 0.012f)
                c.drawLine(cx, yy, gx, yy + u * 0.02f, line)
                oval(c, gx, yy + u * 0.035f, u * 0.034f, u * 0.024f, withAlpha(0xFFE8B83D.toInt(), a))
                oval(c, gx - side * u * 0.012f, yy + u * 0.027f, u * 0.014f, u * 0.009f, withAlpha(0xFFFCE38A.toInt(), a))
            }
            oval(c, w * 0.26f, h * 0.80f, u * 0.035f, u * 0.022f, withAlpha(0xFFE8B83D.toInt(), a))
            oval(c, w * 0.74f, h * 0.77f, u * 0.030f, u * 0.020f, withAlpha(0xFFE8B83D.toInt(), a))
        }
    }

    private fun drawCloudScene(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFBFE0FF.toInt(), 0xFFF2FAFF.toInt())
        popCenter(c, w, h) { a, _ ->
            circ(c, w * 0.80f, h * 0.20f, u * 0.075f, withAlpha(0xFFF7D46A.toInt(), a))
            fill.style = Paint.Style.FILL
            fill.color = withAlpha(0xFFFFFFFF.toInt(), a)
            cloudShape(c, w * 0.46f, h * 0.48f, u * 0.175f)
            fill.color = withAlpha(0xFFEAF4FF.toInt(), a)
            cloudShape(c, w * 0.22f, h * 0.72f, u * 0.095f)
            cloudShape(c, w * 0.76f, h * 0.70f, u * 0.085f)
            circ(c, w * 0.42f, h * 0.47f, u * 0.017f, withAlpha(0xFF6C8AAE.toInt(), a))
            circ(c, w * 0.50f, h * 0.47f, u * 0.017f, withAlpha(0xFF6C8AAE.toInt(), a))
            stroke(c, withAlpha(0xFF6C8AAE.toInt(), a), u * 0.014f)
            c.drawArc(RectF(w * 0.42f, h * 0.46f, w * 0.50f, h * 0.54f), 20f, 140f, false, line)
            drawStar(c, w * 0.18f, h * 0.24f, u * 0.036f, withAlpha(0xFFFFFFFF.toInt(), (a * 0.85f).toInt()))
        }
    }

    private fun drawRain(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFB8CCE0.toInt(), 0xFFE6EEF5.toInt())
        popCenter(c, w, h) { a, _ ->
            fill.style = Paint.Style.FILL
            fill.color = withAlpha(0xFF8FA3BC.toInt(), a)
            cloudShape(c, w * 0.50f, h * 0.27f, u * 0.175f)
            fill.color = withAlpha(0xFFB2C2D6.toInt(), a)
            cloudShape(c, w * 0.30f, h * 0.34f, u * 0.090f)
            cloudShape(c, w * 0.72f, h * 0.34f, u * 0.090f)
            stroke(c, withAlpha(0xFF4A9FE0.toInt(), a), u * 0.030f)
            val xs = floatArrayOf(0.24f, 0.36f, 0.48f, 0.60f, 0.72f, 0.30f, 0.54f, 0.66f)
            val ys = floatArrayOf(0.50f, 0.56f, 0.52f, 0.58f, 0.50f, 0.68f, 0.70f, 0.70f)
            for (i in xs.indices) {
                val x = w * xs[i]; val y = h * ys[i]
                c.drawLine(x, y, x - u * 0.025f, y + u * 0.085f, line)
            }
            oval(c, w * 0.36f, h * 0.86f, u * 0.12f, u * 0.026f, withAlpha(0xFF7FC0EE.toInt(), a))
            oval(c, w * 0.68f, h * 0.89f, u * 0.09f, u * 0.020f, withAlpha(0xFF7FC0EE.toInt(), a))
        }
    }

    private fun drawWind(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFE4F5F3.toInt(), 0xFFFFFCF6.toInt(), 0xFF2FA39A.toInt())
        popCenter(c, w, h) { a, _ ->
            stroke(c, withAlpha(0xFF7FCAC2.toInt(), a), u * 0.040f)
            c.drawPath(Path().apply {
                moveTo(w * 0.10f, h * 0.38f); quadTo(w * 0.30f, h * 0.28f, w * 0.50f, h * 0.36f)
                quadTo(w * 0.62f, h * 0.40f, w * 0.70f, h * 0.34f)
                cubicTo(w * 0.80f, h * 0.26f, w * 0.72f, h * 0.16f, w * 0.64f, h * 0.22f)
            }, line)
            c.drawPath(Path().apply {
                moveTo(w * 0.08f, h * 0.54f); quadTo(w * 0.32f, h * 0.46f, w * 0.56f, h * 0.54f)
                quadTo(w * 0.72f, h * 0.60f, w * 0.84f, h * 0.50f)
                cubicTo(w * 0.94f, h * 0.42f, w * 0.86f, h * 0.30f, w * 0.78f, h * 0.38f)
            }, line)
            stroke(c, withAlpha(0xFF7FCAC2.toInt(), a), u * 0.030f)
            c.drawPath(Path().apply { moveTo(w * 0.14f, h * 0.70f); quadTo(w * 0.36f, h * 0.64f, w * 0.56f, h * 0.72f) }, line)
            drawLeaf(c, w * 0.30f, h * 0.30f, u * 0.130f, u * 0.060f, 20f, withAlpha(0xFF5DB673.toInt(), a), withAlpha(0xFF3F9452.toInt(), a))
            drawLeaf(c, w * 0.62f, h * 0.68f, u * 0.105f, u * 0.050f, -18f, withAlpha(0xFFE8B83D.toInt(), a), withAlpha(0xFFC99A2B.toInt(), a))
            drawLeaf(c, w * 0.80f, h * 0.78f, u * 0.085f, u * 0.040f, 30f, withAlpha(0xFF5DB673.toInt(), a), withAlpha(0xFF3F9452.toInt(), a))
        }
    }

    private fun drawStarScene(c: Canvas, w: Float, h: Float, night: Boolean) {
        val u = min(w, h)
        if (night) {
            sceneBg(c, w, h, 0xFF232E5C.toInt(), 0xFF46559A.toInt())
            fill.style = Paint.Style.FILL
            fill.color = 0x55FFFFFF
            val xs = floatArrayOf(0.10f, 0.22f, 0.30f, 0.70f, 0.84f, 0.92f, 0.16f, 0.62f, 0.78f, 0.40f, 0.54f, 0.26f)
            val ys = floatArrayOf(0.12f, 0.24f, 0.10f, 0.14f, 0.20f, 0.34f, 0.42f, 0.40f, 0.44f, 0.18f, 0.12f, 0.28f)
            for (i in xs.indices) c.drawCircle(w * xs[i], h * ys[i], u * 0.008f, fill)
            popCenter(c, w, h) { a, _ ->
                drawStar(c, w * 0.50f, h * 0.42f, u * 0.17f, withAlpha(0xFFFCE38A.toInt(), a))
                drawStar(c, w * 0.50f, h * 0.42f, u * 0.11f, withAlpha(0xFFFFF8D6.toInt(), a))
                drawStar(c, w * 0.24f, h * 0.58f, u * 0.065f, withAlpha(0xFFFCE38A.toInt(), a))
                drawStar(c, w * 0.76f, h * 0.60f, u * 0.055f, withAlpha(0xFFFCE38A.toInt(), a))
                drawStar(c, w * 0.80f, h * 0.30f, u * 0.040f, withAlpha(0xFFFFF3B0.toInt(), a))
                fill.style = Paint.Style.FILL
                fill.color = withAlpha(0xFF1F2A52.toInt(), a)
                c.drawPath(Path().apply {
                    moveTo(0f, h * 0.86f); quadTo(w * 0.30f, h * 0.76f, w * 0.58f, h * 0.86f)
                    quadTo(w * 0.82f, h * 0.92f, w, h * 0.84f); lineTo(w, h); lineTo(0f, h); close()
                }, fill)
            }
        } else {
            sceneBg(c, w, h, 0xFF2E3766.toInt(), 0xFF4C5A9C.toInt())
            popCenter(c, w, h) { a, _ ->
                val l = w * 0.26f; val r = w * 0.74f; val t = h * 0.18f; val b = h * 0.86f
                rect(c, l, t, r, b, u * 0.03f, withAlpha(0xFFE8C36A.toInt(), a))
                rect(c, l + u * 0.045f, t + u * 0.045f, r - u * 0.045f, b, u * 0.018f, withAlpha(0xFF3A2748.toInt(), a))
                val cx = w * 0.50f; val cy = h * 0.52f
                circ(c, cx, cy, u * 0.16f, withAlpha(0xFF7A5A2E.toInt(), (a * 0.6f).toInt()))
                stroke(c, withAlpha(0xFFFFE9A6.toInt(), a), u * 0.022f)
                for (i in 0 until 8) {
                    val ang = Math.toRadians((i * 45 + 22).toDouble())
                    val c0 = Math.cos(ang).toFloat(); val s0 = Math.sin(ang).toFloat()
                    c.drawLine(cx + c0 * u * 0.075f, cy + s0 * u * 0.075f, cx + c0 * u * 0.145f, cy + s0 * u * 0.145f, line)
                }
                drawStar(c, cx, cy, u * 0.085f, withAlpha(0xFFFCE38A.toInt(), a))
                drawStar(c, cx, cy, u * 0.050f, withAlpha(0xFFFFFFFF.toInt(), a))
                circ(c, r - u * 0.075f, h * 0.56f, u * 0.020f, withAlpha(0xFFB98A3A.toInt(), a))
            }
        }
    }

    private fun drawWinter(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFCFE6FA.toInt(), 0xFFF4FAFF.toInt())
        fill.style = Paint.Style.FILL
        fill.color = 0xCCFFFFFF.toInt()
        val xs = floatArrayOf(0.14f, 0.28f, 0.72f, 0.86f, 0.20f, 0.80f, 0.40f, 0.62f)
        val ys = floatArrayOf(0.16f, 0.30f, 0.20f, 0.36f, 0.58f, 0.62f, 0.12f, 0.44f)
        for (i in xs.indices) c.drawCircle(w * xs[i], h * ys[i], u * 0.016f, fill)
        popCenter(c, w, h) { a, _ ->
            fill.style = Paint.Style.FILL
            fill.color = withAlpha(0xFFFFFFFF.toInt(), a)
            c.drawPath(Path().apply {
                moveTo(0f, h * 0.78f); quadTo(w * 0.28f, h * 0.70f, w * 0.56f, h * 0.78f)
                quadTo(w * 0.82f, h * 0.84f, w, h * 0.76f); lineTo(w, h); lineTo(0f, h); close()
            }, fill)
            val cx = w * 0.62f
            oval(c, cx, h * 0.70f, u * 0.125f, u * 0.115f, withAlpha(0xFFFFFFFF.toInt(), a))
            oval(c, cx, h * 0.52f, u * 0.090f, u * 0.085f, withAlpha(0xFFFFFFFF.toInt(), a))
            circ(c, cx, h * 0.38f, u * 0.070f, withAlpha(0xFFFFFFFF.toInt(), a))
            rect(c, cx - u * 0.075f, h * 0.26f, cx + u * 0.075f, h * 0.31f, u * 0.020f, withAlpha(0xFFE8563A.toInt(), a))
            rect(c, cx - u * 0.048f, h * 0.19f, cx + u * 0.048f, h * 0.30f, u * 0.018f, withAlpha(0xFFE8563A.toInt(), a))
            circ(c, cx - u * 0.025f, h * 0.365f, u * 0.010f, withAlpha(0xFF2B3348.toInt(), a))
            circ(c, cx + u * 0.025f, h * 0.365f, u * 0.010f, withAlpha(0xFF2B3348.toInt(), a))
            triangle(c, cx, h * 0.385f, cx + u * 0.055f, h * 0.398f, cx, h * 0.410f, withAlpha(0xFFE8A33D.toInt(), a))
            circ(c, cx, h * 0.50f, u * 0.012f, withAlpha(0xFF3D4660.toInt(), a))
            circ(c, cx, h * 0.56f, u * 0.012f, withAlpha(0xFF3D4660.toInt(), a))
            drawSnowflake(c, w * 0.26f, h * 0.34f, u * 0.105f, withAlpha(0xFF6FA8DC.toInt(), a))
        }
    }

    private fun drawSnowflake(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        stroke(c, color, r * 0.10f)
        for (i in 0 until 6) {
            val ang = Math.toRadians((i * 60.0))
            val c0 = Math.cos(ang).toFloat(); val s0 = Math.sin(ang).toFloat()
            c.drawLine(cx, cy, cx + c0 * r, cy + s0 * r, line)
            val bx = cx + c0 * r * 0.62f; val by = cy + s0 * r * 0.62f
            val a2 = ang + Math.toRadians(38.0); val a3 = ang - Math.toRadians(38.0)
            c.drawLine(bx, by, bx + Math.cos(a2).toFloat() * r * 0.28f, by + Math.sin(a2).toFloat() * r * 0.28f, line)
            c.drawLine(bx, by, bx + Math.cos(a3).toFloat() * r * 0.28f, by + Math.sin(a3).toFloat() * r * 0.28f, line)
        }
    }

    private fun drawCurve(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFEFF0FF.toInt(), 0xFFFFFCF6.toInt(), 0xFF8B6FD6.toInt())
        popCenter(c, w, h) { a, _ ->
            val cols = intArrayOf(0xFFE8563A.toInt(), 0xFFE8B83D.toInt(), 0xFF2FA39A.toInt())
            val baseY = h * 0.78f
            for (i in 0 until 3) {
                val rr = u * (0.36f - i * 0.060f)
                stroke(c, withAlpha(cols[i], a), u * 0.048f)
                val path = Path().apply {
                    moveTo(w * 0.50f - rr, baseY)
                    cubicTo(w * 0.50f - rr, baseY - rr * 1.35f, w * 0.50f + rr, baseY - rr * 1.35f, w * 0.50f + rr, baseY)
                }
                c.drawPath(path, line)
            }
            fill.style = Paint.Style.FILL
            fill.color = withAlpha(0xFFFFFFFF.toInt(), a)
            cloudShape(c, w * 0.50f - u * 0.34f, baseY + u * 0.01f, u * 0.070f)
            cloudShape(c, w * 0.50f + u * 0.34f, baseY + u * 0.01f, u * 0.070f)
            drawStar(c, w * 0.18f, h * 0.26f, u * 0.040f, withAlpha(0xFFE8A33D.toInt(), a))
            drawStar(c, w * 0.82f, h * 0.30f, u * 0.032f, withAlpha(0xFF8B6FD6.toInt(), a))
        }
    }

    /** 东 / 西 / 南 / 北：罗盘指针（0 右 1 左 2 下 3 上）。 */
    private fun drawCompass(c: Canvas, w: Float, h: Float, dir: Int) {
        val u = min(w, h)
        val bgTop = when (dir) {
            0 -> 0xFFE8F1FF.toInt()
            1 -> 0xFFFFF0E0.toInt()
            2 -> 0xFFFDECEF.toInt()
            else -> 0xFFE8F6FF.toInt()
        }
        sceneBg(c, w, h, bgTop, 0xFFFFFCF6.toInt(), 0xFF4868E0.toInt())
        popCenter(c, w, h) { a, _ ->
            val cx = w * 0.50f; val cy = h * 0.50f; val r = u * 0.27f
            circ(c, cx, cy, r * 1.10f, withAlpha(0xFFD9E2F7.toInt(), a))
            circ(c, cx, cy, r, withAlpha(0xFFFFFFFF.toInt(), a))
            stroke(c, withAlpha(0xFFB9C6E8.toInt(), a), u * 0.014f)
            for (i in 0 until 12) {
                val ang = Math.toRadians(i * 30.0)
                val c0 = Math.cos(ang).toFloat(); val s0 = Math.sin(ang).toFloat()
                c.drawLine(cx + c0 * r * 0.78f, cy + s0 * r * 0.78f, cx + c0 * r * 0.92f, cy + s0 * r * 0.92f, line)
            }
            stroke(c, withAlpha(0xFFD9E2F7.toInt(), a), u * 0.012f)
            c.drawLine(cx - r * 0.62f, cy, cx + r * 0.62f, cy, line)
            c.drawLine(cx, cy - r * 0.62f, cx, cy + r * 0.62f, line)
            val dx = when (dir) { 0 -> 1f; 1 -> -1f; else -> 0f }
            val dy = when (dir) { 2 -> 1f; 3 -> -1f; else -> 0f }
            val nx = -dy; val ny = dx
            val len = r * 0.72f; val half = r * 0.20f
            triangle(c, cx + dx * len, cy + dy * len, cx + nx * half, cy + ny * half, cx - nx * half, cy - ny * half, withAlpha(0xFFE8563A.toInt(), a))
            triangle(c, cx - dx * len * 0.80f, cy - dy * len * 0.80f, cx + nx * half, cy + ny * half, cx - nx * half, cy - ny * half, withAlpha(0xFF9AA9C8.toInt(), a))
            circ(c, cx, cy, r * 0.09f, withAlpha(0xFF3D4660.toInt(), a))
            // 指针指向的端点标记
            val ex = cx + dx * r * 1.34f; val ey = cy + dy * r * 1.34f
            circ(c, ex, ey, u * 0.060f, withAlpha(if (dir == 0) 0xFFF7C24A.toInt() else 0xFF4868E0.toInt(), a))
            drawStar(c, w * 0.20f, h * 0.24f, u * 0.036f, withAlpha(0xFFE8A33D.toInt(), a))
            drawStar(c, w * 0.82f, h * 0.78f, u * 0.030f, withAlpha(0xFF8B6FD6.toInt(), a))
        }
    }

    // ---------------- 植物：花 春 近 树 秋 叶 片 ----------------

    private fun drawBloom(c: Canvas, cx: Float, cy: Float, r: Float, petals: Int, petal: Int, center: Int, a: Int) {
        for (i in 0 until petals) {
            val ang = Math.toRadians((i * 360.0 / petals - 90).toDouble())
            val px = cx + Math.cos(ang).toFloat() * r * 0.62f
            val py = cy + Math.sin(ang).toFloat() * r * 0.62f
            oval(c, px, py, r * 0.46f, r * 0.46f, withAlpha(petal, a))
        }
        circ(c, cx, cy, r * 0.36f, withAlpha(center, a))
        circ(c, cx - r * 0.10f, cy - r * 0.10f, r * 0.12f, withAlpha(0xFFFFFFFF.toInt(), (a * 0.45f).toInt()))
    }

    private fun drawFlowerScene(c: Canvas, w: Float, h: Float, kind: CharShape) {
        val u = min(w, h)
        when (kind) {
            CharShape.FLOWER -> {
                sceneBg(c, w, h, 0xFFEFF9E9.toInt(), 0xFFFFFCF6.toInt(), 0xFFD9607E.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.50f, h * 0.84f, u * 0.42f, u * 0.07f, withAlpha(0xFF9AD68A.toInt(), a))
                    val cx = w * 0.50f; val cy = h * 0.42f; val r = u * 0.135f
                    stroke(c, withAlpha(0xFF3F8F58.toInt(), a), u * 0.032f)
                    c.drawLine(cx, cy + r * 0.4f, cx, h * 0.82f, line)
                    drawLeaf(c, cx - u * 0.015f, h * 0.70f, u * 0.15f, u * 0.065f, -160f, withAlpha(0xFF5DB673.toInt(), a), withAlpha(0xFF4AA562.toInt(), a))
                    drawLeaf(c, cx + u * 0.015f, h * 0.64f, u * 0.14f, u * 0.060f, -20f, withAlpha(0xFF6FC685.toInt(), a), withAlpha(0xFF58B471.toInt(), a))
                    drawBloom(c, cx, cy, r, 5, 0xFFF07A9A.toInt(), 0xFFFCE38A.toInt(), a)
                    stroke(c, withAlpha(0xFF3F8F58.toInt(), a), u * 0.024f)
                    c.drawLine(w * 0.24f, h * 0.62f, w * 0.24f, h * 0.84f, line)
                    c.drawLine(w * 0.76f, h * 0.62f, w * 0.76f, h * 0.84f, line)
                    drawBloom(c, w * 0.24f, h * 0.54f, u * 0.085f, 5, 0xFFE8C93D.toInt(), 0xFFF08A3D.toInt(), a)
                    drawBloom(c, w * 0.76f, h * 0.54f, u * 0.085f, 5, 0xFFB58BE8.toInt(), 0xFFFCE38A.toInt(), a)
                    oval(c, w * 0.80f, h * 0.24f, u * 0.050f, u * 0.036f, withAlpha(0xFFF08A9A.toInt(), a))
                    oval(c, w * 0.86f, h * 0.26f, u * 0.042f, u * 0.030f, withAlpha(0xFFF08A9A.toInt(), a))
                }
            }
            CharShape.SPRING -> {
                sceneBg(c, w, h, 0xFFE4F3FF.toInt(), 0xFFFFFCF0.toInt(), 0xFF8CCB6A.toInt())
                popCenter(c, w, h) { a, _ ->
                    circ(c, w * 0.80f, h * 0.20f, u * 0.085f, withAlpha(0xFFF7C24A.toInt(), a))
                    fill.style = Paint.Style.FILL
                    fill.color = withAlpha(0xFFA6DC90.toInt(), a)
                    c.drawPath(Path().apply {
                        moveTo(0f, h * 0.78f); quadTo(w * 0.30f, h * 0.70f, w * 0.58f, h * 0.77f)
                        quadTo(w * 0.82f, h * 0.82f, w, h * 0.74f); lineTo(w, h); lineTo(0f, h); close()
                    }, fill)
                    val sx = w * 0.34f; val sy = h * 0.79f
                    stroke(c, withAlpha(0xFF3F8F58.toInt(), a), u * 0.032f)
                    c.drawPath(Path().apply { moveTo(sx, sy); quadTo(sx - u * 0.015f, sy - u * 0.10f, sx + u * 0.01f, sy - u * 0.17f) }, line)
                    drawLeaf(c, sx - u * 0.005f, sy - u * 0.10f, u * 0.120f, u * 0.056f, -150f, withAlpha(0xFF5DB673.toInt(), a), withAlpha(0xFF4AA562.toInt(), a))
                    drawLeaf(c, sx + u * 0.010f, sy - u * 0.155f, u * 0.110f, u * 0.050f, -30f, withAlpha(0xFF6FC685.toInt(), a), withAlpha(0xFF58B471.toInt(), a))
                    val fx = w * 0.64f; val fy = h * 0.50f
                    stroke(c, withAlpha(0xFF3F8F58.toInt(), a), u * 0.026f)
                    c.drawLine(fx, fy + u * 0.05f, fx, h * 0.78f, line)
                    drawBloom(c, fx, fy, u * 0.095f, 5, 0xFFF07A9A.toInt(), 0xFFFCE38A.toInt(), a)
                    stroke(c, withAlpha(0xFF3D4660.toInt(), a), u * 0.018f)
                    c.drawPath(Path().apply { moveTo(w * 0.16f, h * 0.24f); quadTo(w * 0.20f, h * 0.20f, w * 0.24f, h * 0.25f); quadTo(w * 0.28f, h * 0.20f, w * 0.32f, h * 0.24f) }, line)
                }
            }
            CharShape.NEAR -> {
                sceneBg(c, w, h, 0xFFFDEEF2.toInt(), 0xFFFFFBF2.toInt(), 0xFFD9607E.toInt())
                popCenter(c, w, h) { a, _ ->
                    drawBloom(c, w * 0.50f, h * 0.50f, u * 0.30f, 6, 0xFFF06A8E.toInt(), 0xFFFCE38A.toInt(), a)
                    drawStar(c, w * 0.82f, h * 0.22f, u * 0.045f, withAlpha(0xFFE8A33D.toInt(), a))
                    drawStar(c, w * 0.18f, h * 0.78f, u * 0.035f, withAlpha(0xFFE8C93D.toInt(), a))
                }
            }
            else -> {}
        }
    }

    private fun drawTreeScene(c: Canvas, w: Float, h: Float, green: Boolean) {
        val u = min(w, h)
        if (green) sceneBg(c, w, h, 0xFFE4F4FF.toInt(), 0xFFFFFCF6.toInt(), 0xFF4E9E5B.toInt())
        else sceneBg(c, w, h, 0xFFFDF1DC.toInt(), 0xFFFFFCF6.toInt(), 0xFFE08A34.toInt())
        popCenter(c, w, h) { a, _ ->
            oval(c, w * 0.50f, h * 0.84f, u * 0.42f, u * 0.07f, withAlpha(if (green) 0xFF9AD68A.toInt() else 0xFFE8CE8A.toInt(), a))
            val cx = w * 0.50f
            rect(c, cx - u * 0.050f, h * 0.50f, cx + u * 0.050f, h * 0.83f, u * 0.025f, withAlpha(0xFF9A6B45.toInt(), a))
            fill.style = Paint.Style.FILL
            fill.color = withAlpha(0xFF8A5A3A.toInt(), a)
            c.drawPath(Path().apply {
                moveTo(cx, h * 0.60f); lineTo(cx + u * 0.13f, h * 0.46f); lineTo(cx + u * 0.09f, h * 0.48f); lineTo(cx, h * 0.55f); close()
            }, fill)
            c.drawPath(Path().apply {
                moveTo(cx, h * 0.56f); lineTo(cx - u * 0.12f, h * 0.43f); lineTo(cx - u * 0.08f, h * 0.45f); lineTo(cx, h * 0.52f); close()
            }, fill)
            val c1 = if (green) 0xFF5DB673.toInt() else 0xFFE8A33D.toInt()
            val c2 = if (green) 0xFF4E9E5B.toInt() else 0xFFE8853A.toInt()
            val c3 = if (green) 0xFF72C486.toInt() else 0xFFF2C44D.toInt()
            circ(c, cx - u * 0.13f, h * 0.38f, u * 0.135f, withAlpha(c2, a))
            circ(c, cx + u * 0.14f, h * 0.38f, u * 0.130f, withAlpha(c1, a))
            circ(c, cx, h * 0.28f, u * 0.155f, withAlpha(c3, a))
            circ(c, cx - u * 0.02f, h * 0.24f, u * 0.060f, withAlpha(0xFFFFFFFF.toInt(), (a * 0.18f).toInt()))
            if (green) {
                circ(c, cx - u * 0.10f, h * 0.40f, u * 0.026f, withAlpha(0xFFE8563A.toInt(), a))
                circ(c, cx + u * 0.09f, h * 0.33f, u * 0.024f, withAlpha(0xFFE8563A.toInt(), a))
                oval(c, w * 0.80f, h * 0.20f, u * 0.050f, u * 0.036f, withAlpha(0xFF4A90D9.toInt(), a))
                triangle(c, w * 0.80f - u * 0.10f, h * 0.20f, w * 0.80f - u * 0.05f, h * 0.185f, w * 0.80f - u * 0.05f, h * 0.215f, withAlpha(0xFFE8A33D.toInt(), a))
            } else {
                drawLeaf(c, w * 0.24f, h * 0.52f, u * 0.085f, u * 0.040f, 28f, withAlpha(0xFFE8A33D.toInt(), a), withAlpha(0xFFC98524.toInt(), a))
                drawLeaf(c, w * 0.76f, h * 0.62f, u * 0.080f, u * 0.038f, -24f, withAlpha(0xFFE8853A.toInt(), a), withAlpha(0xFFC96A24.toInt(), a))
                drawLeaf(c, w * 0.68f, h * 0.82f, u * 0.075f, u * 0.035f, 12f, withAlpha(0xFFF2C44D.toInt(), a), withAlpha(0xFFD9A62B.toInt(), a))
                drawLeaf(c, w * 0.28f, h * 0.80f, u * 0.070f, u * 0.033f, -14f, withAlpha(0xFFE8A33D.toInt(), a), withAlpha(0xFFC98524.toInt(), a))
            }
        }
    }

    private fun drawLeafScene(c: Canvas, w: Float, h: Float, onBranch: Boolean) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFEFF8E9.toInt(), 0xFFFFFCF6.toInt(), 0xFF4E9E5B.toInt())
        popCenter(c, w, h) { a, _ ->
            if (onBranch) {
                stroke(c, withAlpha(0xFF8A5A3A.toInt(), a), u * 0.040f)
                c.drawPath(Path().apply { moveTo(w * 0.06f, h * 0.34f); quadTo(w * 0.34f, h * 0.26f, w * 0.62f, h * 0.38f) }, line)
                drawLeaf(c, w * 0.42f, h * 0.34f, u * 0.36f, u * 0.17f, 14f, withAlpha(0xFF5DB673.toInt(), a), withAlpha(0xFF3F9452.toInt(), a))
                drawLeaf(c, w * 0.30f, h * 0.30f, u * 0.24f, u * 0.11f, -150f, withAlpha(0xFF72C486.toInt(), a), withAlpha(0xFF4AA562.toInt(), a))
                circ(c, w * 0.66f, h * 0.40f, u * 0.025f, withAlpha(0xFFBFE6FA.toInt(), a))
                drawStar(c, w * 0.80f, h * 0.22f, u * 0.035f, withAlpha(0xFFE8C93D.toInt(), a))
            } else {
                stroke(c, withAlpha(0xFFB9D7A8.toInt(), (a * 0.8f).toInt()), u * 0.018f)
                c.drawPath(Path().apply {
                    moveTo(w * 0.20f, h * 0.14f); quadTo(w * 0.36f, h * 0.24f, w * 0.30f, h * 0.36f)
                    quadTo(w * 0.26f, h * 0.44f, w * 0.38f, h * 0.46f)
                }, line)
                drawLeaf(c, w * 0.38f, h * 0.46f, u * 0.30f, u * 0.14f, 38f, withAlpha(0xFFE8B83D.toInt(), a), withAlpha(0xFFC99A2B.toInt(), a))
                drawLeaf(c, w * 0.66f, h * 0.78f, u * 0.12f, u * 0.055f, -20f, withAlpha(0xFFC9D9A8.toInt(), a), withAlpha(0xFFA8BF86.toInt(), a))
            }
        }
    }

    // ---------------- 动物：鸟 虫 鱼 牛 猫 鸭 蛙 ----------------

    private fun drawAnimal(c: Canvas, w: Float, h: Float, kind: CharShape) {
        val u = min(w, h)
        when (kind) {
            CharShape.BIRD -> {
                sceneBg(c, w, h, 0xFFE8F4FF.toInt(), 0xFFFFFCF6.toInt(), 0xFF4A90D9.toInt())
                popCenter(c, w, h) { a, _ ->
                    fill.style = Paint.Style.FILL
                    fill.color = withAlpha(0xFFFFFFFF.toInt(), (a * 0.9f).toInt())
                    cloudShape(c, w * 0.22f, h * 0.24f, u * 0.070f)
                    cloudShape(c, w * 0.80f, h * 0.62f, u * 0.060f)
                    val cx = w * 0.50f; val cy = h * 0.46f
                    val body = 0xFF4A90D9.toInt(); val bodyD = 0xFF2F6FB5.toInt()
                    triangle(c, cx - u * 0.10f, cy + u * 0.02f, cx - u * 0.28f, cy - u * 0.05f, cx - u * 0.26f, cy + u * 0.10f, withAlpha(bodyD, a))
                    oval(c, cx, cy, u * 0.20f, u * 0.155f, withAlpha(body, a))
                    c.save(); c.rotate(-24f, cx, cy)
                    oval(c, cx - u * 0.01f, cy - u * 0.02f, u * 0.12f, u * 0.065f, withAlpha(0xFF6FAFE8.toInt(), a))
                    c.restore()
                    oval(c, cx + u * 0.02f, cy + u * 0.07f, u * 0.12f, u * 0.075f, withAlpha(0xFFFFFFFF.toInt(), a))
                    circ(c, cx + u * 0.15f, cy - u * 0.10f, u * 0.105f, withAlpha(body, a))
                    circ(c, cx + u * 0.18f, cy - u * 0.13f, u * 0.024f, withAlpha(0xFFFFFFFF.toInt(), a))
                    circ(c, cx + u * 0.185f, cy - u * 0.13f, u * 0.013f, withAlpha(0xFF1F2430.toInt(), a))
                    triangle(c, cx + u * 0.24f, cy - u * 0.11f, cx + u * 0.33f, cy - u * 0.075f, cx + u * 0.24f, cy - u * 0.055f, withAlpha(0xFFF5B83D.toInt(), a))
                    stroke(c, withAlpha(0xFFE08A34.toInt(), a), u * 0.022f)
                    c.drawLine(cx - u * 0.01f, cy + u * 0.15f, cx - u * 0.02f, cy + u * 0.22f, line)
                    c.drawLine(cx + u * 0.04f, cy + u * 0.15f, cx + u * 0.055f, cy + u * 0.22f, line)
                    drawStar(c, w * 0.24f, h * 0.66f, u * 0.040f, withAlpha(0xFFE8A33D.toInt(), a))
                }
            }
            CharShape.INSECT -> {
                sceneBg(c, w, h, 0xFFF0F9E8.toInt(), 0xFFFFFCF6.toInt(), 0xFF5DA34F.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.50f, h * 0.62f, u * 0.38f, u * 0.20f, withAlpha(0xFF8CCB6A.toInt(), a))
                    stroke(c, withAlpha(0xFF4E9E5B.toInt(), a), u * 0.018f)
                    c.drawLine(w * 0.16f, h * 0.64f, w * 0.84f, h * 0.58f, line)
                    val cols = intArrayOf(0xFFE8563A.toInt(), 0xFFF08A3D.toInt(), 0xFFE8C93D.toInt(), 0xFF5DB673.toInt(), 0xFF4A9FE0.toInt(), 0xFF8B6FD6.toInt())
                    val n = 6
                    for (i in 0 until n) {
                        val px = w * (0.26f + i * 0.085f)
                        val py = h * (0.44f + (i % 2) * 0.035f) + i * h * 0.006f
                        circ(c, px, py, u * 0.062f, withAlpha(cols[i % cols.size], a))
                        if (i == n - 1) {
                            circ(c, px + u * 0.020f, py - u * 0.010f, u * 0.016f, withAlpha(0xFFFFFFFF.toInt(), a))
                            circ(c, px + u * 0.024f, py - u * 0.010f, u * 0.009f, withAlpha(0xFF1F2430.toInt(), a))
                            stroke(c, withAlpha(0xFF5A4038.toInt(), a), u * 0.014f)
                            c.drawLine(px, py - u * 0.055f, px + u * 0.035f, py - u * 0.105f, line)
                            c.drawLine(px + u * 0.025f, py - u * 0.060f, px + u * 0.070f, py - u * 0.100f, line)
                            circ(c, px + u * 0.035f, py - u * 0.110f, u * 0.014f, withAlpha(0xFFE8563A.toInt(), a))
                            circ(c, px + u * 0.072f, py - u * 0.105f, u * 0.014f, withAlpha(0xFFE8563A.toInt(), a))
                        }
                    }
                }
            }
            CharShape.FISH -> {
                sceneBg(c, w, h, 0xFFE3F2FD.toInt(), 0xFFF5FBFF.toInt(), 0xFF3F8FD0.toInt())
                popCenter(c, w, h) { a, _ ->
                    stroke(c, withAlpha(0xFF9FD0F0.toInt(), a), u * 0.020f)
                    c.drawPath(Path().apply { moveTo(w * 0.10f, h * 0.80f); quadTo(w * 0.24f, h * 0.74f, w * 0.38f, h * 0.80f); quadTo(w * 0.52f, h * 0.86f, w * 0.66f, h * 0.80f) }, line)
                    c.drawPath(Path().apply { moveTo(w * 0.44f, h * 0.90f); quadTo(w * 0.58f, h * 0.84f, w * 0.72f, h * 0.90f); quadTo(w * 0.84f, h * 0.95f, w * 0.94f, h * 0.88f) }, line)
                    val cx = w * 0.50f; val cy = h * 0.46f
                    val body = 0xFFF08A3D.toInt(); val fin = 0xFFE06A2D.toInt()
                    triangle(c, cx - u * 0.16f, cy, cx - u * 0.34f, cy - u * 0.13f, cx - u * 0.34f, cy + u * 0.13f, withAlpha(fin, a))
                    triangle(c, cx - u * 0.02f, cy - u * 0.13f, cx + u * 0.10f, cy - u * 0.13f, cx + u * 0.02f, cy - u * 0.23f, withAlpha(fin, a))
                    triangle(c, cx - u * 0.02f, cy + u * 0.13f, cx + u * 0.10f, cy + u * 0.13f, cx + u * 0.02f, cy + u * 0.22f, withAlpha(fin, a))
                    oval(c, cx, cy, u * 0.23f, u * 0.145f, withAlpha(body, a))
                    oval(c, cx + u * 0.02f, cy + u * 0.06f, u * 0.16f, u * 0.070f, withAlpha(0xFFFFE3C2.toInt(), a))
                    circ(c, cx + u * 0.13f, cy - u * 0.04f, u * 0.036f, withAlpha(0xFFFFFFFF.toInt(), a))
                    circ(c, cx + u * 0.14f, cy - u * 0.04f, u * 0.020f, withAlpha(0xFF1F2430.toInt(), a))
                    stroke(c, withAlpha(0xFFC96A2D.toInt(), (a * 0.6f).toInt()), u * 0.014f)
                    c.drawArc(RectF(cx - u * 0.06f, cy - u * 0.07f, cx + u * 0.02f, cy + u * 0.01f), 20f, 140f, false, line)
                    c.drawArc(RectF(cx - u * 0.10f, cy + u * 0.01f, cx - u * 0.02f, cy + u * 0.09f), 20f, 140f, false, line)
                    circ(c, cx + u * 0.25f, cy - u * 0.18f, u * 0.030f, withAlpha(0x88FFFFFF.toInt(), a))
                    circ(c, cx + u * 0.31f, cy - u * 0.25f, u * 0.020f, withAlpha(0x88FFFFFF.toInt(), a))
                }
            }
            CharShape.COW -> {
                sceneBg(c, w, h, 0xFFEDF7E6.toInt(), 0xFFFFFCF6.toInt(), 0xFF5DA34F.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.50f; val cy = h * 0.52f; val s = u
                    val fur = 0xFFF7F1E6.toInt(); val dark = 0xFF5A5F6E.toInt(); val pink = 0xFFF5B8B0.toInt()
                    stroke(c, withAlpha(0xFFE8D9B8.toInt(), a), s * 0.045f)
                    c.drawArc(RectF(cx - s * 0.26f, cy - s * 0.26f, cx - s * 0.08f, cy - s * 0.04f), 170f, 120f, false, line)
                    c.drawArc(RectF(cx + s * 0.08f, cy - s * 0.26f, cx + s * 0.26f, cy - s * 0.04f), 250f, 120f, false, line)
                    oval(c, cx - s * 0.25f, cy - s * 0.06f, s * 0.085f, s * 0.050f, withAlpha(fur, a))
                    oval(c, cx + s * 0.25f, cy - s * 0.06f, s * 0.085f, s * 0.050f, withAlpha(fur, a))
                    oval(c, cx, cy, s * 0.21f, s * 0.22f, withAlpha(fur, a))
                    oval(c, cx - s * 0.07f, cy - s * 0.12f, s * 0.07f, s * 0.055f, withAlpha(dark, a))
                    circ(c, cx - s * 0.085f, cy - s * 0.045f, s * 0.024f, withAlpha(0xFF1F2430.toInt(), a))
                    circ(c, cx + s * 0.085f, cy - s * 0.045f, s * 0.024f, withAlpha(0xFF1F2430.toInt(), a))
                    circ(c, cx - s * 0.09f, cy - s * 0.052f, s * 0.008f, withAlpha(0xFFFFFFFF.toInt(), a))
                    circ(c, cx + s * 0.08f, cy - s * 0.052f, s * 0.008f, withAlpha(0xFFFFFFFF.toInt(), a))
                    oval(c, cx, cy + s * 0.09f, s * 0.145f, s * 0.095f, withAlpha(pink, a))
                    circ(c, cx - s * 0.045f, cy + s * 0.085f, s * 0.016f, withAlpha(0xFF8A4A42.toInt(), a))
                    circ(c, cx + s * 0.045f, cy + s * 0.085f, s * 0.016f, withAlpha(0xFF8A4A42.toInt(), a))
                    stroke(c, withAlpha(0xFF8A4A42.toInt(), a), s * 0.014f)
                    c.drawArc(RectF(cx - s * 0.04f, cy + s * 0.11f, cx + s * 0.04f, cy + s * 0.155f), 20f, 140f, false, line)
                }
            }
            CharShape.CAT -> {
                sceneBg(c, w, h, 0xFFFDF3E0.toInt(), 0xFFFFFCF6.toInt(), 0xFFE08A34.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.46f; val cy = h * 0.52f; val s = u
                    val fur = 0xFFF5A94A.toInt(); val furD = 0xFFD98A2E.toInt(); val pink = 0xFFF5B8B0.toInt()
                    triangle(c, cx - s * 0.20f, cy - s * 0.10f, cx - s * 0.17f, cy - s * 0.30f, cx - s * 0.04f, cy - s * 0.16f, withAlpha(furD, a))
                    triangle(c, cx + s * 0.20f, cy - s * 0.10f, cx + s * 0.17f, cy - s * 0.30f, cx + s * 0.04f, cy - s * 0.16f, withAlpha(furD, a))
                    triangle(c, cx - s * 0.165f, cy - s * 0.14f, cx - s * 0.155f, cy - s * 0.25f, cx - s * 0.085f, cy - s * 0.17f, withAlpha(pink, a))
                    triangle(c, cx + s * 0.165f, cy - s * 0.14f, cx + s * 0.155f, cy - s * 0.25f, cx + s * 0.085f, cy - s * 0.17f, withAlpha(pink, a))
                    oval(c, cx, cy, s * 0.215f, s * 0.19f, withAlpha(fur, a))
                    circ(c, cx - s * 0.085f, cy - s * 0.02f, s * 0.030f, withAlpha(0xFF1F2430.toInt(), a))
                    circ(c, cx + s * 0.085f, cy - s * 0.02f, s * 0.030f, withAlpha(0xFF1F2430.toInt(), a))
                    circ(c, cx - s * 0.095f, cy - s * 0.03f, s * 0.011f, withAlpha(0xFFFFFFFF.toInt(), a))
                    circ(c, cx + s * 0.075f, cy - s * 0.03f, s * 0.011f, withAlpha(0xFFFFFFFF.toInt(), a))
                    triangle(c, cx - s * 0.020f, cy + s * 0.045f, cx + s * 0.020f, cy + s * 0.045f, cx, cy + s * 0.070f, withAlpha(0xFFE8748A.toInt(), a))
                    stroke(c, withAlpha(0xFF8A4A36.toInt(), a), s * 0.014f)
                    c.drawArc(RectF(cx - s * 0.050f, cy + s * 0.060f, cx, cy + s * 0.105f), 10f, 150f, false, line)
                    c.drawArc(RectF(cx, cy + s * 0.060f, cx + s * 0.050f, cy + s * 0.105f), 20f, 150f, false, line)
                    stroke(c, withAlpha(0xFF8A4A36.toInt(), (a * 0.7f).toInt()), s * 0.012f)
                    c.drawLine(cx - s * 0.12f, cy + s * 0.075f, cx - s * 0.25f, cy + s * 0.050f, line)
                    c.drawLine(cx - s * 0.12f, cy + s * 0.095f, cx - s * 0.25f, cy + s * 0.110f, line)
                    c.drawLine(cx + s * 0.12f, cy + s * 0.075f, cx + s * 0.25f, cy + s * 0.050f, line)
                    c.drawLine(cx + s * 0.12f, cy + s * 0.095f, cx + s * 0.25f, cy + s * 0.110f, line)
                    circ(c, w * 0.80f, h * 0.80f, s * 0.070f, withAlpha(0xFFE8563A.toInt(), a))
                    stroke(c, withAlpha(0xFFC9452A.toInt(), a), s * 0.012f)
                    c.drawArc(RectF(w * 0.80f - s * 0.05f, h * 0.80f - s * 0.05f, w * 0.80f + s * 0.05f, h * 0.80f + s * 0.05f), 30f, 120f, false, line)
                    c.drawArc(RectF(w * 0.80f - s * 0.05f, h * 0.80f - s * 0.05f, w * 0.80f + s * 0.05f, h * 0.80f + s * 0.05f), 200f, 110f, false, line)
                }
            }
            CharShape.DUCK -> {
                sceneBg(c, w, h, 0xFFE8F4FF.toInt(), 0xFFF5FBFF.toInt(), 0xFF4A90D9.toInt())
                popCenter(c, w, h) { a, _ ->
                    fill.style = Paint.Style.FILL
                    fill.color = withAlpha(0xFF9FD0F0.toInt(), a)
                    c.drawPath(Path().apply {
                        moveTo(0f, h * 0.72f); quadTo(w * 0.25f, h * 0.66f, w * 0.50f, h * 0.72f)
                        quadTo(w * 0.75f, h * 0.78f, w, h * 0.70f); lineTo(w, h); lineTo(0f, h); close()
                    }, fill)
                    stroke(c, withAlpha(0xFF6FB2E0.toInt(), a), u * 0.020f)
                    c.drawPath(Path().apply { moveTo(w * 0.08f, h * 0.84f); quadTo(w * 0.22f, h * 0.79f, w * 0.36f, h * 0.84f) }, line)
                    c.drawPath(Path().apply { moveTo(w * 0.64f, h * 0.86f); quadTo(w * 0.78f, h * 0.81f, w * 0.92f, h * 0.86f) }, line)
                    val cx = w * 0.48f; val cy = h * 0.52f; val s = u
                    val y = 0xFFF5C842.toInt(); val yD = 0xFFDFAE2A.toInt(); val orange = 0xFFF08A3D.toInt()
                    oval(c, cx, cy + s * 0.04f, s * 0.24f, s * 0.155f, withAlpha(y, a))
                    oval(c, cx - s * 0.03f, cy + s * 0.03f, s * 0.13f, s * 0.085f, withAlpha(yD, a))
                    triangle(c, cx - s * 0.18f, cy - s * 0.02f, cx - s * 0.32f, cy - s * 0.10f, cx - s * 0.22f, cy + s * 0.06f, withAlpha(y, a))
                    circ(c, cx + s * 0.15f, cy - s * 0.15f, s * 0.115f, withAlpha(y, a))
                    oval(c, cx + s * 0.27f, cy - s * 0.13f, s * 0.075f, s * 0.032f, withAlpha(orange, a))
                    circ(c, cx + s * 0.18f, cy - s * 0.18f, s * 0.022f, withAlpha(0xFF1F2430.toInt(), a))
                    circ(c, cx + s * 0.174f, cy - s * 0.187f, s * 0.008f, withAlpha(0xFFFFFFFF.toInt(), a))
                }
            }
            CharShape.FROG -> {
                sceneBg(c, w, h, 0xFFE8F6E8.toInt(), 0xFFF5FBFF.toInt(), 0xFF5DA34F.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.50f, h * 0.82f, u * 0.42f, u * 0.075f, withAlpha(0xFF8FCBEF.toInt(), a))
                    oval(c, w * 0.50f, h * 0.72f, u * 0.25f, u * 0.060f, withAlpha(0xFF5DB673.toInt(), a))
                    val cx = w * 0.50f; val cy = h * 0.52f; val s = u
                    val g = 0xFF5DB673.toInt(); val gD = 0xFF3F9452.toInt()
                    oval(c, cx - s * 0.22f, cy + s * 0.14f, s * 0.080f, s * 0.050f, withAlpha(gD, a))
                    oval(c, cx + s * 0.22f, cy + s * 0.14f, s * 0.080f, s * 0.050f, withAlpha(gD, a))
                    oval(c, cx, cy + s * 0.03f, s * 0.20f, s * 0.175f, withAlpha(g, a))
                    oval(c, cx, cy + s * 0.10f, s * 0.12f, s * 0.085f, withAlpha(0xFFD9F0C4.toInt(), a))
                    circ(c, cx - s * 0.105f, cy - s * 0.16f, s * 0.075f, withAlpha(g, a))
                    circ(c, cx + s * 0.105f, cy - s * 0.16f, s * 0.075f, withAlpha(g, a))
                    circ(c, cx - s * 0.105f, cy - s * 0.16f, s * 0.050f, withAlpha(0xFFFFFFFF.toInt(), a))
                    circ(c, cx + s * 0.105f, cy - s * 0.16f, s * 0.050f, withAlpha(0xFFFFFFFF.toInt(), a))
                    circ(c, cx - s * 0.095f, cy - s * 0.155f, s * 0.026f, withAlpha(0xFF1F2430.toInt(), a))
                    circ(c, cx + s * 0.115f, cy - s * 0.155f, s * 0.026f, withAlpha(0xFF1F2430.toInt(), a))
                    stroke(c, withAlpha(0xFF2F7E42.toInt(), a), s * 0.018f)
                    c.drawArc(RectF(cx - s * 0.11f, cy - s * 0.04f, cx + s * 0.11f, cy + s * 0.09f), 20f, 140f, false, line)
                    circ(c, cx - s * 0.14f, cy + s * 0.02f, s * 0.026f, withAlpha(0xFFF4A08F.toInt(), (a * 0.6f).toInt()))
                    circ(c, cx + s * 0.14f, cy + s * 0.02f, s * 0.026f, withAlpha(0xFFF4A08F.toInt(), (a * 0.6f).toInt()))
                    circ(c, w * 0.20f, h * 0.30f, u * 0.028f, withAlpha(0xFF8FCBEF.toInt(), a))
                    circ(c, w * 0.80f, h * 0.22f, u * 0.020f, withAlpha(0xFF8FCBEF.toInt(), a))
                }
            }
            else -> {}
        }
    }

    // ---------------- 物品与其他 ----------------

    private fun drawBalloon(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFFDECEF.toInt(), 0xFFFFFCF6.toInt(), 0xFFD9607E.toInt())
        popCenter(c, w, h) { a, _ ->
            stroke(c, withAlpha(0xFFB9A98C.toInt(), a), u * 0.016f)
            c.drawPath(Path().apply { moveTo(w * 0.50f, h * 0.56f); cubicTo(w * 0.46f, h * 0.68f, w * 0.56f, h * 0.76f, w * 0.50f, h * 0.88f) }, line)
            val cx = w * 0.50f; val cy = h * 0.38f; val r = u * 0.165f
            oval(c, cx, cy, r * 0.92f, r * 1.08f, withAlpha(0xFFE8563A.toInt(), a))
            oval(c, cx + r * 0.30f, cy + r * 0.10f, r * 0.42f, r * 0.80f, withAlpha(0xFFD4462D.toInt(), (a * 0.45f).toInt()))
            oval(c, cx - r * 0.34f, cy - r * 0.38f, r * 0.16f, r * 0.28f, withAlpha(0xFFFFFFFF.toInt(), (a * 0.55f).toInt()))
            triangle(c, cx, cy + r * 1.04f, cx - r * 0.14f, cy + r * 1.26f, cx + r * 0.14f, cy + r * 1.26f, withAlpha(0xFFD4462D.toInt(), a))
            oval(c, w * 0.23f, h * 0.60f, u * 0.060f, u * 0.072f, withAlpha(0xFFE8C93D.toInt(), a))
            oval(c, w * 0.78f, h * 0.24f, u * 0.050f, u * 0.060f, withAlpha(0xFF4A90D9.toInt(), a))
            drawStar(c, w * 0.80f, h * 0.62f, u * 0.035f, withAlpha(0xFFE8A33D.toInt(), a))
        }
    }

    private fun drawBoat(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFDCEEFF.toInt(), 0xFFF5FBFF.toInt(), 0xFF3F8FD0.toInt())
        popCenter(c, w, h) { a, _ ->
            fill.style = Paint.Style.FILL
            fill.color = withAlpha(0xFFFFFFFF.toInt(), a)
            cloudShape(c, w * 0.24f, h * 0.22f, u * 0.070f)
            cloudShape(c, w * 0.78f, h * 0.30f, u * 0.055f)
            fill.color = withAlpha(0xFF7FC0EE.toInt(), a)
            c.drawPath(Path().apply {
                moveTo(0f, h * 0.70f); quadTo(w * 0.25f, h * 0.64f, w * 0.50f, h * 0.70f)
                quadTo(w * 0.75f, h * 0.76f, w, h * 0.68f); lineTo(w, h); lineTo(0f, h); close()
            }, fill)
            val cx = w * 0.50f; val wy = h * 0.68f
            fill.style = Paint.Style.FILL
            fill.color = withAlpha(0xFFB5703C.toInt(), a)
            c.drawPath(Path().apply {
                moveTo(cx - u * 0.30f, wy - u * 0.07f); lineTo(cx + u * 0.30f, wy - u * 0.07f)
                lineTo(cx + u * 0.20f, wy + u * 0.075f); lineTo(cx - u * 0.20f, wy + u * 0.075f); close()
            }, fill)
            rect(c, cx - u * 0.285f, wy - u * 0.095f, cx + u * 0.285f, wy - u * 0.060f, u * 0.015f, withAlpha(0xFFD9A26C.toInt(), a))
            stroke(c, withAlpha(0xFF8A5A3A.toInt(), a), u * 0.022f)
            c.drawLine(cx, wy - u * 0.09f, cx, wy - u * 0.44f, line)
            triangle(c, cx + u * 0.015f, wy - u * 0.42f, cx + u * 0.015f, wy - u * 0.13f, cx + u * 0.25f, wy - u * 0.13f, withAlpha(0xFFFFFFFF.toInt(), a))
            triangle(c, cx - u * 0.015f, wy - u * 0.38f, cx - u * 0.015f, wy - u * 0.13f, cx - u * 0.19f, wy - u * 0.13f, withAlpha(0xFFEAF2FB.toInt(), a))
            stroke(c, withAlpha(0xFFFFFFFF.toInt(), (a * 0.65f).toInt()), u * 0.016f)
            c.drawPath(Path().apply { moveTo(cx - u * 0.30f, wy + u * 0.105f); quadTo(cx - u * 0.18f, wy + u * 0.085f, cx - u * 0.06f, wy + u * 0.105f) }, line)
            c.drawPath(Path().apply { moveTo(cx + u * 0.06f, wy + u * 0.115f); quadTo(cx + u * 0.18f, wy + u * 0.095f, cx + u * 0.30f, wy + u * 0.115f) }, line)
        }
    }

    private fun drawBag(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFFDECE7.toInt(), 0xFFFFFCF6.toInt(), 0xFFE8563A.toInt())
        popCenter(c, w, h) { a, _ ->
            val cx = w * 0.50f
            stroke(c, withAlpha(0xFFC9452A.toInt(), a), u * 0.040f)
            c.drawArc(RectF(cx - u * 0.13f, h * 0.16f, cx + u * 0.13f, h * 0.40f), 190f, 160f, false, line)
            rect(c, cx - u * 0.235f, h * 0.30f, cx + u * 0.235f, h * 0.84f, u * 0.075f, withAlpha(0xFFE8563A.toInt(), a))
            rect(c, cx - u * 0.235f, h * 0.30f, cx + u * 0.235f, h * 0.50f, u * 0.075f, withAlpha(0xFFF06A4A.toInt(), a))
            rect(c, cx - u * 0.15f, h * 0.56f, cx + u * 0.15f, h * 0.78f, u * 0.045f, withAlpha(0xFFD4462D.toInt(), a))
            rect(c, cx - u * 0.15f, h * 0.56f, cx + u * 0.15f, h * 0.62f, u * 0.040f, withAlpha(0xFFE8563A.toInt(), a))
            circ(c, cx, h * 0.50f, u * 0.032f, withAlpha(0xFFFCE38A.toInt(), a))
            circ(c, cx, h * 0.60f, u * 0.020f, withAlpha(0xFFFCE38A.toInt(), a))
            drawStar(c, cx - u * 0.04f, h * 0.69f, u * 0.035f, withAlpha(0xFFFFFFFF.toInt(), (a * 0.85f).toInt()))
            drawStar(c, w * 0.18f, h * 0.24f, u * 0.040f, withAlpha(0xFFE8A33D.toInt(), a))
            drawStar(c, w * 0.82f, h * 0.30f, u * 0.032f, withAlpha(0xFF4868E0.toInt(), a))
        }
    }

    private fun drawRuler(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFE8F6F3.toInt(), 0xFFFFFCF6.toInt(), 0xFF2FA39A.toInt())
        popCenter(c, w, h) { a, _ ->
            c.save()
            c.rotate(-18f, w * 0.50f, h * 0.52f)
            val l = w * 0.16f; val r = w * 0.84f; val t = h * 0.44f; val b = h * 0.60f
            rect(c, l, t, r, b, u * 0.03f, withAlpha(0xFFF5C842.toInt(), a))
            rect(c, l, t, r, t + u * 0.028f, u * 0.02f, withAlpha(0xFFDFAE2A.toInt(), a))
            stroke(c, withAlpha(0xFF8A6A1E.toInt(), a), u * 0.014f)
            for (i in 0..9) {
                val x = l + (r - l) * (0.06f + i * 0.098f)
                val len = if (i % 2 == 0) u * 0.060f else u * 0.036f
                c.drawLine(x, t + u * 0.020f, x, t + u * 0.020f + len, line)
            }
            c.restore()
            c.save()
            c.rotate(28f, w * 0.60f, h * 0.38f)
            val px = w * 0.60f; val py = h * 0.36f
            rect(c, px - u * 0.16f, py - u * 0.030f, px + u * 0.12f, py + u * 0.030f, u * 0.012f, withAlpha(0xFFE8563A.toInt(), a))
            triangle(c, px + u * 0.12f, py - u * 0.030f, px + u * 0.12f, py + u * 0.030f, px + u * 0.22f, py, withAlpha(0xFFF5D9A8.toInt(), a))
            triangle(c, px + u * 0.19f, py - u * 0.011f, px + u * 0.19f, py + u * 0.011f, px + u * 0.225f, py, withAlpha(0xFF3D4660.toInt(), a))
            c.restore()
            drawStar(c, w * 0.20f, h * 0.24f, u * 0.036f, withAlpha(0xFFE8A33D.toInt(), a))
        }
    }

    private fun drawThumb(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFFDECE7.toInt(), 0xFFFFFCF6.toInt(), 0xFFE8563A.toInt())
        popCenter(c, w, h) { a, _ ->
            val cx = w * 0.48f; val cy = h * 0.60f; val skin = 0xFFFFD9B8.toInt(); val skinD = 0xFFE6AE86.toInt()
            rect(c, cx - u * 0.075f, cy - u * 0.30f, cx + u * 0.075f, cy + u * 0.06f, u * 0.070f, withAlpha(skin, a))
            rect(c, cx - u * 0.15f, cy - u * 0.04f, cx + u * 0.17f, cy + u * 0.22f, u * 0.080f, withAlpha(skin, a))
            stroke(c, withAlpha(skinD, a), u * 0.020f)
            c.drawLine(cx - u * 0.10f, cy + u * 0.06f, cx + u * 0.12f, cy + u * 0.06f, line)
            c.drawLine(cx - u * 0.10f, cy + u * 0.13f, cx + u * 0.12f, cy + u * 0.13f, line)
            oval(c, cx, cy - u * 0.23f, u * 0.042f, u * 0.050f, withAlpha(0xFFFFF3E6.toInt(), a))
            drawStar(c, w * 0.78f, h * 0.26f, u * 0.085f, withAlpha(0xFFF5C842.toInt(), a))
            drawStar(c, w * 0.20f, h * 0.30f, u * 0.045f, withAlpha(0xFFE8A33D.toInt(), a))
            drawStar(c, w * 0.82f, h * 0.46f, u * 0.036f, withAlpha(0xFFE8563A.toInt(), a))
        }
    }

    private fun drawSound(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFFDF3E0.toInt(), 0xFFFFFCF6.toInt(), 0xFFE08A34.toInt())
        popCenter(c, w, h) { a, _ ->
            val cx = w * 0.38f; val cy = h * 0.52f
            rect(c, cx - u * 0.20f, cy - u * 0.085f, cx + u * 0.02f, cy + u * 0.085f, u * 0.040f, withAlpha(0xFF5B7BE8.toInt(), a))
            fill.style = Paint.Style.FILL
            fill.color = withAlpha(0xFF4868E0.toInt(), a)
            c.drawPath(Path().apply {
                moveTo(cx + u * 0.01f, cy - u * 0.085f); lineTo(cx + u * 0.17f, cy - u * 0.20f)
                lineTo(cx + u * 0.17f, cy + u * 0.20f); lineTo(cx + u * 0.01f, cy + u * 0.085f); close()
            }, fill)
            rect(c, cx - u * 0.17f, cy + u * 0.07f, cx - u * 0.08f, cy + u * 0.24f, u * 0.030f, withAlpha(0xFF3A56C4.toInt(), a))
            for (i in 1..3) {
                stroke(c, withAlpha(0xFFE0A030.toInt(), (a * (0.85f - i * 0.18f)).toInt()), u * 0.030f)
                val rr = u * (0.16f + i * 0.105f)
                c.drawArc(RectF(cx + u * 0.10f - rr, cy - rr, cx + u * 0.10f + rr, cy + rr), -42f, 84f, false, line)
            }
            val nx = w * 0.76f; val ny = h * 0.28f
            oval(c, nx, ny, u * 0.050f, u * 0.038f, withAlpha(0xFFE8563A.toInt(), a))
            stroke(c, withAlpha(0xFFE8563A.toInt(), a), u * 0.022f)
            c.drawLine(nx + u * 0.046f, ny, nx + u * 0.046f, ny - u * 0.14f, line)
            c.drawLine(nx + u * 0.046f, ny - u * 0.14f, nx + u * 0.11f, ny - u * 0.11f, line)
        }
    }

    private fun drawSharp(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFFDF3E0.toInt(), 0xFFFFFCF6.toInt(), 0xFFE0A030.toInt())
        popCenter(c, w, h) { a, _ ->
            c.save()
            c.rotate(40f, w * 0.50f, h * 0.52f)
            val cx = w * 0.50f; val cy = h * 0.52f
            rect(c, cx - u * 0.38f, cy - u * 0.075f, cx - u * 0.29f, cy + u * 0.075f, u * 0.025f, withAlpha(0xFFF08A9A.toInt(), a))
            rect(c, cx - u * 0.30f, cy - u * 0.075f, cx - u * 0.25f, cy + u * 0.075f, u * 0.008f, withAlpha(0xFFC5CCD8.toInt(), a))
            rect(c, cx - u * 0.25f, cy - u * 0.075f, cx + u * 0.16f, cy + u * 0.075f, u * 0.004f, withAlpha(0xFFF5C842.toInt(), a))
            rect(c, cx - u * 0.25f, cy + u * 0.020f, cx + u * 0.16f, cy + u * 0.075f, u * 0.004f, withAlpha(0xFFDFAE2A.toInt(), a))
            triangle(c, cx + u * 0.16f, cy - u * 0.075f, cx + u * 0.16f, cy + u * 0.075f, cx + u * 0.31f, cy, withAlpha(0xFFF5D9A8.toInt(), a))
            triangle(c, cx + u * 0.27f, cy - u * 0.025f, cx + u * 0.27f, cy + u * 0.025f, cx + u * 0.325f, cy, withAlpha(0xFF3D4660.toInt(), a))
            c.restore()
            drawStar(c, w * 0.80f, h * 0.26f, u * 0.075f, withAlpha(0xFFF5C842.toInt(), a))
            drawStar(c, w * 0.86f, h * 0.42f, u * 0.036f, withAlpha(0xFFE8563A.toInt(), a))
            drawStar(c, w * 0.22f, h * 0.76f, u * 0.040f, withAlpha(0xFF4868E0.toInt(), a))
        }
    }

    private fun drawPlane(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFDCEBFF.toInt(), 0xFFF5FBFF.toInt(), 0xFF4868E0.toInt())
        fill.style = Paint.Style.FILL
        fill.color = withAlpha(0xFFFFFFFF.toInt(), 0xCC)
        cloudShape(c, w * 0.24f, h * 0.30f, u * 0.080f)
        cloudShape(c, w * 0.78f, h * 0.68f, u * 0.065f)
        popCenter(c, w, h) { a, _ ->
            stroke(c, withAlpha(0xFF8FB0F0.toInt(), a), u * 0.020f)
            for (i in 0 until 5) {
                val t0 = 0.06f + i * 0.11f
                val y0 = h * (0.78f - t0 * 0.42f) - (if (i % 2 == 0) 0f else h * 0.02f)
                c.drawLine(w * (0.12f + t0 * 0.9f), y0, w * (0.15f + t0 * 0.9f), y0 - h * 0.02f, line)
            }
            val cx = w * 0.52f; val cy = h * 0.44f; val s = u
            triangle(c, cx - s * 0.30f, cy + s * 0.10f, cx + s * 0.32f, cy - s * 0.16f, cx + s * 0.02f, cy + s * 0.20f, withAlpha(0xFFFFFFFF.toInt(), a))
            triangle(c, cx - s * 0.30f, cy + s * 0.10f, cx + s * 0.32f, cy - s * 0.16f, cx - s * 0.06f, cy - s * 0.005f, withAlpha(0xFFD9E6F7.toInt(), a))
            triangle(c, cx - s * 0.06f, cy - s * 0.005f, cx + s * 0.32f, cy - s * 0.16f, cx + s * 0.02f, cy + s * 0.20f, withAlpha(0xFFF0F6FF.toInt(), a))
            stroke(c, withAlpha(0xFF8FB0F0.toInt(), a), s * 0.014f)
            c.drawLine(cx - s * 0.06f, cy - s * 0.005f, cx + s * 0.02f, cy + s * 0.20f, line)
            drawStar(c, w * 0.82f, h * 0.24f, u * 0.040f, withAlpha(0xFFE8C93D.toInt(), a))
        }
    }

    private fun drawColor(c: Canvas, w: Float, h: Float) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFF3EDFB.toInt(), 0xFFFFFCF6.toInt(), 0xFF8B6FD6.toInt())
        popCenter(c, w, h) { a, _ ->
            val cx = w * 0.48f; val cy = h * 0.52f
            oval(c, cx, cy, u * 0.30f, u * 0.24f, withAlpha(0xFFF5E6D0.toInt(), a))
            oval(c, cx, cy, u * 0.27f, u * 0.21f, withAlpha(0xFFFFF8EC.toInt(), a))
            circ(c, cx + u * 0.15f, cy + u * 0.10f, u * 0.045f, withAlpha(0xFFF5E6D0.toInt(), a))
            val cols = intArrayOf(0xFFE8563A.toInt(), 0xFFF5A93D.toInt(), 0xFFF5D43D.toInt(), 0xFF5DB673.toInt(), 0xFF4A90D9.toInt(), 0xFF8B6FD6.toInt())
            val pxs = floatArrayOf(-0.17f, -0.05f, 0.08f, -0.18f, -0.05f, 0.09f)
            val pys = floatArrayOf(-0.10f, -0.13f, -0.09f, 0.04f, 0.07f, 0.02f)
            for (i in 0 until 6) {
                circ(c, cx + u * pxs[i], cy + u * pys[i], u * 0.042f, withAlpha(cols[i], a))
                circ(c, cx + u * pxs[i] - u * 0.012f, cy + u * pys[i] - u * 0.012f, u * 0.012f, withAlpha(0xFFFFFFFF.toInt(), (a * 0.5f).toInt()))
            }
            c.save()
            c.rotate(-32f, cx + u * 0.20f, cy - u * 0.20f)
            rect(c, cx + u * 0.16f, cy - u * 0.235f, cx + u * 0.36f, cy - u * 0.195f, u * 0.015f, withAlpha(0xFFB5703C.toInt(), a))
            rect(c, cx + u * 0.36f, cy - u * 0.235f, cx + u * 0.42f, cy - u * 0.195f, u * 0.008f, withAlpha(0xFFC5CCD8.toInt(), a))
            oval(c, cx + u * 0.44f, cy - u * 0.215f, u * 0.035f, u * 0.030f, withAlpha(0xFFE8563A.toInt(), a))
            c.restore()
            drawStar(c, w * 0.82f, h * 0.22f, u * 0.045f, withAlpha(0xFFE8A33D.toInt(), a))
            drawStar(c, w * 0.18f, h * 0.26f, u * 0.036f, withAlpha(0xFF8B6FD6.toInt(), a))
        }
    }

    private fun drawMiniCat(c: Canvas, cx: Float, cy: Float, s: Float, a: Int, headOnly: Boolean = false) {
        val fur = 0xFFF5A94A.toInt(); val furD = 0xFFD98A2E.toInt(); val pink = 0xFFF5B8B0.toInt()
        if (!headOnly) {
            oval(c, cx, cy + s * 0.24f, s * 0.13f, s * 0.16f, withAlpha(fur, a))
            stroke(c, withAlpha(furD, a), s * 0.045f)
            c.drawArc(RectF(cx + s * 0.06f, cy + s * 0.18f, cx + s * 0.30f, cy + s * 0.40f), -80f, 140f, false, line)
        }
        triangle(c, cx - s * 0.14f, cy, cx - s * 0.12f, cy - s * 0.16f, cx - s * 0.02f, cy - s * 0.06f, withAlpha(furD, a))
        triangle(c, cx + s * 0.14f, cy, cx + s * 0.12f, cy - s * 0.16f, cx + s * 0.02f, cy - s * 0.06f, withAlpha(furD, a))
        triangle(c, cx - s * 0.115f, cy - s * 0.035f, cx - s * 0.11f, cy - s * 0.125f, cx - s * 0.05f, cy - s * 0.065f, withAlpha(pink, a))
        triangle(c, cx + s * 0.115f, cy - s * 0.035f, cx + s * 0.11f, cy - s * 0.125f, cx + s * 0.05f, cy - s * 0.065f, withAlpha(pink, a))
        oval(c, cx, cy, s * 0.16f, s * 0.14f, withAlpha(fur, a))
        circ(c, cx - s * 0.06f, cy - s * 0.01f, s * 0.022f, withAlpha(0xFF1F2430.toInt(), a))
        circ(c, cx + s * 0.06f, cy - s * 0.01f, s * 0.022f, withAlpha(0xFF1F2430.toInt(), a))
        circ(c, cx - s * 0.067f, cy - s * 0.018f, s * 0.008f, withAlpha(0xFFFFFFFF.toInt(), a))
        circ(c, cx + s * 0.053f, cy - s * 0.018f, s * 0.008f, withAlpha(0xFFFFFFFF.toInt(), a))
        triangle(c, cx - s * 0.016f, cy + s * 0.04f, cx + s * 0.016f, cy + s * 0.04f, cx, cy + s * 0.060f, withAlpha(0xFFE8748A.toInt(), a))
        stroke(c, withAlpha(0xFF8A4A36.toInt(), a), s * 0.011f)
        c.drawLine(cx - s * 0.09f, cy + s * 0.06f, cx - s * 0.18f, cy + s * 0.04f, line)
        c.drawLine(cx + s * 0.09f, cy + s * 0.06f, cx + s * 0.18f, cy + s * 0.04f, line)
        if (!headOnly) {
            oval(c, cx - s * 0.07f, cy + s * 0.36f, s * 0.045f, s * 0.026f, withAlpha(fur, a))
            oval(c, cx + s * 0.07f, cy + s * 0.36f, s * 0.045f, s * 0.026f, withAlpha(fur, a))
        }
    }

    private fun drawBoxScene(c: Canvas, w: Float, h: Float, kind: CharShape) {
        val u = min(w, h)
        sceneBg(c, w, h, 0xFFEFF8E9.toInt(), 0xFFFFFCF6.toInt(), 0xFF8CCB6A.toInt())
        popCenter(c, w, h) { a, _ ->
            oval(c, w * 0.50f, h * 0.80f, u * 0.40f, u * 0.065f, withAlpha(0xFF9AD68A.toInt(), a))
            val bx = w * 0.44f; val top = h * 0.40f; val bottom = h * 0.74f; val half = u * 0.165f
            if (kind == CharShape.AT) {
                drawMiniCat(c, w * 0.72f, h * 0.55f, u * 0.62f, a)
                rect(c, bx - half, top, bx + half, bottom, u * 0.030f, withAlpha(0xFFD9A86C.toInt(), a))
                rect(c, bx - half, top, bx + half, top + u * 0.045f, u * 0.020f, withAlpha(0xFFC48F52.toInt(), a))
                rect(c, bx - u * 0.040f, top, bx + u * 0.040f, bottom, u * 0.006f, withAlpha(0xFFE8C79A.toInt(), a))
                oval(c, bx, h * 0.745f, half, u * 0.040f, withAlpha(0xFFC48F52.toInt(), a))
                circ(c, w * 0.72f, h * 0.80f, u * 0.018f, withAlpha(0xFFE8563A.toInt(), a))
            } else {
                rect(c, bx - half, top - u * 0.13f, bx + half, top + u * 0.06f, u * 0.024f, withAlpha(0xFFB57F47.toInt(), a))
                rect(c, bx - half + u * 0.03f, top - u * 0.10f, bx + half - u * 0.03f, top + u * 0.06f, u * 0.018f, withAlpha(0xFF7A5330.toInt(), a))
                rect(c, bx - half, top - u * 0.17f, bx - half + u * 0.035f, bottom, u * 0.018f, withAlpha(0xFFC48F52.toInt(), a))
                if (kind == CharShape.IN) {
                    drawMiniCat(c, bx, top - u * 0.055f, u * 0.60f, a, headOnly = true)
                } else {
                    circ(c, bx - u * 0.04f, top - u * 0.04f, u * 0.012f, withAlpha(0xFFD9C29A.toInt(), a))
                    circ(c, bx + u * 0.05f, top - u * 0.065f, u * 0.009f, withAlpha(0xFFD9C29A.toInt(), a))
                }
                rect(c, bx - half, top, bx + half, bottom, u * 0.030f, withAlpha(0xFFD9A86C.toInt(), a))
                rect(c, bx - half, top, bx + half, top + u * 0.040f, u * 0.020f, withAlpha(0xFFE8C79A.toInt(), a))
                rect(c, bx - u * 0.040f, top, bx + u * 0.040f, bottom, u * 0.006f, withAlpha(0xFFE8C79A.toInt(), a))
            }
            if (kind == CharShape.NONE) {
                stroke(c, withAlpha(0xFF9AA1B2.toInt(), a), u * 0.026f)
                c.drawArc(RectF(w * 0.76f, h * 0.22f, w * 0.86f, h * 0.36f), 180f, 200f, false, line)
                circ(c, w * 0.80f, h * 0.40f, u * 0.015f, withAlpha(0xFF9AA1B2.toInt(), a))
            }
        }
    }

    private fun drawFruitScene(c: Canvas, w: Float, h: Float, kind: CharShape) {
        val u = min(w, h)
        when (kind) {
            CharShape.APPLE -> {
                sceneBg(c, w, h, 0xFFFDECEF.toInt(), 0xFFFFFCF6.toInt(), 0xFFE8563A.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.50f, h * 0.80f, u * 0.26f, u * 0.05f, withAlpha(0xFFEBDCC2.toInt(), a))
                    drawApple(c, w * 0.50f, h * 0.56f, u * 0.23f, a, -4f)
                    drawStar(c, w * 0.22f, h * 0.24f, u * 0.040f, withAlpha(0xFFE8A33D.toInt(), a))
                    drawStar(c, w * 0.80f, h * 0.32f, u * 0.030f, withAlpha(0xFFD9607E.toInt(), a))
                }
            }
            CharShape.APRICOT -> {
                sceneBg(c, w, h, 0xFFFDF5DC.toInt(), 0xFFFFFCF6.toInt(), 0xFFE0A030.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.50f, h * 0.80f, u * 0.30f, u * 0.05f, withAlpha(0xFFEBDCC2.toInt(), a))
                    val cx1 = w * 0.38f; val cy1 = h * 0.54f; val cx2 = w * 0.63f; val cy2 = h * 0.60f
                    circ(c, cx1, cy1, u * 0.145f, withAlpha(0xFFF5B83D.toInt(), a))
                    circ(c, cx1 - u * 0.045f, cy1 - u * 0.045f, u * 0.045f, withAlpha(0xFFFCE38A.toInt(), (a * 0.7f).toInt()))
                    stroke(c, withAlpha(0xFFB57E26.toInt(), (a * 0.7f).toInt()), u * 0.016f)
                    c.drawArc(RectF(cx1 - u * 0.03f, cy1 - u * 0.16f, cx1 + u * 0.03f, cy1 - u * 0.02f), 90f, 180f, false, line)
                    circ(c, cx2, cy2, u * 0.125f, withAlpha(0xFFF5AE2D.toInt(), a))
                    circ(c, cx2 - u * 0.040f, cy2 - u * 0.040f, u * 0.036f, withAlpha(0xFFFCE38A.toInt(), (a * 0.65f).toInt()))
                    drawLeaf(c, cx1, cy1 - u * 0.145f, u * 0.120f, u * 0.055f, -32f, withAlpha(0xFF5DB673.toInt(), a), withAlpha(0xFF4AA562.toInt(), a))
                    drawLeaf(c, cx2, cy2 - u * 0.125f, u * 0.100f, u * 0.048f, -28f, withAlpha(0xFF72C486.toInt(), a), withAlpha(0xFF58B471.toInt(), a))
                }
            }
            CharShape.PEACH -> {
                sceneBg(c, w, h, 0xFFFDEEF2.toInt(), 0xFFFFFCF6.toInt(), 0xFFD9607E.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.50f, h * 0.80f, u * 0.26f, u * 0.05f, withAlpha(0xFFEBDCC2.toInt(), a))
                    val cx = w * 0.50f; val cy = h * 0.56f; val r = u * 0.185f
                    fill.style = Paint.Style.FILL
                    fill.color = withAlpha(0xFFF58CA6.toInt(), a)
                    val peach = Path().apply {
                        moveTo(cx, cy - r * 1.15f)
                        cubicTo(cx + r * 0.45f, cy - r * 0.85f, cx + r * 1.08f, cy - r * 0.35f, cx + r * 0.98f, cy + r * 0.30f)
                        cubicTo(cx + r * 0.90f, cy + r * 0.90f, cx + r * 0.30f, cy + r * 1.08f, cx, cy + r * 1.02f)
                        cubicTo(cx - r * 0.30f, cy + r * 1.08f, cx - r * 0.90f, cy + r * 0.90f, cx - r * 0.98f, cy + r * 0.30f)
                        cubicTo(cx - r * 1.08f, cy - r * 0.35f, cx - r * 0.45f, cy - r * 0.85f, cx, cy - r * 1.15f)
                        close()
                    }
                    c.drawPath(peach, fill)
                    oval(c, cx - r * 0.38f, cy - r * 0.10f, r * 0.30f, r * 0.48f, withAlpha(0xFFFFD0DC.toInt(), (a * 0.55f).toInt()))
                    stroke(c, withAlpha(0xFFD9607E.toInt(), (a * 0.7f).toInt()), r * 0.08f)
                    c.drawPath(Path().apply { moveTo(cx, cy - r * 1.10f); quadTo(cx - r * 0.18f, cy, cx, cy + r * 0.94f) }, line)
                    drawLeaf(c, cx, cy - r * 1.10f, r * 1.15f, r * 0.44f, -28f, withAlpha(0xFF5DB673.toInt(), a), withAlpha(0xFF4AA562.toInt(), a))
                    drawLeaf(c, cx - r * 0.06f, cy - r * 1.10f, r * 0.85f, r * 0.34f, -150f, withAlpha(0xFF72C486.toInt(), a), withAlpha(0xFF58B471.toInt(), a))
                    drawStar(c, w * 0.80f, h * 0.26f, u * 0.036f, withAlpha(0xFFE8A33D.toInt(), a))
                }
            }
            CharShape.BASKET -> {
                sceneBg(c, w, h, 0xFFFDF3E0.toInt(), 0xFFFFFCF6.toInt(), 0xFFE0A030.toInt())
                popCenter(c, w, h) { a, _ ->
                    oval(c, w * 0.50f, h * 0.82f, u * 0.32f, u * 0.05f, withAlpha(0xFFEBDCC2.toInt(), a))
                    val cx = w * 0.50f
                    drawApple(c, cx - u * 0.14f, h * 0.50f, u * 0.105f, a, -8f)
                    circ(c, cx + u * 0.01f, h * 0.48f, u * 0.095f, withAlpha(0xFFF5B83D.toInt(), a))
                    circ(c, cx - u * 0.03f, h * 0.455f, u * 0.030f, withAlpha(0xFFFCE38A.toInt(), (a * 0.7f).toInt()))
                    circ(c, cx + u * 0.12f, h * 0.505f, u * 0.088f, withAlpha(0xFFF58CA6.toInt(), a))
                    stroke(c, withAlpha(0xFFB57E47.toInt(), a), u * 0.045f)
                    c.drawArc(RectF(cx - u * 0.24f, h * 0.28f, cx + u * 0.24f, h * 0.60f), 190f, 160f, false, line)
                    fill.style = Paint.Style.FILL
                    fill.color = withAlpha(0xFFD9A25C.toInt(), a)
                    c.drawPath(Path().apply {
                        moveTo(cx - u * 0.28f, h * 0.56f); lineTo(cx + u * 0.28f, h * 0.56f)
                        lineTo(cx + u * 0.21f, h * 0.80f); lineTo(cx - u * 0.21f, h * 0.80f); close()
                    }, fill)
                    rect(c, cx - u * 0.30f, h * 0.535f, cx + u * 0.30f, h * 0.585f, u * 0.025f, withAlpha(0xFFC48F52.toInt(), a))
                    stroke(c, withAlpha(0xFFA87339.toInt(), (a * 0.75f).toInt()), u * 0.016f)
                    for (i in 0..2) {
                        val yy = h * (0.63f + i * 0.055f)
                        c.drawLine(cx - u * 0.25f + i * u * 0.015f, yy, cx + u * 0.25f - i * u * 0.015f, yy, line)
                    }
                    for (i in -2..2) {
                        c.drawLine(cx + i * u * 0.09f, h * 0.585f, cx + i * u * 0.068f, h * 0.795f, line)
                    }
                }
            }
            else -> {}
        }
    }

    private fun drawBookScene(c: Canvas, w: Float, h: Float, kind: CharShape) {
        val u = min(w, h)
        when (kind) {
            CharShape.BOOK -> {
                sceneBg(c, w, h, 0xFFEAF0FF.toInt(), 0xFFFFFCF6.toInt(), 0xFF4868E0.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.50f; val cy = h * 0.52f
                    rect(c, cx - u * 0.32f, cy - u * 0.20f, cx + u * 0.32f, cy + u * 0.24f, u * 0.025f, withAlpha(0xFF3A56C4.toInt(), a))
                    rect(c, cx - u * 0.30f, cy - u * 0.21f, cx - u * 0.005f, cy + u * 0.20f, u * 0.02f, withAlpha(0xFFFFFFFF.toInt(), a))
                    rect(c, cx + u * 0.005f, cy - u * 0.21f, cx + u * 0.30f, cy + u * 0.20f, u * 0.02f, withAlpha(0xFFF7F9FF.toInt(), a))
                    stroke(c, withAlpha(0xFFB9C6E8.toInt(), a), u * 0.016f)
                    c.drawLine(cx, cy - u * 0.20f, cx, cy + u * 0.19f, line)
                    stroke(c, withAlpha(0xFF9FB0D8.toInt(), a), u * 0.016f)
                    for (i in 0..3) {
                        val yy = cy - u * 0.12f + i * u * 0.070f
                        c.drawLine(cx - u * 0.25f, yy, cx - u * 0.05f, yy, line)
                        c.drawLine(cx + u * 0.05f, yy, cx + u * 0.25f, yy, line)
                    }
                    rect(c, cx + u * 0.10f, cy - u * 0.23f, cx + u * 0.145f, cy + u * 0.10f, u * 0.010f, withAlpha(0xFFE8563A.toInt(), a))
                    drawStar(c, w * 0.20f, h * 0.24f, u * 0.040f, withAlpha(0xFFE8A33D.toInt(), a))
                    drawStar(c, w * 0.82f, h * 0.28f, u * 0.032f, withAlpha(0xFF4868E0.toInt(), a))
                }
            }
            CharShape.NOTEBOOK -> {
                sceneBg(c, w, h, 0xFFEAF0FF.toInt(), 0xFFFFFCF6.toInt(), 0xFF4868E0.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.50f; val cy = h * 0.52f
                    rect(c, cx - u * 0.20f, cy - u * 0.25f, cx + u * 0.22f, cy + u * 0.25f, u * 0.030f, withAlpha(0xFF4868E0.toInt(), a))
                    rect(c, cx - u * 0.20f, cy - u * 0.25f, cx - u * 0.14f, cy + u * 0.25f, u * 0.030f, withAlpha(0xFF3A56C4.toInt(), a))
                    stroke(c, withAlpha(0xFFD9E2F7.toInt(), a), u * 0.022f)
                    for (i in 0..5) {
                        val yy = cy - u * 0.20f + i * u * 0.08f
                        c.drawArc(RectF(cx - u * 0.25f, yy - u * 0.025f, cx - u * 0.12f, yy + u * 0.025f), 0f, 180f, false, line)
                    }
                    rect(c, cx - u * 0.06f, cy - u * 0.12f, cx + u * 0.16f, cy + u * 0.02f, u * 0.020f, withAlpha(0xFFFFFFFF.toInt(), a))
                    stroke(c, withAlpha(0xFF9FB0D8.toInt(), a), u * 0.016f)
                    c.drawLine(cx - u * 0.02f, cy - u * 0.07f, cx + u * 0.11f, cy - u * 0.07f, line)
                    c.drawLine(cx - u * 0.02f, cy - u * 0.03f, cx + u * 0.07f, cy - u * 0.03f, line)
                    drawStar(c, w * 0.82f, h * 0.26f, u * 0.045f, withAlpha(0xFFE8A33D.toInt(), a))
                    drawStar(c, w * 0.20f, h * 0.28f, u * 0.036f, withAlpha(0xFF4868E0.toInt(), a))
                }
            }
            CharShape.HOMEWORK -> {
                sceneBg(c, w, h, 0xFFE8F6F3.toInt(), 0xFFFFFCF6.toInt(), 0xFF2FA39A.toInt())
                popCenter(c, w, h) { a, _ ->
                    val cx = w * 0.46f; val cy = h * 0.54f
                    rect(c, cx - u * 0.26f, cy - u * 0.22f, cx + u * 0.26f, cy + u * 0.22f, u * 0.025f, withAlpha(0xFF2FA39A.toInt(), a))
                    rect(c, cx - u * 0.23f, cy - u * 0.19f, cx + u * 0.23f, cy + u * 0.19f, u * 0.015f, withAlpha(0xFFFFFFFF.toInt(), a))
                    stroke(c, withAlpha(0xFFC5E3DD.toInt(), a), u * 0.014f)
                    for (i in 0..3) {
                        val yy = cy - u * 0.11f + i * u * 0.075f
                        c.drawLine(cx - u * 0.18f, yy, cx + u * 0.18f, yy, line)
                    }
                    stroke(c, withAlpha(0xFF1FA37E.toInt(), a), u * 0.040f)
                    c.drawPath(Path().apply {
                        moveTo(cx - u * 0.10f, cy + u * 0.00f); lineTo(cx - u * 0.03f, cy + u * 0.07f); lineTo(cx + u * 0.12f, cy - u * 0.09f)
                    }, line)
                    c.save()
                    c.rotate(36f, cx + u * 0.24f, cy + u * 0.02f)
                    rect(c, cx + u * 0.20f, cy - u * 0.025f, cx + u * 0.42f, cy + u * 0.025f, u * 0.010f, withAlpha(0xFFF5C842.toInt(), a))
                    triangle(c, cx + u * 0.15f, cy - u * 0.025f, cx + u * 0.15f, cy + u * 0.025f, cx + u * 0.09f, cy, withAlpha(0xFFF5D9A8.toInt(), a))
                    triangle(c, cx + u * 0.115f, cy - u * 0.012f, cx + u * 0.115f, cy + u * 0.012f, cx + u * 0.085f, cy, withAlpha(0xFF3D4660.toInt(), a))
                    rect(c, cx + u * 0.40f, cy - u * 0.025f, cx + u * 0.45f, cy + u * 0.025f, u * 0.010f, withAlpha(0xFFF08A9A.toInt(), a))
                    c.restore()
                    drawStar(c, w * 0.82f, h * 0.24f, u * 0.040f, withAlpha(0xFFE8A33D.toInt(), a))
                }
            }
            else -> {}
        }
    }

    private fun drawManyFew(c: Canvas, w: Float, h: Float, many: Boolean) {
        val u = min(w, h)
        sceneBg(c, w, h, if (many) 0xFFFDF5DC.toInt() else 0xFFEAF0FF.toInt(), 0xFFFFFCF6.toInt(), if (many) 0xFFE0A030.toInt() else 0xFF4868E0.toInt())
        val colors = intArrayOf(0xFFE8563A.toInt(), 0xFFE8A33D.toInt(), 0xFFE8C93D.toInt(), 0xFF4E9E5B.toInt(), 0xFF4A90D9.toInt(), 0xFF8B6FD6.toInt(), 0xFFD9607E.toInt())
        oval(c, w * 0.50f, h * 0.82f, u * 0.36f, u * 0.055f, 0xFFEBDCC2.toInt())
        if (many) {
            val rows = intArrayOf(6, 7, 6)
            val ys = floatArrayOf(0.34f, 0.52f, 0.70f)
            var idx = 0
            for (r in 0..2) {
                val n = rows[r]
                val spacing = w * 0.80f / (n + 1)
                for (col in 1..n) {
                    val p = ep(0.02f + idx * 0.022f)
                    idx++
                    if (p <= 0f) continue
                    val s = popScale(p); val a = popAlpha(p)
                    val x = w * 0.10f + spacing * col
                    val y = h * ys[r] + (if (r == 1) 0f else h * 0.01f)
                    val rr = u * 0.055f * s
                    circ(c, x, y, rr, withAlpha(colors[idx % colors.size], a))
                    oval(c, x - rr * 0.30f, y - rr * 0.32f, rr * 0.26f, rr * 0.16f, withAlpha(0xFFFFFFFF.toInt(), (a * 0.5f).toInt()))
                }
            }
        } else {
            popCenter(c, w, h, 0.06f) { a, s ->
                val cx = w * 0.50f; val cy = h * 0.50f; val rr = u * 0.11f * s
                circ(c, cx, cy, rr, withAlpha(0xFFE8563A.toInt(), a))
                oval(c, cx - rr * 0.30f, cy - rr * 0.32f, rr * 0.26f, rr * 0.16f, withAlpha(0xFFFFFFFF.toInt(), (a * 0.5f).toInt()))
                circ(c, w * 0.30f, h * 0.64f, u * 0.014f, withAlpha(0xFFB9C6E8.toInt(), a))
                circ(c, w * 0.72f, h * 0.38f, u * 0.011f, withAlpha(0xFFB9C6E8.toInt(), a))
                drawStar(c, w * 0.70f, h * 0.70f, u * 0.036f, withAlpha(0xFF8FB0F0.toInt(), a))
            }
        }
    }
}
