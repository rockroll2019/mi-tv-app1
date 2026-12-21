package com.workbuddy.mitvlearn

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 歌曲（童谣）舞台：纯 Canvas 矢量纸艺动画（无位图素材）。
 *
 * 设计坐标固定 1600×900（16:9 横屏），按 View 实际宽高等比缩放居中。
 * 时间轴由外部提供（[positionProvider] 返回当前播放位置，毫秒）：
 *  - 播放时每 33ms 读一次位置并重绘，暂停/停下时画面冻结；
 *  - 场景切换、每个角色的动作、底部字幕全部由同一条时间轴驱动；
 *  - 字幕只显示当前一句（纯汉字，淡入 0.3s / 淡出 0.3s，末句在 lastEndMs 收起）。
 *
 * 两首分镜在 SongStageScenes.kt：
 *  - shengxiao：十二生肖排两排唱童谣，每句对应生肖压低弹起并做动作（走/吼/抖/游/扭/跳/鞠躬/翻筋斗/啄/张望/睡）；
 *  - tongyao：纸艺菜园，城门、萝卜大殿、豆芽奏本、胡萝卜挂帅、葱枪韭刃、四色混战。
 */
class SongStageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    companion object {
        const val DW = 1600f
        const val DH = 900f

        // 纸艺色板（哑光卡纸 / 宣纸底）
        const val C_PAPER = 0xFFEDE2C8.toInt()
        const val C_CREAM = 0xFFF8EFD9.toInt()
        const val C_INK = 0xFF3B3229.toInt()
        const val C_INK2 = 0xFF6B5A46.toInt()
        const val C_SHADOW = 0xFFB58A5E.toInt()
        const val C_SOIL = 0xFFC9A878.toInt()
        const val C_SOIL_DARK = 0xFFAD8B5E.toInt()
        const val C_SOIL_PALE = 0xFFE0C9A0.toInt()
        const val C_LEAF = 0xFF93AC86.toInt()
        const val C_LEAF_DARK = 0xFF6E8C63.toInt()
        const val C_TREE = 0xFF7E9E70.toInt()
        const val C_TREE_DARK = 0xFF648257.toInt()
        const val C_TREE_LIGHT = 0xFF9CB889.toInt()
        const val C_WOOD = 0xFFA9744F.toInt()
        const val C_WOOD_DARK = 0xFF875A3B.toInt()
        const val C_GOLD = 0xFFE0B24C.toInt()
        const val C_RED = 0xFFC0503C.toInt()
        const val C_BRICK = 0xFFD2AE84.toInt()
        const val C_BRICK_DARK = 0xFFB08B62.toInt()
        const val C_CLOUD = 0xFFF8F1DF.toInt()
        const val C_HILL = 0xFFDCCBA8.toInt()
        const val C_HILL2 = 0xFFD1BE97.toInt()
    }

    private var song: Song? = null
    private var timeMs = 0L
    private var playing = false
    private var looping = false

    /** 当前播放位置（毫秒），由播放页提供（MediaPlayer.currentPosition）。 */
    var positionProvider: (() -> Long)? = null

    private var paperTex: Bitmap? = null
    private val paperRect = RectF(0f, 0f, DW, DH)
    private val paperPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)

    // 公共画笔 / 复用对象（internal 顶层，场景文件直接使用）
    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }
    private val subCard = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    fun setSong(s: Song) {
        song = s
        timeMs = 0L
        invalidate()
    }

    fun setPlaying(p: Boolean) {
        if (playing == p) return
        playing = p
        if (p) {
            ensureLoop()
        } else {
            removeCallbacks(frame)
            looping = false
            invalidate()
        }
    }

    /** 立即按当前位置重绘（重听 / 切歌 / 暂停时由播放页调用）。 */
    fun refreshPosition() {
        val s = song ?: return
        val pos = positionProvider?.invoke() ?: return
        timeMs = pos.coerceIn(0L, s.durationMs)
        invalidate()
    }

    private val frame = object : Runnable {
        override fun run() {
            looping = false
            if (!playing) return
            refreshPosition()
            ensureLoop()
        }
    }

    private fun ensureLoop() {
        if (!looping && playing && isAttachedToWindow) {
            looping = true
            postDelayed(frame, 33L)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (playing) ensureLoop()
        invalidate()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        removeCallbacks(frame)
        looping = false
    }

    override fun onDraw(canvas: Canvas) {
        val s = song ?: return
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val sc = min(w / DW, h / DH)
        val ox = (w - DW * sc) * 0.5f
        val oy = (h - DH * sc) * 0.5f
        canvas.save()
        canvas.translate(ox, oy)
        canvas.scale(sc, sc)
        canvas.clipRect(0f, 0f, DW, DH)
        canvas.drawBitmap(ensurePaper(), null, paperRect, paperPaint)
        val t = timeMs / 1000f
        when (s.scene) {
            "shengxiao" -> drawShengxiaoScene(canvas, s, t)
            "tongyao" -> drawTongyaoScene(canvas, s, t)
        }
        drawSubtitle(canvas, s, timeMs)
        canvas.restore()
    }

    // ---------------- 宣纸底纹（一次生成 800×450 小图，放大铺满） ----------------

    private fun ensurePaper(): Bitmap {
        paperTex?.let { return it }
        val w = 800
        val h = 450
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val bg = Paint()
        bg.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            0xFFF4EAD3.toInt(), 0xFFE7D9BA.toInt(), Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)
        var seed = 20261221L
        fun rnd(): Float {
            seed = seed * 6364136223846793005L + 1442695040888963407L
            return ((seed ushr 33) and 0x7FFFFFFF).toFloat() / 0x7FFFFFFF.toFloat()
        }
        val dot = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(1600) {
            val x = rnd() * w
            val y = rnd() * h
            val r = 0.6f + rnd() * 1.7f
            dot.color = if (rnd() < 0.45f) alphaColor(0xFFFFF8E8.toInt(), 0.10f + rnd() * 0.08f)
            else alphaColor(0xFF8C7A5A.toInt(), 0.05f + rnd() * 0.07f)
            c.drawCircle(x, y, r, dot)
        }
        val fiber = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        repeat(240) {
            val x = rnd() * w
            val y = rnd() * h
            val len = 6f + rnd() * 22f
            val ang = (rnd() - 0.5f) * 1.3f
            fiber.color = alphaColor(
                if (rnd() < 0.6f) 0xFF9B8863.toInt() else 0xFF8FA07C.toInt(),
                0.07f + rnd() * 0.08f
            )
            fiber.strokeWidth = 0.8f + rnd() * 0.9f
            c.drawLine(x, y, x + cos(ang) * len, y + sin(ang) * len, fiber)
        }
        paperTex = bmp
        return bmp
    }

    // ---------------- 底部字幕（纯汉字，一句一显示） ----------------

    private fun drawSubtitle(c: Canvas, s: Song, tMs: Long) {
        if (s.lines.isEmpty()) return
        if (tMs < s.lines[0].startMs || tMs >= s.lastEndMs) return
        var idx = 0
        for (i in s.lines.indices) if (tMs >= s.lines[i].startMs) idx = i
        val line = s.lines[idx]
        val lineEnd = if (idx + 1 < s.lines.size) s.lines[idx + 1].startMs else s.lastEndMs
        val fadeIn = ((tMs - line.startMs) / 300f).coerceIn(0f, 1f)
        val fadeOut = ((lineEnd - tMs) / 300f).coerceIn(0f, 1f)
        val k = min(fadeIn, fadeOut)
        if (k <= 0.01f) return
        val n = line.text.length
        val size = when {
            n <= 5 -> 62f
            n <= 7 -> 58f
            else -> 52f
        }
        subPaint.textSize = size
        val tw = subPaint.measureText(line.text)
        val padH = 46f
        val cardH = size + 34f
        val cx = DW / 2f
        val cy = 774f
        val l = cx - tw / 2f - padH
        val r = cx + tw / 2f + padH
        val top = cy - cardH / 2f
        val bottom = cy + cardH / 2f

        // 卡片投影
        subCard.color = alphaColor(C_INK, 0.16f * k)
        c.drawRoundRect(l, top + 5f, r, bottom + 5f, 22f, 22f, subCard)
        // 宣纸卡片
        subCard.color = alphaColor(0xFFFBF3DE.toInt(), 0.92f * k)
        c.drawRoundRect(l, top, r, bottom, 22f, 22f, subCard)
        // 细边
        lineP.color = alphaColor(C_INK, 0.18f * k)
        lineP.strokeWidth = 2f
        c.drawRoundRect(l, top, r, bottom, 22f, 22f, lineP)
        // 墨字
        subPaint.color = alphaColor(C_INK, k)
        val baseline = cy - (subPaint.descent() + subPaint.ascent()) / 2f
        c.drawText(line.text, cx, baseline, subPaint)
    }
}

// ---------------- 顶层绘制工具与缓动（场景文件共用） ----------------

// 公共画笔与复用对象：所有绘制都在主线程 onDraw 中完成，单实例复用避免 GC
internal val fillP = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
internal val lineP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
}
internal val pathA = Path()
internal val rectA = RectF()
internal val ovalA = RectF()
internal val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    textAlign = Paint.Align.CENTER
    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
}

/** 复用矩形：设置 rectA 并返回，便于 Canvas.drawOval / Path.addArc 一行调用。 */
internal fun rectOf(l: Float, top: Float, r: Float, b: Float): RectF {
    rectA.set(l, top, r, b)
    return rectA
}

internal fun alphaColor(color: Int, a: Float): Int =
    withAlpha(color, (a.coerceIn(0f, 1f) * 255f + 0.5f).toInt())

/** 0..1 三次缓出。 */
internal fun easeOut(u: Float): Float {
    val x = u.coerceIn(0f, 1f)
    return 1f - (1f - x) * (1f - x) * (1f - x)
}

/** 0..1 平滑步进。 */
internal fun smooth01(u: Float): Float {
    val x = u.coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}

/** 在 [start, start+dur] 区间内升起再落下的脉冲（0..1）。 */
internal fun pulseAt(u: Float, start: Float, dur: Float): Float {
    if (u < start || u > start + dur) return 0f
    return sin((u - start) / dur * PI.toFloat())
}

/** 纸片形状：先偏移画暖褐投影，再填色，最后描深褐细边。 */
internal fun fillPath(c: Canvas, p: Path, color: Int, shadow: Float = 0.22f, edge: Float = 0.26f) {
    if (shadow > 0f) {
        c.save()
        c.translate(0f, 5f)
        SharedFillPaint.color = alphaColor(SongStageView.C_SHADOW, shadow)
        c.drawPath(p, SharedFillPaint)
        c.restore()
    }
    SharedFillPaint.color = color
    c.drawPath(p, SharedFillPaint)
    if (edge > 0f) {
        SharedLinePaint.color = alphaColor(SongStageView.C_INK, edge)
        SharedLinePaint.strokeWidth = 2.2f
        c.drawPath(p, SharedLinePaint)
    }
}

private val SharedFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
private val SharedLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.STROKE
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
}

private val tmpPath = Path()
private val tmpRect = RectF()

internal fun oval(
    c: Canvas, cx: Float, cy: Float, rx: Float, ry: Float, color: Int,
    shadow: Float = 0.22f, edge: Float = 0.24f
) {
    tmpPath.reset()
    tmpRect.set(cx - rx, cy - ry, cx + rx, cy + ry)
    tmpPath.addOval(tmpRect, Path.Direction.CW)
    fillPath(c, tmpPath, color, shadow, edge)
}

internal fun roundRect(
    c: Canvas, l: Float, top: Float, r: Float, b: Float, rad: Float, color: Int,
    shadow: Float = 0.22f, edge: Float = 0.24f
) {
    tmpPath.reset()
    tmpRect.set(l, top, r, b)
    tmpPath.addRoundRect(tmpRect, rad, rad, Path.Direction.CW)
    fillPath(c, tmpPath, color, shadow, edge)
}

internal fun poly(
    c: Canvas, pts: FloatArray, color: Int,
    shadow: Float = 0.22f, edge: Float = 0.24f
) {
    tmpPath.reset()
    tmpPath.moveTo(pts[0], pts[1])
    var i = 2
    while (i < pts.size) {
        tmpPath.lineTo(pts[i], pts[i + 1])
        i += 2
    }
    tmpPath.close()
    fillPath(c, tmpPath, color, shadow, edge)
}

internal fun dot(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
    SharedFillPaint.color = color
    c.drawCircle(cx, cy, r, SharedFillPaint)
}

internal fun strokePath(c: Canvas, p: Path, color: Int, w: Float) {
    SharedLinePaint.color = color
    SharedLinePaint.strokeWidth = w
    c.drawPath(p, SharedLinePaint)
}

internal fun lineSeg(c: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, color: Int, w: Float) {
    SharedLinePaint.color = color
    SharedLinePaint.strokeWidth = w
    c.drawLine(x0, y0, x1, y1, SharedLinePaint)
}

/** 纸艺树：树干 + 三团树冠（远景装饰）。 */
internal fun drawPaperTree(c: Canvas, x: Float, y: Float, k: Float, t: Float) {
    val sway = sin(t * 0.9f + x * 0.01f) * 1.5f
    c.save()
    c.translate(x, y)
    c.scale(k, k)
    SharedFillPaint.color = alphaColor(SongStageView.C_SHADOW, 0.20f)
    c.drawOval(RectF(-52f, -10f, 60f, 12f), SharedFillPaint)
    roundRect(c, -10f, -88f, 10f, 0f, 5f, SongStageView.C_WOOD, 0.18f)
    c.save()
    c.rotate(sway, 0f, -80f)
    oval(c, -34f, -100f, 36f, 34f, SongStageView.C_TREE_DARK, 0.2f)
    oval(c, 34f, -104f, 38f, 34f, SongStageView.C_TREE_DARK, 0.2f)
    oval(c, 0f, -128f, 42f, 38f, SongStageView.C_TREE, 0.22f)
    oval(c, -8f, -144f, 22f, 18f, SongStageView.C_TREE_LIGHT, 0f, 0f)
    oval(c, -26f, -116f, 14f, 11f, SongStageView.C_TREE_LIGHT, 0f, 0f)
    c.restore()
    c.restore()
}

/** 纸艺云：三个圆叠成，缓慢漂移。 */
internal fun drawPaperCloud(c: Canvas, x: Float, y: Float, k: Float, drift: Float) {
    val cx = x + drift
    c.save()
    c.translate(cx, y)
    c.scale(k, k)
    oval(c, -34f, 2f, 30f, 20f, SongStageView.C_CLOUD, 0.16f, 0.12f)
    oval(c, 4f, -8f, 36f, 26f, SongStageView.C_CLOUD, 0.16f, 0.12f)
    oval(c, 42f, 4f, 26f, 17f, SongStageView.C_CLOUD, 0.16f, 0.12f)
    c.restore()
}

/** 小草簇：几片细叶，按 [sway] 轻摆。 */
internal fun drawGrassTuft(c: Canvas, x: Float, y: Float, k: Float, sway: Float, color: Int) {
    c.save()
    c.translate(x, y)
    c.scale(k, k)
    for (i in 0 until 4) {
        val ang = (i - 1.5f) * 0.26f + sway
        pathA.reset()
        pathA.moveTo((i - 1.5f) * 6f, 0f)
        pathA.quadTo((i - 1.5f) * 9f + ang * 44f, -24f, (i - 1.5f) * 12f + ang * 74f, -46f - (i % 2) * 10f)
        strokePath(c, pathA, color, 5f)
    }
    c.restore()
}

/** 纸艺小土丘。 */
internal fun drawMound(c: Canvas, x: Float, y: Float, w: Float, h: Float, color: Int) {
    oval(c, x, y, w, h, color, 0.16f, 0.16f)
}
