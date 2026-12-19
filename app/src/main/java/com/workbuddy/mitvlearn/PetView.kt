package com.workbuddy.mitvlearn

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.PorterDuff
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View

/**
 * 界面最左侧的 3D 风格宠物小黑猫。
 *
 * 纯 Canvas 绘制：用径向渐变体积光、球面高光、轮廓反光与地面软阴影模拟三维质感；
 * 根据答题反馈切换表情动作：
 *  - [Action.CORRECT] 开心：跳跃、笑眼、举起双爪、尾巴快速摆动、星星与爱心
 *  - [Action.WRONG]   委屈：垂耳、低头、八字眉、半闭眼、汗滴、尾巴下垂
 *  - [Action.RETRY]   打气：歪头、举起肉垫小爪挥动、火花
 *  - [Action.NEXT]    欢呼：连续跳跃、笑眼、星星与爱心
 *  - [Action.TALK]    说话：口型开合、轻微点头
 *  - [Action.IDLE]    待机：呼吸起伏、眨眼、尾巴慢摆
 */
class PetView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    enum class Action { IDLE, TALK, CORRECT, WRONG, RETRY, NEXT }

    private companion object {
        const val HEAD_CY = -1.03f
        const val HEAD_RX = 0.385f
        const val HEAD_RY = 0.335f
        const val EYE_X = 0.155f
        const val EYE_Y = -1.035f
        const val EYE_RX = 0.112f
        const val EYE_RY = 0.132f
        const val UNIT_R = 0.84f
        const val CX_R = 0.53f
    }

    private var action = Action.IDLE
    private var actionStartMs = 0L
    private var actionDurMs = 0L
    private val baseMs = System.nanoTime() / 1_000_000L
    private val density = resources.displayMetrics.density

    // 软件位图缓存：部分电视 GPU 在大倍率缩放的硬件画布上绘制小坐标 Path / 大半径径向渐变会出现丢失或黑斑，
    // 先把小黑猫画进与视图等大的位图，再整体贴到硬件画布，绘制结果稳定且无锯齿异常。
    private var layerBmp: Bitmap? = null
    private var layerCanvas: Canvas? = null
    private var lastFrameAt = 0L
    private val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Palette.line
    }
    private val frameLoop = object : Runnable {
        override fun run() {
            val now = System.nanoTime() / 1_000_000L
            if (now - lastFrameAt >= 33L) {
                lastFrameAt = now
                invalidate()
            }
            postOnAnimation(this)
        }
    }

    // ---------------- 画笔 ----------------
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f, 0f, 0.50f,
            intArrayOf(0x8A141822.toInt(), 0x4D141822, 0x00141822),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private val tailDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        color = 0xFF12141A.toInt()
    }
    private val tailLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        color = 0x664B5366
    }

    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            -0.10f, -0.60f, 0.62f,
            intArrayOf(0xFF596071.toInt(), 0xFF2C303C.toInt(), 0xFF101216.toInt()),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
    }
    private val chestPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0.01f, -0.64f, 0.26f,
            intArrayOf(0xB36C7488.toInt(), 0x40272B35, 0x00272B35),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
    }
    private val pawPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            -0.06f, -0.10f, 0.30f,
            intArrayOf(0xFF50586A.toInt(), 0xFF242833.toInt(), 0xFF101216.toInt()),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
    }
    private val toeLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
        color = 0xCC0A0B0E.toInt(); strokeWidth = 0.018f
    }
    private val collarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        strokeWidth = 0.082f
        shader = LinearGradient(
            -0.30f, 0f, 0.30f, 0f,
            intArrayOf(0xFFB43522.toInt(), 0xFFF0674A.toInt(), 0xFFC73E28.toInt()),
            floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP
        )
    }
    private val bellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            -0.020f, -0.655f, 0.115f,
            intArrayOf(0xFFFFF4B8.toInt(), 0xFFF2BC42.toInt(), 0xFFA27218.toInt()),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
    }
    private val bellRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = 0x996F4B0F.toInt(); strokeWidth = 0.014f
    }
    private val bellShinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xE6FFFFFF.toInt()
    }
    private val bellSlitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
        color = 0xB37A5410.toInt(); strokeWidth = 0.016f
    }

    private val earPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xFF1A1D24.toInt()
    }
    private val earEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeJoin = Paint.Join.ROUND
        color = 0x66434A5C; strokeWidth = 0.014f
    }
    private val earInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xFFE893A2.toInt()
    }
    private val earInnerLight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0x80FFD3DA.toInt()
    }

    private val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            -0.14f, -1.20f, 0.62f,
            intArrayOf(0xFF616879.toInt(), 0xFF2D313D.toInt(), 0xFF101216.toInt()),
            floatArrayOf(0f, 0.52f, 1f), Shader.TileMode.CLAMP
        )
    }
    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
        color = 0x38B4C0DA.toInt(); strokeWidth = 0.018f
    }

    private val irisLeftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            -EYE_X - 0.028f, EYE_Y - 0.045f, 0.17f,
            intArrayOf(0xFFFFF8BE.toInt(), 0xFFF3C63F.toInt(), 0xFFB38018.toInt()),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP
        )
    }
    private val irisRightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            EYE_X - 0.028f, EYE_Y - 0.045f, 0.17f,
            intArrayOf(0xFFFFF8BE.toInt(), 0xFFF3C63F.toInt(), 0xFFB38018.toInt()),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP
        )
    }
    private val pupilPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xFF121419.toInt()
    }
    private val shinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xFFFFFFFF.toInt()
    }
    private val eyeRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = 0xE60A0B0F.toInt(); strokeWidth = 0.016f
    }
    private val eyeRimFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xE60A0B0F.toInt()
    }
    private val closedEyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
        color = 0xFF9099AD.toInt(); strokeWidth = 0.024f
    }
    private val happyEyeGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
        color = 0x4DFFD166; strokeWidth = 0.095f
    }
    private val happyEyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
        color = 0xFFFFE08A.toInt(); strokeWidth = 0.052f
    }
    private val browPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
        color = 0xFF9AA2B5.toInt(); strokeWidth = 0.032f
    }

    private val nosePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xFFF39CA9.toInt()
    }
    private val noseShinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0x99FFFFFF.toInt()
    }
    private val mouthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        color = 0xFFB9C0D2.toInt(); strokeWidth = 0.022f
    }
    private val mouthDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xFF2C1219.toInt()
    }
    private val tonguePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xFFF08EA0.toInt()
    }
    private val mouthOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeJoin = Paint.Join.ROUND
        color = 0x99FFD9DF.toInt(); strokeWidth = 0.016f
    }
    private val whiskerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
        color = 0xFF8E96A8.toInt(); strokeWidth = 0.012f
    }

    private val armPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
        color = 0xFF1E222B.toInt(); strokeWidth = 0.115f
    }
    private val armShinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
        color = 0x59464E60; strokeWidth = 0.024f
    }
    private val raisedPawPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            -0.43f, -0.85f, 0.24f,
            intArrayOf(0xFF565E71.toInt(), 0xFF242833.toInt(), 0xFF101216.toInt()),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
    }
    /** 右爪专用：高光位置镜像到右侧，避免右爪整体发黑。 */
    private val raisedPawPaintR = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0.43f, -0.85f, 0.24f,
            intArrayOf(0xFF565E71.toInt(), 0xFF242833.toInt(), 0xFF101216.toInt()),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
    }
    private val padPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xFFF5A3AF.toInt()
    }

    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val heartPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xFFFF8FA3.toInt()
    }
    private val dropPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xFFA8D4FF.toInt()
    }
    private val dropShinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xCCFFFFFF.toInt()
    }

    private val chipBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val chipStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val chipTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private val scratchPath = Path()
    private val mouthPath = Path()
    private val tmpRect = RectF()

    // ---------------- 对外控制 ----------------

    /** 播放一个表情动作；[durMs] 结束后自动回到待机。 */
    fun play(a: Action, durMs: Long = 0L) {
        action = a
        actionStartMs = System.nanoTime() / 1_000_000L
        actionDurMs = if (a == Action.IDLE) 0L else durMs.coerceAtLeast(600L)
        invalidate()
    }

    fun currentAction(): Action = action

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        lastFrameAt = 0L
        removeCallbacks(frameLoop)
        postOnAnimation(frameLoop)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(frameLoop)
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            val old = layerBmp
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            layerBmp = bmp
            layerCanvas = Canvas(bmp)
            if (old != null && old !== bmp && !old.isRecycled) old.recycle()
            lastFrameAt = 0L
        }
    }

    // ---------------- 绘制 ----------------

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val bmp = layerBmp ?: return
        val bc = layerCanvas ?: return

        // 宠物底卡（直接画在硬件画布）
        drawCard(canvas, w, h)

        // 小黑猫画到软件位图后再贴到硬件画布
        bc.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        drawScene(bc, w, h)
        canvas.drawBitmap(bmp, 0f, 0f, null)
    }

    private fun unitOf(w: Float): Float = w * UNIT_R
    private fun cxOf(w: Float): Float = w * CX_R
    /** 地面线：让「耳朵顶 ~ 名牌底」整体在视图中垂直居中。 */
    private fun groundYOf(h: Float, w: Float): Float {
        val u = unitOf(w)
        return h * 0.5f + 0.78f * u - 29f * density
    }

    private fun drawCard(canvas: Canvas, w: Float, h: Float) {
        val u = unitOf(w)
        val gy = groundYOf(h, w)
        val top = gy - 1.86f * u
        val bottom = gy + 0.30f * u + 58f * density
        val inset = 1.5f * density
        val r = 26f * density
        val rect = RectF(inset, top, w - inset, bottom)
        cardFill.shader = LinearGradient(
            0f, rect.top, 0f, rect.bottom,
            intArrayOf(0xE6FFFFFF.toInt(), 0xA6FFFFFF.toInt(), 0x6BFFFFFF.toInt()),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        cardStroke.strokeWidth = 1.2f * density
        canvas.drawRoundRect(rect, r, r, cardFill)
        canvas.drawRoundRect(rect, r, r, cardStroke)
    }

    private fun drawScene(canvas: Canvas, w: Float, h: Float) {
        val nowMs = System.nanoTime() / 1_000_000L
        if (action != Action.IDLE && actionDurMs > 0 && nowMs - actionStartMs >= actionDurMs) {
            action = Action.IDLE
        }
        val t = ((nowMs - baseMs) / 1000f) % 3600f
        val act = action
        val p = if (act == Action.IDLE) 0f
        else ((nowMs - actionStartMs).toFloat() / actionDurMs.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

        // ---------- 表情包络与动作参数 ----------
        val envIn = (p / 0.10f).coerceIn(0f, 1f)
        val envOut = ((1f - p) / 0.22f).coerceIn(0f, 1f)
        val env = if (act == Action.IDLE) 0f else envIn * envOut
        val sad = if (act == Action.WRONG) env else 0f
        val cheer = if (act == Action.RETRY) env else 0f
        val talk = if (act == Action.TALK) env else 0f
        val arcEyes = (act == Action.CORRECT || act == Action.NEXT) && env > 0.10f

        val jump = when (act) {
            Action.CORRECT -> absf(sinf(p * TWO_PI * 2f)) * 0.105f * (0.62f + 0.38f * (1f - p))
            Action.NEXT -> absf(sinf(p * PI_F * 3f)) * 0.085f
            Action.RETRY -> absf(sinf(p * PI_F)) * 0.045f
            else -> 0f
        }
        val idleBreath = sinf(t * 1.8f)
        val tailSway = when (act) {
            Action.CORRECT -> sinf(p * 24f) * 0.17f * env
            Action.NEXT -> sinf(p * 18f) * 0.14f * env
            Action.RETRY -> sinf(p * 12f) * 0.10f * env
            Action.WRONG -> -0.16f * sad + sinf(t * 1.2f) * 0.012f
            else -> sinf(t * 1.5f) * 0.065f
        }
        val tailLift = 1f - 0.62f * sad + 0.06f * cheer

        val headTilt = when {
            sad > 0f -> -5f * sad + sinf(t * 2.2f) * 1.4f
            cheer > 0f -> -9f * cheer
            arcEyes -> sinf(p * TWO_PI * 2f) * 6f * env
            else -> sinf(t * 1.6f) * 2.2f
        }
        val headDy = sad * 0.085f + idleBreath * 0.006f +
            (if (talk > 0f) sinf(t * 5.5f) * 0.008f else 0f) -
            (if (arcEyes) sinf(p * TWO_PI * 2f) * 0.012f * env else 0f)
        val bodySquish = 1f - 0.065f * sad + idleBreath * 0.008f
        val bodyWide = 1f + 0.035f * sad
        val earDroop = 46f * sad + sinf(t * 2.4f) * 1.5f * sad

        // ---------- 画布映射（猫的局部坐标 → 视图像素） ----------
        val unit = unitOf(w)
        val cx = cxOf(w)
        val groundY = groundYOf(h, w)

        // ---------- 进入猫的局部坐标系（1 单位 = 视图宽度 × 0.94，地面为 y=0） ----------
        canvas.save()
        canvas.translate(cx, groundY)
        canvas.scale(unit, unit)

        // 地面软阴影（随跳跃缩小变淡）
        val jumpK = (jump / 0.105f).coerceIn(0f, 1f)
        val shScale = 1f - 0.22f * jumpK - 0.06f * sad
        canvas.save()
        canvas.translate(0f, 0.012f)
        canvas.scale(shScale, 0.27f)
        canvas.drawCircle(0f, 0f, 0.49f, shadowPaint)
        canvas.restore()

        canvas.translate(0f, -jump)

        drawTail(canvas, tailSway, tailLift)

        // ---------- 身体 ----------
        canvas.save()
        canvas.scale(bodyWide, bodySquish)
        // 臀部与身体（坐姿梨形）
        canvas.drawOval(oval(-0.305f, -0.80f, 0.305f, -0.06f), bodyPaint)
        // 胸口浅色毛
        canvas.drawOval(oval(-0.155f, -0.72f, 0.175f, -0.28f), chestPaint)
        // 后脚
        canvas.drawOval(oval(-0.305f, -0.105f, -0.10f, 0.02f), pawPaint)
        canvas.drawOval(oval(0.10f, -0.105f, 0.305f, 0.02f), pawPaint)
        // 前爪
        canvas.drawOval(oval(-0.235f, -0.125f, -0.035f, 0.015f), pawPaint)
        canvas.drawOval(oval(0.035f, -0.125f, 0.235f, 0.015f), pawPaint)
        // 爪尖分趾
        canvas.drawLine(-0.168f, -0.095f, -0.168f, -0.015f, toeLinePaint)
        canvas.drawLine(-0.102f, -0.095f, -0.102f, -0.015f, toeLinePaint)
        canvas.drawLine(0.102f, -0.095f, 0.102f, -0.015f, toeLinePaint)
        canvas.drawLine(0.168f, -0.095f, 0.168f, -0.015f, toeLinePaint)
        canvas.restore()

        // 项圈与铃铛（随身体轻微缩放）
        drawCollar(canvas, act, p, env, t)

        // ---------- 头部组（含耳朵、脸部） ----------
        canvas.save()
        canvas.translate(0f, headDy)
        canvas.rotate(headTilt, 0f, HEAD_CY)

        // 头
        canvas.drawOval(
            oval(-HEAD_RX, HEAD_CY - HEAD_RY, HEAD_RX, HEAD_CY + HEAD_RY),
            headPaint
        )
        // 右下轮廓反光
        val rimR = oval(-HEAD_RX * 0.94f, HEAD_CY - HEAD_RY * 0.94f, HEAD_RX * 0.94f, HEAD_CY + HEAD_RY * 0.94f)
        canvas.drawArc(rimR, 18f, 62f, false, rimPaint)
        canvas.drawArc(rimR, 122f, 30f, false, rimPaint)
        // 耳朵（叠在头顶，外耳使用与头部一致的体积光，视觉上连成一体）
        drawEars(canvas, earDroop)

        // 眼睛参数
        val blinkCycle = t % 3.6f
        val blinkClose = if (blinkCycle > 3.40f) {
            sinf((blinkCycle - 3.40f) / 0.20f * PI_F).coerceIn(0f, 1f)
        } else 0f
        val eyeOpen = ((1f - 0.45f * sad) * (1f - blinkClose)).coerceIn(0f, 1f)
        val eyeWide = 1f + 0.08f * cheer
        val gazeX = 0.012f * (1f - 0.6f * sad)
        val gazeY = 0.004f + 0.020f * sad

        // 八字眉（委屈）
        if (sad > 0.05f) {
            browPaint.alpha = (235 * sad).toInt().coerceIn(0, 255)
            canvas.drawLine(-0.245f, -1.178f, -0.075f, -1.228f, browPaint)
            canvas.drawLine(0.245f, -1.178f, 0.075f, -1.228f, browPaint)
        }

        if (arcEyes) {
            drawHappyEye(canvas, -EYE_X)
            drawHappyEye(canvas, EYE_X)
        } else {
            drawOpenEye(canvas, -EYE_X, irisLeftPaint, eyeOpen, eyeWide, gazeX, gazeY)
            drawOpenEye(canvas, EYE_X, irisRightPaint, eyeOpen, eyeWide, gazeX, gazeY)
        }

        // 鼻子
        scratchPath.reset()
        scratchPath.moveTo(-0.050f, -0.900f)
        scratchPath.quadTo(0f, -0.912f, 0.050f, -0.900f)
        scratchPath.quadTo(0.020f, -0.862f, 0f, -0.848f)
        scratchPath.quadTo(-0.020f, -0.862f, -0.050f, -0.900f)
        scratchPath.close()
        canvas.drawPath(scratchPath, nosePaint)
        canvas.drawCircle(-0.014f, -0.890f, 0.012f, noseShinePaint)

        // 嘴
        when {
            (act == Action.CORRECT || act == Action.NEXT) && env > 0.10f -> drawOpenSmile(canvas, env)
            act == Action.WRONG && sad > 0.08f -> drawSadMouth(canvas, t, sad)
            act == Action.TALK && talk > 0.05f -> drawTalkMouth(canvas, t, talk)
            else -> drawCatSmile(canvas, if (act == Action.RETRY) env else 0f)
        }

        // 胡须
        drawWhiskers(canvas)

        canvas.restore() // 头部组结束

        // 举爪：再来一次单爪打气；答对了双爪欢呼
        val pawCheer = if (act == Action.CORRECT || act == Action.RETRY) env else 0f
        if (pawCheer > 0.04f) drawRaisedPaw(canvas, t, pawCheer, both = act == Action.CORRECT)

        // 粒子反馈
        drawParticles(canvas, act, p, env, t, sad)

        canvas.restore() // 局部坐标结束

        // 底部名牌
        drawChip(canvas, cx, groundY + 0.30f * unit, act, p)
    }

    // ---------------- 各部件绘制 ----------------

    private fun oval(l: Float, t: Float, r: Float, b: Float): RectF {
        tmpRect.set(l, t, r, b)
        return tmpRect
    }

    private fun drawTail(canvas: Canvas, sway: Float, lift: Float) {
        val path = Path()
        val baseX = -0.22f
        val baseY = -0.15f
        val c1x = -0.46f
        val c1y = -0.10f + sway * 0.26f
        val c2x = -0.54f - sway * 0.34f
        val c2y = -0.50f - 0.30f * lift
        val tipX = -0.38f - sway * 0.58f
        val tipY = -0.66f - 0.46f * lift
        path.moveTo(baseX, baseY)
        path.cubicTo(c1x, c1y, c2x, c2y, tipX, tipY)

        tailDarkPaint.strokeWidth = 0.140f
        canvas.drawPath(path, tailDarkPaint)
        // 受光面细高光
        tailLightPaint.strokeWidth = 0.030f
        canvas.save()
        canvas.translate(0.018f, -0.022f)
        canvas.drawPath(path, tailLightPaint)
        canvas.restore()
    }

    private fun drawCollar(canvas: Canvas, act: Action, p: Float, env: Float, t: Float) {
        val collar = Path()
        collar.moveTo(-0.300f, -0.790f)
        collar.quadTo(0f, -0.660f, 0.300f, -0.790f)
        canvas.drawPath(collar, collarPaint)
        // 项圈高光
        val hi = Path()
        hi.moveTo(-0.235f, -0.760f)
        hi.quadTo(0f, -0.668f, 0.235f, -0.760f)
        val hiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
            color = 0x59FFD9CD.toInt(); strokeWidth = 0.022f
        }
        canvas.drawPath(hi, hiPaint)

        // 铃铛（答对/欢呼时晃动）
        val swing = when (act) {
            Action.CORRECT -> sinf(p * 30f) * 0.035f * env
            Action.NEXT -> sinf(p * 24f) * 0.030f * env
            Action.RETRY -> sinf(p * 16f) * 0.020f * env
            Action.WRONG -> 0f
            else -> sinf(t * 1.4f) * 0.005f
        }
        canvas.save()
        canvas.translate(swing, -0.648f)
        canvas.drawCircle(0f, 0f, 0.068f, bellPaint)
        canvas.drawCircle(0f, 0f, 0.068f, bellRimPaint)
        canvas.drawCircle(-0.024f, -0.024f, 0.017f, bellShinePaint)
        canvas.drawLine(-0.024f, 0.030f, 0.024f, 0.030f, bellSlitPaint)
        canvas.drawCircle(0f, 0.038f, 0.010f, bellSlitPaint)
        canvas.restore()
    }

    private fun drawEars(canvas: Canvas, droop: Float) {
        for (side in intArrayOf(-1, 1)) {
            canvas.save()
            if (side < 0) canvas.scale(-1f, 1f)
            canvas.rotate(droop, 0.225f, -1.255f)

            // 外耳（与头部同渐变，自然融入头顶）
            val outer = Path()
            outer.moveTo(0.045f, -1.270f)
            outer.quadTo(0.130f, -1.430f, 0.245f, -1.625f)
            outer.quadTo(0.345f, -1.480f, 0.350f, -1.175f)
            outer.close()
            canvas.drawPath(outer, headPaint)
            // 外缘受光描边
            val edge = Path()
            edge.moveTo(0.350f, -1.185f)
            edge.quadTo(0.345f, -1.475f, 0.250f, -1.615f)
            canvas.drawPath(edge, earEdgePaint)
            // 内耳
            val inner = Path()
            inner.moveTo(0.128f, -1.292f)
            inner.quadTo(0.175f, -1.425f, 0.238f, -1.568f)
            inner.quadTo(0.305f, -1.452f, 0.305f, -1.268f)
            inner.quadTo(0.215f, -1.245f, 0.128f, -1.292f)
            inner.close()
            canvas.drawPath(inner, earInnerPaint)
            val innerHi = Path()
            innerHi.moveTo(0.165f, -1.315f)
            innerHi.quadTo(0.205f, -1.425f, 0.240f, -1.520f)
            innerHi.quadTo(0.265f, -1.44f, 0.268f, -1.32f)
            innerHi.close()
            canvas.drawPath(innerHi, earInnerLight)

            canvas.restore()
        }
    }

    /** 以「圆心 + 缩放」方式画椭圆，避免小坐标椭圆在部分设备上被近似成菱形。 */
    private fun ovalCircle(canvas: Canvas, cx: Float, cy: Float, rx: Float, ry: Float, paint: Paint) {
        if (rx <= 0f || ry <= 0f) return
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(1f, ry / rx)
        canvas.drawCircle(0f, 0f, rx, paint)
        canvas.restore()
    }

    /**
     * 用四段三次贝塞尔曲线画椭圆路径。
     * 该 TV 的 Skia 会把小尺寸的圆 / 椭圆近似成菱形（嘴部尤其明显），改用曲线路径渲染更圆润稳定。
     */
    private fun ellipsePath(canvas: Canvas, cx: Float, cy: Float, rx: Float, ry: Float, paint: Paint) {
        if (rx <= 0f || ry <= 0f) return
        val k = 0.5522848f
        val ox = rx * k
        val oy = ry * k
        val p = mouthPath
        p.reset()
        p.moveTo(cx, cy - ry)
        p.cubicTo(cx + ox, cy - ry, cx + rx, cy - oy, cx + rx, cy)
        p.cubicTo(cx + rx, cy + oy, cx + ox, cy + ry, cx, cy + ry)
        p.cubicTo(cx - ox, cy + ry, cx - rx, cy + oy, cx - rx, cy)
        p.cubicTo(cx - rx, cy - oy, cx - ox, cy - ry, cx, cy - ry)
        p.close()
        canvas.drawPath(p, paint)
    }

    private fun drawOpenEye(
        canvas: Canvas, ex: Float, irisPaint: Paint,
        open: Float, wide: Float, gazeX: Float, gazeY: Float
    ) {
        val rx = EYE_RX * wide
        val ry = EYE_RY * wide
        if (open <= 0.12f) {
            // 闭眼（眨眼）
            tmpRect.set(ex - 0.10f, EYE_Y - 0.07f, ex + 0.10f, EYE_Y + 0.08f)
            canvas.drawArc(tmpRect, 18f, 144f, false, closedEyePaint)
            return
        }
        // 眼圈：先铺一层略大的深色椭圆当描边（局部坐标下描边圆会被近似成菱形，改用填充叠层）
        val rimPad = 0.020f
        ovalCircle(canvas, ex, EYE_Y, rx + rimPad, ry * open + rimPad, eyeRimFill)
        // 眼睑：按睁开比例在垂直方向压缩（用矩形裁切代替 clipPath）
        val lidTop = EYE_Y - ry * open
        val lidBottom = EYE_Y + ry * open
        canvas.save()
        canvas.clipRect(ex - rx, lidTop, ex + rx, lidBottom)
        // 虹膜（用「圆 + 纵向缩放」绘制椭圆：该 TV 的 Skia 在小坐标椭圆上会出现菱形走样）
        ovalCircle(canvas, ex, EYE_Y, rx, ry, irisPaint)
        // 瞳孔
        val prx = 0.060f * wide
        val pry = 0.086f * wide
        val pcx = ex + gazeX
        val pcy = EYE_Y + gazeY
        ovalCircle(canvas, pcx, pcy, prx, pry, pupilPaint)
        // 高光
        canvas.drawCircle(pcx - prx * 0.40f, pcy - pry * 0.46f, 0.031f * wide, shinePaint)
        canvas.drawCircle(pcx + prx * 0.50f, pcy + pry * 0.44f, 0.013f * wide, shinePaint)
        canvas.restore()
    }

    private fun drawHappyEye(canvas: Canvas, ex: Float) {
        tmpRect.set(ex - 0.108f, EYE_Y - 0.095f, ex + 0.108f, EYE_Y + 0.095f)
        canvas.drawArc(tmpRect, 200f, 140f, false, happyEyeGlow)
        canvas.drawArc(tmpRect, 200f, 140f, false, happyEyePaint)
    }

    private fun drawCatSmile(canvas: Canvas, lift: Float) {
        val up = 0.012f * lift
        val p = Path()
        p.moveTo(0f, -0.846f)
        p.lineTo(0f, -0.822f)
        p.moveTo(0f, -0.822f)
        p.quadTo(-0.025f, -0.786f, -0.078f, -0.800f - up)
        p.moveTo(0f, -0.822f)
        p.quadTo(0.025f, -0.786f, 0.078f, -0.800f - up)
        canvas.drawPath(p, mouthPaint)
    }

    private fun drawOpenSmile(canvas: Canvas, env: Float) {
        val wHalf = 0.082f + 0.010f * env
        val cy = -0.775f
        val hHalf = 0.071f
        // 嘴腔与舌头用「缩放圆」绘制：该 TV 的小尺寸 drawOval 会被近似成菱形
        ellipsePath(canvas, 0f, cy, wHalf, hHalf, mouthDarkPaint)
        canvas.save()
        canvas.clipRect(-wHalf, cy - hHalf, wHalf, cy + hHalf)
        ellipsePath(canvas, 0f, -0.730f, 0.058f, 0.040f, tonguePaint)
        canvas.restore()
        ellipsePath(canvas, 0f, cy, wHalf, hHalf, mouthOutlinePaint)
    }

    private fun drawSadMouth(canvas: Canvas, t: Float, sad: Float) {
        val quiver = sinf(t * 20f) * 0.004f * sad
        tmpRect.set(-0.050f + quiver, -0.812f, 0.050f + quiver, -0.742f)
        canvas.drawArc(tmpRect, 200f, 140f, false, mouthPaint)
    }

    private fun drawTalkMouth(canvas: Canvas, t: Float, talk: Float) {
        val open = 0.5f + 0.5f * sinf(t * 9.5f)
        val h = (0.024f + 0.055f * open) * (0.6f + 0.4f * talk)
        val top = -0.834f
        val cy = top + h / 2f
        ellipsePath(canvas, 0f, cy, 0.054f, h / 2f, mouthDarkPaint)
        if (h > 0.045f) {
            canvas.save()
            canvas.clipRect(-0.054f, top, 0.054f, top + h)
            val tTop = top + h * 0.55f
            val tBot = top + h + 0.02f
            ellipsePath(canvas, 0f, (tTop + tBot) / 2f, 0.036f, (tBot - tTop) / 2f, tonguePaint)
            canvas.restore()
        }
        ellipsePath(canvas, 0f, cy, 0.054f, h / 2f, mouthOutlinePaint)
    }

    private fun drawWhiskers(canvas: Canvas) {
        whiskerPaint.alpha = 205
        for (side in intArrayOf(-1, 1)) {
            canvas.drawLine(side * 0.245f, -0.900f, side * 0.455f, -0.940f, whiskerPaint)
            canvas.drawLine(side * 0.245f, -0.866f, side * 0.460f, -0.830f, whiskerPaint)
        }
    }

    /**
     * 举起并挥动小爪。
     * @param both true 时左右两只爪一起举（答对了），false 只举左爪（再来一次）。
     * 左右爪相位错开，挥动更自然；坐标按 side 直接镜像，不依赖 canvas 镜像变换。
     */
    private fun drawRaisedPaw(canvas: Canvas, t: Float, cheer: Float, both: Boolean) {
        val sides = if (both) intArrayOf(-1, 1) else intArrayOf(-1)
        for (side in sides) {
            val phase = t * 10f + if (side > 0) 1.7f else 0f
            val waveX = sinf(phase) * 0.040f * cheer
            val waveY = cosf(phase) * 0.020f * cheer
            val px = side * (0.245f + 0.155f * cheer) + waveX
            val py = -0.560f - 0.265f * cheer + waveY
            val sx = side * 0.215f
            val sy = -0.520f
            armPaint.strokeWidth = 0.118f
            canvas.drawLine(sx, sy, px, py, armPaint)
            armShinePaint.strokeWidth = 0.026f
            canvas.drawLine(sx + side * 0.012f, sy - 0.01f, px + side * 0.018f, py + 0.01f, armShinePaint)
            // 爪掌
            val pawPaint = if (side > 0) raisedPawPaintR else raisedPawPaint
            canvas.drawOval(RectF(px - 0.098f, py - 0.088f, px + 0.098f, py + 0.092f), pawPaint)
            // 肉垫
            val padAlpha = ((cheer - 0.35f) / 0.5f).coerceIn(0f, 1f)
            if (padAlpha > 0.01f) {
                padPaint.alpha = (255 * padAlpha).toInt().coerceIn(0, 255)
                canvas.drawOval(RectF(px - 0.036f, py - 0.004f, px + 0.040f, py + 0.058f), padPaint)
                canvas.drawCircle(px - 0.046f, py - 0.030f, 0.022f, padPaint)
                canvas.drawCircle(px, py - 0.050f, 0.024f, padPaint)
                canvas.drawCircle(px + 0.046f, py - 0.030f, 0.022f, padPaint)
            }
        }
    }

    // ---------------- 粒子 ----------------

    private fun drawParticles(
        canvas: Canvas, act: Action, p: Float, env: Float, t: Float, sad: Float
    ) {
        when (act) {
            Action.CORRECT, Action.NEXT -> {
                val fade = sinf(p * PI_F)
                if (fade <= 0.02f) return
                val dirs = if (act == Action.CORRECT) DIRS_CORRECT else DIRS_NEXT
                val grow = 1f - (1f - p) * (1f - p)
                for (i in dirs.indices) {
                    val dx = dirs[i][0]
                    val dy = dirs[i][1]
                    val dist = 0.17f + 0.36f * grow
                    val px = dx * dist + sinf(t * 5f + i) * 0.012f
                    val py = -1.24f + dy * dist + cosf(t * 4f + i) * 0.010f
                    val r = (if (i % 2 == 0) 0.072f else 0.046f) * (0.55f + 0.55f * fade)
                    starPaint.color = if (i % 2 == 0) 0xFFFFD166.toInt() else 0xFFFFF0B8.toInt()
                    starPaint.alpha = (255 * fade).toInt().coerceIn(0, 255)
                    drawSparkle(canvas, px, py, r, starPaint, i * 20f + p * 100f)
                }
                heartPaint.alpha = (215 * fade).toInt().coerceIn(0, 255)
                drawHeart(canvas, -0.27f - 0.09f * p, -1.50f - 0.20f * p, 0.078f * (0.65f + 0.45f * fade), heartPaint)
                drawHeart(canvas, 0.28f + 0.08f * p, -1.46f - 0.17f * p, 0.062f * (0.65f + 0.45f * fade), heartPaint)
            }
            Action.RETRY -> {
                val fade = sinf(p * PI_F)
                if (fade <= 0.02f) return
                val spots = arrayOf(
                    floatArrayOf(-0.50f, -0.96f, 0.052f),
                    floatArrayOf(-0.30f, -1.02f, 0.040f),
                    floatArrayOf(-0.52f, -0.76f, 0.036f),
                    floatArrayOf(0.56f, -1.22f, 0.050f)
                )
                for (i in spots.indices) {
                    val tw = 0.65f + 0.35f * sinf(t * 9f + i * 1.7f)
                    starPaint.color = if (i % 2 == 0) 0xFFF0A93C.toInt() else 0xFFFFD166.toInt()
                    starPaint.alpha = (245 * fade * tw).toInt().coerceIn(0, 255)
                    drawSparkle(
                        canvas, spots[i][0], spots[i][1], spots[i][2] * (0.8f + 0.3f * tw),
                        starPaint, i * 25f + t * 40f
                    )
                }
            }
            Action.WRONG -> {
                if (sad <= 0.04f) return
                val fade = sinf(p * PI_F).coerceAtLeast(0.25f)
                val p2 = (p * 1.18f).coerceIn(0f, 1f)
                dropPaint.alpha = (235 * fade).toInt().coerceIn(0, 255)
                dropShinePaint.alpha = (200 * fade).toInt().coerceIn(0, 255)
                // 眼泪从眼角沿脸颊往下滑（头局部坐标：眼睛在 x=±0.155, y=-1.035，脸颊在 y≈-0.90）
                drawDrop(canvas, 0.262f, -0.930f + 0.15f * p, 0.78f)
                drawDrop(canvas, -0.262f, -0.920f + 0.13f * p2, 0.66f)
            }
            else -> Unit
        }
    }

    private fun drawSparkle(canvas: Canvas, x: Float, y: Float, r: Float, paint: Paint, rotDeg: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(rotDeg)
        val path = Path()
        val inner = r * 0.30f
        for (i in 0 until 8) {
            val rad = if (i % 2 == 0) r else inner
            val a = (i * 45f - 90f) * PI_F / 180f
            val px = cosf(a) * rad
            val py = sinf(a) * rad
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        canvas.drawPath(path, paint)
        canvas.restore()
    }

    private fun drawHeart(canvas: Canvas, x: Float, y: Float, s: Float, paint: Paint) {
        val path = Path()
        path.moveTo(x, y + 0.50f * s)
        path.cubicTo(x - 1.05f * s, y - 0.20f * s, x - 0.55f * s, y - 0.95f * s, x, y - 0.35f * s)
        path.cubicTo(x + 0.55f * s, y - 0.95f * s, x + 1.05f * s, y - 0.20f * s, x, y + 0.50f * s)
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun drawDrop(canvas: Canvas, x: Float, y: Float, scale: Float) {
        val s = 0.072f * scale
        val path = Path()
        path.moveTo(x, y - s * 1.35f)
        path.cubicTo(x + s * 0.95f, y - s * 0.30f, x + s * 1.0f, y + s * 0.85f, x, y + s * 0.95f)
        path.cubicTo(x - s * 1.0f, y + s * 0.85f, x - s * 0.95f, y - s * 0.30f, x, y - s * 1.35f)
        path.close()
        canvas.drawPath(path, dropPaint)
        canvas.drawCircle(x - s * 0.28f, y + s * 0.05f, s * 0.26f, dropShinePaint)
    }

    // ---------------- 名牌 ----------------

    private fun drawChip(canvas: Canvas, cx: Float, cy: Float, act: Action, p: Float) {
        val (label, bg, fg, border) = when (act) {
            Action.IDLE -> Chip("小黑", 0xE6FFFFFF.toInt(), Palette.ink2, Palette.line)
            Action.TALK -> Chip("听老师讲", Palette.indigoSoft, Palette.indigoDeep, 0x804868E0.toInt())
            Action.CORRECT -> Chip("好棒！", Palette.jadeSoft, Palette.jadeDeep, 0x991FA37E.toInt())
            Action.WRONG -> Chip("别难过", Palette.roseSoft, Palette.roseDeep, 0x99E05572.toInt())
            Action.RETRY -> Chip("加油！", Palette.amberSoft, Palette.amberDeep, 0x99E8A33D.toInt())
            Action.NEXT -> Chip("真厉害", Palette.indigoSoft, Palette.indigoDeep, 0x994868E0.toInt())
        }
        val pop = if (act == Action.IDLE) 1f else 1f + 0.10f * sinf(p * PI_F)
        val textSize = 12.5f * density
        chipTextPaint.textSize = textSize
        val tw = chipTextPaint.measureText(label)
        val padH = 11f * density
        val chipW = tw + padH * 2f
        val chipH = 26f * density
        val r = chipH / 2f

        canvas.save()
        canvas.scale(pop, pop, cx, cy)
        val rect = RectF(cx - chipW / 2f, cy - chipH / 2f, cx + chipW / 2f, cy + chipH / 2f)
        chipBgPaint.color = bg
        canvas.drawRoundRect(rect, r, r, chipBgPaint)
        chipStrokePaint.color = border
        chipStrokePaint.strokeWidth = 1.3f * density
        canvas.drawRoundRect(rect, r, r, chipStrokePaint)
        val fm = chipTextPaint.fontMetrics
        val baseline = cy - (fm.ascent + fm.descent) / 2f
        chipTextPaint.color = fg
        canvas.drawText(label, cx, baseline, chipTextPaint)
        canvas.restore()
    }

    private data class Chip(val label: String, val bg: Int, val fg: Int, val border: Int)

    private fun sinf(v: Float): Float = kotlin.math.sin(v.toDouble()).toFloat()
    private fun cosf(v: Float): Float = kotlin.math.cos(v.toDouble()).toFloat()
    private fun absf(v: Float): Float = if (v < 0f) -v else v
}

private const val PI_F = 3.1415927f
private const val TWO_PI = 6.2831855f
private val DIRS_CORRECT = arrayOf(
    floatArrayOf(-0.44f, -0.08f),
    floatArrayOf(0.42f, -0.12f),
    floatArrayOf(-0.26f, -0.34f),
    floatArrayOf(0.26f, -0.36f),
    floatArrayOf(0.00f, -0.44f),
    floatArrayOf(-0.54f, -0.26f)
)
private val DIRS_NEXT = arrayOf(
    floatArrayOf(-0.42f, -0.04f),
    floatArrayOf(0.42f, -0.06f),
    floatArrayOf(-0.30f, -0.30f),
    floatArrayOf(0.30f, -0.30f),
    floatArrayOf(0.00f, -0.42f),
    floatArrayOf(0.52f, -0.24f)
)
