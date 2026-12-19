package com.workbuddy.mitvlearn

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 英语情景单词舞台（纯 Canvas 矢量绘制，无位图素材）。
 *
 * 两个阶段：
 *  1. WORD：左侧单词卡（英文 + 中文 / 闯关模式隐藏中文）+ 右侧代码绘制苹果；支持 6 秒跟读倒计时环。
 *  2. DRAMA：纸艺果园短剧 —— 露西（Lucy）在苹果树下指苹果、接苹果、咬一口、举手开心，
 *     全部由骨骼姿态（手部 IK）、关键帧与过程动画驱动。
 *
 * 设计坐标固定 1600×600，绘制时按 View 实际宽高缩放。
 */
class EnglishStageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    enum class Phase { WORD, DISSOLVE, DRAMA }

    companion object {
        const val DISSOLVE_MS = 900L
        /** 短剧总时长（毫秒），与 EnglishLessonActivity 的排程保持一致。 */
        const val DRAMA_DURATION = 24150L

        private const val DW = 1600f
        private const val DH = 600f

        // 色板
        private const val C_INK = 0xFF1F2430.toInt()
        private const val C_INK2 = 0xFF5C6376.toInt()
        private const val C_INK3 = 0xFF9AA1B2.toInt()
        private const val C_INDIGO = 0xFF4868E0.toInt()
        private const val C_INDIGO_DEEP = 0xFF3A56C4.toInt()
        private const val C_INDIGO_SOFT = 0xFFE9EEFC.toInt()
        private const val C_BRAND = 0xFFE8563A.toInt()
        private const val C_BRAND_DEEP = 0xFFC9452A.toInt()
        private const val C_BRAND_SOFT = 0xFFFDECE7.toInt()
        private const val C_JADE = 0xFF1FA37E.toInt()
        private const val C_JADE_SOFT = 0xFFE3F4EE.toInt()
        private const val C_AMBER = 0xFFE8A33D.toInt()

        private const val C_APPLE = 0xFFE4473D.toInt()
        private const val C_SKIN = 0xFFFFD8B7.toInt()
        private const val C_SKIN_DARK = 0xFFE9B28E.toInt()
        private const val C_HAIR = 0xFF4B2E28.toInt()
        private const val C_HAIR_HI = 0xFF70463B.toInt()
        private const val C_DRESS = 0xFF5C7DCC.toInt()
        private const val C_DRESS_LIGHT = 0xFF8DA8E6.toInt()
        private const val C_YELLOW = 0xFFF6C453.toInt()
        private const val C_TRUNK = 0xFF8D5B3F.toInt()
        private const val C_TRUNK_DARK = 0xFF6F452D.toInt()
        private const val C_LEAF = 0xFF5EAE67.toInt()
        private const val C_LEAF_DARK = 0xFF3F8A55.toInt()
        private const val C_LEAF_LIGHT = 0xFF82CE83.toInt()
        private const val C_SHOE = 0xFF8B4A2F.toInt()
        private const val C_SHOE_HI = 0xFFAD6B4A.toInt()

        // 树冠三组叶团（x, y, r 三元组）
        private val CANOPY_DARK = floatArrayOf(
            880f, 260f, 82f, 985f, 190f, 92f, 1105f, 150f, 102f, 1245f, 178f, 98f,
            1380f, 236f, 92f, 1445f, 310f, 78f, 1315f, 315f, 86f, 1150f, 282f, 88f,
            1000f, 300f, 82f, 820f, 318f, 58f, 1055f, 235f, 86f
        )
        private val CANOPY_MID = floatArrayOf(
            900f, 232f, 58f, 1005f, 168f, 64f, 1110f, 128f, 70f, 1240f, 156f, 66f,
            1360f, 215f, 60f, 1405f, 278f, 50f, 1262f, 268f, 56f, 1085f, 232f, 58f,
            965f, 256f, 54f, 1200f, 208f, 54f
        )
        private val CANOPY_LIGHT = floatArrayOf(
            900f, 202f, 30f, 1020f, 145f, 36f, 1140f, 110f, 38f, 1258f, 150f, 32f,
            1340f, 205f, 28f, 1062f, 192f, 26f, 980f, 228f, 22f, 1188f, 190f, 24f
        )
        private val TREE_APPLES = floatArrayOf(
            985f, 210f, 26f, 1185f, 204f, 30f, 1332f, 250f, 27f, 1030f, 300f, 25f,
            1408f, 330f, 24f, 940f, 248f, 23f, 1262f, 305f, 24f
        )
        private val STAR_POS = floatArrayOf(
            948f, 196f, 20f, 1280f, 176f, 15f, 1300f, 398f, 18f, 948f, 390f, 14f
        )
        private val FLOWERS = floatArrayOf(
            140f, 470f, 1f, 235f, 498f, 0.85f, 330f, 462f, 0.9f, 700f, 505f, 0.8f,
            1480f, 480f, 0.95f, 1330f, 520f, 0.8f, 90f, 540f, 0.75f
        )
        private val TUFTS = floatArrayOf(
            200f, 520f, 0.9f, 420f, 540f, 0.8f, 640f, 522f, 0.9f, 790f, 554f, 0.7f,
            860f, 505f, 0.8f, 1420f, 530f, 0.9f, 1540f, 548f, 0.85f, 1220f, 560f, 0.8f,
            520f, 485f, 0.7f, 60f, 505f, 0.8f
        )
    }

    var phase: Phase = Phase.WORD
        private set

    private var showChinese = true
    private var quizMode = false
    private var wordStart = 0L
    private var dissolveStart = 0L
    private var dramaStart = 0L
    private var countdownStart = -1L
    private var countdownDur = 6000L
    private var shakeStart = -99999L
    private var pulseStart = -99999L
    private var chineseRevealStart = -99999L
    private var looping = false
    /** 暂停时钟：暂停期间画面时间冻结（闯关短剧逐句暂停用）。 */
    private var pausedTotal = 0L
    private var pauseRealStart = -1L
    /** 短剧定格时间点（短剧内绝对毫秒）：帧循环走到该时间点时精确暂停并通知外部。 */
    private var pauseAtMs = -1L
    /** 到达定格点时的回调（主线程）。 */
    var onPausePoint: (() -> Unit)? = null

    // 画笔与复用对象
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private val path = Path()
    private val tmpPath = Path()
    private val bitePath = Path()
    private val oval = RectF()
    private val rect = RectF()
    private val leftCard = RectF(28f, 24f, 636f, 576f)
    private val rightCard = RectF(652f, 24f, 1572f, 576f)
    private val skyShader = LinearGradient(
        0f, 0f, 0f, 440f,
        0xFFC4E7FA.toInt(), 0xFFFFF2DA.toInt(), Shader.TileMode.CLAMP
    )
    private val groundShader = LinearGradient(
        0f, 430f, 0f, 600f,
        0xFFA9D989.toInt(), 0xFF7DBD61.toInt(), Shader.TileMode.CLAMP
    )
    private val stageBg = LinearGradient(
        0f, 0f, DW, DH,
        0xFFFBF6EC.toInt(), 0xFFFFF2E0.toInt(), Shader.TileMode.CLAMP
    )

    /** 舞台虚拟时钟（毫秒）：暂停时冻结，恢复后从冻结处继续。 */
    private val now: Long get() =
        (if (pauseRealStart >= 0L) pauseRealStart else SystemClock.uptimeMillis()) - pausedTotal

    private fun resetClockPause() {
        pausedTotal = 0L
        pauseRealStart = -1L
        pauseAtMs = -1L
    }

    /** 设置短剧自动定格点（短剧绝对时间，毫秒）；传负数取消。在帧循环内按虚拟时钟精确触发。 */
    fun setPausePoint(atMs: Long) {
        pauseAtMs = atMs
    }

    fun clearPausePoint() {
        pauseAtMs = -1L
    }

    /** 暂停动画（冻结在当前帧），配合 [resumeAnimation] 使用。 */
    fun pauseAnimation() {
        if (pauseRealStart >= 0L) return
        pauseRealStart = SystemClock.uptimeMillis()
        removeCallbacks(frame)
        looping = false
        invalidate()
    }

    /** 从暂停处继续播放动画。 */
    fun resumeAnimation() {
        if (pauseRealStart < 0L) return
        pausedTotal += SystemClock.uptimeMillis() - pauseRealStart
        pauseRealStart = -1L
        invalidate()
        ensureLoop()
    }

    /** 短剧当前已播放时间（毫秒，虚拟时钟；暂停期间不变）。 */
    fun dramaTimeMs(): Long =
        if (phase == Phase.DRAMA) (now - dramaStart).coerceAtLeast(0L) else 0L

    private val frame = object : Runnable {
        override fun run() {
            looping = false
            if (pauseRealStart >= 0L) return
            if (phase == Phase.DRAMA && pauseAtMs >= 0L && now - dramaStart >= pauseAtMs) {
                pauseAtMs = -1L
                pauseAnimation()
                onPausePoint?.invoke()
                return
            }
            invalidate()
            val n = now
            val alive = when (phase) {
                Phase.WORD -> true
                Phase.DISSOLVE -> n - dissolveStart < 1200L
                Phase.DRAMA -> n - dramaStart < DRAMA_DURATION + 150L
            }
            if (alive) ensureLoop()
        }
    }

    private fun ensureLoop() {
        if (!looping && isAttachedToWindow && pauseRealStart < 0L) {
            looping = true
            postOnAnimation(frame)
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        removeCallbacks(frame)
        looping = false
    }

    // ---------------- 对外控制 ----------------

    fun showWord(showZh: Boolean, quiz: Boolean) {
        resetClockPause()
        showChinese = showZh
        quizMode = quiz
        phase = Phase.WORD
        wordStart = now
        countdownStart = -1L
        shakeStart = -99999L
        pulseStart = -99999L
        chineseRevealStart = if (showZh) wordStart else -99999L
        invalidate()
        ensureLoop()
    }

    fun revealChinese() {
        if (showChinese) return
        showChinese = true
        chineseRevealStart = now
        invalidate()
    }

    fun hideChinese() {
        showChinese = false
        chineseRevealStart = -99999L
        invalidate()
    }

    fun pulseWord() {
        pulseStart = now
        invalidate()
    }

    fun shakeWord() {
        shakeStart = now
        invalidate()
    }

    fun startCountdown(durationMs: Long) {
        countdownStart = now
        countdownDur = durationMs
        invalidate()
        ensureLoop()
    }

    fun stopCountdown() {
        countdownStart = -1L
        invalidate()
    }

    fun startDissolve() {
        phase = Phase.DISSOLVE
        dissolveStart = now
        countdownStart = -1L
        invalidate()
        ensureLoop()
    }

    fun startDrama() {
        resetClockPause()
        phase = Phase.DRAMA
        dramaStart = now
        invalidate()
        ensureLoop()
    }

    // ---------------- 绘制入口 ----------------

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        canvas.save()
        canvas.scale(w / DW, h / DH)
        when (phase) {
            Phase.WORD -> drawWordScene(canvas)
            Phase.DISSOLVE -> drawDissolve(canvas)
            Phase.DRAMA -> drawDramaScene(canvas, (now - dramaStart).coerceAtLeast(0L))
        }
        canvas.restore()
    }

    // =====================================================================
    //  第一阶段：单词卡 + 苹果图
    // =====================================================================

    private fun drawWordScene(c: Canvas) {
        val tNow = now
        val wt = (tNow - wordStart).toFloat()
        // 背景
        // 背景（注意：Paint 的 alpha 会调制 shader，必须先把颜色重置为不透明白，否则天空会随上一帧遗留的 alpha 闪烁变色）
        fill.color = 0xFFFFFFFF.toInt()
        fill.shader = stageBg
        c.drawRect(0f, 0f, DW, DH, fill)
        fill.shader = null
        fill.color = 0x32FFF0D6
        c.drawCircle(120f, 640f, 270f, fill)
        fill.color = 0x2EEDF0FF
        c.drawCircle(1500f, -30f, 250f, fill)
        fill.color = 0x22D9C9AE.toInt()
        for (i in 0 until 7) {
            for (j in 0 until 4) {
                c.drawCircle(720f + i * 26f, 40f + j * 26f, 3.2f, fill)
            }
        }

        val enter = easeOutCubic((wt / 430f).coerceIn(0f, 1f))
        val slide = (1f - enter) * 22f

        c.save()
        c.translate(0f, slide)

        // 左卡（单词）
        fill.color = 0x1E1F2430
        rect.set(30f, 34f, 638f, 586f)
        c.drawRoundRect(rect, 44f, 44f, fill)
        fill.color = 0xFFFFFFFF.toInt()
        c.drawRoundRect(leftCard, 42f, 42f, fill)
        stroke.color = 0xFFEDE1D0.toInt()
        stroke.strokeWidth = 2.2f
        c.drawRoundRect(leftCard, 42f, 42f, stroke)

        // 右卡（图画）
        fill.color = 0x1E1F2430
        rect.set(654f, 34f, 1574f, 586f)
        c.drawRoundRect(rect, 44f, 44f, fill)
        val picShader = LinearGradient(
            652f, 24f, 1572f, 576f,
            0xFFFFF8EB.toInt(), 0xFFFFE9CF.toInt(), Shader.TileMode.CLAMP
        )
        fill.color = 0xFFFFFFFF.toInt()
        fill.shader = picShader
        c.drawRoundRect(rightCard, 42f, 42f, fill)
        fill.shader = null
        stroke.color = 0xFFF3E1C6.toInt()
        stroke.strokeWidth = 2.2f
        c.drawRoundRect(rightCard, 42f, 42f, stroke)

        // 右卡装饰：圆环 + 暖白光斑
        val cxPic = 1112f
        val cyPic = 302f
        fill.color = 0xCCFFFCF6.toInt()
        c.drawCircle(cxPic, cyPic, 212f, fill)
        stroke.color = 0xAAF1DDC0.toInt()
        stroke.strokeWidth = 2.6f
        c.drawCircle(cxPic, cyPic, 232f, stroke)
        fill.color = 0x55E8B78A
        for (i in 0 until 10) {
            val a = i * (2f * PI / 10f).toFloat() + wt * 0.0004f
            c.drawCircle(cxPic + cos(a) * 252f, cyPic + sin(a) * 252f, 3.2f, fill)
        }

        // 左卡：顶部胶囊
        val tag = "今日单词"
        textPaint.textSize = 25f
        textPaint.color = C_INDIGO_DEEP
        val tagW = textPaint.measureText(tag) + 54f
        rect.set(332f - tagW / 2f, 70f, 332f + tagW / 2f, 112f)
        fill.color = C_INDIGO_SOFT
        c.drawRoundRect(rect, 21f, 21f, fill)
        c.drawText(tag, 332f, 100f, textPaint)

        // 单词（带脉冲与错误抖动）
        val pulseT = (tNow - pulseStart).toFloat()
        val pulse = if (pulseT in 0f..420f) sin((pulseT / 420f) * PI).toFloat() * 0.05f else 0f
        val shakeT = (tNow - shakeStart).toFloat()
        val shakeX = if (shakeT in 0f..420f) sin(shakeT * 0.055f) * 10f * (1f - shakeT / 420f) else 0f
        c.save()
        c.translate(shakeX, 0f)
        c.scale(1f + pulse, 1f + pulse, 332f, 262f)
        drawTextCenter(c, "apple", 332f, 264f, 148f, C_INK)
        c.restore()

        // 中文翻译 / 闯关提示胶囊
        val pillCy = 394f
        if (showChinese) {
            var pop = 1f
            val ct = (tNow - chineseRevealStart).toFloat()
            if (ct in 0f..380f) {
                val u = ct / 380f
                pop = 0.55f + 0.45f * easeOutBack(u) + 0.10f * sin(u * PI).toFloat()
            }
            val label = "苹果"
            c.save()
            c.scale(pop, pop, 332f, pillCy)
            textPaint.textSize = 58f
            textPaint.color = C_BRAND_DEEP
            val tw = textPaint.measureText(label) + 84f
            rect.set(332f - tw / 2f, pillCy - 38f, 332f + tw / 2f, pillCy + 38f)
            fill.color = C_BRAND_SOFT
            c.drawRoundRect(rect, 36f, 36f, fill)
            c.drawText(label, 332f, pillCy + 20f, textPaint)
            c.restore()
        } else {
            c.save()
            val scaleBreathe = 1f + 0.02f * sin(wt * 0.003f).toFloat()
            c.scale(scaleBreathe, scaleBreathe, 332f, pillCy)
            val label = "读给爸爸妈妈听"
            textPaint.textSize = 27f
            textPaint.color = C_INDIGO_DEEP
            val tw = textPaint.measureText(label) + 58f
            rect.set(332f - tw / 2f, pillCy - 29f, 332f + tw / 2f, pillCy + 29f)
            fill.color = C_INDIGO_SOFT
            c.drawRoundRect(rect, 29f, 29f, fill)
            c.drawText(label, 332f, pillCy + 10f, textPaint)
            c.restore()
        }

        // 倒计时环或底部提示
        val cdRaw = countdownStart.takeIf { it > 0 }?.let { ((tNow - it).toFloat() / countdownDur).coerceIn(0f, 1f) }
        if (cdRaw != null) {
            val ringCx = 332f
            val ringCy = 476f
            val rr = 34f
            stroke.color = 0xFFE8E0D2.toInt()
            stroke.strokeWidth = 9f
            c.drawCircle(ringCx, ringCy, rr, stroke)
            stroke.color = C_JADE
            stroke.strokeWidth = 9f
            oval.set(ringCx - rr, ringCy - rr, ringCx + rr, ringCy + rr)
            c.drawArc(oval, -90f, 360f * cdRaw, false, stroke)
            val remain = max(1, (countdownDur * (1f - cdRaw) / 1000f + 0.99f).toInt())
            drawTextCenter(c, remain.toString(), ringCx, ringCy, 32f, C_INK)
            drawTextCenter(c, "跟读倒计时 · 按确定键跳过", 332f, 545f, 22f, C_INK3, bold = false)
        } else {
            val hint = when {
                quizMode && showChinese -> "答对啦！一起看看小故事吧"
                quizMode -> "看英文，读给爸爸妈妈听"
                else -> "先听一听，再大声跟读"
            }
            val hintColor = when {
                quizMode && showChinese -> C_JADE
                quizMode -> C_INDIGO_DEEP
                else -> C_INK3
            }
            drawTextCenter(c, hint, 332f, 545f, 22f, hintColor, bold = false)
        }

        // 右侧苹果
        val bob = sin(wt * 0.0022f).toFloat() * 7f
        val rot = sin(wt * 0.0014f).toFloat() * 2.6f
        fill.color = 0x28A9763F
        oval.set(cxPic - 104f, 490f + bob * 0.3f - 18f, cxPic + 104f, 490f + bob * 0.3f + 18f)
        c.drawOval(oval, fill)
        drawApple(
            c, cxPic, 302f + bob, 138f * (1f + pulse), rotDeg = rot, bitten = false,
            leafSway = sin(wt * 0.003f).toFloat(), alpha = 255
        )
        // 苹果周围闪烁星点
        for (i in 0 until 4) {
            val px = STAR_POS[i * 3]
            val py = STAR_POS[i * 3 + 1]
            val sz = STAR_POS[i * 3 + 2]
            val tw = 0.55f + 0.45f * sin(wt * 0.0045f + i * 1.7f).toFloat()
            drawSparkle(c, px, py, sz * (0.8f + 0.3f * tw), (200f * tw).toInt(), 0xFFFFD166.toInt())
        }

        c.restore()
    }

    private fun drawDissolve(c: Canvas) {
        val tNow = now
        val raw = ((tNow - dissolveStart).toFloat() / DISSOLVE_MS).coerceIn(0f, 1f)
        val p = smooth(raw)
        val alpha = ((1f - p) * 255f).toInt().coerceIn(0, 255)
        c.saveLayerAlpha(null, alpha, Canvas.ALL_SAVE_FLAG)
        val sc = 1f + 0.075f * p
        c.scale(sc, sc, 800f, 300f)
        drawWordScene(c)
        c.restore()

        // 彩色光点向四周飞散
        val colors = intArrayOf(C_INDIGO, C_BRAND, C_JADE, C_AMBER, 0xFFFFD166.toInt())
        val tMs = raw * DISSOLVE_MS
        for (i in 0 until 26) {
            val ang = i * 0.9f + 0.4f
            val speed = 0.16f + (i % 5) * 0.05f
            val dist = speed * tMs
            val x = 800f + cos(ang) * dist * 1.4f
            val y = 300f + sin(ang) * dist * 0.8f
            fill.color = withAlpha(colors[i % colors.size], ((1f - raw) * 210f).toInt())
            c.drawCircle(x, y, 5f + (i % 3) * 2.5f, fill)
        }
        // 尾段提升到暖白，衔接短剧开场
        val flash = smooth(((raw - 0.42f) / 0.58f).coerceIn(0f, 1f))
        fill.color = withAlpha(0xFFFFF9EF.toInt(), (flash * 255f).toInt())
        c.drawRect(0f, 0f, DW, DH, fill)
    }

    // =====================================================================
    //  第二阶段：纸艺果园短剧
    // =====================================================================

    private fun drawDramaScene(c: Canvas, tMs: Long) {
        val t = (tMs / 1000f).coerceAtMost(DRAMA_DURATION / 1000f)

        // 天空（重置 paint 颜色为不透明白，避免上一帧遗留 alpha 调制天空渐变造成闪烁）
        fill.color = 0xFFFFFFFF.toInt()
        fill.shader = skyShader
        c.drawRect(0f, 0f, DW, 460f, fill)
        fill.shader = null
        drawSun(c, t)
        drawCloud(c, 540f + sin(t * 0.15f).toFloat() * 16f, 102f, 1.0f)
        drawCloud(c, 930f + sin(t * 0.12f + 1f).toFloat() * 14f, 72f, 0.78f)
        drawCloud(c, 1300f + sin(t * 0.10f + 2f).toFloat() * 12f, 118f, 0.62f)

        // 远处树林与山坡
        fill.color = 0xFFB9E0BD.toInt()
        path.reset()
        path.moveTo(0f, 468f)
        path.cubicTo(170f, 392f, 330f, 428f, 520f, 440f)
        path.cubicTo(760f, 450f, 900f, 384f, 1170f, 422f)
        path.cubicTo(1380f, 444f, 1500f, 418f, 1600f, 438f)
        path.lineTo(1600f, 600f)
        path.lineTo(0f, 600f)
        path.close()
        c.drawPath(path, fill)
        fill.color = 0xFFA2D6A5.toInt()
        path.reset()
        path.moveTo(0f, 488f)
        path.cubicTo(240f, 436f, 470f, 470f, 700f, 462f)
        path.cubicTo(980f, 452f, 1200f, 468f, 1600f, 446f)
        path.lineTo(1600f, 600f)
        path.lineTo(0f, 600f)
        path.close()
        c.drawPath(path, fill)
        // 远景小树
        drawMiniTree(c, 120f, 430f, 0.65f)
        drawMiniTree(c, 250f, 446f, 0.5f)
        drawMiniTree(c, 1490f, 436f, 0.62f)
        drawMiniTree(c, 1380f, 452f, 0.48f)

        // 草地
        fill.color = 0xFFFFFFFF.toInt()
        fill.shader = groundShader
        path.reset()
        path.moveTo(0f, 450f)
        path.cubicTo(240f, 432f, 470f, 456f, 720f, 442f)
        path.cubicTo(980f, 430f, 1220f, 446f, 1600f, 424f)
        path.lineTo(1600f, 600f)
        path.lineTo(0f, 600f)
        path.close()
        c.drawPath(path, fill)
        fill.shader = null
        // 草地亮带
        fill.color = 0x33FFFFD0
        path.reset()
        path.moveTo(0f, 462f)
        path.cubicTo(250f, 446f, 500f, 468f, 760f, 454f)
        path.cubicTo(1000f, 442f, 1220f, 458f, 1600f, 438f)
        path.lineTo(1600f, 466f)
        path.cubicTo(1220f, 482f, 980f, 468f, 740f, 480f)
        path.cubicTo(480f, 494f, 240f, 472f, 0f, 490f)
        path.close()
        c.drawPath(path, fill)
        // 树下淡土径
        fill.color = 0x2ED2AE7E
        oval.set(830f, 520f, 1450f, 586f)
        c.drawOval(oval, fill)

        drawFlowersAndGrass(c, t)

        // 飘落的叶子
        for (i in 0 until 4) {
            val lx = 300f + i * 330f + sin(t * 0.7f + i * 1.3f).toFloat() * 46f - (t * 16f) % 120f
            val ly = ((t * (20f + i * 4f) + i * 150f) % 520f) + 40f
            drawFloatingLeaf(c, lx, ly, 0.7f + (i % 2) * 0.25f, t * 1.4f + i)
        }

        // 蝴蝶
        drawButterfly(c, 350f + sin(t * 0.9f).toFloat() * 60f, 420f + sin(t * 1.7f).toFloat() * 24f, t, 0xFFFFD166.toInt())
        drawButterfly(c, 1480f + cos(t * 0.7f).toFloat() * 50f, 395f + sin(t * 1.3f + 1f).toFloat() * 20f, t, 0xFFFF9FB2.toInt())

        // 苹果树（含树上的苹果）
        drawTree(c, t)

        // 飞鸟（尾声掠过）
        if (t > 15.2f) {
            for (k in 0 until 2) {
                val bx = 1650f - (t - 15.2f) * 78f - k * 95f
                val by = 96f + k * 28f + sin(t * 3.4f + k).toFloat() * 6f
                if (bx > -40f && bx < 1640f) drawBird(c, bx, by, 1.0f - k * 0.18f, t)
            }
        }

        // 露西的落影
        val rootX = rootXAt(t)
        val rootY = rootYAt(t)
        val hop = rootY - 552f
        val shadowScale = (1f + hop / 90f).coerceIn(0.72f, 1.08f)
        fill.color = withAlpha(0x1E2F6B3A, 76)
        oval.set(rootX - 82f * shadowScale, 553f - 15f, rootX + 82f * shadowScale, 553f + 16f)
        c.drawOval(oval, fill)

        // 下落的苹果（在落影之后、人物之前）
        if (t >= 6.65f && t < 7.35f) {
            val u = ((t - 6.65f) / 0.70f).coerceIn(0f, 1f)
            val ax = 842f + (528f - 842f) * (u * 0.55f + 0.45f * u * u)
            val ay = 292f + (406f - 292f) * (u * u)
            drawApple(c, ax, ay, 34f, rotDeg = 240f * u, bitten = false, leafSway = sin(t * 18f).toFloat() * 0.5f)
        }

        // 露西
        drawLucy(c, t, rootX, rootY)

        // 特效层
        drawDramaFx(c, t, rootX, rootY)

        // 开场由暖白淡入
        val fade = 1f - smooth((t / 0.38f).coerceIn(0f, 1f))
        if (fade > 0.002f) {
            fill.color = withAlpha(0xFFFFF9EF.toInt(), (fade * 255f).toInt())
            c.drawRect(0f, 0f, DW, DH, fill)
        }
    }

    // ---------------- 背景元素 ----------------

    private fun drawSun(c: Canvas, t: Float) {
        val cx = 248f
        val cy = 96f
        fill.color = withAlpha(0xFFFFDF9C.toInt(), 22)
        c.drawCircle(cx, cy, 172f, fill)
        fill.color = withAlpha(0xFFFFDF9C.toInt(), 34)
        c.drawCircle(cx, cy, 126f, fill)
        fill.color = withAlpha(0xFFFFE4A8.toInt(), 58)
        c.drawCircle(cx, cy, 88f, fill)
        fill.color = 0xFFFFE7A6.toInt()
        c.drawCircle(cx, cy, 58f, fill)
        fill.color = 0xB3FFF4D4.toInt()
        c.drawCircle(cx - 14f, cy - 16f, 22f, fill)
        // 缓慢旋转的细光芒
        stroke.color = withAlpha(0xFFFFE1A0.toInt(), 70)
        stroke.strokeWidth = 4f
        for (i in 0 until 8) {
            val a = i * (PI / 4) + sin(t * 0.25f).toFloat() * 0.12f
            val r1 = 76f
            val r2 = 96f + 6f * sin(t * 0.8f + i).toFloat()
            c.drawLine(
                cx + cos(a).toFloat() * r1, cy + sin(a).toFloat() * r1,
                cx + cos(a).toFloat() * r2, cy + sin(a).toFloat() * r2, stroke
            )
        }
    }

    private fun drawCloud(c: Canvas, cx: Float, cy: Float, scale: Float) {
        val blobs = floatArrayOf(
            0f, 0f, 40f, -44f, 10f, 30f, 42f, 12f, 32f, -80f, 16f, 24f, 80f, 18f, 22f, 10f, -16f, 30f
        )
        // 底部阴影
        fill.color = 0x99D4E6F0.toInt()
        for (i in 0 until 6) {
            val bx = cx + blobs[i * 3] * scale
            val by = cy + blobs[i * 3 + 1] * scale + 7f * scale
            c.drawCircle(bx, by, blobs[i * 3 + 2] * scale, fill)
        }
        fill.color = 0xF2FFFFFF.toInt()
        for (i in 0 until 6) {
            val bx = cx + blobs[i * 3] * scale
            val by = cy + blobs[i * 3 + 1] * scale
            c.drawCircle(bx, by, blobs[i * 3 + 2] * scale, fill)
        }
    }

    private fun drawMiniTree(c: Canvas, x: Float, y: Float, s: Float) {
        stroke.color = withAlpha(C_TRUNK.toInt(), 190)
        stroke.strokeWidth = 8f * s
        c.drawLine(x, y, x, y - 34f * s, stroke)
        fill.color = withAlpha(0xFF69B978.toInt(), 210)
        c.drawCircle(x - 15f * s, y - 40f * s, 20f * s, fill)
        c.drawCircle(x + 14f * s, y - 40f * s, 19f * s, fill)
        fill.color = withAlpha(0xFF86CE8C.toInt(), 220)
        c.drawCircle(x, y - 54f * s, 22f * s, fill)
        fill.color = withAlpha(0xFFA5DDA6.toInt(), 150)
        c.drawCircle(x - 7f * s, y - 60f * s, 10f * s, fill)
    }

    private fun drawFlowersAndGrass(c: Canvas, t: Float) {
        // 草丛
        for (i in 0 until TUFTS.size / 3) {
            val x = TUFTS[i * 3]
            val y = TUFTS[i * 3 + 1]
            val s = TUFTS[i * 3 + 2]
            val sway = sin(t * 1.6f + i).toFloat() * 3.5f * s
            stroke.color = 0x994F9A52.toInt()
            stroke.strokeWidth = 3.4f * s
            c.drawLine(x, y, x - 8f * s + sway * 0.4f, y - 20f * s, stroke)
            c.drawLine(x, y, x + sway, y - 26f * s, stroke)
            c.drawLine(x, y, x + 9f * s + sway * 0.4f, y - 19f * s, stroke)
        }
        // 小花
        val petalColors = intArrayOf(0xFFFFFDF6.toInt(), 0xFFFFD166.toInt(), 0xFFFFB5C2.toInt())
        for (i in 0 until FLOWERS.size / 3) {
            val x = FLOWERS[i * 3]
            val y = FLOWERS[i * 3 + 1]
            val s = FLOWERS[i * 3 + 2]
            val sway = sin(t * 1.3f + i * 0.8f).toFloat() * 3f * s
            val hy = y - 22f * s
            stroke.color = 0xFF4F9A52.toInt()
            stroke.strokeWidth = 2.8f * s
            c.drawLine(x, y, x + sway, hy, stroke)
            val pc = petalColors[i % petalColors.size]
            fill.color = pc
            for (p in 0 until 5) {
                val a = p * (2 * PI / 5) + i * 0.4f
                c.drawCircle(
                    x + sway + cos(a).toFloat() * 6.5f * s,
                    hy + sin(a).toFloat() * 6.5f * s,
                    5.2f * s, fill
                )
            }
            fill.color = 0xFFF4A62A.toInt()
            c.drawCircle(x + sway, hy, 3.6f * s, fill)
        }
    }

    private fun drawFloatingLeaf(c: Canvas, x: Float, y: Float, s: Float, rot: Float) {
        c.save()
        c.translate(x, y)
        c.rotate((rot * 40f) % 360f)
        c.scale(s, s)
        fill.color = withAlpha(0xFF7CC77F.toInt(), 200)
        path.reset()
        path.moveTo(-15f, 0f)
        path.cubicTo(-7f, -10f, 7f, -10f, 15f, 0f)
        path.cubicTo(7f, 10f, -7f, 10f, -15f, 0f)
        path.close()
        c.drawPath(path, fill)
        stroke.color = withAlpha(0xFF4E965A.toInt(), 170)
        stroke.strokeWidth = 1.8f
        c.drawLine(-12f, 0f, 12f, 0f, stroke)
        c.restore()
    }

    private fun drawButterfly(c: Canvas, x: Float, y: Float, t: Float, color: Int) {
        val flap = sin(t * 16f).toFloat()
        val wing = 0.55f + 0.45f * abs(flap)
        c.save()
        c.translate(x, y)
        c.rotate(-14f + sin(t * 3f).toFloat() * 10f)
        // 左翅
        c.save()
        c.scale(wing, 1f)
        fill.color = color
        oval.set(-22f, -16f, -2f, 2f)
        c.drawOval(oval, fill)
        fill.color = withAlpha(color, 190)
        oval.set(-16f, 0f, -3f, 12f)
        c.drawOval(oval, fill)
        c.restore()
        // 右翅
        c.save()
        c.scale(wing, 1f)
        fill.color = color
        oval.set(2f, -16f, 22f, 2f)
        c.drawOval(oval, fill)
        fill.color = withAlpha(color, 190)
        oval.set(3f, 0f, 16f, 12f)
        c.drawOval(oval, fill)
        c.restore()
        // 身体与触角
        stroke.color = 0xFF4A3A34.toInt()
        stroke.strokeWidth = 3.4f
        c.drawLine(0f, -10f, 0f, 10f, stroke)
        stroke.strokeWidth = 1.8f
        c.drawLine(0f, -10f, -5f, -17f, stroke)
        c.drawLine(0f, -10f, 5f, -17f, stroke)
        c.restore()
    }

    private fun drawBird(c: Canvas, x: Float, y: Float, s: Float, t: Float) {
        val flap = sin(t * 6f + x * 0.01f).toFloat() * 7f
        stroke.color = 0xC04C6B7A.toInt()
        stroke.strokeWidth = 4.6f * s
        path.reset()
        path.moveTo(x - 22f * s, y + flap * 0.5f)
        path.quadTo(x - 9f * s, y - 8f * s - flap * 0.6f, x, y)
        path.quadTo(x + 9f * s, y - 8f * s - flap * 0.6f, x + 22f * s, y + flap * 0.5f)
        c.drawPath(path, stroke)
    }

    // ---------------- 苹果树 ----------------

    private fun drawTree(c: Canvas, t: Float) {
        // 树影
        fill.color = 0x302F6B3A
        oval.set(770f, 538f, 1480f, 592f)
        c.drawOval(oval, fill)

        // 树根
        stroke.color = C_TRUNK
        stroke.strokeWidth = 26f
        c.drawLine(1110f, 548f, 1040f, 574f, stroke)
        c.drawLine(1118f, 548f, 1200f, 576f, stroke)
        c.drawLine(1114f, 550f, 1126f, 582f, stroke)
        stroke.color = C_TRUNK_DARK
        stroke.strokeWidth = 8f
        c.drawLine(1100f, 566f, 1062f, 578f, stroke)
        c.drawLine(1130f, 566f, 1176f, 580f, stroke)

        // 主干
        stroke.color = C_TRUNK
        stroke.strokeWidth = 62f
        path.reset()
        path.moveTo(1116f, 560f)
        path.cubicTo(1084f, 520f, 1110f, 468f, 1102f, 410f)
        path.cubicTo(1096f, 372f, 1112f, 346f, 1098f, 316f)
        c.drawPath(path, stroke)
        // 受光面 / 背光面
        stroke.color = 0x66C08A61
        stroke.strokeWidth = 16f
        path.reset()
        path.moveTo(1094f, 552f)
        path.cubicTo(1070f, 512f, 1092f, 466f, 1084f, 410f)
        c.drawPath(path, stroke)
        stroke.color = 0x5570462C
        stroke.strokeWidth = 13f
        path.reset()
        path.moveTo(1140f, 540f)
        path.cubicTo(1116f, 500f, 1134f, 448f, 1122f, 392f)
        c.drawPath(path, stroke)
        // 树皮纹
        stroke.color = 0x8870462C.toInt()
        stroke.strokeWidth = 4f
        c.drawLine(1100f, 500f, 1090f, 468f, stroke)
        c.drawLine(1116f, 474f, 1106f, 446f, stroke)
        c.drawLine(1090f, 440f, 1102f, 420f, stroke)
        c.drawLine(1132f, 464f, 1120f, 436f, stroke)

        // 主枝
        stroke.color = C_TRUNK
        stroke.strokeWidth = 34f
        path.reset()
        path.moveTo(1100f, 338f)
        path.cubicTo(1030f, 306f, 960f, 288f, 900f, 270f)
        c.drawPath(path, stroke)
        path.reset()
        path.moveTo(1104f, 330f)
        path.cubicTo(1180f, 290f, 1240f, 268f, 1310f, 250f)
        c.drawPath(path, stroke)
        path.reset()
        path.moveTo(1100f, 318f)
        path.cubicTo(1102f, 260f, 1100f, 215f, 1104f, 170f)
        c.drawPath(path, stroke)
        stroke.strokeWidth = 15f
        stroke.color = 0xFF9A6647.toInt()
        c.drawLine(1030f, 306f, 990f, 282f, stroke)
        c.drawLine(1182f, 286f, 1215f, 268f, stroke)
        stroke.strokeWidth = 7f
        // 挂目标苹果的小枝
        c.drawLine(905f, 272f, 856f, 268f, stroke)
        c.drawLine(856f, 268f, 842f, 276f, stroke)

        // 树冠：深 / 中 / 亮 三层，轻微摇摆
        drawClusters(c, CANOPY_DARK, 0xFF3F8A55.toInt(), t, 0f)
        drawClusters(c, CANOPY_MID, 0xFF57AC68.toInt(), t, 1.5f)
        drawClusters(c, CANOPY_LIGHT, 0xFF80CC81.toInt(), t, 3.1f)

        // 树上普通苹果（随风轻摆）
        for (i in 0 until TREE_APPLES.size / 3) {
            val ax = TREE_APPLES[i * 3] + sin(t * 1.4f + i).toFloat() * 2.2f
            val ay = TREE_APPLES[i * 3 + 1] + cos(t * 1.2f + i * 1.3f).toFloat() * 1.8f
            val ar = TREE_APPLES[i * 3 + 2]
            drawApple(
                c, ax, ay, ar,
                rotDeg = sin(t * 1.15f + i * 0.7f).toFloat() * 4.5f,
                bitten = false,
                leafSway = sin(t * 1.8f + i).toFloat() * 0.4f
            )
        }

        // 目标苹果：在 6.65s 掉落之前挂在枝头
        if (t < 6.65f) {
            val wob = when {
                t in 2.95f..4.55f -> {
                    val u = (t - 2.95f) / 1.6f
                    8f * sin((t - 2.95f) * 17f) * (1f - smooth(u))
                }
                t in 6.12f..6.65f -> {
                    val u = (t - 6.12f) / 0.53f
                    19f * sin((t - 6.12f) * 33f) * u
                }
                else -> sin(t * 1.35f).toFloat() * 2.4f
            }
            drawApple(
                c, 842f, 292f, 34f, rotDeg = wob, bitten = false,
                leafSway = sin(t * 2f).toFloat() * 0.35f + wob * 0.02f
            )
        }
    }

    private fun drawClusters(c: Canvas, data: FloatArray, color: Int, t: Float, phase: Float) {
        fill.color = color
        var i = 0
        var k = 0
        while (i < data.size) {
            val dx = sin(t * 1.25f + phase + k * 0.45f).toFloat() * 2.6f
            val dy = cos(t * 1.05f + phase + k * 0.37f).toFloat() * 1.6f
            c.drawCircle(data[i] + dx, data[i + 1] + dy, data[i + 2], fill)
            i += 3
            k++
        }
    }

    // ---------------- 露西（Lucy） ----------------

    private fun rootXAt(t: Float): Float = kf(
        t,
        0f to 20f, 0.15f to 20f, 1.85f to 450f, 6.60f to 450f, 7.30f to 486f, 30f to 486f
    )

    private fun rootYAt(t: Float): Float {
        val walkW = smooth(t, 0.08f, 0.25f) * (1f - smooth(t, 1.45f, 1.9f))
        val bob = -8f * abs(sin(t * 10.5f)) * walkW
        val hopU = (t - 16.92f) / 0.46f
        val hop = if (hopU in 0f..1f) -24f * sin((hopU * PI).toFloat()) else 0f
        val hop2U = (t - 21.35f) / 0.36f
        val hop2 = if (hop2U in 0f..1f) -10f * sin((hop2U * PI).toFloat()) else 0f
        return 552f + bob + hop + hop2
    }

    private fun drawLucy(c: Canvas, t: Float, rootX: Float, rootY: Float) {
        // 姿态参数
        val walkW = smooth(t, 0.08f, 0.25f) * (1f - smooth(t, 1.45f, 1.9f))
        val wp = t * 10.5f

        // 手持苹果（7.35s 接住之后）
        val heldX = kf(
            t,
            7.35f to 40f, 11.40f to 40f, 16.35f to 40f,
            16.75f to 92f, 20.85f to 92f, 21.25f to 88f, 30f to 88f
        )
        val heldY = kf(
            t,
            7.35f to -146f, 7.62f to -188f, 7.90f to -198f, 10.90f to -198f,
            11.40f to -190f, 11.85f to -148f, 16.35f to -148f,
            16.75f to -208f, 20.85f to -208f, 21.25f to -202f, 30f to -202f
        )
        // 右手目标
        var rHX = kf(
            t,
            0f to 46f, 1.80f to 46f, 2.28f to 104f, 6.50f to 104f,
            6.85f to 94f, 7.35f to 64f, 11.40f to 64f, 11.85f to 64f,
            16.35f to 64f, 16.75f to 90f, 20.90f to 90f, 21.30f to 92f, 30f to 92f
        )
        var rHY = kf(
            t,
            0f to -102f, 1.80f to -102f, 2.28f to -206f, 6.50f to -206f,
            6.85f to -190f, 7.35f to -140f, 7.90f to -190f, 11.40f to -190f,
            11.85f to -140f, 16.35f to -140f, 16.75f to -178f, 20.90f to -178f,
            21.30f to -172f, 30f to -172f
        )
        // 左手目标
        var lHX = kf(
            t,
            0f to -46f, 1.80f to -46f, 2.28f to -26f, 6.50f to -26f,
            6.85f to -4f, 7.35f to 16f, 11.40f to 16f, 11.85f to 16f,
            16.35f to 16f, 16.75f to -30f, 20.90f to -30f, 21.45f to -96f, 30f to -96f
        )
        var lHY = kf(
            t,
            0f to -102f, 1.80f to -102f, 2.28f to -124f, 6.50f to -124f,
            6.85f to -180f, 7.35f to -140f, 7.90f to -188f, 11.40f to -188f,
            11.85f to -138f, 16.35f to -138f, 16.75f to -122f, 20.90f to -122f,
            21.45f to -202f, 30f to -202f
        )
        val swing = 14f * sin(wp) * walkW
        rHX += swing
        lHX -= swing
        val waveW = smooth(t, 21.30f, 21.55f)
        lHX += 13f * sin((t - 21.45f) * 9.5f) * waveW
        lHY += 4f * cos((t - 21.45f) * 9.5f) * waveW

        val headTilt = kf(
            t,
            0f to 0f, 1.9f to 0f, 2.3f to -8f, 4.5f to -8f, 5.6f to -4f,
            6.6f to -7f, 7.0f to -4f, 7.35f to 1f, 7.9f to 4f, 8.8f to 1f,
            11.4f to 1f, 11.85f to 0f, 16.35f to 0f, 16.8f to -5f,
            18.8f to 2f, 21.2f to 0f, 30f to 0f
        )
        val gazeX = kf(
            t,
            0f to 0.3f, 2.2f to 1f, 6.6f to 1f, 7.35f to 0.8f, 7.9f to 0.8f,
            11.4f to 0.4f, 13f to 0f, 30f to 0f
        )
        val gazeY = kf(
            t,
            0f to 0f, 2.2f to -1f, 6.6f to -1f, 7.0f to -0.4f, 7.35f to 0.2f,
            7.9f to 0.5f, 11.4f to 0.4f, 13f to 0f, 30f to 0f
        )
        val brow = kf(
            t,
            0f to 0.15f, 2.2f to 0.45f, 4.5f to 0.2f, 6.6f to 0.35f, 7.0f to 1f,
            7.5f to 0.7f, 7.9f to 0.35f, 11.4f to 0.2f, 16.7f to 0.75f,
            18.8f to 0.35f, 21.5f to 0.2f
        )
        val eyeHappy = kf(
            t,
            0f to 0f, 11.9f to 0f, 12.3f to 0.9f, 15.6f to 0.85f, 16.2f to 0f,
            16.8f to 0.55f, 18.8f to 0.3f, 21.2f to 0.35f, 22.3f to 0.85f, 30f to 0.85f
        )
        var mouth = max(talk(t, 2.35f, 4.35f), talk(t, 8.30f, 11.88f))
        mouth = max(mouth, talk(t, 16.75f, 18.82f))
        if (t in 6.95f..7.30f) {
            val u = (t - 6.95f) / 0.35f
            mouth = max(mouth, 0.42f * sin((u * PI).toFloat()))
        }
        if (t in 7.68f..7.98f) {
            val u = (t - 7.68f) / 0.30f
            mouth = max(mouth, 0.8f * sin((u * PI).toFloat()))
        }
        val chewW = smooth(t, 12.0f, 12.25f) * (1f - smooth(t, 16.05f, 16.35f))
        if (chewW > 0.01f) {
            mouth = max(mouth, chewW * (0.10f + 0.14f * abs(sin(t * 11f))))
        }
        val chewBulge = chewW * (0.5f + 0.5f * sin(t * 11f))
        val blink = if (eyeHappy > 0.55f) 0f else blinkAt(t)
        val bitten = t >= 7.75f
        val pointW = smooth(t, 2.0f, 2.3f) * (1f - smooth(t, 6.5f, 6.85f))

        c.save()
        c.translate(rootX, rootY)

        // 腿与鞋（走路时交替迈步）
        val step = sin(wp) * walkW
        val liftR = max(0f, cos(wp)) * walkW * 10f
        val liftL = max(0f, -cos(wp)) * walkW * 10f
        val ankleRX = 16f + 20f * step
        val ankleLX = -16f + 20f * step
        val ankleRY = -16f - liftR
        val ankleLY = -16f - liftL
        drawLeg(c, -16f, ankleLX, ankleLY, true)
        drawLeg(c, 16f, ankleRX, ankleRY, false)

        // 连衣裙
        val hem = sin(t * 2.2f).toFloat() * 1.6f + 3f * step
        path.reset()
        path.moveTo(-30f, -184f)
        path.cubicTo(-36f, -160f, -28f, -136f, -24f, -116f)
        path.cubicTo(-34f, -100f, -46f, -84f, -54f, -66f + hem)
        path.cubicTo(-30f, -59f, -6f, -63f, 0f, -60f + hem)
        path.cubicTo(6f, -63f, 30f, -59f, 54f, -66f + hem * 0.8f)
        path.cubicTo(46f, -84f, 34f, -100f, 24f, -116f)
        path.cubicTo(28f, -136f, 36f, -160f, 30f, -184f)
        path.close()
        fill.color = C_DRESS
        c.drawPath(path, fill)
        // 裙摆左侧暗面
        path.reset()
        path.moveTo(-30f, -184f)
        path.cubicTo(-36f, -160f, -28f, -136f, -24f, -116f)
        path.cubicTo(-34f, -100f, -46f, -84f, -54f, -66f + hem)
        path.cubicTo(-38f, -62f, -28f, -62f, -22f, -64f + hem)
        path.cubicTo(-18f, -86f, -10f, -104f, -6f, -118f)
        path.cubicTo(-10f, -140f, -12f, -164f, -14f, -184f)
        path.close()
        fill.color = 0x332B3F78
        c.drawPath(path, fill)
        // 裙摆缝线与高光
        stroke.color = C_DRESS_LIGHT
        stroke.strokeWidth = 2.4f
        path.reset()
        path.moveTo(-46f, -72f + hem)
        path.quadTo(0f, -64f + hem, 46f, -72f + hem * 0.8f)
        c.drawPath(path, stroke)
        // 背带裤扣子
        fill.color = C_YELLOW
        c.drawCircle(-16f, -160f, 5.2f, fill)
        c.drawCircle(16f, -160f, 5.2f, fill)
        stroke.color = 0x88B8891F.toInt()
        stroke.strokeWidth = 1.8f
        c.drawCircle(-16f, -160f, 5.2f, stroke)
        c.drawCircle(16f, -160f, 5.2f, stroke)
        // 胸前小口袋
        stroke.color = 0xFF8EA9E8.toInt()
        stroke.strokeWidth = 2.2f
        rect.set(-16f, -142f, 16f, -120f)
        c.drawRoundRect(rect, 6f, 6f, stroke)
        // 裙摆小雏菊刺绣
        val fx = 30f
        val fy = -96f + hem * 0.5f
        fill.color = 0xFFFFF8EC.toInt()
        for (p in 0 until 5) {
            val a = p * (2 * PI / 5)
            c.drawCircle(fx + cos(a).toFloat() * 5f, fy + sin(a).toFloat() * 5f, 3.6f, fill)
        }
        fill.color = C_YELLOW
        c.drawCircle(fx, fy, 2.8f, fill)

        // 脖子与领口
        fill.color = C_SKIN
        rect.set(-8f, -198f, 8f, -178f)
        c.drawRoundRect(rect, 6f, 6f, fill)
        fill.color = 0xFFFFFBF4.toInt()
        oval.set(-24f, -194f, -2f, -176f)
        c.save(); c.rotate(24f, -13f, -185f); c.drawOval(oval, fill); c.restore()
        oval.set(2f, -194f, 24f, -176f)
        c.save(); c.rotate(-24f, 13f, -185f); c.drawOval(oval, fill); c.restore()

        // 头部（绕脖子旋转）
        c.save()
        c.rotate(headTilt, 0f, -190f)

        // 后发与双丸子头
        fill.color = C_HAIR
        oval.set(-66f, -312f, 66f, -180f)
        c.drawOval(oval, fill)
        c.drawCircle(-52f, -298f, 23f, fill)
        c.drawCircle(52f, -298f, 23f, fill)
        fill.color = withAlpha(C_HAIR_HI, 180)
        c.drawCircle(-59f, -305f, 7f, fill)
        c.drawCircle(45f, -305f, 7f, fill)
        // 黄色发饰蝴蝶结
        fill.color = C_YELLOW
        c.drawCircle(-38f, -284f, 6.5f, fill)
        c.drawCircle(38f, -284f, 6.5f, fill)
        fill.color = 0xFFFFE08C.toInt()
        c.drawCircle(-39.5f, -286f, 2.6f, fill)
        c.drawCircle(36.5f, -286f, 2.6f, fill)

        // 耳朵
        fill.color = C_SKIN
        c.drawCircle(-55f, -242f, 10f, fill)
        stroke.color = C_SKIN_DARK
        stroke.strokeWidth = 2.2f
        oval.set(-62f, -248f, -52f, -236f)
        c.drawArc(oval, 90f, 180f, false, stroke)

        // 脸
        fill.color = C_SKIN
        oval.set(-56f, -298f, 56f, -188f)
        c.drawOval(oval, fill)
        // 腮红（咀嚼时右侧微鼓）
        fill.color = withAlpha(0xFFFF8F80.toInt(), 66)
        c.drawCircle(-38f, -226f, 11f + chewBulge * 1.5f, fill)
        c.drawCircle(36f, -225f, 11f + chewBulge * 3.2f, fill)

        // 刘海与侧发
        fill.color = C_HAIR
        path.reset()
        path.moveTo(-56f, -246f)
        path.cubicTo(-64f, -300f, -32f, -316f, 0f, -316f)
        path.cubicTo(34f, -316f, 64f, -298f, 56f, -246f)
        path.cubicTo(50f, -264f, 38f, -276f, 24f, -278f)
        path.cubicTo(10f, -262f, -12f, -262f, -30f, -278f)
        path.cubicTo(-44f, -270f, -52f, -260f, -56f, -246f)
        path.close()
        c.drawPath(path, fill)
        stroke.color = C_HAIR
        stroke.strokeWidth = 8f
        path.reset()
        path.moveTo(-55f, -262f)
        path.quadTo(-63f, -236f, -58f, -208f)
        c.drawPath(path, stroke)
        path.reset()
        path.moveTo(56f, -260f)
        path.quadTo(63f, -236f, 59f, -210f)
        c.drawPath(path, stroke)
        // 发丝高光
        stroke.color = withAlpha(C_HAIR_HI, 110)
        stroke.strokeWidth = 4f
        path.reset()
        path.moveTo(-32f, -301f)
        path.quadTo(-2f, -311f, 30f, -301f)
        c.drawPath(path, stroke)

        // 眉毛
        val browOff = -brow * 4f
        stroke.color = 0xFF4B2E27.toInt()
        stroke.strokeWidth = 3.2f
        path.reset()
        path.moveTo(-33f, -269f + browOff)
        path.quadTo(-21f, -275f + browOff, -9f, -270f + browOff)
        c.drawPath(path, stroke)
        path.reset()
        path.moveTo(11f, -270f + browOff)
        path.quadTo(23f, -276f + browOff, 35f, -270f + browOff)
        c.drawPath(path, stroke)

        // 眼睛
        drawEye(c, -19f, -246f, gazeX * 3.2f, gazeY * 3.2f, blink, eyeHappy)
        drawEye(c, 23f, -247f, gazeX * 3.2f, gazeY * 3.2f, blink, eyeHappy)

        // 鼻子
        stroke.color = 0xFFDD9E7B.toInt()
        stroke.strokeWidth = 2.4f
        path.reset()
        path.moveTo(2f, -235f)
        path.quadTo(6f, -231f, 10f, -234f)
        c.drawPath(path, stroke)

        // 嘴巴
        drawMouth(c, 5f, -217f, mouth, eyeHappy)

        c.restore() // head

        // 手臂（IK）
        val rSol = solveArm(34f, -172f, rHX, rHY)
        val lSol = solveArm(-34f, -172f, lHX, lHY)
        drawArmStroke(c, 34f, -172f, rSol)
        drawArmStroke(c, -34f, -172f, lSol)

        // 手持苹果
        if (t >= 7.35f) {
            val heldRot = kf(
                t,
                7.35f to 12f, 7.75f to 4f, 11.4f to 4f, 11.9f to -6f,
                16.35f to -6f, 16.8f to -10f, 20.9f to 2f, 21.3f to -4f, 30f to 2f
            ) + sin(t * 1.7f).toFloat() * 2f
            drawApple(
                c, heldX, heldY, 34f, rotDeg = heldRot, bitten = bitten,
                leafSway = sin(t * 2.2f).toFloat() * 0.25f, biteAngleDeg = 210f
            )
        }

        // 手掌（掌心盖在苹果边缘上，表现「握住」）
        c.drawCircle(rSol[2], rSol[3], 10.5f, skinPaint)
        c.drawCircle(lSol[2], lSol[3], 10.5f, skinPaint)
        // 指向苹果的食指
        if (pointW > 0.5f) {
            var dx = rSol[2] - rSol[0]
            var dy = rSol[3] - rSol[1]
            val len = max(0.001f, sqrt(dx * dx + dy * dy))
            dx /= len; dy /= len
            stroke.color = C_SKIN
            stroke.strokeWidth = 6f
            c.drawLine(rSol[2], rSol[3], rSol[2] + dx * 15f, rSol[3] + dy * 15f, stroke)
            c.drawCircle(rSol[2] + dx * 15f, rSol[3] + dy * 15f, 3.4f, skinPaint)
        }
        c.restore()
    }

    private val skinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = C_SKIN; style = Paint.Style.FILL }

    private fun drawLeg(c: Canvas, hipX: Float, ankleX: Float, ankleY: Float, left: Boolean) {
        stroke.color = C_SKIN
        stroke.strokeWidth = 14f
        c.drawLine(hipX, -96f, ankleX, ankleY - 2f, stroke)
        // 白色短袜
        stroke.color = 0xFFFDFBF7.toInt()
        stroke.strokeWidth = 15f
        c.drawLine(ankleX, ankleY - 15f, ankleX, ankleY - 1f, stroke)
        // 小皮鞋
        fill.color = C_SHOE
        rect.set(ankleX - 11f, ankleY - 2f, ankleX + 21f, ankleY + 16f)
        c.drawRoundRect(rect, 8f, 8f, fill)
        fill.color = C_SHOE_HI
        oval.set(ankleX - 2f, ankleY + 1f, ankleX + 14f, ankleY + 8f)
        c.drawOval(oval, fill)
        stroke.color = 0xFF5F2F1E.toInt()
        stroke.strokeWidth = 2.2f
        c.drawLine(ankleX - 8f, ankleY + 14f, ankleX + 18f, ankleY + 14f, stroke)
    }

    private fun drawArmStroke(c: Canvas, sx: Float, sy: Float, sol: FloatArray) {
        val ex = sol[0]; val ey = sol[1]
        stroke.color = C_SKIN
        stroke.strokeWidth = 14f
        c.drawLine(sx, sy, ex, ey, stroke)
        c.drawLine(ex, ey, sol[2], sol[3], stroke)
        // 白色泡泡袖
        fill.color = 0xFFFFFBF4.toInt()
        c.drawCircle(sx, sy - 1.5f, 15.5f, fill)
        // 袖口小圆弧高光
        stroke.color = 0xFFE9DCC8.toInt()
        stroke.strokeWidth = 2f
        oval.set(sx - 11f, sy - 4f, sx + 11f, sy + 14f)
        c.drawArc(oval, 20f, 140f, false, stroke)
    }

    private fun solveArm(sx: Float, sy: Float, tx: Float, ty: Float): FloatArray {
        val l = 42f
        var dx = tx - sx
        var dy = ty - sy
        var d = sqrt(dx * dx + dy * dy)
        val maxD = 2f * l - 1f
        val minD = 10f
        if (d > maxD) {
            val k = maxD / d
            dx *= k; dy *= k; d = maxD
        } else if (d < minD) {
            val k = minD / max(0.001f, d)
            dx *= k; dy *= k; d = minD
        }
        val ux = dx / d
        val uy = dy / d
        val a = d / 2f
        val h = sqrt(max(0f, l * l - a * a))
        val mx = sx + ux * a
        val my = sy + uy * a
        val e1x = mx - uy * h
        val e1y = my + ux * h
        val e2x = mx + uy * h
        val e2y = my - ux * h
        // 肘部选择：向身体外侧弯曲（右臂取 x 更大的解、左臂取 x 更小的解）；
        // 肩手水平（两解 x 相同）时取较低的解，避免手臂像「翅膀」一样向上内折。
        val useFirst = if (sx >= 0f) {
            if (abs(e1x - e2x) > 0.01f) e1x > e2x else e1y > e2y
        } else {
            if (abs(e1x - e2x) > 0.01f) e1x < e2x else e1y > e2y
        }
        return floatArrayOf(
            if (useFirst) e1x else e2x,
            if (useFirst) e1y else e2y,
            sx + dx, sy + dy
        )
    }

    private fun drawEye(c: Canvas, cx: Float, cy: Float, gx: Float, gy: Float, blink: Float, happy: Float) {
        if (happy > 0.55f) {
            stroke.color = 0xFF3B2520.toInt()
            stroke.strokeWidth = 3.8f
            path.reset()
            path.moveTo(cx - 13f, cy + 3f)
            path.quadTo(cx, cy - 9f, cx + 13f, cy + 3f)
            c.drawPath(path, stroke)
            return
        }
        if (blink > 0.5f) {
            stroke.color = 0xFF3B2520.toInt()
            stroke.strokeWidth = 3.4f
            path.reset()
            path.moveTo(cx - 12f, cy + 1f)
            path.quadTo(cx, cy + 6f, cx + 12f, cy + 1f)
            c.drawPath(path, stroke)
            return
        }
        // 眼白
        fill.color = 0xFFFFFFFF.toInt()
        oval.set(cx - 13f, cy - 15f, cx + 13f, cy + 15f)
        c.drawOval(oval, fill)
        // 虹膜、瞳孔、高光
        val ix = cx + gx
        val iy = cy + gy
        fill.color = 0xFF5A3A2C.toInt()
        c.drawCircle(ix, iy, 10.8f, fill)
        fill.color = 0xFF2B1B15.toInt()
        c.drawCircle(ix, iy, 6.4f, fill)
        fill.color = 0xFFFFFFFF.toInt()
        c.drawCircle(ix - 3.6f, iy - 3.6f, 3.7f, fill)
        c.drawCircle(ix + 3.2f, iy + 3.0f, 1.8f, fill)
        // 上睫毛
        stroke.color = 0xFF3B2520.toInt()
        stroke.strokeWidth = 3.2f
        oval.set(cx - 14f, cy - 16f, cx + 14f, cy + 14f)
        c.drawArc(oval, 200f, 140f, false, stroke)
    }

    private fun drawMouth(c: Canvas, cx: Float, cy: Float, open: Float, happy: Float) {
        if (open > 0.06f) {
            val rx = 10f + 4.5f * open
            val ry = 2.2f + 11.5f * open
            fill.color = 0xFF7C2E2B.toInt()
            oval.set(cx - rx, cy - ry, cx + rx, cy + ry)
            c.drawOval(oval, fill)
            if (open > 0.30f) {
                fill.color = 0xFFFFFBF3.toInt()
                rect.set(cx - rx * 0.56f, cy - ry * 0.82f, cx + rx * 0.56f, cy - ry * 0.82f + 3.6f)
                c.drawRoundRect(rect, 1.6f, 1.6f, fill)
            }
            fill.color = 0xFFF28585.toInt()
            oval.set(cx - rx * 0.46f, cy + ry * 0.12f, cx + rx * 0.46f, cy + ry * 0.86f)
            c.drawOval(oval, fill)
        } else {
            stroke.color = 0xFF8C3B34.toInt()
            stroke.strokeWidth = 3.4f
            val wide = 1f + happy * 0.15f
            path.reset()
            path.moveTo(cx - 13f * wide, cy - 2f)
            path.quadTo(cx, cy + 10f + happy * 2f, cx + 14f * wide, cy - 3f)
            c.drawPath(path, stroke)
        }
    }

    // ---------------- 短剧特效层 ----------------

    private fun drawDramaFx(c: Canvas, t: Float, rootX: Float, rootY: Float) {
        // 目标苹果在枝头的星光（晃动 / 即将掉落）
        if (t < 6.65f) {
            val a1 = when {
                t in 2.9f..4.9f -> sin(((t - 2.9f) / 2.0f * PI).toFloat()).coerceAtLeast(0f)
                t in 6.0f..6.65f -> (6.0f.let { ((t - it) / 0.65f) }) * 0.9f
                else -> 0f
            }
            if (a1 > 0.02f) {
                for (i in 0 until 4) {
                    val ang = t * 2.3f + i * 1.57f
                    val r = 58f + 8f * sin(t * 5f + i).toFloat()
                    val sx = 842f + cos(ang) * r
                    val sy = 292f + sin(ang) * r * 0.85f
                    drawSparkle(c, sx, sy, 12f + 4f * sin(t * 7f + i).toFloat(), (230f * a1).toInt(), 0xFFFFD86B.toInt())
                }
            }
        }

        // 接住苹果瞬间的冲击星芒
        if (t in 7.35f..7.72f) {
            val u = (t - 7.35f) / 0.37f
            val cx = rootX + 40f
            val cy = rootY - 146f
            stroke.color = withAlpha(0xFFFFF4B8.toInt(), (220f * (1f - u)).toInt())
            stroke.strokeWidth = 4.5f
            for (i in 0 until 8) {
                val a = i * (PI / 4) + 0.2f
                val r1 = 42f + 26f * u
                val r2 = r1 + 16f
                c.drawLine(
                    cx + cos(a).toFloat() * r1, cy + sin(a).toFloat() * r1,
                    cx + cos(a).toFloat() * r2, cy + sin(a).toFloat() * r2, stroke
                )
            }
        }

        // 咬苹果时飞出的碎屑
        if (t in 7.75f..8.35f) {
            val dt = t - 7.75f
            val ox = rootX + 24f
            val oy = rootY - 206f
            for (i in 0 until 6) {
                val vx = -40f - i * 16f + (i % 2) * 70f
                val vy = -70f - (i % 3) * 26f
                val px = ox + vx * dt
                val py = oy + vy * dt + 190f * dt * dt
                val a = ((1f - dt / 0.6f).coerceIn(0f, 1f) * 255f).toInt()
                fill.color = withAlpha(if (i % 2 == 0) 0xFFFFF2D8.toInt() else 0xFFE8574B.toInt(), a)
                c.drawCircle(px, py, 4.2f - i * 0.25f, fill)
            }
        }

        // 举高苹果时的星光与爱心
        if (t >= 16.75f) {
            val hx = rootX + 92f
            val hy = rootY - 208f
            val env = smooth(t, 16.75f, 17.15f) * (1f - 0.45f * smooth(t, 21.0f, 21.6f))
            for (i in 0 until 5) {
                val ang = t * 1.6f + i * 1.26f
                val r = 62f + 10f * sin(t * 3f + i).toFloat()
                val tw = 0.55f + 0.45f * sin(t * 5f + i * 1.3f).toFloat()
                drawSparkle(
                    c, hx + cos(ang) * r, hy + sin(ang) * r * 0.8f,
                    11f + 4f * tw, (210f * env * tw).toInt(), 0xFFFFD86B.toInt()
                )
            }
            // 尾声飘起的爱心
            if (t >= 21.0f) {
                for (i in 0 until 3) {
                    val u = ((t - 21.0f - i * 0.55f) / 2.6f)
                    if (u > 0f && u < 1f) {
                        val hx2 = rootX + 132f + i * 26f + sin(u * 6f + i).toFloat() * 14f
                        val hy2 = rootY - 246f - u * 130f
                        val a = (sin((u * PI).toFloat()) * 215f).toInt()
                        drawHeart(c, hx2, hy2, 13f + i * 2f, a)
                    }
                }
            }
        }
    }

    // ---------------- 通用图形原语 ----------------

    private fun drawApple(
        c: Canvas, cx: Float, cy: Float, r: Float,
        rotDeg: Float = 0f, bitten: Boolean = false,
        leafSway: Float = 0f, alpha: Int = 255, biteAngleDeg: Float = 210f
    ) {
        c.save()
        c.translate(cx, cy)
        c.rotate(rotDeg)

        // 苹果轮廓（大坐标贝塞尔，避免小坐标缩放失真）
        path.reset()
        path.moveTo(0f, -0.70f * r)
        path.cubicTo(0.18f * r, -0.98f * r, 0.62f * r, -1.04f * r, 0.86f * r, -0.74f * r)
        path.cubicTo(1.08f * r, -0.46f * r, 1.06f * r, 0.12f * r, 0.82f * r, 0.48f * r)
        path.cubicTo(0.62f * r, 0.80f * r, 0.26f * r, 1.02f * r, 0.04f * r, 0.86f * r)
        path.cubicTo(0.02f * r, 0.84f * r, -0.02f * r, 0.84f * r, -0.04f * r, 0.86f * r)
        path.cubicTo(-0.26f * r, 1.02f * r, -0.62f * r, 0.80f * r, -0.82f * r, 0.48f * r)
        path.cubicTo(-1.06f * r, 0.12f * r, -1.08f * r, -0.46f * r, -0.86f * r, -0.74f * r)
        path.cubicTo(-0.62f * r, -1.04f * r, -0.18f * r, -0.98f * r, 0f, -0.70f * r)
        path.close()

        if (bitten) {
            val rad = Math.toRadians(biteAngleDeg.toDouble())
            val bx = (cos(rad) * 0.54 * r).toFloat()
            val by = (sin(rad) * 0.54 * r).toFloat()
            bitePath.reset()
            bitePath.addCircle(bx, by, 0.40f * r, Path.Direction.CW)
            tmpPath.set(path)
            tmpPath.op(bitePath, Path.Op.DIFFERENCE)
            fill.color = withAlpha(C_APPLE, alpha)
            c.drawPath(tmpPath, fill)
        } else {
            fill.color = withAlpha(C_APPLE, alpha)
            c.drawPath(path, fill)
        }

        // 体积层次（内部椭圆，不越出轮廓）
        if (bitten) {
            fill.color = withAlpha(0xFFB62B2A.toInt(), (alpha * 0.32f).toInt())
            oval.set(-0.36f * r, 0.06f * r, 0.28f * r, 0.62f * r)
            c.drawOval(oval, fill)
            fill.color = withAlpha(0xFFFF8A6E.toInt(), (alpha * 0.38f).toInt())
            oval.set(-0.54f * r, -0.46f * r, 0.02f * r, 0.06f * r)
            c.drawOval(oval, fill)
            fill.color = withAlpha(0xFFFFFFFF.toInt(), (alpha * 0.82f).toInt())
            oval.set(-0.56f * r, -0.52f * r, -0.36f * r, -0.40f * r)
            c.drawOval(oval, fill)
            fill.color = withAlpha(0xFFFFFFFF.toInt(), (alpha * 0.55f).toInt())
            c.drawCircle(-0.28f * r, -0.58f * r, 0.035f * r, fill)
        } else {
            fill.color = withAlpha(0xFFB62B2A.toInt(), (alpha * 0.32f).toInt())
            oval.set(-0.42f * r, -0.04f * r, 0.68f * r, 0.74f * r)
            c.drawOval(oval, fill)
            fill.color = withAlpha(0xFFFF8A6E.toInt(), (alpha * 0.40f).toInt())
            oval.set(-0.58f * r, -0.56f * r, 0.18f * r, 0.06f * r)
            c.drawOval(oval, fill)
            fill.color = withAlpha(0xFFFFFFFF.toInt(), (alpha * 0.85f).toInt())
            oval.set(-0.52f * r, -0.54f * r, -0.28f * r, -0.38f * r)
            c.drawOval(oval, fill)
            fill.color = withAlpha(0xFFFFFFFF.toInt(), (alpha * 0.58f).toInt())
            c.drawCircle(-0.25f * r, -0.62f * r, 0.045f * r, fill)
        }

        // 果柄
        stroke.color = withAlpha(0xFF6E4227.toInt(), alpha)
        stroke.strokeWidth = 0.095f * r
        path.reset()
        path.moveTo(0f, -0.68f * r)
        path.quadTo(0.03f * r, -0.92f * r, 0.10f * r, -1.06f * r)
        c.drawPath(path, stroke)

        // 叶子
        c.save()
        c.translate(0.05f * r, -0.97f * r)
        c.rotate(-18f + leafSway * 18f)
        path.reset()
        path.moveTo(0f, 0f)
        path.cubicTo(0.20f * r, -0.24f * r, 0.50f * r, -0.22f * r, 0.66f * r, -0.02f * r)
        path.cubicTo(0.48f * r, 0.16f * r, 0.16f * r, 0.14f * r, 0f, 0f)
        path.close()
        fill.color = withAlpha(0xFF63B76B.toInt(), alpha)
        c.drawPath(path, fill)
        fill.color = withAlpha(0xFF86D48B.toInt(), (alpha * 0.65f).toInt())
        path.reset()
        path.moveTo(0.06f * r, -0.04f * r)
        path.cubicTo(0.22f * r, -0.16f * r, 0.44f * r, -0.14f * r, 0.56f * r, -0.03f * r)
        path.close()
        c.drawPath(path, fill)
        stroke.color = withAlpha(0xFF3F8A55.toInt(), alpha)
        stroke.strokeWidth = 0.035f * r
        c.drawLine(0.05f * r, -0.02f * r, 0.56f * r, -0.03f * r, stroke)
        c.restore()

        c.restore()
    }

    private fun drawSparkle(c: Canvas, cx: Float, cy: Float, radius: Float, alpha: Int, color: Int) {
        if (alpha <= 4) return
        fill.color = withAlpha(color, alpha)
        path.reset()
        val r = radius
        val r2 = radius * 0.30f
        path.moveTo(cx, cy - r)
        path.quadTo(cx + r2 * 0.4f, cy - r2 * 0.4f, cx + r, cy)
        path.quadTo(cx + r2 * 0.4f, cy + r2 * 0.4f, cx, cy + r)
        path.quadTo(cx - r2 * 0.4f, cy + r2 * 0.4f, cx - r, cy)
        path.quadTo(cx - r2 * 0.4f, cy - r2 * 0.4f, cx, cy - r)
        path.close()
        c.drawPath(path, fill)
        fill.color = withAlpha(0xFFFFFFFF.toInt(), alpha / 2)
        c.drawCircle(cx, cy, radius * 0.26f, fill)
    }

    private fun drawHeart(c: Canvas, cx: Float, cy: Float, size: Float, alpha: Int) {
        if (alpha <= 4) return
        fill.color = withAlpha(0xFFFF7D94.toInt(), alpha)
        path.reset()
        path.moveTo(cx, cy + size * 0.85f)
        path.cubicTo(cx - size * 1.25f, cy + size * 0.15f, cx - size * 0.85f, cy - size * 0.95f, cx, cy - size * 0.30f)
        path.cubicTo(cx + size * 0.85f, cy - size * 0.95f, cx + size * 1.25f, cy + size * 0.15f, cx, cy + size * 0.85f)
        path.close()
        c.drawPath(path, fill)
        fill.color = withAlpha(0xFFFFFFFF.toInt(), alpha / 3)
        c.drawCircle(cx - size * 0.35f, cy - size * 0.28f, size * 0.20f, fill)
    }

    // ---------------- 数学与动画辅助 ----------------

    private fun drawTextCenter(c: Canvas, text: String, cx: Float, cy: Float, size: Float, color: Int, bold: Boolean = true) {
        textPaint.textSize = size
        textPaint.color = color
        textPaint.typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        val fm = textPaint.fontMetrics
        val baseline = cy - (fm.ascent + fm.descent) / 2f
        c.drawText(text, cx, baseline, textPaint)
    }

    private fun smooth(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private fun smooth(x: Float, a: Float, b: Float): Float = smooth((x - a) / (b - a))

    private fun easeOutCubic(t: Float): Float {
        val u = 1f - t.coerceIn(0f, 1f)
        return 1f - u * u * u
    }

    private fun easeOutBack(t: Float): Float {
        val u = t.coerceIn(0f, 1f) - 1f
        val c1 = 1.70158f
        return 1f + (c1 + 1f) * u * u * u + c1 * u * u
    }

    /** 关键帧插值：pts 为 (timeSec, value) 对，段内使用 smoothstep。 */
    private fun kf(t: Float, vararg pts: Pair<Float, Float>): Float {
        if (pts.isEmpty()) return 0f
        if (t <= pts[0].first) return pts[0].second
        for (i in 0 until pts.size - 1) {
            val (t0, v0) = pts[i]
            val (t1, v1) = pts[i + 1]
            if (t <= t1) {
                val u = ((t - t0) / (t1 - t0)).coerceIn(0f, 1f)
                return v0 + (v1 - v0) * smooth(u)
            }
        }
        return pts.last().second
    }

    private fun talk(t: Float, start: Float, end: Float): Float {
        if (t < start || t > end) return 0f
        val env = smooth(t, start, start + 0.08f) * (1f - smooth(t, end - 0.12f, end))
        val osc = abs(sin((t - start) * 19f + 0.6f * sin((t - start) * 6f)))
        return env * (0.22f + 0.55f * osc)
    }

    private fun blinkAt(t: Float): Float {
        val times = floatArrayOf(
            1.15f, 2.05f, 4.15f, 5.35f, 6.15f, 7.55f, 9.30f, 13.60f, 15.20f,
            17.55f, 19.70f, 22.30f, 23.60f
        )
        for (bt in times) {
            val d = t - bt
            if (d > -0.07f && d < 0.07f) return 1f - abs(d) / 0.07f
        }
        return 0f
    }
}
