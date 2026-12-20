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
 * 按关卡图画类型 [WordArt] 分四类场景：
 *   - 水果（apple…peach）：果园 / 香蕉树 / 葡萄架，露西指水果、接住、咬一口、举起挥手；
 *   - 颜色（red…white）：三个同色气球 + 同色点缀（花 / 蝴蝶 / 云 / 灌木 / 阳光）；
 *   - 彩虹：雨后大彩虹从两端向中间画出，云朵托住彩虹脚；
 *   - 动物（cat…panda）：草地或池塘（fish / duck），小动物跳一跳、摇尾巴、扇翅膀。
 *
 * 两个阶段：
 *  1. WORD：左侧单词卡（英文 + 中文 / 闯关模式隐藏中文）+ 右侧代码绘制词图；支持 3 秒跟读倒计时环。
 *  2. DRAMA：约 24 秒的纸艺短剧，全部由骨骼姿态（手部 IK）、关键帧与过程动画驱动。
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

    /** 当前关卡的单词 / 中文 / 水果类型（showWord 时传入）。 */
    private var word = "apple"
    private var zhText = "苹果"
    private var art = WordArt.APPLE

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

    fun showWord(word: String, translation: String, art: WordArt, showZh: Boolean, quiz: Boolean) {
        resetClockPause()
        this.word = word
        this.zhText = translation
        this.art = art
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
        val wordSize = when {
            word.length >= 10 -> 86f
            word.length >= 8 -> 102f
            word.length >= 6 -> 126f
            else -> 148f
        }
        drawTextCenter(c, word, 332f, 264f, wordSize, C_INK)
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
            val label = zhText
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

        // 右侧图（水果 / 颜料滴 / 彩虹 / 小动物，含落影）
        val bob = sin(wt * 0.0022f).toFloat() * 7f
        val rot = sin(wt * 0.0014f).toFloat() * 2.6f
        drawWordIcon(c, cxPic, 302f + bob, 1f + pulse, rot, wt)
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

        // 场景主体：果树 / 颜色气球 / 彩虹 / 小动物
        drawSceneFeature(c, t)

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

        // 下落的目标水果（仅水果关；在落影之后、人物之前）
        if (isFruitArt() && t >= 6.65f && t < 7.35f) {
            val u = ((t - 6.65f) / 0.70f).coerceIn(0f, 1f)
            val ax = 842f + (528f - 842f) * (u * 0.55f + 0.45f * u * u)
            val ay = 292f + (406f - 292f) * (u * u)
            drawFruit(c, ax, ay, 34f, art, rotDeg = 240f * u, bitten = false, leafSway = sin(t * 18f).toFloat() * 0.5f)
        }

        // 露西
        drawLucy(c, t, rootX, rootY)

        // 特效层
        if (isFruitArt()) drawDramaFx(c, t, rootX, rootY) else drawShowFx(c, t, rootX, rootY)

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

    // ---------------- 果园场景：果树 / 香蕉树 / 葡萄架 ----------------

    private fun drawOrchardTree(c: Canvas, t: Float) {
        when (art) {
            WordArt.BANANA -> drawBananaTree(c, t)
            WordArt.GRAPE -> drawGrapeTrellis(c, t)
            else -> drawFruitTree(c, t)
        }
    }

    /** 目标水果挂在枝头时的晃动角度（2.95~4.55s 指向时、6.12~6.65s 掉落前）。 */
    private fun targetWobble(t: Float): Float = when {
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

    /** 苹果 / 橙子 / 梨 / 桃 共用同一棵果树结构，树冠与果实按 art 变化。 */
    private fun drawFruitTree(c: Canvas, t: Float) {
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

        // 树冠：深 / 中 / 亮 三层，轻微摇摆（配色按水果变化）
        val (leafDark, leafMid, leafLight) = when (art) {
            WordArt.ORANGE -> Triple(0xFF327446.toInt(), 0xFF469455.toInt(), 0xFF74BC74.toInt())
            WordArt.PEAR -> Triple(0xFF3F8A55.toInt(), 0xFF5FAE63.toInt(), 0xFF8ED08B.toInt())
            WordArt.PEACH -> Triple(0xFF4A8C58.toInt(), 0xFF66AF6B.toInt(), 0xFF93CF8C.toInt())
            else -> Triple(0xFF3F8A55.toInt(), 0xFF57AC68.toInt(), 0xFF80CC81.toInt())
        }
        drawClusters(c, CANOPY_DARK, leafDark, t, 0f)
        drawClusters(c, CANOPY_MID, leafMid, t, 1.5f)
        drawClusters(c, CANOPY_LIGHT, leafLight, t, 3.1f)

        // 桃树：树冠上点缀粉色桃花
        if (art == WordArt.PEACH) {
            val blossoms = floatArrayOf(
                905f, 196f, 985f, 140f, 1095f, 112f, 1215f, 140f, 1330f, 188f,
                1030f, 232f, 1140f, 196f, 1260f, 240f, 1385f, 268f, 960f, 262f
            )
            for (i in 0 until blossoms.size / 2) {
                val bx = blossoms[i * 2] + sin(t * 1.1f + i).toFloat() * 2f
                val by = blossoms[i * 2 + 1] + cos(t * 0.9f + i * 1.4f).toFloat() * 1.6f
                drawBlossom(c, bx, by, 13f + (i % 3) * 2.4f, 0xFFF8B9CD.toInt())
            }
        }

        // 树上普通果实（随风轻摆）
        for (i in 0 until TREE_APPLES.size / 3) {
            val ax = TREE_APPLES[i * 3] + sin(t * 1.4f + i).toFloat() * 2.2f
            val ay = TREE_APPLES[i * 3 + 1] + cos(t * 1.2f + i * 1.3f).toFloat() * 1.8f
            val ar = TREE_APPLES[i * 3 + 2]
            drawFruit(
                c, ax, ay, ar, art,
                rotDeg = sin(t * 1.15f + i * 0.7f).toFloat() * 4.5f,
                bitten = false,
                leafSway = sin(t * 1.8f + i).toFloat() * 0.4f
            )
        }

        // 目标水果：在 6.65s 掉落之前挂在枝头
        if (t < 6.65f) {
            val wob = targetWobble(t)
            drawFruit(
                c, 842f, 292f, 34f, art, rotDeg = wob, bitten = false,
                leafSway = sin(t * 2f).toFloat() * 0.35f + wob * 0.02f
            )
        }
    }

    /** 树冠上的五瓣小花（桃树用）。 */
    private fun drawBlossom(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        fill.color = color
        for (p in 0 until 5) {
            val a = p * (2 * PI / 5) - PI / 2
            c.drawCircle(cx + cos(a).toFloat() * r * 0.62f, cy + sin(a).toFloat() * r * 0.62f, r * 0.56f, fill)
        }
        fill.color = 0xFFFFE7A0.toInt()
        c.drawCircle(cx, cy, r * 0.30f, fill)
    }

    /** 香蕉树：粗壮假茎 + 顶部大宽叶 + 香蕉串；目标香蕉挂在左叶下 842,292。 */
    private fun drawBananaTree(c: Canvas, t: Float) {
        // 树影
        fill.color = 0x302F6B3A
        oval.set(780f, 538f, 1470f, 592f)
        c.drawOval(oval, fill)

        // 树根
        stroke.color = 0xFF7FA347.toInt()
        stroke.strokeWidth = 24f
        c.drawLine(1118f, 558f, 1046f, 578f, stroke)
        c.drawLine(1126f, 560f, 1204f, 582f, stroke)
        c.drawLine(1120f, 560f, 1132f, 586f, stroke)

        // 假茎（绿色粗茎，带浅色受光面与叶鞘纹）
        stroke.color = 0xFF7FA347.toInt()
        stroke.strokeWidth = 80f
        path.reset()
        path.moveTo(1124f, 566f)
        path.cubicTo(1104f, 500f, 1130f, 418f, 1118f, 322f)
        c.drawPath(path, stroke)
        stroke.color = 0xFFA9C96A.toInt()
        stroke.strokeWidth = 16f
        path.reset()
        path.moveTo(1100f, 548f)
        path.cubicTo(1082f, 490f, 1106f, 416f, 1098f, 340f)
        c.drawPath(path, stroke)
        stroke.color = 0x66567C30
        stroke.strokeWidth = 16f
        path.reset()
        path.moveTo(1152f, 544f)
        path.cubicTo(1132f, 486f, 1154f, 414f, 1140f, 338f)
        c.drawPath(path, stroke)
        stroke.color = 0x77567C30
        stroke.strokeWidth = 4f
        c.drawLine(1094f, 486f, 1148f, 468f, stroke)
        c.drawLine(1092f, 430f, 1150f, 410f, stroke)
        c.drawLine(1090f, 374f, 1146f, 356f, stroke)
        c.drawLine(1094f, 322f, 1144f, 306f, stroke)

        // 顶部大宽叶（从茎顶向四周散开，深 / 中 / 亮三层叠加）
        val topX = 1118f
        val topY = 306f
        val leafAngles = floatArrayOf(-166f, -140f, -110f, -76f, -46f, -18f)
        val leafLens = floatArrayOf(240f, 290f, 318f, 308f, 280f, 224f)
        val leafWidths = floatArrayOf(62f, 74f, 82f, 80f, 72f, 58f)
        for (i in 0 until leafAngles.size) {
            val ang = leafAngles[i] + sin(t * 1.15f + i * 1.3f).toFloat() * 3.6f
            drawBananaLeaf(c, topX, topY, ang, leafLens[i], leafWidths[i], 0xFF3F8A55.toInt())
        }
        for (i in 0 until leafAngles.size) {
            val ang = leafAngles[i] + sin(t * 1.15f + i * 1.3f).toFloat() * 3.6f
            drawBananaLeaf(c, topX, topY, ang, leafLens[i] * 0.88f, leafWidths[i] * 0.68f, 0xFF57AC68.toInt())
        }
        for (i in 0 until leafAngles.size) {
            val ang = leafAngles[i] + sin(t * 1.15f + i * 1.3f).toFloat() * 3.6f
            drawBananaLeaf(c, topX, topY, ang, leafLens[i] * 0.62f, leafWidths[i] * 0.34f, 0xFF80CC81.toInt())
        }
        // 茎顶嫩芯
        stroke.color = 0xFF8CC46A.toInt()
        stroke.strokeWidth = 14f
        c.drawLine(topX, topY + 12f, topX + 4f, topY - 42f, stroke)

        // 树上香蕉串（茎顶偏右垂挂）
        stroke.color = 0xFF6B8F3A.toInt()
        stroke.strokeWidth = 8f
        path.reset()
        path.moveTo(1124f, 318f)
        path.quadTo(1148f, 350f, 1116f, 400f)
        c.drawPath(path, stroke)
        for (i in 0 until 5) {
            val bx = 1116f + (i - 2) * 12f + sin(t * 1.2f + i).toFloat() * 1.6f
            val by = 388f + (i % 3) * 14f + cos(t * 1.0f + i * 1.3f).toFloat() * 1.4f
            drawFruit(
                c, bx, by, 27f, WordArt.BANANA,
                rotDeg = 76f + (i - 2) * 12f + sin(t * 1.4f + i * 0.8f).toFloat() * 3f,
                bitten = false, leafSway = sin(t * 1.6f + i).toFloat() * 0.4f
            )
        }

        // 挂目标香蕉的细茎
        stroke.color = 0xFF6B8F3A.toInt()
        stroke.strokeWidth = 6f
        path.reset()
        path.moveTo(902f, 244f)
        path.quadTo(862f, 250f, 846f, 274f)
        c.drawPath(path, stroke)

        if (t < 6.65f) {
            val wob = targetWobble(t)
            drawFruit(
                c, 842f, 292f, 36f, WordArt.BANANA, rotDeg = 6f + wob * 0.8f, bitten = false,
                leafSway = sin(t * 2f).toFloat() * 0.35f
            )
        }
    }

    private fun drawBananaLeaf(c: Canvas, bx: Float, by: Float, angleDeg: Float, len: Float, width: Float, color: Int) {
        c.save()
        c.translate(bx, by)
        c.rotate(angleDeg)
        path.reset()
        path.moveTo(0f, 0f)
        path.cubicTo(len * 0.20f, -width * 1.02f, len * 0.72f, -width * 0.92f, len, -width * 0.06f)
        path.cubicTo(len * 0.74f, width * 0.78f, len * 0.24f, width * 0.86f, 0f, 0f)
        path.close()
        fill.color = color
        c.drawPath(path, fill)
        // 中脉
        stroke.color = withAlpha(0xFF2F6E44.toInt(), 120)
        stroke.strokeWidth = max(3f, width * 0.075f)
        path.reset()
        path.moveTo(len * 0.05f, 0f)
        path.quadTo(len * 0.52f, -width * 0.10f, len * 0.95f, -width * 0.04f)
        c.drawPath(path, stroke)
        c.restore()
    }

    /** 葡萄架：木柱 + 横梁 + 藤蔓叶团 + 垂挂葡萄串；目标葡萄串挂在架下 842,292。 */
    private fun drawGrapeTrellis(c: Canvas, t: Float) {
        // 树影
        fill.color = 0x302F6B3A
        oval.set(760f, 538f, 1480f, 592f)
        c.drawOval(oval, fill)

        // 立柱
        stroke.color = C_TRUNK
        stroke.strokeWidth = 24f
        c.drawLine(800f, 560f, 800f, 224f, stroke)
        c.drawLine(1392f, 560f, 1392f, 224f, stroke)
        stroke.color = 0x66C08A61
        stroke.strokeWidth = 7f
        c.drawLine(793f, 540f, 793f, 240f, stroke)
        c.drawLine(1385f, 540f, 1385f, 240f, stroke)
        // 斜撑
        stroke.color = C_TRUNK_DARK
        stroke.strokeWidth = 12f
        c.drawLine(800f, 284f, 866f, 226f, stroke)
        c.drawLine(1392f, 284f, 1326f, 226f, stroke)
        // 横梁
        stroke.color = C_TRUNK
        stroke.strokeWidth = 22f
        c.drawLine(766f, 220f, 1426f, 220f, stroke)
        stroke.color = 0x66C08A61
        stroke.strokeWidth = 6f
        c.drawLine(776f, 214f, 1416f, 214f, stroke)
        // 柱根
        stroke.color = C_TRUNK
        stroke.strokeWidth = 18f
        c.drawLine(800f, 558f, 764f, 574f, stroke)
        c.drawLine(1392f, 558f, 1430f, 576f, stroke)

        // 藤条
        stroke.color = 0xFF4E965A.toInt()
        stroke.strokeWidth = 8f
        path.reset()
        path.moveTo(786f, 212f)
        path.cubicTo(880f, 250f, 950f, 168f, 1040f, 206f)
        path.cubicTo(1130f, 244f, 1200f, 164f, 1290f, 204f)
        path.cubicTo(1340f, 226f, 1380f, 226f, 1414f, 196f)
        c.drawPath(path, stroke)

        // 叶团（沿横梁铺开，深浅三层）
        val leaves = floatArrayOf(
            // x, y, r, tone(0深/1中/2亮), phase
            800f, 204f, 46f, 0f, 0.2f,
            872f, 182f, 52f, 1f, 0.9f,
            952f, 208f, 50f, 0f, 1.7f,
            1028f, 176f, 54f, 1f, 2.4f,
            1108f, 204f, 52f, 2f, 3.1f,
            1186f, 178f, 54f, 0f, 3.9f,
            1262f, 206f, 50f, 1f, 4.6f,
            1338f, 182f, 52f, 2f, 5.3f,
            1404f, 204f, 44f, 0f, 6.0f,
            836f, 158f, 34f, 2f, 0.6f,
            1000f, 152f, 38f, 2f, 1.3f,
            1152f, 148f, 40f, 1f, 2.1f,
            1302f, 154f, 36f, 2f, 2.8f
        )
        for (i in 0 until leaves.size / 5) {
            val lx = leaves[i * 5] + sin(t * 1.2f + leaves[i * 5 + 4]).toFloat() * 2.4f
            val ly = leaves[i * 5 + 1] + cos(t * 1.0f + leaves[i * 5 + 4] * 1.3f).toFloat() * 1.8f
            val lr = leaves[i * 5 + 2]
            fill.color = when (leaves[i * 5 + 3].toInt()) {
                0 -> 0xFF3F8A55.toInt()
                1 -> 0xFF57AC68.toInt()
                else -> 0xFF80CC81.toInt()
            }
            c.drawCircle(lx, ly, lr, fill)
        }

        // 垂挂的普通葡萄串
        val bunches = floatArrayOf(
            986f, 290f, 26f, 0.4f,
            1138f, 296f, 28f, 1.5f,
            1284f, 284f, 26f, 2.6f,
            1376f, 302f, 22f, 3.4f
        )
        for (i in 0 until bunches.size / 4) {
            val gx = bunches[i * 4] + sin(t * 1.3f + bunches[i * 4 + 3]).toFloat() * 2.6f
            val gy = bunches[i * 4 + 1] + cos(t * 1.1f + i).toFloat() * 1.6f
            val gr = bunches[i * 4 + 2]
            stroke.color = 0xFF6B8F3A.toInt()
            stroke.strokeWidth = 4f
            c.drawLine(gx, 224f, gx, gy - gr * 0.9f, stroke)
            drawFruit(
                c, gx, gy, gr, WordArt.GRAPE,
                rotDeg = sin(t * 1.2f + i * 0.7f).toFloat() * 3.4f,
                bitten = false, leafSway = sin(t * 1.6f + i).toFloat() * 0.35f
            )
        }

        // 目标葡萄串挂在架下
        stroke.color = 0xFF6B8F3A.toInt()
        stroke.strokeWidth = 5f
        c.drawLine(842f, 224f, 842f, 262f, stroke)
        if (t < 6.65f) {
            val wob = targetWobble(t)
            drawFruit(
                c, 842f, 292f, 36f, WordArt.GRAPE, rotDeg = wob * 0.7f, bitten = false,
                leafSway = sin(t * 2f).toFloat() * 0.35f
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
        val fruitStory = isFruitArt()

        // 手持物（仅水果关：7.35s 接住之后拿着水果）
        val heldX: Float
        val heldY: Float
        // 右手目标
        var rHX: Float
        var rHY: Float
        // 左手目标
        var lHX: Float
        var lHY: Float
        if (fruitStory) {
            heldX = kf(
                t,
                7.35f to 40f, 11.40f to 40f, 16.35f to 40f,
                16.75f to 92f, 20.85f to 92f, 21.25f to 88f, 30f to 88f
            )
            heldY = kf(
                t,
                7.35f to -146f, 7.62f to -188f, 7.90f to -198f, 10.90f to -198f,
                11.40f to -190f, 11.85f to -148f, 16.35f to -148f,
                16.75f to -208f, 20.85f to -208f, 21.25f to -202f, 30f to -202f
            )
            rHX = kf(
                t,
                0f to 46f, 1.80f to 46f, 2.28f to 104f, 6.50f to 104f,
                6.85f to 94f, 7.35f to 64f, 11.40f to 64f, 11.85f to 64f,
                16.35f to 64f, 16.75f to 90f, 20.90f to 90f, 21.30f to 92f, 30f to 92f
            )
            rHY = kf(
                t,
                0f to -102f, 1.80f to -102f, 2.28f to -206f, 6.50f to -206f,
                6.85f to -190f, 7.35f to -140f, 7.90f to -190f, 11.40f to -190f,
                11.85f to -140f, 16.35f to -140f, 16.75f to -178f, 20.90f to -178f,
                21.30f to -172f, 30f to -172f
            )
            lHX = kf(
                t,
                0f to -46f, 1.80f to -46f, 2.28f to -26f, 6.50f to -26f,
                6.85f to -4f, 7.35f to 16f, 11.40f to 16f, 11.85f to 16f,
                16.35f to 16f, 16.75f to -30f, 20.90f to -30f, 21.45f to -96f, 30f to -96f
            )
            lHY = kf(
                t,
                0f to -102f, 1.80f to -102f, 2.28f to -124f, 6.50f to -124f,
                6.85f to -180f, 7.35f to -140f, 7.90f to -188f, 11.40f to -188f,
                11.85f to -138f, 16.35f to -138f, 16.75f to -122f, 20.90f to -122f,
                21.45f to -202f, 30f to -202f
            )
        } else {
            // 展示模式（颜色 / 彩虹 / 动物）：先指向右侧主体，再张开双手轻拍，
            // 第三句双手举起欢呼，最后左手挥手告别
            heldX = 0f
            heldY = 0f
            rHX = kf(
                t,
                0f to 46f, 1.80f to 46f, 2.28f to 108f, 6.50f to 108f,
                6.85f to 84f, 7.35f to 86f, 8.25f to 86f, 8.55f to 56f, 8.85f to 86f,
                11.40f to 86f, 11.85f to 66f, 16.35f to 66f,
                16.75f to 92f, 20.90f to 92f, 21.30f to 92f, 30f to 92f
            )
            rHY = kf(
                t,
                0f to -102f, 1.80f to -102f, 2.28f to -206f, 6.50f to -206f,
                6.85f to -166f, 7.35f to -170f, 8.25f to -170f, 8.55f to -132f, 8.85f to -170f,
                11.40f to -170f, 11.85f to -140f, 16.35f to -140f,
                16.75f to -198f, 20.90f to -198f, 21.30f to -178f, 30f to -178f
            )
            lHX = kf(
                t,
                0f to -46f, 1.80f to -46f, 2.28f to -34f, 6.50f to -34f,
                6.85f to -84f, 7.35f to -86f, 8.25f to -86f, 8.55f to -56f, 8.85f to -86f,
                11.40f to -86f, 11.85f to -62f, 16.35f to -62f,
                16.75f to -92f, 20.90f to -92f, 21.45f to -96f, 30f to -96f
            )
            lHY = kf(
                t,
                0f to -102f, 1.80f to -102f, 2.28f to -124f, 6.50f to -124f,
                6.85f to -166f, 7.35f to -170f, 8.25f to -170f, 8.55f to -132f, 8.85f to -170f,
                11.40f to -170f, 11.85f to -140f, 16.35f to -140f,
                16.75f to -198f, 20.90f to -198f, 21.45f to -202f, 30f to -202f
            )
        }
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
        val chewBulge: Float
        val bitten: Boolean
        if (fruitStory) {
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
            chewBulge = chewW * (0.5f + 0.5f * sin(t * 11f))
            bitten = t >= 7.75f
        } else {
            // 展示模式：7 秒左右惊喜张嘴，其余时间保持笑容
            if (t in 6.70f..7.25f) {
                val u = (t - 6.70f) / 0.55f
                mouth = max(mouth, 0.72f * sin((u * PI).toFloat()))
            }
            chewBulge = 0f
            bitten = false
        }
        val blink = if (eyeHappy > 0.55f) 0f else blinkAt(t)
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

        // 手持水果（仅水果关）
        if (fruitStory && t >= 7.35f) {
            val heldRot = kf(
                t,
                7.35f to 12f, 7.75f to 4f, 11.4f to 4f, 11.9f to -6f,
                16.35f to -6f, 16.8f to -10f, 20.9f to 2f, 21.3f to -4f, 30f to 2f
            ) + sin(t * 1.7f).toFloat() * 2f
            drawFruit(
                c, heldX, heldY, 34f, art, rotDeg = heldRot, bitten = bitten,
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

        // 咬水果时飞出的碎屑（颜色随水果变化）
        if (t in 7.75f..8.35f) {
            val dt = t - 7.75f
            val ox = rootX + 24f
            val oy = rootY - 206f
            val (crumbLight, crumbMain) = when (art) {
                WordArt.APPLE -> 0xFFFFF2D8.toInt() to 0xFFE8574B.toInt()
                WordArt.BANANA -> 0xFFFFF0A8.toInt() to 0xFFE2B93A.toInt()
                WordArt.ORANGE -> 0xFFFFD089.toInt() to 0xFFF08A1F.toInt()
                WordArt.PEAR -> 0xFFEAF3A6.toInt() to 0xFFB4C947.toInt()
                WordArt.GRAPE -> 0xFFD8C8F5.toInt() to 0xFF7C5AC8.toInt()
                WordArt.PEACH -> 0xFFFFD9C2.toInt() to 0xFFFF8E77.toInt()
                else -> 0xFFFFF2D8.toInt() to 0xFFE8574B.toInt()
            }
            for (i in 0 until 6) {
                val vx = -40f - i * 16f + (i % 2) * 70f
                val vy = -70f - (i % 3) * 26f
                val px = ox + vx * dt
                val py = oy + vy * dt + 190f * dt * dt
                val a = ((1f - dt / 0.6f).coerceIn(0f, 1f) * 255f).toInt()
                fill.color = withAlpha(if (i % 2 == 0) crumbLight else crumbMain, a)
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

    /** 按水果类型分派绘制（词卡大图 / 树上果实 / 掉落 / 手持共用）。 */
    private fun drawFruit(
        c: Canvas, cx: Float, cy: Float, r: Float, kind: WordArt = art,
        rotDeg: Float = 0f, bitten: Boolean = false,
        leafSway: Float = 0f, alpha: Int = 255, biteAngleDeg: Float = 210f
    ) {
        when (kind) {
            WordArt.APPLE -> drawApple(c, cx, cy, r, rotDeg, bitten, leafSway, alpha, biteAngleDeg)
            WordArt.BANANA -> drawBanana(c, cx, cy, r, rotDeg, bitten, leafSway, alpha, biteAngleDeg)
            WordArt.ORANGE -> drawOrange(c, cx, cy, r, rotDeg, bitten, leafSway, alpha, biteAngleDeg)
            WordArt.PEAR -> drawPear(c, cx, cy, r, rotDeg, bitten, leafSway, alpha, biteAngleDeg)
            WordArt.GRAPE -> drawGrape(c, cx, cy, r, rotDeg, bitten, leafSway, alpha, biteAngleDeg)
            WordArt.PEACH -> drawPeach(c, cx, cy, r, rotDeg, bitten, leafSway, alpha, biteAngleDeg)
            else -> drawApple(c, cx, cy, r, rotDeg, bitten, leafSway, alpha, biteAngleDeg)
        }
    }

    /** 用咬口圆从轮廓中减去缺口后填充。 */
    private fun drawBittenShape(
        c: Canvas, shape: Path, r: Float, color: Int, alpha: Int, bitten: Boolean, biteAngleDeg: Float
    ) {
        if (bitten) {
            val rad = Math.toRadians(biteAngleDeg.toDouble())
            val bx = (cos(rad) * 0.54 * r).toFloat()
            val by = (sin(rad) * 0.54 * r).toFloat()
            bitePath.reset()
            bitePath.addCircle(bx, by, 0.40f * r, Path.Direction.CW)
            tmpPath.set(shape)
            tmpPath.op(bitePath, Path.Op.DIFFERENCE)
            fill.color = withAlpha(color, alpha)
            c.drawPath(tmpPath, fill)
        } else {
            fill.color = withAlpha(color, alpha)
            c.drawPath(shape, fill)
        }
    }

    /** 一片小叶：从 (x,y) 向 angleDeg 方向伸出，size 为叶长。 */
    private fun drawLeaf(c: Canvas, x: Float, y: Float, size: Float, angleDeg: Float, color: Int, alpha: Int) {
        c.save()
        c.translate(x, y)
        c.rotate(angleDeg)
        path.reset()
        path.moveTo(0f, 0f)
        path.cubicTo(size * 0.30f, -size * 0.42f, size * 0.76f, -size * 0.34f, size, 0f)
        path.cubicTo(size * 0.72f, size * 0.30f, size * 0.28f, size * 0.28f, 0f, 0f)
        path.close()
        fill.color = withAlpha(color, alpha)
        c.drawPath(path, fill)
        stroke.color = withAlpha(0xFF3F8A55.toInt(), (alpha * 0.7f).toInt())
        stroke.strokeWidth = max(1.5f, size * 0.045f)
        c.drawLine(size * 0.08f, 0f, size * 0.86f, 0f, stroke)
        c.restore()
    }

    /** 香蕉：横向月牙，左端果柄、右端花蒂尖。 */
    private fun drawBanana(
        c: Canvas, cx: Float, cy: Float, r: Float,
        rotDeg: Float, bitten: Boolean, leafSway: Float, alpha: Int, biteAngleDeg: Float
    ) {
        c.save()
        c.translate(cx, cy)
        c.rotate(rotDeg)

        path.reset()
        path.moveTo(-0.98f * r, -0.34f * r)
        path.cubicTo(-0.52f * r, 0.98f * r, 0.52f * r, 0.98f * r, 0.98f * r, -0.34f * r)
        path.cubicTo(0.48f * r, 0.30f * r, -0.48f * r, 0.30f * r, -0.98f * r, -0.34f * r)
        path.close()
        drawBittenShape(c, path, r, 0xFFF8D34C.toInt(), alpha, bitten, biteAngleDeg)

        // 下缘阴影与上缘高光
        stroke.color = withAlpha(0xFFD9A82E.toInt(), (alpha * 0.72f).toInt())
        stroke.strokeWidth = 0.085f * r
        path.reset()
        path.moveTo(-0.78f * r, -0.06f * r)
        path.cubicTo(-0.42f * r, 0.70f * r, 0.42f * r, 0.70f * r, 0.78f * r, -0.06f * r)
        c.drawPath(path, stroke)
        stroke.color = withAlpha(0xFFFFF2AE.toInt(), (alpha * 0.9f).toInt())
        stroke.strokeWidth = 0.10f * r
        path.reset()
        path.moveTo(-0.52f * r, 0.08f * r)
        path.quadTo(0f, 0.50f * r, 0.52f * r, 0.08f * r)
        c.drawPath(path, stroke)

        // 左端果柄、右端花蒂尖
        stroke.color = withAlpha(0xFF8A6A2B.toInt(), alpha)
        stroke.strokeWidth = 0.14f * r
        c.drawLine(-0.96f * r, -0.32f * r, -1.06f * r, -0.56f * r, stroke)
        fill.color = withAlpha(0xFF6F501F.toInt(), alpha)
        c.drawCircle(0.99f * r, -0.38f * r, 0.075f * r, fill)
        c.restore()
    }

    /** 橙子：橙黄色圆果 + 果皮小孔 + 高光 + 小绿叶。 */
    private fun drawOrange(
        c: Canvas, cx: Float, cy: Float, r: Float,
        rotDeg: Float, bitten: Boolean, leafSway: Float, alpha: Int, biteAngleDeg: Float
    ) {
        c.save()
        c.translate(cx, cy)
        c.rotate(rotDeg)

        path.reset()
        path.addOval(-0.94f * r, -0.90f * r, 0.94f * r, 0.90f * r, Path.Direction.CW)
        drawBittenShape(c, path, r, 0xFFFA9A2C.toInt(), alpha, bitten, biteAngleDeg)

        // 底部阴影
        fill.color = withAlpha(0xFFDD7A10.toInt(), (alpha * 0.30f).toInt())
        oval.set(-0.52f * r, 0.20f * r, 0.62f * r, 0.86f * r)
        c.drawOval(oval, fill)
        // 果皮小孔
        fill.color = withAlpha(0xFFD3710C.toInt(), (alpha * 0.42f).toInt())
        val pores = floatArrayOf(-0.34f, -0.10f, 0.28f, -0.26f, 0.44f, 0.12f, -0.16f, 0.34f, 0.18f, 0.46f, -0.52f, 0.16f)
        for (i in 0 until pores.size / 2) {
            c.drawCircle(pores[i * 2] * r, pores[i * 2 + 1] * r, 0.032f * r, fill)
        }
        // 高光
        fill.color = withAlpha(0xFFFFC56E.toInt(), (alpha * 0.70f).toInt())
        oval.set(-0.62f * r, -0.66f * r, 0.10f * r, -0.16f * r)
        c.drawOval(oval, fill)
        fill.color = withAlpha(0xFFFFFFFF.toInt(), (alpha * 0.75f).toInt())
        oval.set(-0.48f * r, -0.58f * r, -0.26f * r, -0.36f * r)
        c.drawOval(oval, fill)

        // 果蒂与叶子
        drawLeaf(c, 0.06f * r, -0.88f * r, 0.62f * r, -24f + leafSway * 16f, 0xFF5FB56B.toInt(), alpha)
        stroke.color = withAlpha(0xFF5F8A3A.toInt(), alpha)
        stroke.strokeWidth = 0.09f * r
        c.drawLine(0f, -0.84f * r, 0.04f * r, -1.02f * r, stroke)
        fill.color = withAlpha(0xFF4E8A3C.toInt(), alpha)
        c.drawCircle(0f, -0.88f * r, 0.075f * r, fill)
        c.restore()
    }

    /** 梨：上窄下宽的葫芦形，黄绿色。 */
    private fun drawPear(
        c: Canvas, cx: Float, cy: Float, r: Float,
        rotDeg: Float, bitten: Boolean, leafSway: Float, alpha: Int, biteAngleDeg: Float
    ) {
        c.save()
        c.translate(cx, cy)
        c.rotate(rotDeg)

        path.reset()
        path.moveTo(0f, -0.94f * r)
        path.cubicTo(0.24f * r, -0.98f * r, 0.34f * r, -0.62f * r, 0.38f * r, -0.36f * r)
        path.cubicTo(0.44f * r, -0.04f * r, 0.90f * r, 0.06f * r, 0.90f * r, 0.46f * r)
        path.cubicTo(0.90f * r, 0.84f * r, 0.46f * r, 1.04f * r, 0f, 1.04f * r)
        path.cubicTo(-0.46f * r, 1.04f * r, -0.90f * r, 0.84f * r, -0.90f * r, 0.46f * r)
        path.cubicTo(-0.90f * r, 0.06f * r, -0.44f * r, -0.04f * r, -0.38f * r, -0.36f * r)
        path.cubicTo(-0.34f * r, -0.62f * r, -0.24f * r, -0.98f * r, 0f, -0.94f * r)
        path.close()
        drawBittenShape(c, path, r, 0xFFC9DB52.toInt(), alpha, bitten, biteAngleDeg)

        // 体积光感
        fill.color = withAlpha(0xFFA2B538.toInt(), (alpha * 0.30f).toInt())
        oval.set(-0.10f * r, 0.10f * r, 0.86f * r, 0.98f * r)
        c.drawOval(oval, fill)
        fill.color = withAlpha(0xFFE6F08E.toInt(), (alpha * 0.45f).toInt())
        oval.set(-0.72f * r, 0.20f * r, -0.10f * r, 0.80f * r)
        c.drawOval(oval, fill)
        fill.color = withAlpha(0xFFFFFFFF.toInt(), (alpha * 0.72f).toInt())
        oval.set(-0.54f * r, -0.22f * r, -0.36f * r, 0.02f * r)
        c.drawOval(oval, fill)
        // 果点
        fill.color = withAlpha(0xFF8FA32F.toInt(), (alpha * 0.45f).toInt())
        for (i in 0 until 5) {
            val px = (-0.26f + i * 0.24f) * r
            val py = (0.30f + (i % 2) * 0.24f) * r
            c.drawCircle(px, py, 0.028f * r, fill)
        }

        // 果柄与叶子
        stroke.color = withAlpha(0xFF7A5230.toInt(), alpha)
        stroke.strokeWidth = 0.085f * r
        path.reset()
        path.moveTo(-0.02f * r, -0.92f * r)
        path.quadTo(0.02f * r, -1.06f * r, 0.10f * r, -1.16f * r)
        c.drawPath(path, stroke)
        drawLeaf(c, 0.02f * r, -0.98f * r, 0.52f * r, -28f + leafSway * 16f, 0xFF63B76B.toInt(), alpha)
        c.restore()
    }

    /** 葡萄：倒三角的一串紫色果粒 + 藤梗与两片叶子。 */
    private fun drawGrape(
        c: Canvas, cx: Float, cy: Float, r: Float,
        rotDeg: Float, bitten: Boolean, leafSway: Float, alpha: Int, biteAngleDeg: Float
    ) {
        c.save()
        c.translate(cx, cy)
        c.rotate(rotDeg)

        val gx = floatArrayOf(-0.42f, 0f, 0.42f, -0.60f, -0.20f, 0.20f, 0.60f, -0.40f, 0f, 0.40f, -0.18f, 0.18f, 0f)
        val gy = floatArrayOf(-0.60f, -0.64f, -0.60f, -0.16f, -0.20f, -0.20f, -0.16f, 0.28f, 0.26f, 0.28f, 0.68f, 0.68f, 1.04f)

        // 轮廓 = 全部果粒圆的并集
        path.reset()
        for (i in gx.indices) {
            path.addCircle(gx[i] * r, gy[i] * r, 0.29f * r, Path.Direction.CW)
        }
        drawBittenShape(c, path, r, 0xFF6C4BB7.toInt(), alpha, bitten, biteAngleDeg)

        // 逐粒果身 + 暗面 + 高光
        for (i in gx.indices) {
            val px = gx[i] * r
            val py = gy[i] * r
            fill.color = withAlpha(0xFF8A66D4.toInt(), alpha)
            c.drawCircle(px, py, 0.255f * r, fill)
            fill.color = withAlpha(0xFF5E3FA3.toInt(), (alpha * 0.32f).toInt())
            c.drawCircle(px + 0.07f * r, py + 0.08f * r, 0.15f * r, fill)
            fill.color = withAlpha(0xFFCDBDF5.toInt(), (alpha * 0.80f).toInt())
            c.drawCircle(px - 0.09f * r, py - 0.10f * r, 0.075f * r, fill)
        }

        // 藤梗与两片叶子
        stroke.color = withAlpha(0xFF6B8F3A.toInt(), alpha)
        stroke.strokeWidth = 0.10f * r
        path.reset()
        path.moveTo(0f, -0.86f * r)
        path.quadTo(-0.04f * r, -1.04f * r, 0.08f * r, -1.18f * r)
        c.drawPath(path, stroke)
        drawLeaf(c, 0.02f * r, -0.94f * r, 0.62f * r, -150f + leafSway * 12f, 0xFF63B76B.toInt(), alpha)
        drawLeaf(c, 0.06f * r, -0.96f * r, 0.58f * r, -26f - leafSway * 12f, 0xFF57AC68.toInt(), alpha)
        c.restore()
    }

    /** 桃子：粉橙色圆果 + 中缝 + 顶部两片叶子。 */
    private fun drawPeach(
        c: Canvas, cx: Float, cy: Float, r: Float,
        rotDeg: Float, bitten: Boolean, leafSway: Float, alpha: Int, biteAngleDeg: Float
    ) {
        c.save()
        c.translate(cx, cy)
        c.rotate(rotDeg)

        path.reset()
        path.moveTo(0f, -0.86f * r)
        path.cubicTo(0.32f * r, -1.02f * r, 0.92f * r, -0.78f * r, 0.94f * r, -0.10f * r)
        path.cubicTo(0.96f * r, 0.50f * r, 0.46f * r, 1.04f * r, 0f, 1.04f * r)
        path.cubicTo(-0.46f * r, 1.04f * r, -0.96f * r, 0.50f * r, -0.94f * r, -0.10f * r)
        path.cubicTo(-0.92f * r, -0.78f * r, -0.32f * r, -1.02f * r, 0f, -0.86f * r)
        path.close()
        drawBittenShape(c, path, r, 0xFFFF9E87.toInt(), alpha, bitten, biteAngleDeg)

        // 体积光感
        fill.color = withAlpha(0xFFEC7A67.toInt(), (alpha * 0.30f).toInt())
        oval.set(-0.50f * r, 0.18f * r, 0.62f * r, 0.98f * r)
        c.drawOval(oval, fill)
        fill.color = withAlpha(0xFFFF7E93.toInt(), (alpha * 0.26f).toInt())
        c.drawCircle(0.42f * r, -0.02f * r, 0.36f * r, fill)
        fill.color = withAlpha(0xFFFFD0A6.toInt(), (alpha * 0.72f).toInt())
        oval.set(-0.66f * r, -0.68f * r, -0.02f * r, -0.06f * r)
        c.drawOval(oval, fill)
        fill.color = withAlpha(0xFFFFFFFF.toInt(), (alpha * 0.70f).toInt())
        oval.set(-0.50f * r, -0.60f * r, -0.28f * r, -0.38f * r)
        c.drawOval(oval, fill)

        // 中缝
        stroke.color = withAlpha(0xFFDE6B60.toInt(), (alpha * 0.62f).toInt())
        stroke.strokeWidth = 0.055f * r
        path.reset()
        path.moveTo(0.02f * r, -0.86f * r)
        path.cubicTo(-0.20f * r, -0.40f * r, 0.22f * r, 0.36f * r, 0.06f * r, 0.90f * r)
        c.drawPath(path, stroke)

        // 顶部两片叶子与果柄
        drawLeaf(c, 0.02f * r, -0.90f * r, 0.64f * r, -152f + leafSway * 12f, 0xFF63B76B.toInt(), alpha)
        drawLeaf(c, 0.04f * r, -0.92f * r, 0.60f * r, -28f - leafSway * 12f, 0xFF57AC68.toInt(), alpha)
        stroke.color = withAlpha(0xFF7A5230.toInt(), alpha)
        stroke.strokeWidth = 0.075f * r
        path.reset()
        path.moveTo(0f, -0.88f * r)
        path.quadTo(0.02f * r, -1.0f * r, 0.10f * r, -1.10f * r)
        c.drawPath(path, stroke)
        c.restore()
    }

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

    // =====================================================================
    //  颜色 / 彩虹 / 动物：词卡图标与短剧场景
    // =====================================================================

    private val rainbowColors = intArrayOf(
        0xFFE8524D.toInt(), 0xFFF59A3C.toInt(), 0xFFF7CE46.toInt(),
        0xFF63BE6E.toInt(), 0xFF54A8EE.toInt(), 0xFF9A77DE.toInt()
    )

    private fun isFruitArt(): Boolean = art.isFruit

    private fun colorOf(a: WordArt): Int = when (a) {
        WordArt.RED -> 0xFFEA5148.toInt()
        WordArt.YELLOW -> 0xFFF8C63C.toInt()
        WordArt.BLUE -> 0xFF52A5EE.toInt()
        WordArt.GREEN -> 0xFF5CBB69.toInt()
        WordArt.PINK -> 0xFFF58CAB.toInt()
        WordArt.PURPLE -> 0xFF9B78DF.toInt()
        WordArt.WHITE -> 0xFFFDFAF3.toInt()
        WordArt.BLACK -> 0xFF3A3A44.toInt()
        WordArt.BROWN -> 0xFF9A6237.toInt()
        else -> 0
    }

    private fun isColorArt(): Boolean = art.category == WordCategory.COLOR

    /** 颜色明暗调整（保持 alpha）：f<1 变深、f>1 变浅。 */
    private fun shade(color: Int, f: Float): Int {
        val a = (color ushr 24) and 0xFF
        val r = (((color shr 16) and 0xFF) * f).toInt().coerceIn(0, 255)
        val g = (((color shr 8) and 0xFF) * f).toInt().coerceIn(0, 255)
        val b = ((color and 0xFF) * f).toInt().coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    /** 词卡右卡大图：按类型分派水果 / 颜料 / 彩虹 / 数字 / 小动物 / 物体图标（含落影）。 */
    private fun drawWordIcon(c: Canvas, cx: Float, cy: Float, scale: Float, rotDeg: Float, wt: Float) {
        val r = 138f * scale
        val t = wt / 1000f
        when {
            isFruitArt() -> {
                fill.color = 0x28A9763F
                oval.set(cx - 104f, 472f, cx + 104f, 508f)
                c.drawOval(oval, fill)
                drawFruit(
                    c, cx, cy, r, art, rotDeg = rotDeg, bitten = false,
                    leafSway = sin(wt * 0.003f).toFloat(), alpha = 255
                )
            }
            isColorArt() -> {
                fill.color = 0x28A9763F
                oval.set(cx - 104f, 444f, cx + 104f, 480f)
                c.drawOval(oval, fill)
                drawPaintBlob(c, cx, cy, r, colorOf(art), rotDeg)
            }
            art == WordArt.RAINBOW -> {
                fill.color = 0x28A9763F
                oval.set(cx - 100f, 432f, cx + 100f, 464f)
                c.drawOval(oval, fill)
                drawRainbowIcon(c, cx, cy, r, t)
            }
            art.category == WordCategory.NUMBER -> drawNumberIcon(c, cx, cy, scale, rotDeg, wt)
            art.category == WordCategory.ANIMAL -> {
                when (art) {
                    WordArt.FISH -> {
                        fill.color = 0x337FC8F3
                        oval.set(cx - 92f, cy + 74f, cx + 92f, cy + 110f)
                        c.drawOval(oval, fill)
                        drawAnimal(c, cx, cy, r / 70f, art, t, 0f)
                    }
                    WordArt.DUCK -> {
                        val ay = cy + r * 0.56f
                        fill.color = 0x337FC8F3
                        oval.set(cx - 100f, ay - 10f, cx + 100f, ay + 22f)
                        c.drawOval(oval, fill)
                        drawAnimal(c, cx, ay, r / 106f, art, t, 0f)
                    }
                    else -> {
                        // 陆地动物：脚底站在落影上方
                        val feetY = cy + r * 1.02f + sin(t * 2f).toFloat() * 2.5f
                        fill.color = 0x28A9763F
                        oval.set(cx - 88f, feetY - 10f, cx + 88f, feetY + 18f)
                        c.drawOval(oval, fill)
                        val s = if (art == WordArt.BIRD) r / 128f else r / 126f
                        drawAnimal(c, cx, feetY, s, art, t, 0f)
                    }
                }
            }
            else -> drawObjWordIcon(c, cx, cy, r, rotDeg, wt)
        }
    }

    /** 词卡右卡：通用物体类图标（形状 / 家人 / 身体 / 食物 / 交通 / 学习 / 家居 / 自然 / 玩具）。 */
    private fun drawObjWordIcon(c: Canvas, cx: Float, cy: Float, r: Float, rotDeg: Float, wt: Float) {
        fill.color = 0x28A9763F
        oval.set(cx - 96f, cy + r * 0.98f, cx + 96f, cy + r * 1.22f)
        c.drawOval(oval, fill)
        c.save()
        c.translate(cx, cy + 4f)
        c.rotate(rotDeg)
        val s = r / 106f
        c.scale(s, s)
        WordGlyphs.draw(c, art, wt / 1000f, 0f)
        c.restore()
    }

    /** 词卡右卡：数字关卡的大数字 + 下方 n 个小苹果（两行，每行最多 10 个）。 */
    private fun drawNumberIcon(c: Canvas, cx: Float, cy: Float, scale: Float, rotDeg: Float, wt: Float) {
        val n = art.numberValue ?: return
        val t = wt / 1000f
        fill.color = 0x66FFF3D6
        c.drawCircle(cx, cy, 152f * scale, fill)
        c.save()
        c.translate(cx, cy)
        c.rotate(rotDeg)
        textPaint.color = 0xFF3F6BD8.toInt()
        textPaint.textSize = 196f
        c.drawText(n.toString(), 0f, 26f, textPaint)
        val rows = if (n <= 10) 1 else 2
        val ar = when {
            n <= 5 -> 17f
            n <= 8 -> 13f
            n <= 10 -> 11.5f
            else -> 11f
        }
        val sp = ar * 2.25f
        val startY = if (rows == 1) 88f else 66f
        var idx = 0
        for (row in 0 until rows) {
            val cnt = if (rows == 1) n else if (row == 0) (n + 1) / 2 else n - (n + 1) / 2
            val rowW = (cnt - 1) * sp
            for (col in 0 until cnt) {
                val x = -rowW / 2f + col * sp
                val y = startY + row * (ar * 2.35f)
                drawApple(
                    c, x, y, ar,
                    rotDeg = sin(t * 2f + idx * 0.6f).toFloat() * 5f, bitten = false,
                    leafSway = sin(t * 2.6f + idx).toFloat(), alpha = 255
                )
                idx++
            }
        }
        c.restore()
    }

    /** 词卡：一大滴带高光的颜料（白色也靠外描边看清）。 */
    private fun drawPaintBlob(c: Canvas, cx: Float, cy: Float, r: Float, color: Int, rotDeg: Float) {
        c.save()
        c.translate(cx, cy)
        c.rotate(rotDeg)
        val blobs = floatArrayOf(
            0f, 0.02f, 0.70f,
            -0.46f, 0.24f, 0.42f,
            0.48f, 0.20f, 0.44f,
            0.04f, -0.44f, 0.44f,
            0.40f, -0.34f, 0.32f,
            -0.42f, -0.28f, 0.34f
        )
        // 外描边 + 本体
        for (pass in 0 until 2) {
            val grow = if (pass == 0) 1.09f else 1f
            path.reset()
            for (i in 0 until blobs.size / 3) {
                path.addCircle(
                    blobs[i * 3] * r * grow, blobs[i * 3 + 1] * r * grow,
                    blobs[i * 3 + 2] * r * grow, Path.Direction.CW
                )
            }
            fill.color = if (pass == 0) shade(color, 0.74f) else color
            c.drawPath(path, fill)
        }
        // 底部暗面
        fill.color = withAlpha(shade(color, 0.80f), 72)
        oval.set(-0.58f * r, 0.10f * r, 0.62f * r, 0.72f * r)
        c.drawOval(oval, fill)
        // 高光
        fill.color = 0x73FFFFFF
        oval.set(-0.50f * r, -0.52f * r, -0.06f * r, -0.16f * r)
        c.drawOval(oval, fill)
        fill.color = 0xCCFFFFFF.toInt()
        c.drawCircle(-0.48f * r, -0.10f * r, 0.085f * r, fill)
        // 飞到四周的小颜料点
        val drops = floatArrayOf(
            0.96f, -0.56f, 0.11f, 1.04f, -0.22f, 0.065f, -0.92f, -0.60f, 0.075f,
            0.88f, 0.68f, 0.08f, -0.66f, 0.80f, 0.06f, 0.42f, -0.92f, 0.055f
        )
        for (i in 0 until drops.size / 3) {
            val dx = drops[i * 3] * r
            val dy = drops[i * 3 + 1] * r
            val dr = drops[i * 3 + 2] * r
            fill.color = shade(color, 0.74f)
            c.drawCircle(dx, dy, dr * 1.18f, fill)
            fill.color = color
            c.drawCircle(dx, dy, dr, fill)
        }
        c.restore()
    }

    /** 词卡：六色彩虹 + 两端小白云。 */
    private fun drawRainbowIcon(c: Canvas, cx: Float, cy: Float, r: Float, t: Float) {
        val ccy = cy + r * 0.50f
        val band = r * 0.105f
        val outer = r * 1.02f
        // 底部柔光
        fill.color = 0x55FFFFFF
        oval.set(cx - outer, ccy - outer * 0.42f, cx + outer, ccy + outer * 0.22f)
        c.drawOval(oval, fill)
        for (i in rainbowColors.indices) {
            stroke.color = rainbowColors[i]
            stroke.strokeWidth = band + 1f
            val rr = outer - band * 0.5f - band * i
            oval.set(cx - rr, ccy - rr, cx + rr, ccy + rr)
            c.drawArc(oval, 180f, 180f, false, stroke)
        }
        // 两端白云（盖住弧脚）
        val cs = r / 250f
        drawCloud(c, cx - outer + 22f * cs, ccy + 6f, cs)
        drawCloud(c, cx + outer - 22f * cs, ccy + 6f, cs)
        // 小闪光
        for (i in 0 until 3) {
            val a = t * 1.4f + i * 2.1f
            val tw = 0.5f + 0.5f * sin(t * 3f + i * 1.7f).toFloat()
            drawSparkle(
                c, cx + cos(a).toFloat() * (outer + 12f), ccy - outer * 0.60f + sin(a).toFloat() * 26f,
                11f + 4f * tw, (190f * tw).toInt(), 0xFFFFD86B.toInt()
            )
        }
    }

    // ---------------- 颜色：气球草地短剧 ----------------

    private fun drawBalloon(c: Canvas, cx: Float, cy: Float, r: Float, color: Int, t: Float, phase: Float) {
        // 气球绳
        val knotY = cy + r * 1.12f
        val sw = sin(t * 1.6f + phase).toFloat() * 14f
        stroke.color = 0x993F4A5E.toInt()
        stroke.strokeWidth = 2.4f
        path.reset()
        path.moveTo(cx, knotY)
        path.cubicTo(cx - 8f + sw * 0.4f, knotY + r * 0.7f, cx + 10f + sw, knotY + r * 1.3f, cx + sw * 0.6f, knotY + r * 1.9f)
        c.drawPath(path, stroke)
        // 气球结
        fill.color = shade(color, 0.74f)
        path.reset()
        path.moveTo(cx - r * 0.13f, knotY)
        path.lineTo(cx + r * 0.13f, knotY)
        path.lineTo(cx, knotY + r * 0.16f)
        path.close()
        c.drawPath(path, fill)
        // 气球身：深色描边 + 本体
        fill.color = shade(color, 0.74f)
        oval.set(cx - r * 0.86f * 1.06f, cy - r * 1.06f, cx + r * 0.86f * 1.06f, cy + r * 1.04f * 1.06f)
        c.drawOval(oval, fill)
        fill.color = color
        oval.set(cx - r * 0.86f, cy - r, cx + r * 0.86f, cy + r * 1.04f)
        c.drawOval(oval, fill)
        // 体积暗面
        fill.color = withAlpha(shade(color, 0.78f), 76)
        oval.set(cx - r * 0.30f, cy - r * 0.20f, cx + r * 0.80f, cy + r * 1.00f)
        c.drawOval(oval, fill)
        // 高光
        fill.color = 0x8CFFFFFF.toInt()
        oval.set(cx - r * 0.58f, cy - r * 0.74f, cx - r * 0.16f, cy - r * 0.34f)
        c.drawOval(oval, fill)
        fill.color = 0xD9FFFFFF.toInt()
        c.drawCircle(cx - r * 0.56f, cy - r * 0.16f, r * 0.10f, fill)
    }

    /** 颜色关短剧：三个同色气球在右侧飘着，背景点缀与颜色呼应。 */
    private fun drawColorScene(c: Canvas, t: Float) {
        val color = colorOf(art)
        // 背景点缀（位于气球后方）
        when (art) {
            WordArt.RED -> {
                for (i in 0 until 6) {
                    val bx = 742f + i * 112f + sin(t * 1.1f + i).toFloat() * 5f
                    val by = 150f + (i % 2) * 46f
                    drawBlossom(c, bx, by, 15f + (i % 3) * 3f, 0xFFF58A84.toInt())
                }
                drawButterfly(c, 1380f + cos(t * 0.9f).toFloat() * 34f, 230f, t, color)
            }
            WordArt.YELLOW -> {
                // 暖阳光芒 + 黄蝴蝶
                stroke.color = withAlpha(0xFFFFE08A.toInt(), 95)
                stroke.strokeWidth = 5f
                for (i in 0 until 10) {
                    val a = i * (PI / 5) + sin(t * 0.5f).toFloat() * 0.1f
                    val r1 = 168f
                    val r2 = 202f + 10f * sin(t * 1.4f + i).toFloat()
                    c.drawLine(
                        248f + cos(a).toFloat() * r1, 96f + sin(a).toFloat() * r1,
                        248f + cos(a).toFloat() * r2, 96f + sin(a).toFloat() * r2, stroke
                    )
                }
                drawButterfly(c, 760f + sin(t * 1.1f).toFloat() * 40f, 210f, t, color)
                drawButterfly(c, 1380f + cos(t * 0.9f).toFloat() * 36f, 190f, t + 1f, color)
            }
            WordArt.BLUE -> {
                drawButterfly(c, 760f + sin(t * 1.1f).toFloat() * 40f, 210f, t, color)
                drawButterfly(c, 1380f + cos(t * 0.9f).toFloat() * 36f, 190f, t + 1f, color)
                drawButterfly(c, 1470f + sin(t * 1.3f + 1f).toFloat() * 26f, 300f, t + 2f, color)
            }
            WordArt.GREEN -> {
                // 右下小灌木与蝴蝶
                fill.color = 0xFF4FA45C.toInt()
                c.drawCircle(1330f, 520f, 58f, fill)
                c.drawCircle(1400f, 500f, 48f, fill)
                c.drawCircle(1458f, 528f, 42f, fill)
                fill.color = 0xFF72C27B.toInt()
                c.drawCircle(1320f, 500f, 34f, fill)
                c.drawCircle(1392f, 480f, 28f, fill)
                drawButterfly(c, 780f + sin(t * 1.2f).toFloat() * 36f, 250f, t, color)
            }
            WordArt.PINK -> {
                // 粉色花枝与蝴蝶
                for (i in 0 until 7) {
                    drawBlossom(
                        c, 760f + i * 88f + sin(t * 1.1f + i).toFloat() * 4f, 190f + (i % 2) * 46f,
                        18f + (i % 3) * 3f, 0xFFFBC0D2.toInt()
                    )
                }
                drawButterfly(c, 1370f + sin(t * 1.0f).toFloat() * 40f, 300f, t, color)
            }
            WordArt.PURPLE -> {
                for (i in 0 until 6) {
                    drawBlossom(
                        c, 752f + i * 112f, 462f + (i % 2) * 26f,
                        15f + (i % 2) * 3f, 0xFFB79BE8.toInt()
                    )
                }
                drawButterfly(c, 1370f + cos(t * 1.0f).toFloat() * 44f, 240f, t, color)
                drawButterfly(c, 780f + sin(t * 1.2f).toFloat() * 30f, 300f, t + 1.4f, color)
            }
            WordArt.WHITE -> {
                drawCloud(c, 1430f + sin(t * 0.14f + 1f).toFloat() * 14f, 210f, 0.85f)
                drawCloud(c, 760f + sin(t * 0.17f).toFloat() * 12f, 190f, 0.7f)
            }
            WordArt.BLACK -> {
                // 夜空里闪烁的小星星
                val sx = floatArrayOf(760f, 880f, 1000f, 1120f, 1240f, 1380f, 1480f)
                val sy = floatArrayOf(150f, 220f, 130f, 240f, 150f, 210f, 140f)
                for (i in 0 until sx.size) {
                    val tw = 0.55f + 0.45f * sin(t * 2.6f + i * 1.3f).toFloat()
                    drawSparkle(c, sx[i], sy[i], 10f + 4f * tw, (215f * tw).toInt(), 0xFFFFE9A8.toInt())
                }
            }
            WordArt.BROWN -> {
                // 草地上的小蘑菇
                for (i in 0 until 4) {
                    val mx = 770f + i * 150f
                    val my = 500f + (i % 2) * 18f
                    fill.color = 0xFFF4E3C8.toInt()
                    rect.set(mx - 14f, my, mx + 14f, my + 48f)
                    c.drawRoundRect(rect, 9f, 9f, fill)
                    fill.color = 0xFF9A6237.toInt()
                    oval.set(mx - 36f, my - 34f, mx + 36f, my + 16f)
                    c.drawOval(oval, fill)
                    fill.color = 0xFFF4E3C8.toInt()
                    c.drawCircle(mx - 14f, my - 10f, 6f, fill)
                    c.drawCircle(mx + 12f, my - 14f, 4.5f, fill)
                }
                drawButterfly(c, 1370f + cos(t * 1.0f).toFloat() * 36f, 230f, t, color)
            }
            else -> {}
        }
        // 6.65~7.35s 轻弹一下，16.75s 后欢呼上浮
        val bounce = when {
            t in 6.65f..7.35f -> sin(((t - 6.65f) / 0.70f * PI).toFloat()) * 30f
            t in 16.75f..17.35f -> sin(((t - 16.75f) / 0.60f * PI).toFloat()) * 26f
            else -> 0f
        }
        val b1 = sin(t * 1.25f).toFloat() * 9f
        val b2 = sin(t * 1.05f + 1.3f).toFloat() * 11f
        val b3 = sin(t * 1.4f + 2.4f).toFloat() * 8f
        drawBalloon(c, 842f, 310f - b1 - bounce * 0.8f, 66f, color, t, 0.4f)
        drawBalloon(c, 1172f, 310f - b3 - bounce * 0.85f, 60f, color, t, 2.0f)
        drawBalloon(c, 1010f, 246f - b2 - bounce, 80f, color, t, 1.2f)
        // 指一指 / 欢呼时气球周围星光
        val a1 = when {
            t in 2.9f..4.9f -> sin(((t - 2.9f) / 2.0f * PI).toFloat()).coerceAtLeast(0f)
            t >= 16.8f -> 0.55f + 0.35f * sin(t * 3.2f).toFloat()
            else -> 0f
        }
        if (a1 > 0.03f) {
            for (i in 0 until 4) {
                val ang = t * 1.7f + i * 1.57f
                val rr = 150f + 14f * sin(t * 2.4f + i).toFloat()
                drawSparkle(
                    c, 1010f + cos(ang).toFloat() * rr * 0.9f, 270f + sin(ang).toFloat() * rr * 0.55f,
                    13f + 5f * sin(t * 4f + i).toFloat(),
                    (200f * a1).coerceIn(0f, 255f).toInt(), 0xFFFFE082.toInt()
                )
            }
        }
    }

    // ---------------- 彩虹：雨后大彩虹短剧 ----------------

    private fun drawRainbowScene(c: Canvas, t: Float) {
        val progress = smooth(t, 0.45f, 2.35f)
        val ccx = 1062f
        val ccy = 444f
        val band = 30f
        val outer = 336f
        if (progress > 0.001f) {
            // 6.65~7.35s、16.75s 后轻微呼吸膨胀
            val pulse = when {
                t in 6.65f..7.35f -> sin(((t - 6.65f) / 0.70f * PI).toFloat()) * 0.025f
                t in 16.75f..17.4f -> sin(((t - 16.75f) / 0.65f * PI).toFloat()) * 0.02f
                else -> 0f
            }
            c.save()
            c.scale(1f + pulse, 1f + pulse, ccx, ccy)
            // 柔光衬底
            stroke.color = withAlpha(0xFFFFFFFF.toInt(), (70f * progress).toInt())
            stroke.strokeWidth = band + 26f
            val halo = outer + band * 0.1f
            oval.set(ccx - halo, ccy - halo, ccx + halo, ccy + halo)
            c.drawArc(oval, 180f, 180f * progress, false, stroke)
            // 六条色带：从两端向中间生长
            val sweep = 90f * progress
            for (i in rainbowColors.indices) {
                val rr = outer - band * i
                stroke.color = rainbowColors[i]
                stroke.strokeWidth = band + 1f
                oval.set(ccx - rr, ccy - rr, ccx + rr, ccy + rr)
                c.drawArc(oval, 180f, sweep, false, stroke)
                c.drawArc(oval, 270f + 90f * (1f - progress), sweep, false, stroke)
            }
            c.restore()
        }
        // 两朵大云叠在彩虹脚上，托住两端
        drawCloud(c, 706f + sin(t * 0.2f).toFloat() * 5f, 438f, 1.55f)
        drawCloud(c, 1418f + sin(t * 0.17f + 1f).toFloat() * 5f, 432f, 1.45f)
        // 彩虹顶上的闪光
        if (progress > 0.9f) {
            val env = ((progress - 0.9f) / 0.1f).coerceIn(0f, 1f)
            for (i in 0 until 5) {
                val ang = t * 1.2f + i * 1.26f
                val rr = 300f + 26f * sin(t * 2.1f + i).toFloat()
                val tw = 0.55f + 0.45f * sin(t * 3.6f + i * 1.4f).toFloat()
                drawSparkle(
                    c, ccx + cos(ang).toFloat() * rr, 300f + sin(ang).toFloat() * 80f,
                    13f + 5f * tw, (170f * env * tw).toInt(), 0xFFFFE082.toInt()
                )
            }
        }
    }

    // ---------------- 动物：草地 / 池塘短剧 ----------------

    private fun drawSceneFeature(c: Canvas, t: Float) {
        when (art.category) {
            WordCategory.FRUIT -> drawOrchardTree(c, t)
            WordCategory.COLOR -> drawColorScene(c, t)
            WordCategory.RAINBOW -> drawRainbowScene(c, t)
            WordCategory.ANIMAL -> drawAnimalScene(c, t)
            WordCategory.NUMBER -> drawNumberScene(c, t)
            else -> drawObjectScene(c, t)
        }
    }

    /** 数字关短剧：草地上按数量依次弹出 n 个苹果，顶部木牌显示数字。 */
    private fun drawNumberScene(c: Canvas, t: Float) {
        val n = art.numberValue ?: return
        val cx = 1010f
        val react = max(
            smooth(t, 6.55f, 6.75f) * (1f - smooth(t, 7.45f, 7.8f)),
            smooth(t, 16.72f, 16.9f) * (1f - smooth(t, 19.0f, 19.6f))
        )
        fill.color = 0x38FFFFFF
        oval.set(cx - 320f, 60f, cx + 320f, 560f)
        c.drawOval(oval, fill)
        // 顶部数字木牌
        val tagA = smooth(t, 0.25f, 0.65f)
        if (tagA > 0.01f) {
            c.save()
            c.translate(cx, 110f)
            val ts = 0.82f + 0.18f * easeOutBack(tagA)
            c.scale(ts, ts)
            fill.color = 0xFFB97B4C.toInt()
            rect.set(-78f, -48f, 78f, 48f)
            c.drawRoundRect(rect, 22f, 22f, fill)
            fill.color = 0xFFFFF3DC.toInt()
            rect.set(-70f, -40f, 70f, 40f)
            c.drawRoundRect(rect, 17f, 17f, fill)
            textPaint.color = 0xFF3F6BD8.toInt()
            textPaint.textSize = 62f
            c.drawText(n.toString(), 0f, 22f, textPaint)
            c.restore()
        }
        val rows = if (n <= 10) 1 else 2
        val colsMax = if (rows == 1) n else (n + 1) / 2
        val sp = if (colsMax > 1) minOf(100f, 720f / (colsMax - 1)) else 0f
        val ar = when {
            n <= 5 -> 36f
            n <= 10 -> 31f
            else -> 27f
        }
        val startY = if (rows == 1) 366f else 302f
        val rowGap = 112f
        var idx = 0
        for (row in 0 until rows) {
            val cnt = if (rows == 1) n else if (row == 0) (n + 1) / 2 else n - (n + 1) / 2
            val rowW = (cnt - 1) * sp
            for (col in 0 until cnt) {
                val i = idx
                idx++
                val popStart = 0.45f + i * 0.07f
                val pop = smooth(t, popStart, popStart + 0.30f)
                if (pop <= 0.01f) continue
                val x = cx - rowW / 2f + col * sp
                val bob = sin(t * 2.0f + i * 0.7f).toFloat() * 4.5f
                var jump = 0f
                val j1 = (t - 6.68f - (i % 6) * 0.03f) / 0.46f
                if (j1 in 0f..1f) jump -= 26f * sin((j1 * PI).toFloat())
                val j2 = (t - 16.82f - (i % 5) * 0.05f) / 0.44f
                if (j2 in 0f..1f) jump -= 22f * sin((j2 * PI).toFloat())
                val j3 = (t - 17.42f - (i % 4) * 0.04f) / 0.40f
                if (j3 in 0f..1f) jump -= 16f * sin((j3 * PI).toFloat())
                // 小落影（固定在草地上）
                fill.color = withAlpha(0x1E2F6B3A, 56)
                val sy = startY + row * rowGap + ar * 0.92f
                oval.set(x - ar * 0.9f, sy - 5f, x + ar * 0.9f, sy + 9f)
                c.drawOval(oval, fill)
                val sc = 0.35f + 0.65f * easeOutBack(pop)
                drawApple(
                    c, x, startY + row * rowGap + bob + jump, ar * sc * (1f + 0.05f * react),
                    rotDeg = sin(t * 1.8f + i * 0.6f).toFloat() * 5f, bitten = false,
                    leafSway = sin(t * 2.2f + i).toFloat(), alpha = 255
                )
            }
        }
    }

    /** 通用物体短剧：草地右侧的大图标（形状 / 家人 / 身体 / 食物 / 交通 / 学习 / 家居 / 自然 / 玩具）。 */
    private fun drawObjectScene(c: Canvas, t: Float) {
        val react = max(
            smooth(t, 6.55f, 6.75f) * (1f - smooth(t, 7.45f, 7.8f)),
            smooth(t, 16.72f, 16.9f) * (1f - smooth(t, 19.0f, 19.6f))
        )
        val cx = 952f
        val baseY = 338f
        val idle = sin(t * 1.7f).toFloat() * 6f
        val u1 = (t - 6.70f) / 0.52f
        val hop1 = if (u1 in 0f..1f) -32f * sin((u1 * PI).toFloat()) else 0f
        val u2 = (t - 16.84f) / 0.46f
        val hop2 = if (u2 in 0f..1f) -26f * sin((u2 * PI).toFloat()) else 0f
        val u3 = (t - 17.42f) / 0.42f
        val hop3 = if (u3 in 0f..1f) -18f * sin((u3 * PI).toFloat()) else 0f
        val hop = hop1 + hop2 + hop3
        // 落影
        fill.color = withAlpha(0x1E2F6B3A, 76)
        val shr = (1f + hop / 240f).coerceIn(0.72f, 1f)
        oval.set(cx - 168f * shr, 536f, cx + 168f * shr, 576f)
        c.drawOval(oval, fill)
        // 柔光底
        fill.color = 0x33FFFFFF
        c.drawCircle(cx, baseY + 8f, 214f, fill)
        // 主体图标
        c.save()
        c.translate(cx, baseY + idle + hop)
        c.rotate(sin(t * 1.5f).toFloat() * 2.6f)
        val sc = 2.35f * (1f + 0.05f * react)
        c.scale(sc, sc)
        WordGlyphs.draw(c, art, t, react)
        c.restore()
    }

    private fun drawPond(c: Canvas, t: Float) {
        val cx = 1024f
        val cy = 520f
        // 岸边
        fill.color = 0xFFD6C49E.toInt()
        oval.set(cx - 360f, cy - 88f, cx + 360f, cy + 76f)
        c.drawOval(oval, fill)
        // 水面
        fill.color = 0xFF7FC8F3.toInt()
        oval.set(cx - 338f, cy - 74f, cx + 338f, cy + 62f)
        c.drawOval(oval, fill)
        fill.color = 0xFFA6DBF8.toInt()
        oval.set(cx - 286f, cy - 54f, cx + 286f, cy + 42f)
        c.drawOval(oval, fill)
        // 波纹
        stroke.color = 0x99FFFFFF.toInt()
        stroke.strokeWidth = 3.2f
        for (i in 0 until 3) {
            val w = 70f + 54f * i
            val sx = cx - 160f + i * 150f + sin(t * 1.1f + i * 1.4f).toFloat() * 14f
            oval.set(sx - w, cy + 10f + i * 8f, sx + w, cy + 34f + i * 8f)
            c.drawArc(oval, 200f, 140f, false, stroke)
        }
        // 左侧荷叶与荷花
        fill.color = 0xFF5DB36A.toInt()
        oval.set(cx - 292f, cy - 22f, cx - 190f, cy + 12f)
        c.drawOval(oval, fill)
        stroke.color = 0xFF3F8F52.toInt()
        stroke.strokeWidth = 2.4f
        c.drawLine(cx - 244f, cy - 5f, cx - 216f, cy - 3f, stroke)
        drawBlossom(c, cx - 246f, cy - 32f, 20f, 0xFFF9B5CC.toInt())
    }

    /** 动物关短剧：草地上的小动物（或池塘里的鱼 / 鸭）在右侧与露西互动。 */
    private fun drawAnimalScene(c: Canvas, t: Float) {
        val inWater = art == WordArt.FISH || art == WordArt.DUCK
        if (inWater) drawPond(c, t)
        val ax = 952f
        val groundY = 552f
        // 6.65~7.4s、16.72~19s 兴奋互动
        val react = max(
            smooth(t, 6.55f, 6.75f) * (1f - smooth(t, 7.45f, 7.8f)),
            smooth(t, 16.72f, 16.9f) * (1f - smooth(t, 19.0f, 19.6f))
        )
        when (art) {
            WordArt.FISH -> {
                val jumpU = (t - 6.72f) / 0.62f
                val jump = if (jumpU in 0f..1f) -96f * sin((jumpU * PI).toFloat()) else 0f
                val jump2U = (t - 16.88f) / 0.56f
                val jump2 = if (jump2U in 0f..1f) -74f * sin((jump2U * PI).toFloat()) else 0f
                val bob = sin(t * 2.1f).toFloat() * 6f
                val fy = 506f + bob + jump + jump2
                val rot = (jump + jump2) / 96f * 16f
                c.save()
                c.translate(ax, fy)
                c.rotate(rot)
                drawAnimal(c, 0f, 0f, 1.35f, art, t, react)
                c.restore()
                // 跃起 / 落水时的水花
                if (jumpU in 0.3f..1f || jump2U in 0.3f..1f) {
                    val k = if (jumpU in 0.3f..1f) (jumpU - 0.3f) / 0.7f else (jump2U - 0.3f) / 0.7f
                    stroke.color = withAlpha(0xCCFFFFFF.toInt(), ((1f - k) * 220f).toInt())
                    stroke.strokeWidth = 3f
                    for (i in 0 until 5) {
                        val dx = (i - 2) * 26f
                        val dy = -14f - sin((k * PI).toFloat()) * (26f + (i % 2) * 14f)
                        c.drawCircle(ax + dx, 492f + dy, 4.5f + (i % 2) * 1.5f, stroke)
                    }
                }
            }
            WordArt.DUCK -> {
                val bob = sin(t * 2.0f).toFloat() * 4f - react * 5f
                drawAnimal(c, ax, 528f + bob, 1.15f, art, t, react)
            }
            else -> {
                val hop = animalHop(t)
                fill.color = withAlpha(0x1E2F6B3A, 76)
                val shr = (1f + hop / 420f).coerceIn(0.6f, 1f)
                oval.set(ax - 78f * shr, groundY - 14f, ax + 78f * shr, groundY + 16f)
                c.drawOval(oval, fill)
                val s = when (art) {
                    WordArt.BIRD -> 1.05f
                    else -> 1.25f
                }
                drawAnimal(c, ax, groundY + hop, s, art, t, react)
            }
        }
    }

    /** 陆地动物起跳位移：6.72s 跳一下、16.88s 连跳两下、21.4s 小跳。 */
    private fun animalHop(t: Float): Float {
        var hop = 0f
        val u1 = (t - 6.72f) / 0.48f
        if (u1 in 0f..1f) hop -= 34f * sin((u1 * PI).toFloat())
        val u2 = (t - 16.88f) / 0.42f
        if (u2 in 0f..1f) hop -= 30f * sin((u2 * PI).toFloat())
        val u3 = (t - 17.42f) / 0.42f
        if (u3 in 0f..1f) hop -= 24f * sin((u3 * PI).toFloat())
        val u4 = (t - 21.40f) / 0.36f
        if (u4 in 0f..1f) hop -= 16f * sin((u4 * PI).toFloat())
        return hop
    }

    /** 展示类短剧（颜色 / 彩虹 / 动物）的特效层：与水果关同节奏的星光、星芒与结尾爱心。 */
    private fun showFxCenter(): Pair<Float, Float> = when {
        isColorArt() -> 1010f to 262f
        art == WordArt.RAINBOW -> 1062f to 280f
        art.category == WordCategory.NUMBER -> 1010f to 330f
        art.category == WordCategory.ANIMAL ->
            if (art == WordArt.FISH || art == WordArt.DUCK) 960f to 470f else 952f to 430f
        else -> 952f to 338f
    }

    private fun drawShowFx(c: Canvas, t: Float, rootX: Float, rootY: Float) {
        val fx = showFxCenter()
        val cx = fx.first
        val cy = fx.second
        // 指一指时的环绕星光
        val a1 = when {
            t in 2.9f..4.9f -> sin(((t - 2.9f) / 2.0f * PI).toFloat()).coerceAtLeast(0f)
            t in 6.0f..6.7f -> ((t - 6.0f) / 0.7f) * 0.9f
            else -> 0f
        }
        if (a1 > 0.02f) {
            for (i in 0 until 4) {
                val ang = t * 2.3f + i * 1.57f
                val r = 140f + 12f * sin(t * 5f + i).toFloat()
                drawSparkle(
                    c, cx + cos(ang).toFloat() * r * 0.85f, cy + sin(ang).toFloat() * r * 0.55f,
                    12f + 4f * sin(t * 7f + i).toFloat(), (210f * a1).toInt(), 0xFFFFD86B.toInt()
                )
            }
        }
        // 6.65s 主体反应时的星芒
        if (t in 6.65f..7.5f) {
            val u = (t - 6.65f) / 0.85f
            for (i in 0 until 8) {
                val ang = i * (PI / 4) + 0.2f
                val r1 = 90f + 54f * u
                val r2 = r1 + 20f
                stroke.color = withAlpha(0xFFFFF4B8.toInt(), (220f * (1f - u)).toInt())
                stroke.strokeWidth = 4.5f
                c.drawLine(
                    cx + cos(ang).toFloat() * r1, cy + sin(ang).toFloat() * r1,
                    cx + cos(ang).toFloat() * r2, cy + sin(ang).toFloat() * r2, stroke
                )
            }
        }
        // 尾声的星光与爱心
        if (t >= 16.75f) {
            val env = smooth(t, 16.75f, 17.15f) * (1f - 0.45f * smooth(t, 21.0f, 21.6f))
            for (i in 0 until 5) {
                val ang = t * 1.6f + i * 1.26f
                val r = 118f + 12f * sin(t * 3f + i).toFloat()
                val tw = 0.55f + 0.45f * sin(t * 5f + i * 1.3f).toFloat()
                drawSparkle(
                    c, cx + cos(ang).toFloat() * r, cy - 20f + sin(ang).toFloat() * r * 0.7f,
                    12f + 4f * tw, (205f * env * tw).toInt(), 0xFFFFD86B.toInt()
                )
            }
            if (t >= 21.0f) {
                for (i in 0 until 3) {
                    val u = (t - 21.0f - i * 0.28f) / 2.6f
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

    /** 小动物统一入口：除 FISH 以身体中心为锚点外，(x, y) 为脚底 / 水面接触点。 */
    private fun drawAnimal(c: Canvas, x: Float, y: Float, s: Float, kind: WordArt, t: Float, react: Float) {
        c.save()
        c.translate(x, y)
        c.scale(s, s)
        when (kind) {
            WordArt.CAT -> drawCat(c, t, react)
            WordArt.DOG -> drawDog(c, t, react)
            WordArt.BIRD -> drawBird(c, t, react)
            WordArt.FISH -> drawFish(c, t, react)
            WordArt.DUCK -> drawDuck(c, t, react)
            WordArt.RABBIT -> drawRabbit(c, t, react)
            WordArt.PANDA -> drawPanda(c, t, react)
            else -> {}
        }
        c.restore()
    }

    /** 小动物眼睛：react>0.6 时笑成弯月，blink 时一条线，否则黑亮圆眼。 */
    private fun aEye(c: Canvas, x: Float, y: Float, r: Float, react: Float, blink: Float) {
        if (react > 0.6f) {
            stroke.color = 0xFF33241E.toInt()
            stroke.strokeWidth = r * 0.46f
            path.reset()
            path.moveTo(x - r * 1.05f, y + r * 0.42f)
            path.quadTo(x, y - r * 0.90f, x + r * 1.05f, y + r * 0.42f)
            c.drawPath(path, stroke)
            return
        }
        if (blink > 0.5f) {
            stroke.color = 0xFF33241E.toInt()
            stroke.strokeWidth = r * 0.42f
            c.drawLine(x - r, y, x + r, y, stroke)
            return
        }
        fill.color = 0xFF2E211C.toInt()
        c.drawCircle(x, y, r, fill)
        fill.color = 0xFFFFFFFF.toInt()
        c.drawCircle(x - r * 0.34f, y - r * 0.36f, r * 0.34f, fill)
    }

    /** 小猫：橘色坐姿，尾巴摇动，额纹 + 胡须。 */
    private fun drawCat(c: Canvas, t: Float, react: Float) {
        val fur = 0xFFF2A65A.toInt()
        val dark = 0xFFD9873C.toInt()
        val cream = 0xFFFFF4E4.toInt()
        val wag = sin(t * (3.2f + react * 6f)).toFloat()
        // 尾巴
        stroke.color = dark
        stroke.strokeWidth = 14f
        path.reset()
        path.moveTo(32f, -32f)
        path.cubicTo(66f, -34f, 80f, -78f - wag * 8f, 64f + wag * 14f, -112f)
        c.drawPath(path, stroke)
        // 耳朵（在头后）
        for (sign in intArrayOf(-1, 1)) {
            fill.color = fur
            path.reset()
            path.moveTo(sign * 42f, -142f)
            path.lineTo(sign * 34f, -186f)
            path.lineTo(sign * 8f, -152f)
            path.close()
            c.drawPath(path, fill)
            fill.color = 0xFFFFC2B2.toInt()
            path.reset()
            path.moveTo(sign * 34f, -148f)
            path.lineTo(sign * 30f, -172f)
            path.lineTo(sign * 17f, -154f)
            path.close()
            c.drawPath(path, fill)
        }
        // 身体
        fill.color = fur
        oval.set(-40f, -100f, 40f, 2f)
        c.drawOval(oval, fill)
        fill.color = cream
        oval.set(-22f, -74f, 22f, 0f)
        c.drawOval(oval, fill)
        // 前爪
        oval.set(-28f, -22f, -4f, 4f)
        c.drawOval(oval, fill)
        oval.set(4f, -22f, 28f, 4f)
        c.drawOval(oval, fill)
        stroke.color = 0x553D2A1E
        stroke.strokeWidth = 2f
        c.drawLine(-19f, -5f, -19f, 0f, stroke)
        c.drawLine(-11f, -5f, -11f, 0f, stroke)
        c.drawLine(11f, -5f, 11f, 0f, stroke)
        c.drawLine(19f, -5f, 19f, 0f, stroke)
        // 头
        fill.color = fur
        oval.set(-44f, -166f, 44f, -84f)
        c.drawOval(oval, fill)
        // 额头虎斑
        stroke.color = dark
        stroke.strokeWidth = 5f
        c.drawLine(-11f, -161f, -7f, -148f, stroke)
        c.drawLine(0f, -163f, 0f, -150f, stroke)
        c.drawLine(11f, -161f, 7f, -148f, stroke)
        // 口鼻
        fill.color = cream
        oval.set(-20f, -120f, 1f, -94f)
        c.drawOval(oval, fill)
        oval.set(-1f, -120f, 20f, -94f)
        c.drawOval(oval, fill)
        fill.color = 0xFFF28A8E.toInt()
        path.reset()
        path.moveTo(-6f, -116f)
        path.lineTo(6f, -116f)
        path.lineTo(0f, -107f)
        path.close()
        c.drawPath(path, fill)
        // 嘴
        stroke.color = 0xFF6B4433.toInt()
        stroke.strokeWidth = 2.6f
        path.reset()
        path.moveTo(0f, -107f)
        path.quadTo(-4f, -99f, -10f, -103f)
        c.drawPath(path, stroke)
        path.reset()
        path.moveTo(0f, -107f)
        path.quadTo(4f, -99f, 10f, -103f)
        c.drawPath(path, stroke)
        // 胡须
        stroke.color = 0xAA6B4433.toInt()
        stroke.strokeWidth = 2f
        c.drawLine(-20f, -109f, -44f, -114f, stroke)
        c.drawLine(-20f, -103f, -44f, -100f, stroke)
        c.drawLine(20f, -109f, 44f, -114f, stroke)
        c.drawLine(20f, -103f, 44f, -100f, stroke)
        // 眼睛、腮红
        val blink = blinkAt(t)
        aEye(c, -18f, -132f, 6.8f, react, blink)
        aEye(c, 18f, -132f, 6.8f, react, blink)
        fill.color = 0x55FF8F80
        c.drawCircle(-31f, -118f, 6f, fill)
        c.drawCircle(31f, -118f, 6f, fill)
    }

    /** 小狗：棕色坐姿，垂耳 + 摇尾巴，开心时吐舌头。 */
    private fun drawDog(c: Canvas, t: Float, react: Float) {
        val fur = 0xFFBE7E52.toInt()
        val dark = 0xFF905A36.toInt()
        val cream = 0xFFFFF1DE.toInt()
        val wag = sin(t * (4f + react * 9f)).toFloat()
        // 尾巴（摇）
        stroke.color = dark
        stroke.strokeWidth = 13f
        path.reset()
        path.moveTo(36f, -34f)
        path.quadTo(68f + wag * 10f, -52f, 62f + wag * 24f, -96f)
        c.drawPath(path, stroke)
        // 垂耳（在头后）
        for (sign in intArrayOf(-1, 1)) {
            fill.color = dark
            c.save()
            c.rotate(sign * 10f, sign * 36f, -150f)
            oval.set(sign * 40f - 16f, -168f, sign * 40f + 16f, -102f)
            c.drawOval(oval, fill)
            c.restore()
        }
        // 身体
        fill.color = fur
        oval.set(-42f, -102f, 42f, 2f)
        c.drawOval(oval, fill)
        fill.color = cream
        oval.set(-22f, -78f, 22f, 0f)
        c.drawOval(oval, fill)
        // 前爪
        oval.set(-28f, -20f, -4f, 4f)
        c.drawOval(oval, fill)
        oval.set(4f, -20f, 28f, 4f)
        c.drawOval(oval, fill)
        stroke.color = 0x553D2A1E
        stroke.strokeWidth = 2f
        c.drawLine(-19f, -4f, -19f, 1f, stroke)
        c.drawLine(19f, -4f, 19f, 1f, stroke)
        // 头
        fill.color = fur
        oval.set(-42f, -168f, 42f, -88f)
        c.drawOval(oval, fill)
        // 口鼻
        fill.color = cream
        oval.set(-24f, -118f, 24f, -82f)
        c.drawOval(oval, fill)
        // 鼻子
        fill.color = 0xFF3A2A22.toInt()
        oval.set(-10f, -118f, 10f, -102f)
        c.drawOval(oval, fill)
        // 舌头
        if (react > 0.25f || sin(t * 1.3f).toFloat() > 0.55f) {
            fill.color = 0xFFFF8E9E.toInt()
            oval.set(-7f, -97f, 7f, -74f)
            c.drawOval(oval, fill)
            stroke.color = 0xFFE06C7E.toInt()
            stroke.strokeWidth = 2f
            c.drawLine(0f, -94f, 0f, -81f, stroke)
        }
        // 嘴
        stroke.color = 0xFF6B4433.toInt()
        stroke.strokeWidth = 2.6f
        path.reset()
        path.moveTo(0f, -103f)
        path.quadTo(-5f, -92f, -12f, -97f)
        c.drawPath(path, stroke)
        path.reset()
        path.moveTo(0f, -103f)
        path.quadTo(5f, -92f, 12f, -97f)
        c.drawPath(path, stroke)
        // 眼睛、腮红
        val blink = blinkAt(t)
        aEye(c, -17f, -134f, 6.8f, react, blink)
        aEye(c, 17f, -134f, 6.8f, react, blink)
        fill.color = 0x55FF8F80
        c.drawCircle(-30f, -118f, 6f, fill)
        c.drawCircle(30f, -118f, 6f, fill)
    }

    /** 小鸟：蓝身白肚、橙喙，扇翅蹦跳。 */
    private fun drawBird(c: Canvas, t: Float, react: Float) {
        val blue = 0xFF5FB0F0.toInt()
        val dark = 0xFF3F8BD1.toInt()
        val belly = 0xFFD2ECFF.toInt()
        // 腿
        stroke.color = 0xFFF0A03C.toInt()
        stroke.strokeWidth = 4f
        c.drawLine(-10f, -24f, -10f, 0f, stroke)
        c.drawLine(8f, -24f, 8f, 0f, stroke)
        c.drawLine(-10f, 0f, -18f, 2f, stroke)
        c.drawLine(-10f, 0f, -4f, 2f, stroke)
        c.drawLine(8f, 0f, 0f, 2f, stroke)
        c.drawLine(8f, 0f, 16f, 2f, stroke)
        // 尾羽
        stroke.color = dark
        stroke.strokeWidth = 8f
        c.drawLine(-32f, -64f, -62f, -86f, stroke)
        c.drawLine(-34f, -60f, -68f, -68f, stroke)
        // 身体
        fill.color = blue
        oval.set(-42f, -104f, 36f, -16f)
        c.drawOval(oval, fill)
        fill.color = belly
        oval.set(-28f, -76f, 28f, -22f)
        c.drawOval(oval, fill)
        // 翅膀（扇动）
        val flap = sin(t * (6f + react * 8f)).toFloat() * (8f + react * 16f)
        c.save()
        c.rotate(flap * 0.7f, 0f, -74f)
        fill.color = dark
        oval.set(-26f, -86f, 26f, -40f)
        c.drawOval(oval, fill)
        fill.color = 0xFF8ACBFA.toInt()
        oval.set(-18f, -79f, 20f, -46f)
        c.drawOval(oval, fill)
        c.restore()
        // 头
        fill.color = blue
        c.drawCircle(20f, -114f, 28f, fill)
        // 头顶翎毛
        stroke.color = dark
        stroke.strokeWidth = 6f
        c.drawLine(14f, -138f, 8f, -156f, stroke)
        c.drawLine(22f, -140f, 22f, -160f, stroke)
        // 喙
        fill.color = 0xFFF5A13A.toInt()
        path.reset()
        path.moveTo(44f, -120f)
        path.lineTo(70f, -110f)
        path.lineTo(44f, -102f)
        path.close()
        c.drawPath(path, fill)
        stroke.color = 0xFFD9822A.toInt()
        stroke.strokeWidth = 2f
        c.drawLine(46f, -110f, 65f, -110f, stroke)
        // 眼睛
        aEye(c, 28f, -122f, 5.4f, react, blinkAt(t))
        fill.color = 0x55FF8F80
        c.drawCircle(35f, -108f, 5f, fill)
    }

    /** 小鱼：橙色鱼身 + 摆尾 + 气泡（以身体中心为原点）。 */
    private fun drawFish(c: Canvas, t: Float, react: Float) {
        val body = 0xFFF69348.toInt()
        val dark = 0xFFE2732E.toInt()
        val light = 0xFFFFD3A0.toInt()
        val wag = sin(t * (3.4f + react * 7f)).toFloat()
        // 尾鳍
        fill.color = dark
        path.reset()
        path.moveTo(-34f, 0f)
        path.cubicTo(-48f, -8f, -58f + wag * 8f, -26f, -70f + wag * 12f, -24f)
        path.quadTo(-62f + wag * 10f, -4f, -70f + wag * 12f, 24f)
        path.cubicTo(-58f + wag * 8f, 26f, -48f, 8f, -34f, 0f)
        path.close()
        c.drawPath(path, fill)
        // 背鳍
        path.reset()
        path.moveTo(-14f, -26f)
        path.quadTo(2f, -46f, 22f, -24f)
        path.close()
        c.drawPath(path, fill)
        // 身体
        fill.color = body
        path.reset()
        path.moveTo(50f, 0f)
        path.cubicTo(34f, -30f, 2f, -34f, -36f, -10f)
        path.lineTo(-36f, 10f)
        path.cubicTo(2f, 34f, 34f, 30f, 50f, 0f)
        path.close()
        c.drawPath(path, fill)
        // 肚皮
        fill.color = light
        oval.set(-26f, 4f, 36f, 26f)
        c.drawOval(oval, fill)
        // 鳞片
        stroke.color = 0x66D96A25
        stroke.strokeWidth = 2.4f
        for (i in 0 until 2) {
            val sx = -6f - i * 16f
            oval.set(sx - 9f, -9f, sx + 9f, 9f)
            c.drawArc(oval, -70f, 140f, false, stroke)
        }
        // 侧鳍
        fill.color = dark
        c.save()
        c.rotate(wag * 18f, -4f, 4f)
        oval.set(-14f, -2f, 10f, 16f)
        c.drawOval(oval, fill)
        c.restore()
        // 眼睛
        if (blinkAt(t) > 0.5f) {
            stroke.color = 0xFF3B2A22.toInt()
            stroke.strokeWidth = 3.2f
            c.drawLine(21f, -8f, 35f, -8f, stroke)
        } else {
            fill.color = 0xFFFFFFFF.toInt()
            c.drawCircle(28f, -8f, 8.5f, fill)
            fill.color = 0xFF2E211C.toInt()
            c.drawCircle(30f, -8f, 4.8f, fill)
            fill.color = 0xFFFFFFFF.toInt()
            c.drawCircle(28.4f, -9.8f, 1.9f, fill)
        }
        // 嘴
        stroke.color = 0xFFB8551E.toInt()
        stroke.strokeWidth = 2.6f
        path.reset()
        path.moveTo(46f, 4f)
        path.quadTo(39f, 9f, 34f, 5f)
        c.drawPath(path, stroke)
        // 气泡
        val bub = t * 34f
        for (i in 0 until 3) {
            val by = -34f - ((bub + i * 36f) % 96f)
            val bx = 56f + i * 9f + sin(t * 2f + i).toFloat() * 5f
            stroke.color = 0x99FFFFFF.toInt()
            stroke.strokeWidth = 2.4f
            c.drawCircle(bx, by, 4.2f + i * 1.2f, stroke)
        }
    }

    /** 小鸭：黄身橙喙，浮在水面，拍翅膀。 */
    private fun drawDuck(c: Canvas, t: Float, react: Float) {
        val yellow = 0xFFFFD75E.toInt()
        val light = 0xFFFFF0B0.toInt()
        val wing = 0xFFF2BE3C.toInt()
        // 水面波纹
        stroke.color = 0x99FFFFFF.toInt()
        stroke.strokeWidth = 3f
        oval.set(-64f, -12f, 64f, 14f)
        c.drawArc(oval, 12f, 156f, false, stroke)
        oval.set(-44f, -16f, 44f, 8f)
        c.drawArc(oval, 20f, 140f, false, stroke)
        // 尾巴尖
        fill.color = yellow
        path.reset()
        path.moveTo(-46f, -58f)
        path.lineTo(-76f, -76f)
        path.lineTo(-42f, -76f)
        path.close()
        c.drawPath(path, fill)
        // 身体
        oval.set(-56f, -84f, 44f, -4f)
        c.drawOval(oval, fill)
        // 肚子亮面
        fill.color = light
        oval.set(-40f, -58f, 26f, -12f)
        c.drawOval(oval, fill)
        // 翅膀（扇动）
        val flap = sin(t * (4f + react * 8f)).toFloat() * (4f + react * 10f)
        c.save()
        c.rotate(-flap, -8f, -56f)
        fill.color = wing
        oval.set(-40f, -70f, 16f, -34f)
        c.drawOval(oval, fill)
        stroke.color = 0xFFD9A52C.toInt()
        stroke.strokeWidth = 2.4f
        c.drawArc(oval, 20f, 140f, false, stroke)
        c.restore()
        // 头
        fill.color = yellow
        c.drawCircle(26f, -98f, 27f, fill)
        // 喙
        fill.color = 0xFFF5A13A.toInt()
        path.reset()
        path.moveTo(48f, -104f)
        path.lineTo(82f, -96f)
        path.lineTo(48f, -86f)
        path.close()
        c.drawPath(path, fill)
        stroke.color = 0xFFD9822A.toInt()
        stroke.strokeWidth = 2f
        c.drawLine(50f, -95f, 77f, -95f, stroke)
        // 眼睛
        aEye(c, 35f, -106f, 5.4f, react, blinkAt(t))
        fill.color = 0x55FF8F80
        c.drawCircle(40f, -92f, 5f, fill)
    }

    /** 小兔：奶白坐姿、长耳朵、粉鼻与门牙，圆尾巴。 */
    private fun drawRabbit(c: Canvas, t: Float, react: Float) {
        val white = 0xFFFDFAF3.toInt()
        val shadeC = 0xFFE9DCC9.toInt()
        val pink = 0xFFF7B5C4.toInt()
        val line = 0xFFC8B7A1.toInt()
        // 圆尾巴
        fill.color = white
        c.drawCircle(42f, -36f, 17f, fill)
        stroke.color = line
        stroke.strokeWidth = 3f
        c.drawCircle(42f, -36f, 17f, stroke)
        // 长耳朵（轻摆）
        val twitch = sin(t * 2.2f).toFloat() * 4f + react * 6f
        for (sign in intArrayOf(-1, 1)) {
            c.save()
            c.rotate(sign * (4f + twitch * 0.6f), sign * 14f, -140f)
            fill.color = white
            oval.set(sign * 14f - 13f, -202f, sign * 14f + 13f, -126f)
            c.drawOval(oval, fill)
            stroke.color = line
            stroke.strokeWidth = 3f
            c.drawOval(oval, stroke)
            fill.color = pink
            oval.set(sign * 14f - 6f, -190f, sign * 14f + 6f, -140f)
            c.drawOval(oval, fill)
            c.restore()
        }
        // 身体
        fill.color = white
        oval.set(-40f, -94f, 40f, 2f)
        c.drawOval(oval, fill)
        stroke.color = line
        stroke.strokeWidth = 3f
        c.drawOval(oval, stroke)
        fill.color = shadeC
        oval.set(-22f, -64f, 22f, -4f)
        c.drawOval(oval, fill)
        // 后脚
        fill.color = white
        oval.set(-40f, -18f, -8f, 4f)
        c.drawOval(oval, fill)
        oval.set(8f, -18f, 40f, 4f)
        c.drawOval(oval, fill)
        stroke.color = line
        stroke.strokeWidth = 2.6f
        oval.set(-40f, -18f, -8f, 4f)
        c.drawOval(oval, stroke)
        oval.set(8f, -18f, 40f, 4f)
        c.drawOval(oval, stroke)
        // 前爪
        fill.color = white
        oval.set(-17f, -48f, 0f, -18f)
        c.drawOval(oval, fill)
        oval.set(0f, -48f, 17f, -18f)
        c.drawOval(oval, fill)
        // 头
        fill.color = white
        oval.set(-38f, -150f, 38f, -74f)
        c.drawOval(oval, fill)
        stroke.color = line
        stroke.strokeWidth = 3f
        c.drawOval(oval, stroke)
        // 腮红
        fill.color = 0x66FF9FB2
        c.drawCircle(-25f, -102f, 8f, fill)
        c.drawCircle(25f, -102f, 8f, fill)
        // 眼睛
        val blink = blinkAt(t)
        aEye(c, -14f, -118f, 6f, react, blink)
        aEye(c, 14f, -118f, 6f, react, blink)
        // 鼻子与嘴
        fill.color = pink
        path.reset()
        path.moveTo(-5f, -107f)
        path.lineTo(5f, -107f)
        path.lineTo(0f, -100f)
        path.close()
        c.drawPath(path, fill)
        stroke.color = 0xFF8A6A5A.toInt()
        stroke.strokeWidth = 2.2f
        path.reset()
        path.moveTo(0f, -100f)
        path.quadTo(-3f, -94f, -8f, -97f)
        c.drawPath(path, stroke)
        path.reset()
        path.moveTo(0f, -100f)
        path.quadTo(3f, -94f, 8f, -97f)
        c.drawPath(path, stroke)
        // 门牙
        fill.color = 0xFFFFFFFF.toInt()
        rect.set(-4f, -98f, 4f, -89f)
        c.drawRoundRect(rect, 1.6f, 1.6f, fill)
        stroke.color = line
        stroke.strokeWidth = 1.4f
        c.drawLine(0f, -97f, 0f, -90f, stroke)
    }

    /** 熊猫：黑白坐姿，抱一根青竹，黑眼圈里白色小眼睛。 */
    private fun drawPanda(c: Canvas, t: Float, react: Float) {
        val white = 0xFFFDFBF7.toInt()
        val black = 0xFF33313A.toInt()
        val line = 0xFFD6CCBC.toInt()
        // 竹子（轻晃）
        val sway = sin(t * 1.8f).toFloat() * 3f + react * 3f
        c.save()
        c.rotate(sway, 50f, 0f)
        stroke.color = 0xFF67B45E.toInt()
        stroke.strokeWidth = 7f
        c.drawLine(48f, 0f, 56f, -152f, stroke)
        stroke.color = 0xFF4A9648.toInt()
        stroke.strokeWidth = 2.2f
        for (i in 0 until 4) {
            c.drawLine(46f + i * 2.6f, -28f - i * 36f, 58f + i * 2.6f, -30f - i * 36f, stroke)
        }
        drawLeaf(c, 55f, -134f, 34f, -40f, 0xFF6BC26A.toInt(), 255)
        drawLeaf(c, 54f, -118f, 32f, -140f, 0xFF57B25D.toInt(), 255)
        drawLeaf(c, 56f, -146f, 30f, -20f, 0xFF7BCB74.toInt(), 255)
        c.restore()
        // 身体
        fill.color = white
        oval.set(-46f, -98f, 46f, 2f)
        c.drawOval(oval, fill)
        stroke.color = line
        stroke.strokeWidth = 3f
        c.drawOval(oval, stroke)
        // 黑色手臂与脚
        fill.color = black
        oval.set(-54f, -84f, -14f, -28f)
        c.drawOval(oval, fill)
        oval.set(14f, -84f, 54f, -28f)
        c.drawOval(oval, fill)
        oval.set(-42f, -18f, -8f, 4f)
        c.drawOval(oval, fill)
        oval.set(8f, -18f, 42f, 4f)
        c.drawOval(oval, fill)
        // 肚皮
        fill.color = white
        oval.set(-24f, -74f, 24f, -24f)
        c.drawOval(oval, fill)
        // 耳朵
        fill.color = black
        c.drawCircle(-36f, -158f, 17f, fill)
        c.drawCircle(36f, -158f, 17f, fill)
        // 头
        fill.color = white
        oval.set(-46f, -166f, 46f, -78f)
        c.drawOval(oval, fill)
        stroke.color = line
        stroke.strokeWidth = 3f
        c.drawOval(oval, stroke)
        // 黑眼圈
        fill.color = black
        c.save()
        c.rotate(-18f, -19f, -126f)
        oval.set(-33f, -140f, -5f, -112f)
        c.drawOval(oval, fill)
        c.restore()
        c.save()
        c.rotate(18f, 19f, -126f)
        oval.set(5f, -140f, 33f, -112f)
        c.drawOval(oval, fill)
        c.restore()
        // 眼睛（黑眼圈里用白色弯月 / 白点）
        val blink = blinkAt(t)
        if (react > 0.6f) {
            stroke.color = 0xFFFFFFFF.toInt()
            stroke.strokeWidth = 3.4f
            path.reset()
            path.moveTo(-25f, -123f)
            path.quadTo(-19f, -131f, -13f, -123f)
            c.drawPath(path, stroke)
            path.reset()
            path.moveTo(13f, -123f)
            path.quadTo(19f, -131f, 25f, -123f)
            c.drawPath(path, stroke)
        } else if (blink > 0.5f) {
            stroke.color = 0xFFFFFFFF.toInt()
            stroke.strokeWidth = 3.2f
            c.drawLine(-24f, -126f, -14f, -126f, stroke)
            c.drawLine(14f, -126f, 24f, -126f, stroke)
        } else {
            fill.color = 0xFFFFFFFF.toInt()
            c.drawCircle(-19f, -126f, 5.2f, fill)
            c.drawCircle(19f, -126f, 5.2f, fill)
            fill.color = 0xFF1F1E24.toInt()
            c.drawCircle(-19f, -126f, 2.8f, fill)
            c.drawCircle(19f, -126f, 2.8f, fill)
            fill.color = 0xFFFFFFFF.toInt()
            c.drawCircle(-20.2f, -127.4f, 1.3f, fill)
            c.drawCircle(17.8f, -127.4f, 1.3f, fill)
        }
        // 鼻子
        fill.color = black
        oval.set(-7f, -110f, 7f, -100f)
        c.drawOval(oval, fill)
        // 嘴
        stroke.color = 0xFF4A4348.toInt()
        stroke.strokeWidth = 2.4f
        path.reset()
        path.moveTo(0f, -101f)
        path.quadTo(-4f, -93f, -11f, -97f)
        c.drawPath(path, stroke)
        path.reset()
        path.moveTo(0f, -101f)
        path.quadTo(4f, -93f, 11f, -97f)
        c.drawPath(path, stroke)
        // 腮红
        fill.color = 0x55FF9FB0
        c.drawCircle(-34f, -106f, 7f, fill)
        c.drawCircle(34f, -106f, 7f, fill)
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
