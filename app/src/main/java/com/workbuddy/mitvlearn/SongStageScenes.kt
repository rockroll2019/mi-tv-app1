package com.workbuddy.mitvlearn

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

// 纸艺色板（与 SongStageView.Companion 对应，便于扩展函数直接使用）
private val INK = SongStageView.C_INK
private val SHADOW = SongStageView.C_SHADOW
private val CREAM = SongStageView.C_CREAM
private val SOIL = SongStageView.C_SOIL
private val SOIL_DARK = SongStageView.C_SOIL_DARK
private val SOIL_PALE = SongStageView.C_SOIL_PALE
private val LEAF = SongStageView.C_LEAF
private val LEAF_DARK = SongStageView.C_LEAF_DARK
private val TREE = SongStageView.C_TREE
private val TREE_DARK = SongStageView.C_TREE_DARK
private val TREE_LIGHT = SongStageView.C_TREE_LIGHT
private val WOOD = SongStageView.C_WOOD
private val WOOD_DARK = SongStageView.C_WOOD_DARK
private val GOLD = SongStageView.C_GOLD
private val RED = SongStageView.C_RED
private val BRICK = SongStageView.C_BRICK
private val BRICK_DARK = SongStageView.C_BRICK_DARK
private val CLOUD = SongStageView.C_CLOUD
private val HILL = SongStageView.C_HILL
private val HILL2 = SongStageView.C_HILL2

private fun radians(deg: Float): Float = deg * PI.toFloat() / 180f

private val TWO_PI = (PI * 2).toFloat()

// ============================================================================
// 一、十二生肖歌
// ============================================================================

private val SX_X = floatArrayOf(180f, 436f, 692f, 948f, 1204f, 1460f, 180f, 436f, 692f, 948f, 1204f, 1460f)
private val SX_Y = floatArrayOf(432f, 432f, 432f, 432f, 432f, 432f, 706f, 706f, 706f, 706f, 706f, 706f)
private val SX_K = floatArrayOf(0.86f, 0.86f, 0.86f, 0.86f, 0.86f, 0.86f, 1f, 1f, 1f, 1f, 1f, 1f)

private val SX_GRASS = floatArrayOf(
    40f, 520f, 0.9f, 310f, 486f, 0.8f, 520f, 492f, 0.85f, 780f, 486f, 0.8f,
    1020f, 494f, 0.85f, 1280f, 486f, 0.8f, 1520f, 494f, 0.9f,
    56f, 780f, 1.0f, 330f, 762f, 0.9f, 580f, 768f, 0.95f, 840f, 764f, 0.9f,
    1100f, 770f, 0.95f, 1360f, 762f, 0.9f, 1580f, 782f, 1.0f
)
private val SX_FLOWER = floatArrayOf(
    120f, 580f, 900f, 492f, 1400f, 576f, 460f, 792f, 1220f, 790f
)

internal fun SongStageView.drawShengxiaoScene(c: Canvas, s: Song, t: Float) {
    val n = min(s.lines.size, SX_X.size)
    val lastEnd = s.lastEndMs / 1000f
    var idx = -1
    for (i in 0 until n) if (t >= s.lines[i].startMs / 1000f) idx = i
    if (t >= lastEnd) idx = -1

    // 镜头：当前句轻推近，只做小幅推近和纵向跟随，不横向平移，保证十二只生肖始终完整入镜
    val kFocus = if (idx in 0 until n) smooth01((t - s.lines[idx].startMs / 1000f) / 0.45f) else 0f
    val fy = if (idx in 0 until n) SX_Y[idx] - 70f else 520f
    val k = 1f + 0.04f * kFocus
    val px = 800f
    val py = 500f + (fy - 500f) * 0.16f * kFocus
    c.save()
    c.translate(800f, 500f)
    c.scale(k, k)
    c.translate(-px, -py)

    drawSxBackground(c, t)

    for (i in 0 until n) {
        val lineStart = s.lines[i].startMs / 1000f
        val lineEnd = if (i + 1 < n) s.lines[i + 1].startMs / 1000f else lastEnd
        val u = t - lineStart
        val dur = lineEnd - lineStart
        val active = u >= 0f && u <= dur + 0.35f
        val uu = if (u >= 0f && u <= dur + 0.6f) u else -1f
        val cx = SX_X[i]
        val cy = SX_Y[i]
        val sc = SX_K[i]

        var dx = 0f
        var dy = sin(t * 1.1f + i * 0.9f) * 2f
        var rot = 0f
        var sx = 1f
        var sy = 1f
        if (active) {
            when (i) {
                0 -> { // 鼠：碎步左右张望
                    dx = sin(u * 2.6f) * 14f
                    dy -= abs(sin(u * 6.5f)) * 5f
                }
                1 -> { // 牛：慢走点头
                    dx = -sin(u * 1.6f) * 10f
                    rot = sin(u * 1.9f) * 3.2f
                }
                2 -> { // 虎：压低再弹起（吼）
                    val p = pulseAt(u, 0.1f, 0.8f)
                    sy = 1f + 0.07f * p
                    sx = 1f + 0.04f * p
                    rot = -4f * p
                }
                3 -> { // 兔：抖三抖
                    val d = (1f - u / 2.2f).coerceIn(0.2f, 1f)
                    rot = sin(u * 24f) * 6.5f * d
                }
                4 -> { // 龙：升空游动
                    dy -= 36f * easeOut((u / 0.55f).coerceIn(0f, 1f)) + sin(u * 2.2f) * 6f
                    dx = sin(u * 1.4f) * 16f
                    rot = sin(u * 1.3f) * 4f
                }
                5 -> { // 蛇：左右扭
                    rot = sin(u * 7.5f) * 7f
                    dx = sin(u * 7.5f) * 6f
                }
                6 -> { // 马：跳山沟
                    val j = ((u - 0.05f) / 0.9f).coerceIn(0f, 1f)
                    val arc = sin(j * PI.toFloat())
                    dy -= arc * 80f
                    rot = -9f * arc
                }
                7 -> { // 羊：慢慢立起一鞠躬
                    val p = pulseAt(u, 0.25f, 0.75f)
                    rot = 13f * p
                    dy -= abs(p) * 2f
                }
                8 -> { // 猴：抛起翻筋斗
                    val r = ((u - 0.2f) / 1.0f).coerceIn(0f, 1f)
                    rot = -360f * smooth01(r)
                    dy -= sin(r * PI.toFloat()) * 74f
                }
                9 -> { // 鸡：啄两下 + 跳一下
                    val d = (1f - u / 1.8f).coerceIn(0f, 1f)
                    val pk = abs(sin(u * 9f)) * d
                    rot = 7f * pk
                    dy -= pulseAt(u, 0.85f, 0.45f) * 36f
                }
                10 -> { // 狗：左右张望
                    val look = sin(u * 2.8f)
                    rot = look * 5f
                    dx = sin(u * 1.3f) * 9f
                }
                11 -> { // 猪：慢慢趴下
                    val p = easeOut(((u - 0.25f) / 1.3f).coerceIn(0f, 1f))
                    sy = 1f - 0.14f * p
                    sx = 1f + 0.05f * p
                    dy += 6f * p
                }
            }
        }

        c.save()
        c.translate(cx + dx, cy + dy)
        if (i == idx) {
            fillP.color = alphaColor(0xFFF9E7B4.toInt(), 0.42f)
            c.drawOval(rectOf(-88f * sc, -26f, 88f * sc, 14f), fillP)
        }
        fillP.color = alphaColor(SHADOW, 0.28f)
        c.drawOval(rectOf(-52f * sc, -12f, 52f * sc, 9f), fillP)
        c.scale(sc, sc)
        c.translate(0f, -66f)
        c.rotate(rot)
        c.translate(0f, 66f)
        c.scale(sx, sy)
        drawZodiac(c, i, t, uu)
        c.restore()
    }

    drawSxEffects(c, idx, t, s)
    c.restore()
}

private fun drawSxBackground(c: Canvas, t: Float) {
    // 远山（两层）
    fillP.color = alphaColor(HILL, 0.9f)
    pathA.reset()
    pathA.moveTo(-180f, 470f)
    pathA.cubicTo(140f, 330f, 380f, 410f, 640f, 356f)
    pathA.cubicTo(960f, 290f, 1220f, 384f, 1780f, 336f)
    pathA.lineTo(1780f, 500f)
    pathA.lineTo(-180f, 500f)
    pathA.close()
    c.drawPath(pathA, fillP)
    fillP.color = alphaColor(HILL2, 0.85f)
    pathA.reset()
    pathA.moveTo(-180f, 490f)
    pathA.cubicTo(280f, 420f, 540f, 470f, 880f, 436f)
    pathA.cubicTo(1220f, 402f, 1440f, 462f, 1780f, 430f)
    pathA.lineTo(1780f, 520f)
    pathA.lineTo(-180f, 520f)
    pathA.close()
    c.drawPath(pathA, fillP)

    // 山道（横向暖褐带）
    fillP.color = alphaColor(SOIL, 0.5f)
    pathA.reset()
    pathA.moveTo(-180f, 540f)
    pathA.cubicTo(300f, 500f, 620f, 580f, 980f, 550f)
    pathA.cubicTo(1300f, 524f, 1500f, 580f, 1780f, 562f)
    pathA.lineTo(1780f, 648f)
    pathA.cubicTo(1480f, 664f, 1260f, 612f, 960f, 638f)
    pathA.cubicTo(600f, 668f, 300f, 592f, -180f, 628f)
    pathA.close()
    c.drawPath(pathA, fillP)
    lineP.color = alphaColor(SOIL_PALE, 0.8f)
    lineP.strokeWidth = 6f
    pathA.reset()
    pathA.moveTo(-180f, 558f)
    pathA.cubicTo(300f, 518f, 620f, 598f, 980f, 568f)
    pathA.cubicTo(1300f, 542f, 1500f, 598f, 1780f, 580f)
    c.drawPath(pathA, lineP)

    // 云
    drawPaperCloud(c, 280f, 116f, 1f, sin(t * 0.25f) * 10f)
    drawPaperCloud(c, 920f, 80f, 0.8f, sin(t * 0.2f + 1.2f) * 12f)
    drawPaperCloud(c, 1420f, 146f, 0.9f, sin(t * 0.22f + 2.4f) * 10f)

    // 小屋
    drawCottage(c, 1140f, 400f, 1f)

    // 树
    drawPaperTree(c, 70f, 400f, 1f, t)
    drawPaperTree(c, 650f, 388f, 0.9f, t)
    drawPaperTree(c, 1560f, 408f, 1.05f, t)

    // 角色脚下的纸艺土坡
    for (i in 0 until SX_X.size) {
        drawMound(c, SX_X[i], SX_Y[i] + 4f, 74f * SX_K[i], 14f * SX_K[i], SOIL_PALE)
    }
    // 草丛
    var gi = 0
    while (gi + 2 < SX_GRASS.size) {
        val gx = SX_GRASS[gi]
        val sway = sin(t * 1.6f + gx * 0.02f) * 0.12f
        drawGrassTuft(c, gx, SX_GRASS[gi + 1], SX_GRASS[gi + 2], sway, if (gi % 2 == 0) LEAF_DARK else LEAF)
        gi += 3
    }
    // 小花
    var fi = 0
    while (fi + 1 < SX_FLOWER.size) {
        val fx = SX_FLOWER[fi]
        val fy = SX_FLOWER[fi + 1]
        dot(c, fx, fy, 6f, 0xFFE8907C.toInt())
        dot(c, fx, fy, 2.4f, GOLD)
        fi += 2
    }
}

private fun drawCottage(c: Canvas, x: Float, y: Float, k: Float) {
    c.save()
    c.translate(x, y)
    c.scale(k, k)
    oval(c, 0f, -4f, 92f, 12f, alphaColor(SHADOW, 0.20f), 0f, 0f)
    roundRect(c, -52f, -86f, 52f, 0f, 6f, CREAM, 0.2f)
    poly(c, floatArrayOf(-68f, -84f, 68f, -84f, 44f, -138f, -44f, -138f), RED, 0.24f)
    roundRect(c, -16f, -56f, 16f, 0f, 7f, WOOD_DARK, 0.12f)
    roundRect(c, 22f, -64f, 42f, -44f, 4f, GOLD, 0.1f)
    c.restore()
}

private fun drawZodiac(c: Canvas, i: Int, t: Float, uu: Float) {
    when (i) {
        0 -> drawMouse(c, t)
        1 -> drawOx(c, t)
        2 -> drawTiger(c, t, uu)
        3 -> drawRabbit(c, t, uu)
        4 -> drawDragon(c, t)
        5 -> drawSnake(c, t, uu)
        6 -> drawHorse(c, t)
        7 -> drawGoat(c, t)
        8 -> drawMonkey(c, t)
        9 -> drawRooster(c, t)
        10 -> drawDog(c, t, uu)
        else -> drawPig(c, t)
    }
}

/** 通用脸部：眼睛（带高光）+ 腮红 + 嘴（0 小微笑 / 1 张嘴圆 / 2 大笑弧 / 3 不画）。 */
private fun face(
    c: Canvas, eyeY: Float, eyeDx: Float, r: Float, mouth: Int,
    look: Float = 0f, blush: Boolean = true
) {
    dot(c, -eyeDx + look, eyeY, r, INK)
    dot(c, eyeDx + look, eyeY, r, INK)
    dot(c, -eyeDx + look - r * 0.32f, eyeY - r * 0.36f, r * 0.34f, 0xFFFFFFFF.toInt())
    dot(c, eyeDx + look - r * 0.32f, eyeY - r * 0.36f, r * 0.34f, 0xFFFFFFFF.toInt())
    if (blush) {
        fillP.color = alphaColor(0xFFE8907C.toInt(), 0.35f)
        c.drawOval(rectOf(-eyeDx - 16f, eyeY + 6f, -eyeDx, eyeY + 15f), fillP)
        c.drawOval(rectOf(eyeDx, eyeY + 6f, eyeDx + 16f, eyeY + 15f), fillP)
    }
    when (mouth) {
        1 -> oval(c, 0f, eyeY + 20f, 9f, 11f, 0xFF5A2E22.toInt(), 0f, 0f)
        2 -> {
            pathA.reset()
            pathA.moveTo(-9f, eyeY + 16f)
            pathA.quadTo(0f, eyeY + 26f, 9f, eyeY + 16f)
            strokePath(c, pathA, INK, 2.4f)
        }
        0 -> {
            pathA.reset()
            pathA.moveTo(-6f, eyeY + 18f)
            pathA.quadTo(0f, eyeY + 23f, 6f, eyeY + 18f)
            strokePath(c, pathA, alphaColor(INK, 0.75f), 2.2f)
        }
    }
}

// ---------- 十二只生肖（局部坐标：脚底中心为原点，向上为负） ----------

private fun drawMouse(c: Canvas, t: Float) {
    val b = 0xFF9A948C.toInt()
    // 长尾
    pathA.reset()
    pathA.moveTo(34f, -20f)
    pathA.quadTo(88f, -26f + sin(t * 6f) * 6f, 70f, -66f + sin(t * 6f) * 4f)
    strokePath(c, pathA, b, 6f)
    oval(c, 0f, -40f, 44f, 38f, b)
    // 大圆耳
    oval(c, -26f, -108f, 20f, 20f, b)
    oval(c, -26f, -108f, 11f, 11f, 0xFFE8C9BD.toInt(), 0f, 0f)
    oval(c, 26f, -108f, 20f, 20f, b)
    oval(c, 26f, -108f, 11f, 11f, 0xFFE8C9BD.toInt(), 0f, 0f)
    // 脚
    oval(c, -20f, -6f, 14f, 7f, 0xFFE8C9BD.toInt(), 0.1f)
    oval(c, 20f, -6f, 14f, 7f, 0xFFE8C9BD.toInt(), 0.1f)
    oval(c, 0f, -88f, 32f, 28f, 0xFFA59F97.toInt())
    face(c, -90f, 12f, 5f, 0)
    dot(c, 0f, -82f, 4f, 0xFFE8907C.toInt())
    lineSeg(c, -32f, -86f, -52f, -90f, alphaColor(INK, 0.45f), 1.8f)
    lineSeg(c, 32f, -86f, 52f, -90f, alphaColor(INK, 0.45f), 1.8f)
}

private fun drawOx(c: Canvas, t: Float) {
    val b = 0xFF7B6A58.toInt()
    // 角
    pathA.reset()
    pathA.moveTo(-22f, -116f)
    pathA.quadTo(-52f, -128f, -44f, -150f)
    strokePath(c, pathA, 0xFFEFE3C8.toInt(), 9f)
    pathA.reset()
    pathA.moveTo(22f, -116f)
    pathA.quadTo(52f, -128f, 44f, -150f)
    strokePath(c, pathA, 0xFFEFE3C8.toInt(), 9f)
    // 耳
    oval(c, -40f, -104f, 14f, 9f, b)
    oval(c, 40f, -104f, 14f, 9f, b)
    // 尾
    pathA.reset()
    pathA.moveTo(48f, -52f)
    pathA.quadTo(72f, -44f + sin(t * 2.2f) * 6f, 68f, -18f)
    strokePath(c, pathA, b, 5f)
    oval(c, 0f, -46f, 54f, 42f, b)
    oval(c, -26f, -8f, 12f, 10f, 0xFF5E5040.toInt(), 0.1f)
    oval(c, 26f, -8f, 12f, 10f, 0xFF5E5040.toInt(), 0.1f)
    oval(c, 0f, -92f, 38f, 34f, 0xFF8A7864.toInt())
    oval(c, 0f, -76f, 22f, 15f, 0xFFD9A48F.toInt(), 0.1f, 0.2f)
    dot(c, -8f, -76f, 2.6f, INK)
    dot(c, 8f, -76f, 2.6f, INK)
    face(c, -100f, 14f, 4.6f, 0)
}

private fun drawTiger(c: Canvas, t: Float, uu: Float) {
    val b = 0xFFD98A34.toInt()
    // 尾巴
    pathA.reset()
    pathA.moveTo(40f, -26f)
    pathA.quadTo(88f, -40f + sin(t * 3f) * 5f, 78f, -84f)
    strokePath(c, pathA, b, 9f)
    oval(c, 0f, -46f, 50f, 42f, b)
    oval(c, 0f, -36f, 28f, 24f, 0xFFF3D3A0.toInt(), 0f, 0f)
    oval(c, -30f, -118f, 15f, 14f, b)
    oval(c, -30f, -118f, 7f, 7f, 0xFFF3D3A0.toInt(), 0f, 0f)
    oval(c, 30f, -118f, 15f, 14f, b)
    oval(c, 30f, -118f, 7f, 7f, 0xFFF3D3A0.toInt(), 0f, 0f)
    oval(c, 0f, -94f, 38f, 33f, 0xFFE39A48.toInt())
    // 额头「王」字纹
    val ink = alphaColor(0xFF4B2E1A.toInt(), 0.72f)
    lineSeg(c, -12f, -123f, 12f, -123f, ink, 3.4f)
    lineSeg(c, -9f, -115f, 9f, -115f, ink, 3.4f)
    lineSeg(c, -12f, -107f, 12f, -107f, ink, 3.4f)
    lineSeg(c, 0f, -123f, 0f, -107f, ink, 3.4f)
    lineSeg(c, -37f, -98f, -26f, -92f, ink, 3.4f)
    lineSeg(c, 37f, -98f, 26f, -92f, ink, 3.4f)
    val roar = if (uu >= 0f) pulseAt(uu, 0.1f, 0.8f) else 0f
    face(c, -96f, 14f, 5f, if (roar > 0.25f) 1 else 2)
}

private fun drawRabbit(c: Canvas, t: Float, uu: Float) {
    val b = 0xFFEDE4D2.toInt()
    oval(c, 40f, -40f, 13f, 13f, 0xFFFBF5E8.toInt())
    val wig = if (uu >= 0f) sin(uu * 24f) * 8f * (1f - uu / 2.4f).coerceIn(0.2f, 1f) else 0f
    c.save()
    c.rotate(-10f + wig, -18f, -120f)
    oval(c, -20f, -130f, 12f, 38f, b)
    oval(c, -20f, -130f, 6f, 26f, 0xFFF0B9B2.toInt(), 0f, 0f)
    c.restore()
    c.save()
    c.rotate(10f + wig, 18f, -120f)
    oval(c, 20f, -130f, 12f, 38f, b)
    oval(c, 20f, -130f, 6f, 26f, 0xFFF0B9B2.toInt(), 0f, 0f)
    c.restore()
    oval(c, 0f, -40f, 40f, 38f, b)
    oval(c, -20f, -6f, 13f, 8f, 0xFFFBF5E8.toInt(), 0.1f)
    oval(c, 20f, -6f, 13f, 8f, 0xFFFBF5E8.toInt(), 0.1f)
    oval(c, 0f, -86f, 34f, 30f, 0xFFF6EFE0.toInt())
    face(c, -90f, 13f, 4.6f, 2)
    dot(c, 0f, -82f, 4f, 0xFFE8907C.toInt())
}

private fun drawDragon(c: Canvas, t: Float) {
    val b = 0xFF4F9A86.toInt()
    // 尾
    pathA.reset()
    pathA.moveTo(40f, -30f)
    pathA.quadTo(94f, -34f + sin(t * 3f) * 6f, 86f, -78f)
    strokePath(c, pathA, b, 12f)
    // 背鳍
    poly(c, floatArrayOf(-48f, -74f, -68f, -92f, -54f, -50f), GOLD, 0.16f, 0.2f)
    oval(c, 0f, -48f, 50f, 40f, b)
    oval(c, 0f, -40f, 28f, 24f, 0xFFCDE6D6.toInt(), 0f, 0f)
    oval(c, 0f, -98f, 36f, 32f, 0xFF5AA891.toInt())
    // 龙角
    pathA.reset()
    pathA.moveTo(-16f, -122f)
    pathA.lineTo(-28f, -148f)
    pathA.moveTo(-22f, -134f)
    pathA.lineTo(-38f, -140f)
    strokePath(c, pathA, GOLD, 6f)
    pathA.reset()
    pathA.moveTo(16f, -122f)
    pathA.lineTo(28f, -148f)
    pathA.moveTo(22f, -134f)
    pathA.lineTo(38f, -140f)
    strokePath(c, pathA, GOLD, 6f)
    // 龙须
    pathA.reset()
    pathA.moveTo(-30f, -92f)
    pathA.quadTo(-58f, -84f + sin(t * 4f) * 5f, -54f, -68f)
    strokePath(c, pathA, alphaColor(GOLD, 0.9f), 3.5f)
    pathA.reset()
    pathA.moveTo(30f, -92f)
    pathA.quadTo(58f, -84f + sin(t * 4f + 1f) * 5f, 54f, -68f)
    strokePath(c, pathA, alphaColor(GOLD, 0.9f), 3.5f)
    face(c, -100f, 14f, 5f, 2)
    dot(c, 0f, -88f, 4f, 0xFFF0B9B2.toInt())
}

private fun drawSnake(c: Canvas, t: Float, uu: Float) {
    val b = 0xFF7FA85A.toInt()
    val sway = if (uu >= 0f) sin(uu * 8f) else sin(t * 1.6f) * 0.25f
    // 盘底
    oval(c, 0f, -14f, 48f, 16f, 0xFF6E964C.toInt())
    // S 形身体
    pathA.reset()
    pathA.moveTo(-36f, -16f)
    pathA.cubicTo(-54f + sway * 16f, -50f, 26f + sway * 20f, -54f, 8f + sway * 12f, -88f)
    strokePath(c, pathA, b, 24f)
    // 头部
    val hx = 8f + sway * 12f
    oval(c, hx, -100f, 26f, 20f, 0xFF8FB46A.toInt())
    // 分叉舌
    lineSeg(c, hx + 2f, -88f, hx + 2f, -74f, 0xFFD4553F.toInt(), 3.5f)
    lineSeg(c, hx + 2f, -78f, hx - 6f, -70f, 0xFFD4553F.toInt(), 3f)
    lineSeg(c, hx + 2f, -78f, hx + 10f, -70f, 0xFFD4553F.toInt(), 3f)
    // 脸（平移到头位置，用局部坐标）
    c.save()
    c.translate(hx, 0f)
    face(c, -104f, 10f, 4.2f, 2, blush = false)
    c.restore()
}

private fun drawHorse(c: Canvas, t: Float) {
    val b = 0xFFA86A44.toInt()
    pathA.reset()
    pathA.moveTo(44f, -60f)
    pathA.quadTo(86f, -46f + sin(t * 3f) * 5f, 80f, -14f)
    strokePath(c, pathA, 0xFF6F452D.toInt(), 9f)
    roundRect(c, -34f, -34f, -14f, -2f, 6f, 0xFF8E5636.toInt(), 0.12f)
    roundRect(c, 14f, -34f, 34f, -2f, 6f, 0xFF8E5636.toInt(), 0.12f)
    oval(c, 0f, -52f, 56f, 36f, b)
    // 脖子与长脸
    c.save()
    c.rotate(-16f, 0f, -80f)
    oval(c, 0f, -104f, 26f, 38f, 0xFFB3774F.toInt())
    // 鬃毛
    pathA.reset()
    pathA.moveTo(14f, -134f)
    pathA.quadTo(38f, -110f, 26f, -74f)
    strokePath(c, pathA, 0xFF5E3A24.toInt(), 12f)
    oval(c, -16f, -138f, 7f, 12f, b)
    face(c, -114f, 10f, 4.4f, 2)
    oval(c, 0f, -78f, 13f, 9f, 0xFFE8C9BD.toInt(), 0.1f, 0.2f)
    dot(c, -5f, -77f, 2f, INK)
    dot(c, 5f, -77f, 2f, INK)
    c.restore()
}

private fun drawGoat(c: Canvas, t: Float) {
    val wool = 0xFFE6DDC8.toInt()
    roundRect(c, -34f, -30f, -18f, -2f, 5f, 0xFF8E7C64.toInt(), 0.1f)
    roundRect(c, 18f, -30f, 34f, -2f, 5f, 0xFF8E7C64.toInt(), 0.1f)
    oval(c, 0f, -46f, 54f, 40f, wool)
    oval(c, -34f, -60f, 22f, 22f, wool)
    oval(c, 34f, -60f, 22f, 22f, wool)
    oval(c, 0f, -76f, 26f, 20f, wool)
    // 卷角
    pathA.reset()
    pathA.addArc(rectOf(-60f, -116f, -22f, -80f), 120f, 250f)
    strokePath(c, pathA, 0xFFC9A878.toInt(), 9f)
    pathA.reset()
    pathA.addArc(rectOf(22f, -116f, 60f, -80f), 170f, 250f)
    strokePath(c, pathA, 0xFFC9A878.toInt(), 9f)
    oval(c, 0f, -94f, 24f, 26f, 0xFF8E7C64.toInt())
    face(c, -98f, 9f, 3.8f, 2, blush = false)
    lineSeg(c, 0f, -80f, 0f, -72f, alphaColor(INK, 0.5f), 2.2f)
}

private fun drawMonkey(c: Canvas, t: Float) {
    val b = 0xFFA5764C.toInt()
    // 卷尾
    pathA.reset()
    pathA.moveTo(34f, -30f)
    pathA.cubicTo(88f, -30f, 92f, -80f + sin(t * 2f) * 5f, 62f, -82f)
    pathA.cubicTo(44f, -82f, 44f, -60f, 58f, -62f)
    strokePath(c, pathA, b, 8f)
    oval(c, -34f, -40f, 12f, 22f, b)
    oval(c, 34f, -40f, 12f, 22f, b)
    oval(c, 0f, -46f, 40f, 38f, b)
    oval(c, 0f, -42f, 24f, 24f, 0xFFE8C9A8.toInt(), 0f, 0f)
    oval(c, -36f, -92f, 15f, 15f, b)
    oval(c, -36f, -92f, 8f, 8f, 0xFFE8C9A8.toInt(), 0f, 0f)
    oval(c, 36f, -92f, 15f, 15f, b)
    oval(c, 36f, -92f, 8f, 8f, 0xFFE8C9A8.toInt(), 0f, 0f)
    oval(c, 0f, -94f, 34f, 30f, b)
    oval(c, 0f, -90f, 25f, 22f, 0xFFE8C9A8.toInt(), 0f, 0f)
    face(c, -96f, 11f, 4.4f, 2, blush = false)
    dot(c, 0f, -86f, 3f, 0xFF8A5A3A.toInt())
    oval(c, -18f, -6f, 12f, 7f, 0xFF8A5A3A.toInt(), 0.1f)
    oval(c, 18f, -6f, 12f, 7f, 0xFF8A5A3A.toInt(), 0.1f)
}

private fun drawRooster(c: Canvas, t: Float) {
    val b = 0xFFD4553F.toInt()
    // 尾羽
    for (k in 0 until 3) {
        pathA.reset()
        pathA.moveTo(34f, -44f)
        pathA.quadTo(72f + k * 7f, -76f - k * 12f, 46f + k * 8f + sin(t * 2.4f + k) * 4f, -106f - k * 10f)
        strokePath(c, pathA, if (k == 1) GOLD else 0xFFA9744F.toInt(), 11f)
    }
    lineSeg(c, -14f, -20f, -14f, -2f, GOLD, 6f)
    lineSeg(c, 14f, -20f, 14f, -2f, GOLD, 6f)
    oval(c, 0f, -46f, 42f, 36f, b)
    oval(c, -14f, -44f, 22f, 16f, 0xFFE58A6A.toInt(), 0.12f)
    oval(c, 0f, -92f, 27f, 26f, 0xFFE06048.toInt())
    // 鸡冠
    oval(c, -13f, -120f, 10f, 11f, 0xFFD93B2E.toInt())
    oval(c, 0f, -126f, 11f, 12f, 0xFFD93B2E.toInt())
    oval(c, 13f, -120f, 10f, 11f, 0xFFD93B2E.toInt())
    // 喙
    poly(c, floatArrayOf(-9f, -84f, 9f, -84f, 0f, -70f), 0xFFE8A33D.toInt(), 0.1f, 0.2f)
    face(c, -100f, 11f, 4.2f, 3)
}

private fun drawDog(c: Canvas, t: Float, uu: Float) {
    val b = 0xFF9A7B58.toInt()
    pathA.reset()
    pathA.moveTo(38f, -36f)
    pathA.quadTo(72f, -60f, 58f, -90f + sin(t * 8f) * 5f)
    strokePath(c, pathA, b, 10f)
    oval(c, 0f, -44f, 46f, 38f, b)
    oval(c, 0f, -38f, 24f, 22f, 0xFFE8D2B0.toInt(), 0f, 0f)
    oval(c, -22f, -6f, 13f, 8f, 0xFF8A6C4C.toInt(), 0.1f)
    oval(c, 22f, -6f, 13f, 8f, 0xFF8A6C4C.toInt(), 0.1f)
    // 项圈
    pathA.reset()
    pathA.addArc(rectOf(-32f, -74f, 32f, -52f), 10f, 160f)
    strokePath(c, pathA, RED, 6f)
    // 立耳
    oval(c, -28f, -122f, 12f, 20f, 0xFF8A6C4C.toInt())
    oval(c, 28f, -122f, 12f, 20f, 0xFF8A6C4C.toInt())
    oval(c, 0f, -94f, 34f, 30f, 0xFFA98A64.toInt())
    oval(c, 0f, -82f, 20f, 14f, 0xFFE8D2B0.toInt(), 0.1f, 0.2f)
    oval(c, 0f, -88f, 7f, 5f, INK, 0.08f, 0f)
    val look = if (uu >= 0f) sin(uu * 2.8f).coerceIn(-1f, 1f) * 6f else 0f
    face(c, -104f, 13f, 4.4f, 2, look = look, blush = false)
}

private fun drawPig(c: Canvas, t: Float) {
    val b = 0xFFE0A9A6.toInt()
    // 卷尾
    pathA.reset()
    pathA.moveTo(42f, -36f)
    pathA.cubicTo(76f, -40f + sin(t * 2f) * 4f, 76f, -64f, 60f, -62f)
    pathA.cubicTo(50f, -60f, 54f, -46f, 62f, -50f)
    strokePath(c, pathA, 0xFFC98C88.toInt(), 7f)
    oval(c, -28f, -6f, 13f, 8f, 0xFFC98C88.toInt(), 0.1f)
    oval(c, 28f, -6f, 13f, 8f, 0xFFC98C88.toInt(), 0.1f)
    oval(c, 0f, -50f, 58f, 44f, b)
    // 垂耳
    poly(c, floatArrayOf(-48f, -100f, -22f, -114f, -36f, -80f), 0xFFD09490.toInt())
    poly(c, floatArrayOf(48f, -100f, 22f, -114f, 36f, -80f), 0xFFD09490.toInt())
    face(c, -72f, 18f, 5f, 2)
    // 大鼻子
    oval(c, 0f, -46f, 22f, 16f, 0xFFD08A88.toInt(), 0.12f, 0.2f)
    dot(c, -8f, -46f, 3.5f, 0xFF7A4A48.toInt())
    dot(c, 8f, -46f, 3.5f, 0xFF7A4A48.toInt())
}

/** 每句对应的纸片特效（与角色同一镜头坐标）。 */
private fun SongStageView.drawSxEffects(c: Canvas, idx: Int, t: Float, s: Song) {
    if (idx !in 0 until 12) return
    val lineStart = s.lines[idx].startMs / 1000f
    val lineEnd = if (idx + 1 < s.lines.size) s.lines[idx + 1].startMs / 1000f else s.lastEndMs / 1000f
    val u = t - lineStart
    val dur = (lineEnd - lineStart).coerceAtLeast(0.5f)
    val cx = SX_X[idx]
    val cy = SX_Y[idx]
    val sc = SX_K[idx]
    when (idx) {
        2 -> { // 虎：吼声波纹
            val p = ((u - 0.12f) / 0.9f).coerceIn(0f, 1f)
            if (u in 0.1f..1.05f) {
                for (r in 0 until 3) {
                    val rr = 46f + p * 80f + r * 20f
                    val a = (1f - p) * (0.85f - r * 0.22f)
                    if (a <= 0.02f) continue
                    pathA.reset()
                    rectOf(cx + 30f * sc - rr, cy - 118f * sc - rr, cx + 30f * sc + rr, cy - 118f * sc + rr)
                    pathA.addArc(rectA, -42f, 84f)
                    strokePath(c, pathA, alphaColor(0xFFD4553F.toInt(), a), 5.5f)
                }
            }
        }
        3 -> { // 兔：花瓣飘落
            val p = ((u - 0.35f) / dur).coerceIn(0f, 1f)
            if (u >= 0.35f && p < 1f) {
                for (i in 0 until 4) {
                    val px = cx + (i - 1.5f) * 34f + sin(p * 6f + i * 1.3f) * 12f
                    val py = cy - 150f * sc + p * 130f - i * 10f
                    val a = (1f - p).coerceIn(0f, 1f) * 0.9f
                    oval(c, px, py, 9f, 5.5f, alphaColor(0xFFF0B9B2.toInt(), a), 0f, 0f)
                }
            }
        }
        4 -> { // 龙：小云飘过
            val p = ((u - 0.2f) / dur).coerceIn(0f, 1f)
            if (u >= 0.2f && p < 1f) {
                val a = (p * 4f).coerceAtMost(1f) * ((1f - p) * 4f).coerceAtMost(1f) * 0.85f
                for (i in 0 until 2) {
                    val px = cx - 120f + p * 260f + i * 130f
                    val py = cy - 190f * sc - i * 26f
                    val col = alphaColor(CLOUD, a)
                    oval(c, px - 14f, py + 2f, 16f, 11f, col, 0f, 0f)
                    oval(c, px + 6f, py - 4f, 20f, 14f, col, 0f, 0f)
                    oval(c, px + 26f, py + 3f, 14f, 9f, col, 0f, 0f)
                }
            }
        }
        6 -> { // 马：落地尘土
            val p = ((u - 0.72f) / 0.55f).coerceIn(0f, 1f)
            if (u in 0.72f..1.3f) {
                for (i in 0 until 3) {
                    val a = (1f - p) * 0.55f
                    val ox = (i - 1) * 24f + sin(p * 4f + i) * 8f
                    oval(c, cx + ox, cy - 6f - p * (18f + i * 6f), 10f + p * 6f, 8f + p * 4f,
                        alphaColor(SOIL_DARK, a), 0f, 0f)
                }
            }
        }
        9 -> { // 鸡：音符上飘
            val p = ((u - 0.75f) / dur).coerceIn(0f, 1f)
            if (u >= 0.75f && p < 1f) {
                notePaint.textSize = 34f
                for (i in 0 until 3) {
                    val pp = ((p - i * 0.12f) / 0.7f).coerceIn(0f, 1f)
                    if (pp <= 0f || pp >= 1f) continue
                    val a = (1f - pp) * 0.95f
                    notePaint.color = alphaColor(0xFFC0503C.toInt(), a)
                    val nx = cx + 26f + i * 30f + sin(pp * 5f + i) * 10f
                    val ny = cy - 150f - pp * 74f - i * 10f
                    c.drawText(if (i % 2 == 0) "♪" else "♫", nx, ny, notePaint)
                }
            }
        }
        11 -> { // 猪：Zzz
            val p = ((u - 0.4f) / dur).coerceIn(0f, 1f)
            if (u >= 0.4f && p < 1f) {
                for (i in 0 until 3) {
                    val pp = ((p - i * 0.16f) / 0.72f).coerceIn(0f, 1f)
                    if (pp <= 0f || pp >= 1f) continue
                    val a = (1f - pp) * 0.9f
                    notePaint.color = alphaColor(0xFF6B5A46.toInt(), a)
                    notePaint.textSize = 26f + i * 8f + pp * 10f
                    val nx = cx + 46f + pp * 34f + i * 8f
                    val ny = cy - 140f - pp * 60f - i * 12f
                    c.drawText("Z", nx, ny, notePaint)
                }
            }
        }
    }
}

// ============================================================================
// 二、一园青菜成了精
// ============================================================================

private val CARROT_LEAVES = arrayOf(-14f to -26f, 0f to 0f, 14f to 26f)
private val CONFETTI_COLORS = intArrayOf(
    0xFFC0503C.toInt(), 0xFFE0B24C.toInt(), 0xFF7FA06A.toInt(),
    0xFFF8EFD9.toInt(), 0xFFD98A34.toInt()
)

internal fun SongStageView.drawTongyaoScene(c: Canvas, s: Song, t: Float) {
    val n = s.lines.size
    val lastEnd = s.lastEndMs / 1000f
    var idx = -1
    for (i in 0 until n) if (t >= s.lines[i].startMs / 1000f) idx = i
    if (t >= lastEnd) idx = -1

    // 第 1 句「出了城门往正东」：镜头缓缓右移
    val p0 = ((t - s.lines[0].startMs / 1000f) / 2.4f).coerceIn(0f, 1f)
    val camDx = if (idx == 0) -34f + 68f * smooth01(p0) else 0f
    c.save()
    c.translate(camDx, 0f)

    drawTyBackground(c, t)

    fun uOf(i: Int): Float {
        if (i !in 0 until n) return -1f
        return t - s.lines[i].startMs / 1000f
    }

    // 城门（第 1 句时门洞亮起）
    val gateGlow = if (idx == 0) pulseAt(uOf(0), 0.15f, 1.6f).coerceAtLeast(0.25f) else 0f
    drawGate(c, 150f, 456f, 1f, t, gateGlow)

    // 后排：绿头萝卜、红头萝卜
    run {
        val u2 = uOf(2)
        val p2 = if (u2 >= 0f) pulseAt(u2, 0.1f, 0.9f) else 0f
        val crown2 = if (idx >= 2) easeOut(((t - s.lines[2].startMs / 1000f - 0.1f) / 0.4f).coerceIn(0f, 1f)) else 0f
        c.save()
        c.translate(470f, 456f)
        c.scale(1.22f * (1f + 0.06f * p2), 1.22f * (1f + 0.06f * p2))
        drawRadishVeg(c, 0xFF8FAE76.toInt(), 0xFF5F8A4F.toInt(), t, crown2, if (idx == 2) 1f else 0f)
        c.restore()
    }
    run {
        val u3 = uOf(3)
        val p3 = if (u3 >= 0f) pulseAt(u3, 0.1f, 0.9f) else 0f
        val crown3 = if (idx >= 3) easeOut(((t - s.lines[3].startMs / 1000f - 0.1f) / 0.4f).coerceIn(0f, 1f)) else 0f
        c.save()
        c.translate(780f, 456f)
        c.scale(1.16f * (1f + 0.06f * p3), 1.16f * (1f + 0.06f * p3))
        drawRadishVeg(c, 0xFFC0503C.toInt(), 0xFF5F8A4F.toInt(), t, crown3, if (idx == 3) 1f else 0f)
        c.restore()
    }

    // 中排左：小葱六根（第 7 句依次亮银枪）
    val u6 = uOf(6)
    for (i in 0 until 6) {
        val spear = if (u6 >= 0f) easeOut(((u6 - i * 0.11f) / 0.28f).coerceIn(0f, 1f)) else 0f
        c.save()
        c.translate(80f + i * 64f, 612f)
        c.scale(0.88f, 0.88f)
        drawScallionVeg(c, t, i, spear)
        c.restore()
    }
    // 豆芽菜（第 5 句跪下奏本）
    c.save()
    c.translate(560f, 618f)
    drawSproutVeg(c, t, uOf(4))
    c.restore()
    // 胡萝卜（第 6 句挂帅出征）
    c.save()
    c.translate(720f, 618f)
    c.scale(1.05f, 1.05f)
    drawCarrotVeg(c, t, uOf(5))
    c.restore()
    // 中排右：韭菜六根（第 8 句依次亮双刃）
    val u7 = uOf(7)
    for (i in 0 until 6) {
        val blade = if (u7 >= 0f) easeOut(((u7 - i * 0.11f) / 0.28f).coerceIn(0f, 1f)) else 0f
        c.save()
        c.translate(940f + i * 64f, 612f)
        c.scale(0.88f, 0.88f)
        drawChivesVeg(c, t, i, blade)
        c.restore()
    }
    // 右侧菜叶丛
    drawLeafClump(c, 1400f, 618f, 1.05f, t)

    // 前排混战四将（第 9~12 句）
    run {
        val u8 = uOf(8)
        val hit = if (u8 >= 0f) (1f - (u8 / 1.1f).coerceIn(0f, 1f)) else 0f
        c.save()
        c.translate(240f, 726f)
        c.rotate(sin(u8 * 30f) * 7f * hit, 0f, -50f)
        c.scale(1.25f, 1.25f)
        drawChiliVeg(c, t)
        c.restore()
        if (u8 >= 0f) drawHitBurst(c, 240f, 640f, u8, 0xFFCC4030.toInt())
    }
    run {
        val u9 = uOf(9)
        val hit = if (u9 >= 0f) (1f - (u9 / 1.1f).coerceIn(0f, 1f)) else 0f
        c.save()
        c.translate(520f, 726f)
        c.rotate(sin(u9 * 30f + 1f) * 7f * hit, 0f, -55f)
        c.scale(1.05f, 1.05f)
        drawEggplantVeg(c, t)
        c.restore()
        if (u9 >= 0f) drawHitBurst(c, 520f, 640f, u9, 0xFF6B4A7A.toInt())
    }
    run {
        val u10 = uOf(10)
        c.save()
        c.translate(800f, 726f)
        c.scale(1.15f, 1.15f)
        drawGarlicVeg(c, t, u10)
        c.restore()
        if (u10 >= 0f) drawHitBurst(c, 800f, 640f, u10, 0xFFE8E0C8.toInt())
    }
    run {
        val u11 = uOf(11)
        val bounce = if (u11 >= 0f) abs(sin(u11 * 7f)) else 0f
        c.save()
        c.translate(1080f, 726f - 20f * bounce)
        c.scale(1.15f, 1.15f)
        drawCucumberVeg(c, t)
        c.restore()
        if (u11 >= 0f) drawHitBurst(c, 1080f, 640f - 20f * bounce, u11, 0xFF5A9B5A.toInt())
    }
    drawLeafClump(c, 1400f, 724f, 0.95f, t)

    // 彩纸屑：第 2 句、第 11~12 句与尾奏
    val confettiOn = idx == 1 || idx >= 10 || t >= lastEnd
    drawConfetti(c, t, s.lines[1].startMs / 1000f, confettiOn)

    c.restore()
}

private fun drawTyBackground(c: Canvas, t: Float) {
    // 远山
    fillP.color = alphaColor(HILL, 0.9f)
    pathA.reset()
    pathA.moveTo(-180f, 450f)
    pathA.cubicTo(180f, 350f, 460f, 410f, 760f, 372f)
    pathA.cubicTo(1100f, 330f, 1360f, 400f, 1780f, 360f)
    pathA.lineTo(1780f, 480f)
    pathA.lineTo(-180f, 480f)
    pathA.close()
    c.drawPath(pathA, fillP)
    fillP.color = alphaColor(HILL2, 0.82f)
    pathA.reset()
    pathA.moveTo(-180f, 480f)
    pathA.cubicTo(300f, 430f, 620f, 466f, 940f, 442f)
    pathA.cubicTo(1240f, 420f, 1500f, 464f, 1780f, 440f)
    pathA.lineTo(1780f, 500f)
    pathA.lineTo(-180f, 500f)
    pathA.close()
    c.drawPath(pathA, fillP)

    // 云
    drawPaperCloud(c, 620f, 92f, 0.9f, sin(t * 0.22f) * 10f)
    drawPaperCloud(c, 1340f, 130f, 0.78f, sin(t * 0.18f + 1.6f) * 12f)

    // 土垄（横向波浪带）
    val bands = floatArrayOf(486f, 560f, 648f, 742f)
    for (b in bands.indices) {
        val y = bands[b]
        fillP.color = alphaColor(SOIL, 0.36f)
        pathA.reset()
        pathA.moveTo(-180f, y)
        pathA.cubicTo(280f, y - 20f, 620f, y + 18f, 980f, y - 4f)
        pathA.cubicTo(1300f, y - 22f, 1500f, y + 14f, 1780f, y - 2f)
        pathA.lineTo(1780f, y + 22f)
        pathA.cubicTo(1500f, y + 38f, 1300f, y + 4f, 980f, y + 22f)
        pathA.cubicTo(620f, y + 44f, 280f, y + 4f, -180f, y + 24f)
        pathA.close()
        c.drawPath(pathA, fillP)
    }

    // 远处小篱笆（右后）
    drawFence(c, 860f, 506f, 1f, 10)
    drawFence(c, 1260f, 512f, 0.9f, 8)

    // 树
    drawPaperTree(c, 1250f, 470f, 0.95f, t)
    drawPaperTree(c, 1530f, 484f, 1.0f, t)

    // 远处菜叶丛
    drawLeafClump(c, 1020f, 520f, 0.8f, t)
}

private fun drawFence(c: Canvas, x: Float, y: Float, k: Float, count: Int) {
    c.save()
    c.translate(x, y)
    c.scale(k, k)
    val len = count * 22f
    roundRect(c, -6f, -34f, len + 6f, -26f, 3f, WOOD, 0.14f, 0.2f)
    for (i in 0 until count) {
        val px = i * 22f
        roundRect(c, px, -46f, px + 9f, 0f, 3f, 0xFFB98B62.toInt(), 0.14f, 0.2f)
    }
    c.restore()
}

private fun drawGate(c: Canvas, x: Float, y: Float, k: Float, t: Float, glow: Float) {
    c.save()
    c.translate(x, y)
    c.scale(k, k)
    oval(c, 0f, -2f, 136f, 14f, alphaColor(SHADOW, 0.24f), 0f, 0f)
    // 城墙
    roundRect(c, -112f, -150f, 112f, 0f, 6f, BRICK, 0.22f)
    for (row in 0 until 3) {
        lineSeg(c, -104f, -112f + row * 32f, 104f, -112f + row * 32f, alphaColor(BRICK_DARK, 0.55f), 3f)
    }
    // 垛口
    for (i in 0 until 5) {
        val bx = -104f + i * 44f
        roundRect(c, bx, -166f, bx + 26f, -150f, 3f, BRICK, 0.14f, 0.2f)
    }
    // 城楼屋顶
    poly(c, floatArrayOf(-128f, -166f, 128f, -166f, 88f, -226f, -88f, -226f), WOOD, 0.24f)
    // 门洞
    roundRect(c, -40f, -74f, 40f, 0f, 2f, 0xFF6B4E38.toInt(), 0f, 0f)
    oval(c, 0f, -74f, 40f, 36f, 0xFF6B4E38.toInt(), 0f, 0f)
    if (glow > 0.02f) {
        fillP.color = alphaColor(0xFFF3D28E.toInt(), glow * 0.55f)
        c.drawOval(rectOf(-32f, -104f, 32f, -4f), fillP)
    }
    // 屋顶小旗
    lineSeg(c, 0f, -226f, 0f, -272f, WOOD_DARK, 5f)
    val wave = sin(t * 3f) * 6f
    poly(c, floatArrayOf(0f, -270f, 48f, -254f + wave, 0f, -238f), RED, 0.14f, 0.2f)
    c.restore()
}

private fun drawLeafClump(c: Canvas, x: Float, y: Float, k: Float, t: Float) {
    c.save()
    c.translate(x, y)
    c.scale(k, k)
    oval(c, -22f, -16f, 26f, 16f, LEAF_DARK, 0.16f, 0.18f)
    oval(c, 20f, -18f, 28f, 18f, LEAF, 0.16f, 0.18f)
    c.save()
    c.rotate(sin(t * 1.5f + x) * 3f, 0f, -20f)
    oval(c, 0f, -34f, 22f, 24f, 0xFF7FA06A.toInt(), 0.16f, 0.18f)
    c.restore()
    c.restore()
}

// ---------- 蔬菜（局部坐标：脚底中心为原点，向上为负） ----------

private fun drawRadishVeg(c: Canvas, body: Int, leaf: Int, t: Float, crown: Float, hi: Float) {
    oval(c, 0f, -2f, 66f, 12f, alphaColor(SHADOW, 0.26f), 0f, 0f)
    if (hi > 0.02f) {
        fillP.color = alphaColor(0xFFF9E7B4.toInt(), 0.36f * hi)
        c.drawOval(rectOf(-86f, -34f, 86f, 10f), fillP)
    }
    // 三片缨子
    val sway = sin(t * 1.4f) * 3f
    c.save()
    c.rotate(-30f + sway, 0f, -128f)
    oval(c, 0f, -160f, 14f, 36f, leaf, 0.16f, 0.18f)
    c.restore()
    c.save()
    c.rotate(30f + sway, 0f, -128f)
    oval(c, 0f, -160f, 14f, 36f, leaf, 0.16f, 0.18f)
    c.restore()
    oval(c, 0f, -172f, 15f, 38f, leaf, 0.18f, 0.18f)
    // 萝卜身
    oval(c, 0f, -72f, 62f, 66f, body)
    // 根尖
    poly(c, floatArrayOf(-9f, -12f, 9f, -12f, 0f, 4f), body, 0f, 0f)
    // 横纹
    lineSeg(c, -34f, -98f, 34f, -98f, alphaColor(INK, 0.16f), 3f)
    lineSeg(c, -28f, -76f, 28f, -76f, alphaColor(INK, 0.16f), 3f)
    face(c, -88f, 20f, 6.4f, 2)
    if (crown > 0.02f) drawCrown(c, 0f, -152f, crown)
}

private fun drawCrown(c: Canvas, x: Float, y: Float, k: Float) {
    c.save()
    c.translate(x, y)
    c.scale(k, k)
    poly(
        c,
        floatArrayOf(-26f, 0f, -30f, -24f, -12f, -10f, 0f, -32f, 12f, -10f, 30f, -24f, 26f, 0f),
        GOLD, 0.2f, 0.24f
    )
    dot(c, -30f, -26f, 4f, RED)
    dot(c, 0f, -35f, 4.6f, RED)
    dot(c, 30f, -26f, 4f, RED)
    c.restore()
}

private fun drawSproutVeg(c: Canvas, t: Float, u: Float) {
    val bow = if (u >= 0f) pulseAt(u, 0.1f, 1.0f) else 0f
    val scroll = if (u >= 0f) easeOut(((u - 0.35f) / 0.45f).coerceIn(0f, 1f)) else 0f
    oval(c, 0f, -2f, 40f, 9f, alphaColor(SHADOW, 0.24f), 0f, 0f)
    c.save()
    c.rotate(-bow * 24f, 0f, -4f)
    // 弯曲芽杆
    pathA.reset()
    pathA.moveTo(0f, -6f)
    pathA.cubicTo(-24f, -40f, 24f, -66f, 0f, -96f)
    strokePath(c, pathA, 0xFFE8D9A0.toInt(), 14f)
    // 豆瓣
    oval(c, -8f, -110f, 23f, 18f, 0xFFE8D9A0.toInt())
    oval(c, 12f, -106f, 18f, 14f, 0xFFF2E6BC.toInt(), 0.12f, 0.2f)
    face(c, -112f, 11f, 4.4f, 2)
    c.restore()
    if (scroll > 0.02f) {
        val w = 68f * scroll
        c.save()
        c.translate(36f, -42f)
        c.rotate(-8f)
        roundRect(c, -w / 2f, -20f, w / 2f, 20f, 4f, 0xFFF8F0D8.toInt(), 0.18f)
        lineSeg(c, -w / 2f + 6f, -8f, w / 2f - 6f, -8f, alphaColor(WOOD_DARK, 0.45f), 2.2f)
        lineSeg(c, -w / 2f + 6f, 2f, w / 2f - 6f, 2f, alphaColor(WOOD_DARK, 0.45f), 2.2f)
        lineSeg(c, -w / 2f + 6f, 12f, w / 2f - 6f, 12f, alphaColor(WOOD_DARK, 0.45f), 2.2f)
        c.restore()
    }
}

private fun drawCarrotVeg(c: Canvas, t: Float, u: Float) {
    val flag = if (u >= 0f) easeOut(((u - 0.1f) / 0.45f).coerceIn(0f, 1f)) else 0f
    oval(c, 0f, -2f, 36f, 9f, alphaColor(SHADOW, 0.24f), 0f, 0f)
    // 羽状叶簇
    for (lf in CARROT_LEAVES) {
        c.save()
        c.rotate(lf.second + sin(t * 1.6f + lf.first) * 3f, 0f, -104f)
        oval(c, lf.first, -128f, 8f, 26f, if (lf.second == 0f) LEAF else LEAF_DARK, 0.14f, 0.18f)
        c.restore()
    }
    // 倒锥身体
    pathA.reset()
    pathA.moveTo(-30f, -100f)
    pathA.quadTo(-32f, -62f, -4f, -4f)
    pathA.quadTo(0f, 2f, 4f, -4f)
    pathA.quadTo(32f, -62f, 30f, -100f)
    pathA.quadTo(0f, -112f, -30f, -100f)
    pathA.close()
    fillPath(c, pathA, 0xFFDD8A3A.toInt(), 0.24f)
    lineSeg(c, -20f, -76f, 20f, -76f, alphaColor(INK, 0.18f), 3f)
    lineSeg(c, -14f, -54f, 14f, -54f, alphaColor(INK, 0.18f), 3f)
    face(c, -84f, 13f, 4.8f, 2)
    // 令旗
    if (flag > 0.02f) {
        val fx = 46f
        val top = -42f - 70f * flag
        lineSeg(c, fx, 4f, fx, top, WOOD_DARK, 5f)
        val wave = sin(t * 5f) * 5f
        poly(c, floatArrayOf(fx, top + 2f, fx + 44f, top + 18f + wave, fx, top + 36f), RED, 0.16f, 0.2f)
        dot(c, fx, top - 2f, 5f, GOLD)
    }
}

private fun drawScallionVeg(c: Canvas, t: Float, i: Int, spear: Float) {
    oval(c, 0f, -2f, 22f, 7f, alphaColor(SHADOW, 0.24f), 0f, 0f)
    // 葱白
    roundRect(c, -12f, -52f, 12f, -4f, 8f, 0xFFF6F0E0.toInt(), 0.2f)
    // 绿叶三片
    val sway = sin(t * 1.8f + i * 0.7f) * 5f
    for (j in 0 until 3) {
        val ang = (j - 1) * 14f + sway
        c.save()
        c.rotate(ang, 0f, -52f)
        roundRect(
            c, -5f, -120f - (if (j == 1) 8f else 0f), 5f, -48f, 5f,
            if (j == 1) 0xFF6A9B5A.toInt() else 0xFF5C8B4E.toInt(), 0.14f, 0.18f
        )
        c.restore()
    }
    face(c, -36f, 7f, 3.2f, 2, blush = false)
    // 银杆枪
    if (spear > 0.02f) {
        c.save()
        c.translate(18f, -14f)
        c.rotate(8f)
        val len = 112f * spear
        lineSeg(c, 0f, 0f, 0f, -len, 0xFFE6E1D4.toInt(), 6f)
        lineSeg(c, 0f, 0f, 0f, -len, alphaColor(INK, 0.22f), 1.6f)
        poly(c, floatArrayOf(-8f, -len + 2f, 8f, -len + 2f, 0f, -len - 24f), 0xFFD9D4C6.toInt(), 0.16f, 0.24f)
        poly(c, floatArrayOf(-9f, -len + 4f, 9f, -len + 4f, 0f, -len + 20f), RED, 0f, 0f)
        c.restore()
    }
}

private fun drawChivesVeg(c: Canvas, t: Float, i: Int, blade: Float) {
    oval(c, 0f, -2f, 24f, 7f, alphaColor(SHADOW, 0.24f), 0f, 0f)
    roundRect(c, -18f, -24f, 18f, -4f, 7f, 0xFFF2ECD8.toInt(), 0.2f)
    // 五片长叶
    val sway = sin(t * 1.7f + i * 0.5f) * 4f
    for (j in 0 until 5) {
        val ang = (j - 2) * 12f + sway
        c.save()
        c.rotate(ang, 0f, -24f)
        roundRect(
            c, -4.5f, -114f - (if (j == 2) 10f else 0f), 4.5f, -20f, 4.5f,
            if (j % 2 == 0) 0xFF4F7F45.toInt() else 0xFF5E9150.toInt(), 0.12f, 0.16f
        )
        c.restore()
    }
    face(c, -30f, 9f, 3.2f, 2, blush = false)
    // 双刃
    if (blade > 0.02f) {
        c.save()
        c.translate(16f, -18f)
        c.rotate(6f)
        val len = 98f * blade
        for (s in 0 until 2) {
            val dir = if (s == 0) -1f else 1f
            poly(
                c,
                floatArrayOf(0f, 0f, dir * 22f, -len + 8f, dir * 8f, -len, 0f, -len + 2f),
                if (s == 0) 0xFFE8C762.toInt() else 0xFFD9B24A.toInt(), 0.16f, 0.24f
            )
            lineSeg(c, 0f, -4f, dir * 10f, -len + 6f, alphaColor(CREAM, 0.65f), 2.5f)
        }
        c.restore()
    }
}

private fun drawChiliVeg(c: Canvas, t: Float) {
    oval(c, 0f, -2f, 26f, 8f, alphaColor(SHADOW, 0.24f), 0f, 0f)
    pathA.reset()
    pathA.moveTo(-4f, -8f)
    pathA.cubicTo(24f, -26f, 26f, -66f, 6f, -96f)
    pathA.cubicTo(-10f, -74f, -18f, -40f, -18f, -10f)
    pathA.close()
    fillPath(c, pathA, 0xFFCC4030.toInt(), 0.22f)
    pathA.reset()
    pathA.moveTo(-8f, -24f)
    pathA.quadTo(-10f, -52f, 0f, -74f)
    strokePath(c, pathA, alphaColor(0xFFFFE1D6.toInt(), 0.55f), 4f)
    oval(c, 0f, -102f, 14f, 9f, 0xFF6E964C.toInt(), 0.16f, 0.2f)
    pathA.reset()
    pathA.moveTo(0f, -104f)
    pathA.quadTo(12f, -116f, 4f, -124f)
    strokePath(c, pathA, 0xFF6E964C.toInt(), 5f)
    face(c, -72f, 10f, 3.8f, 2, blush = false)
}

private fun drawEggplantVeg(c: Canvas, t: Float) {
    oval(c, 0f, -2f, 36f, 9f, alphaColor(SHADOW, 0.24f), 0f, 0f)
    oval(c, 0f, -62f, 42f, 60f, 0xFF6B4A7A.toInt())
    oval(c, -14f, -78f, 8f, 22f, alphaColor(0xFFB79BC6.toInt(), 0.45f), 0f, 0f)
    poly(
        c,
        floatArrayOf(-24f, -112f, -10f, -122f, 0f, -112f, 10f, -122f, 24f, -112f, 12f, -100f, -12f, -100f),
        0xFF5F8A4F.toInt(), 0.16f, 0.2f
    )
    pathA.reset()
    pathA.moveTo(0f, -118f)
    pathA.quadTo(14f, -134f, 6f, -142f)
    strokePath(c, pathA, 0xFF5F8A4F.toInt(), 5f)
    face(c, -64f, 14f, 4.6f, 2)
}

private fun drawGarlicVeg(c: Canvas, t: Float, u: Float) {
    val split = if (u >= 0f) easeOut(((u - 0.1f) / 0.55f).coerceIn(0f, 1f)) else 0f
    oval(c, 0f, -2f, 44f, 10f, alphaColor(SHADOW, 0.24f), 0f, 0f)
    // 顶芽
    oval(c, 0f, -108f, 9f, 24f, 0xFFD9CFAE.toInt(), 0.14f, 0.2f)
    // 左右蒜瓣（裂开时外移并旋转）
    c.save()
    c.rotate(-10f * split, -18f, -40f)
    c.translate(-26f * split, 0f)
    oval(c, -18f, -52f, 24f, 44f, 0xFFEDE4CC.toInt())
    c.restore()
    c.save()
    c.rotate(10f * split, 18f, -40f)
    c.translate(26f * split, 0f)
    oval(c, 18f, -52f, 24f, 44f, 0xFFEDE4CC.toInt())
    c.restore()
    // 中瓣
    oval(c, 0f, -56f, 27f, 46f, 0xFFF5EED8.toInt())
    lineSeg(c, 0f, -94f, 0f, -20f, alphaColor(0xFFB8A57D.toInt(), 0.45f * (1f - split)), 2.5f)
    face(c, -66f, 11f, 4.4f, 2)
}

private fun drawCucumberVeg(c: Canvas, t: Float) {
    oval(c, 0f, -2f, 30f, 8f, alphaColor(SHADOW, 0.24f), 0f, 0f)
    pathA.reset()
    pathA.moveTo(-6f, -112f)
    pathA.cubicTo(30f, -92f, 30f, -36f, -10f, -8f)
    pathA.cubicTo(-34f, -34f, -36f, -88f, -6f, -112f)
    pathA.close()
    fillPath(c, pathA, 0xFF5A9B5A.toInt(), 0.22f)
    for (i in 0 until 8) {
        dot(c, -16f + (i % 3) * 12f, -90f + (i / 3) * 24f, 2.2f, alphaColor(0xFF2F5F33.toInt(), 0.6f))
    }
    oval(c, -6f, -114f, 10f, 6f, 0xFF4F7F45.toInt(), 0.12f, 0.18f)
    face(c, -64f, 11f, 4.2f, 2)
}

/** 命中瞬间的放射纸屑。 */
private fun drawHitBurst(c: Canvas, cx: Float, cy: Float, u: Float, color: Int) {
    val p = (u / 0.9f).coerceIn(0f, 1f)
    if (u < 0f || p >= 1f) return
    for (i in 0 until 6) {
        val ang = i * 60f + 20f
        val r = 26f + easeOut(p) * 58f
        val px = cx + cos(radians(ang)) * r
        val py = cy + sin(radians(ang)) * r * 0.8f
        fillP.color = alphaColor(color, (1f - p) * 0.95f)
        c.save()
        c.translate(px, py)
        c.rotate(ang + p * 80f)
        c.drawRect(-8f, -5f, 8f, 5f, fillP)
        c.restore()
    }
}

/** 彩纸屑飘落。 */
private fun drawConfetti(c: Canvas, t: Float, start: Float, active: Boolean) {
    if (!active) return
    val elapsed = (t - start).coerceAtLeast(0f)
    for (i in 0 until 12) {
        val x0 = 90f + i * 122f + (i % 3) * 18f
        val speed = 70f + (i % 4) * 18f
        val y = -40f + ((elapsed * speed + i * 53f) % 1000f)
        val rot = (elapsed * (90f + i * 12f) + i * 40f) % 360f
        c.save()
        c.translate(x0 + sin(elapsed * 1.3f + i) * 26f, y)
        c.rotate(rot)
        fillP.color = alphaColor(CONFETTI_COLORS[i % CONFETTI_COLORS.size], 0.9f)
        c.drawRect(-9f, -5f, 9f, 5f, fillP)
        c.restore()
    }
}
