package com.workbuddy.mitvlearn

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface

/**
 * 英语扩展单词（形状 / 家人 / 身体 / 食物 / 交通工具 / 学习用品 / 家居 / 自然 / 玩具）的矢量图标库。
 *
 * 坐标系：以 (0, 0) 为中心，范围约 -100..100；调用方负责 translate / scale。
 * 图标全部由基础几何图形（圆、椭圆、圆角矩形、路径）自绘，风格与水果 / 动物一致。
 */
internal object WordGlyphs {

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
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
    private val path2 = Path()
    private val rect = RectF()
    private val oval = RectF()

    private const val INK = 0xFF3A3340.toInt()
    private const val SKIN = 0xFFF8D5B8.toInt()
    private const val SKIN_LINE = 0xFFD9A47F.toInt()
    private const val SKIN_DARK = 0xFFE8B18A.toInt()
    private const val WHITE = 0xFFFFFDF7.toInt()
    private const val CREAM = 0xFFFBE9C8.toInt()
    private const val WOOD = 0xFFC58B55.toInt()
    private const val WOOD_D = 0xFF9A6436.toInt()
    private const val BLUE = 0xFF5AA9E6.toInt()
    private const val BLUE_D = 0xFF3E86C4.toInt()
    private const val BLUE_L = 0xFFBFE6FF.toInt()
    private const val RED = 0xFFE8574D.toInt()
    private const val RED_D = 0xFFC23E37.toInt()
    private const val YELLOW = 0xFFF8C63C.toInt()
    private const val YELLOW_D = 0xFFDDA31F.toInt()
    private const val YELLOW_L = 0xFFFFE08C.toInt()
    private const val GREEN = 0xFF5CBB69.toInt()
    private const val GREEN_D = 0xFF3F9850.toInt()
    private const val GREEN_L = 0xFF8AD892.toInt()
    private const val PINK = 0xFFF58CAB.toInt()
    private const val PINK_D = 0xFFD96A8B.toInt()
    private const val PINK_L = 0xFFFFC7D9.toInt()
    private const val ORANGE = 0xFFF59A3C.toInt()
    private const val ORANGE_D = 0xFFD97A1F.toInt()
    private const val GREY = 0xFFB8C0CC.toInt()
    private const val GREY_D = 0xFF8C95A3.toInt()
    private const val DARK = 0xFF454C5A.toInt()

    // ---------------- 基础绘制原语 ----------------

    private fun circle(c: Canvas, x: Float, y: Float, r: Float, color: Int) {
        fill.color = color
        c.drawCircle(x, y, r, fill)
    }

    private fun oval(c: Canvas, l: Float, t: Float, r: Float, b: Float, color: Int) {
        fill.color = color
        oval.set(l, t, r, b)
        c.drawOval(oval, fill)
    }

    private fun round(c: Canvas, l: Float, t: Float, r: Float, b: Float, rad: Float, color: Int) {
        fill.color = color
        rect.set(l, t, r, b)
        c.drawRoundRect(rect, rad, rad, fill)
    }

    private fun line(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, color: Int, w: Float) {
        stroke.color = color
        stroke.strokeWidth = w
        c.drawLine(x1, y1, x2, y2, stroke)
    }

    private fun strokeOval(c: Canvas, l: Float, t: Float, r: Float, b: Float, color: Int, w: Float) {
        stroke.color = color
        stroke.strokeWidth = w
        oval.set(l, t, r, b)
        c.drawOval(oval, stroke)
    }

    private fun strokeRound(c: Canvas, l: Float, t: Float, r: Float, b: Float, rad: Float, color: Int, w: Float) {
        stroke.color = color
        stroke.strokeWidth = w
        rect.set(l, t, r, b)
        c.drawRoundRect(rect, rad, rad, stroke)
    }

    private fun strokeCircle(c: Canvas, x: Float, y: Float, r: Float, color: Int, w: Float) {
        stroke.color = color
        stroke.strokeWidth = w
        c.drawCircle(x, y, r, stroke)
    }

    /** 圆润的卡通笑脸：默认位置适配中心在 (cx, cy) 的圆脸。 */
    private fun face(
        c: Canvas,
        cx: Float = 0f,
        cy: Float = 0f,
        eyeDx: Float = 22f,
        eyeY: Float = -6f,
        eyeR: Float = 5.6f,
        smileW: Float = 20f,
        smileY: Float = 16f,
        lineColor: Int = INK,
        react: Float = 0f
    ) {
        if (react > 0.6f) {
            stroke.color = lineColor
            stroke.strokeWidth = 4.6f
            oval.set(cx - eyeDx - 8f, cy + eyeY - 5f, cx - eyeDx + 8f, cy + eyeY + 6f)
            c.drawArc(oval, 200f, 140f, false, stroke)
            oval.set(cx + eyeDx - 8f, cy + eyeY - 5f, cx + eyeDx + 8f, cy + eyeY + 6f)
            c.drawArc(oval, 200f, 140f, false, stroke)
        } else {
            for (s in intArrayOf(-1, 1)) {
                circle(c, cx + s * eyeDx, cy + eyeY, eyeR, lineColor)
                circle(c, cx + s * eyeDx - eyeR * 0.3f, cy + eyeY - eyeR * 0.35f, eyeR * 0.32f, 0xCCFFFFFF.toInt())
            }
        }
        stroke.color = lineColor
        stroke.strokeWidth = 5f
        oval.set(cx - smileW, cy + smileY - smileW * 0.85f, cx + smileW, cy + smileY + smileW * 0.85f)
        c.drawArc(oval, 24f, 132f, false, stroke)
        // 腮红
        oval(c, cx - eyeDx - 16f, cy + eyeY + 8f, cx - eyeDx - 4f, cy + eyeY + 16f, 0x55FF8F80)
        oval(c, cx + eyeDx + 4f, cy + eyeY + 8f, cx + eyeDx + 16f, cy + eyeY + 16f, 0x55FF8F80)
    }

    private fun starPath(cx: Float, cy: Float, outer: Float, inner: Float, points: Int = 5, startDeg: Float = -90f) {
        path.reset()
        val total = points * 2
        for (i in 0 until total) {
            val rr = if (i % 2 == 0) outer else inner
            val a = Math.toRadians((startDeg + i * 180.0 / points))
            val x = cx + (Math.cos(a) * rr).toFloat()
            val y = cy + (Math.sin(a) * rr).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
    }

    /** 小水滴（雨滴）。 */
    private fun drop(c: Canvas, x: Float, y: Float, r: Float, color: Int) {
        circle(c, x, y, r, color)
        path.reset()
        path.moveTo(x, y - r * 2.4f)
        path.lineTo(x - r * 0.92f, y - r * 0.15f)
        path.lineTo(x + r * 0.92f, y - r * 0.15f)
        path.close()
        fill.color = color
        c.drawPath(path, fill)
    }

    private fun heartPath(cx: Float, cy: Float, s: Float) {
        path.reset()
        path.moveTo(cx, cy + s * 0.72f)
        path.cubicTo(cx - s * 1.02f, cy + s * 0.02f, cx - s * 0.78f, cy - s * 0.86f, cx, cy - s * 0.36f)
        path.cubicTo(cx + s * 0.78f, cy - s * 0.86f, cx + s * 1.02f, cy + s * 0.02f, cx, cy + s * 0.72f)
        path.close()
    }

    // ---------------- 总入口 ----------------

    fun draw(c: Canvas, art: WordArt, t: Float, react: Float) {
        when (art) {
            // 形状
            WordArt.CIRCLE -> drawCircleShape(c, react)
            WordArt.SQUARE -> drawSquareShape(c, react)
            WordArt.TRIANGLE -> drawTriangleShape(c, react)
            WordArt.STAR -> drawStarShape(c, react)
            WordArt.HEART -> drawHeartShape(c, react)
            // 家人
            WordArt.MOM -> person(c, 0f, 4f, 1f, 0xFF6B4226.toInt(), PINK, 0)
            WordArt.DAD -> person(c, 0f, 4f, 1f, 0xFF3F2D23.toInt(), 0xFF4C8FE8.toInt(), 1)
            WordArt.BROTHER -> person(c, 0f, 12f, 0.9f, 0xFF7A4E2A.toInt(), GREEN, 2)
            WordArt.SISTER -> person(c, 0f, 12f, 0.9f, 0xFF8A5A2E.toInt(), 0xFFFFB04D.toInt(), 3)
            WordArt.BABY -> person(c, 0f, 14f, 0.84f, 0xFFB08050.toInt(), 0xFFFFD966.toInt(), 4)
            WordArt.GRANDMA -> person(c, 0f, 4f, 1f, 0xFFC9CCD6.toInt(), 0xFF9B78DF.toInt(), 5, glasses = true)
            WordArt.GRANDPA -> person(c, 0f, 4f, 1f, 0xFFC9CCD6.toInt(), 0xFF8C6A4A.toInt(), 1, glasses = true, mustache = true)
            // 身体
            WordArt.EYE -> drawEyeGlyph(c)
            WordArt.EAR -> drawEarGlyph(c)
            WordArt.NOSE -> drawNoseGlyph(c)
            WordArt.MOUTH -> drawMouthGlyph(c)
            WordArt.HAND -> drawHandGlyph(c)
            WordArt.FOOT -> drawFootGlyph(c)
            // 食物
            WordArt.BREAD -> drawBread(c)
            WordArt.EGG -> drawEgg(c)
            WordArt.MILK -> drawMilk(c)
            WordArt.WATER -> drawWater(c)
            WordArt.RICE -> drawRice(c)
            WordArt.CAKE -> drawCake(c, t)
            WordArt.COOKIE -> drawCookie(c)
            WordArt.CANDY -> drawCandy(c)
            WordArt.ICE_CREAM -> drawIceCream(c)
            WordArt.JUICE -> drawJuice(c)
            // 交通工具
            WordArt.CAR -> drawCar(c)
            WordArt.BUS -> drawBus(c)
            WordArt.BIKE -> drawBike(c)
            WordArt.TRAIN -> drawTrain(c, t)
            WordArt.PLANE -> drawPlane(c, t)
            WordArt.BOAT -> drawBoat(c, t)
            // 学习用品
            WordArt.BOOK -> drawBook(c)
            WordArt.PEN -> drawPen(c)
            WordArt.PENCIL -> drawPencil(c)
            WordArt.BAG -> drawBag(c)
            WordArt.RULER -> drawRuler(c)
            WordArt.CRAYON -> drawCrayon(c)
            // 家居
            WordArt.CUP -> drawCup(c, t)
            WordArt.SPOON -> drawSpoon(c)
            WordArt.BED -> drawBed(c)
            WordArt.DOOR -> drawDoor(c)
            WordArt.CLOCK -> drawClock(c)
            // 自然
            WordArt.SUN -> drawSunGlyph(c, t, react)
            WordArt.MOON -> drawMoon(c, t, react)
            WordArt.CLOUD -> drawCloudGlyph(c, react)
            WordArt.RAIN -> drawRainGlyph(c, t)
            WordArt.SNOW -> drawSnowGlyph(c)
            WordArt.TREE -> drawTreeGlyph(c)
            WordArt.FLOWER -> drawFlowerGlyph(c)
            // 玩具
            WordArt.BALL -> drawBall(c)
            WordArt.KITE -> drawKite(c, t)
            WordArt.BALLOON -> drawBalloonGlyph(c, t)
            WordArt.DOLL -> drawDoll(c)
            WordArt.ROBOT -> drawRobot(c, t)
            else -> {}
        }
    }

    // ================= 形状 =================

    private fun drawCircleShape(c: Canvas, react: Float) {
        circle(c, 0f, 0f, 80f, 0xFF4C9FD8.toInt())
        circle(c, 0f, 0f, 73f, 0xFF7FC8F5.toInt())
        oval(c, -46f, -52f, -14f, -26f, 0x88FFFFFF.toInt())
        face(c, 0f, 4f, react = react)
    }

    private fun drawSquareShape(c: Canvas, react: Float) {
        round(c, -74f, -74f, 74f, 74f, 22f, 0xFFD45F44.toInt())
        round(c, -68f, -68f, 68f, 68f, 18f, 0xFFF58B6E.toInt())
        oval(c, -46f, -54f, -18f, -30f, 0x66FFFFFF)
        face(c, 0f, 4f, react = react)
    }

    private fun drawTriangleShape(c: Canvas, react: Float) {
        path.reset()
        path.moveTo(0f, -86f)
        path.lineTo(88f, 68f)
        path.lineTo(-88f, 68f)
        path.close()
        stroke.color = 0xFF2F8740.toInt()
        stroke.strokeWidth = 12f
        c.drawPath(path, stroke)
        fill.color = 0xFF6DCB76.toInt()
        c.drawPath(path, fill)
        oval(c, -34f, -34f, -10f, -10f, 0x55FFFFFF)
        face(c, 0f, 22f, eyeDx = 20f, eyeY = -2f, smileW = 18f, smileY = 16f, react = react)
    }

    private fun drawStarShape(c: Canvas, react: Float) {
        starPath(0f, 2f, 90f, 44f)
        stroke.color = 0xFFE0A72C.toInt()
        stroke.strokeWidth = 10f
        c.drawPath(path, stroke)
        fill.color = 0xFFFFD257.toInt()
        c.drawPath(path, fill)
        oval(c, -26f, -33f, -8f, -15f, 0x77FFFFFF)
        face(c, 0f, 8f, eyeDx = 19f, eyeY = -2f, eyeR = 5.2f, smileW = 16f, smileY = 14f, react = react)
    }

    private fun drawHeartShape(c: Canvas, react: Float) {
        heartPath(0f, 2f, 88f)
        stroke.color = 0xFFC43A4A.toInt()
        stroke.strokeWidth = 10f
        c.drawPath(path, stroke)
        fill.color = 0xFFFF6F79.toInt()
        c.drawPath(path, fill)
        oval(c, -52f, -44f, -26f, -22f, 0x66FFFFFF)
        face(c, 0f, 4f, eyeDx = 20f, eyeY = -2f, eyeR = 5.2f, smileW = 16f, smileY = 13f, lineColor = 0xFF7A2430.toInt(), react = react)
    }

    // ================= 家人（通用小人） =================

    /**
     * style: 0 妈妈（长发）1 爸爸/爷爷（短发）2 哥哥（短发+刘海）3 姐姐（双辫）
     * 4 宝宝（头顶小卷毛）5 奶奶（发髻+眼镜）
     */
    private fun person(
        c: Canvas, cx: Float, cy: Float, s: Float, hair: Int, top: Int, style: Int,
        glasses: Boolean = false, mustache: Boolean = false
    ) {
        c.save()
        c.translate(cx, cy)
        c.scale(s, s)

        // 后发
        when (style) {
            0, 5 -> round(c, -42f, -74f, 42f, 34f, 30f, hair)
            3 -> {
                circle(c, -48f, -26f, 19f, hair)
                circle(c, 48f, -26f, 19f, hair)
                circle(c, -58f, -18f, 8f, PINK)
                circle(c, 58f, -18f, 8f, PINK)
            }
            1, 2, 4 -> {}
        }
        if (style == 5) circle(c, 0f, -84f, 16f, hair)

        // 身体（肩膀）
        round(c, -42f, 2f, 42f, 86f, 26f, top)
        // 领口与纽扣
        oval(c, -15f, -2f, 15f, 16f, 0x44FFFFFF)
        circle(c, 0f, 34f, 4.5f, 0x55FFFFFF)
        circle(c, 0f, 52f, 4.5f, 0x55FFFFFF)
        // 脖子
        round(c, -8f, -16f, 8f, 8f, 6f, SKIN)
        // 头
        oval(c, -34f, -78f, 34f, -10f, SKIN)
        // 耳朵
        circle(c, -33f, -40f, 7f, SKIN)
        circle(c, 33f, -40f, 7f, SKIN)

        // 前发
        path.reset()
        path.moveTo(-34f, -44f)
        path.cubicTo(-36f, -86f, 36f, -86f, 34f, -44f)
        when (style) {
            0 -> {
                path.cubicTo(28f, -62f, 10f, -66f, 0f, -56f)
                path.cubicTo(-12f, -66f, -28f, -60f, -34f, -44f)
            }
            2 -> {
                path.cubicTo(26f, -60f, 12f, -54f, 2f, -64f)
                path.cubicTo(-8f, -54f, -26f, -54f, -34f, -44f)
            }
            3 -> {
                path.cubicTo(30f, -60f, 14f, -66f, 0f, -58f)
                path.cubicTo(-14f, -66f, -30f, -60f, -34f, -44f)
            }
            4 -> {
                path.cubicTo(24f, -64f, 8f, -68f, 0f, -60f)
                path.cubicTo(-10f, -68f, -26f, -62f, -34f, -44f)
            }
            else -> path.cubicTo(20f, -56f, -20f, -56f, -34f, -44f)
        }
        path.close()
        fill.color = hair
        c.drawPath(path, fill)
        if (style == 4) {
            // 宝宝头顶小卷毛
            stroke.color = hair
            stroke.strokeWidth = 5f
            path.reset()
            path.moveTo(0f, -82f)
            path.quadTo(8f, -96f, -2f, -98f)
            c.drawPath(path, stroke)
        }
        // 头发高光
        stroke.color = 0x55FFFFFF
        stroke.strokeWidth = 4f
        path.reset()
        path.moveTo(-18f, -70f)
        path.quadTo(-2f, -78f, 16f, -70f)
        c.drawPath(path, stroke)

        // 五官
        face(
            c, 0f, -42f, eyeDx = 12.5f, eyeY = -3f, eyeR = 3.9f,
            smileW = 10f, smileY = 10f, lineColor = INK
        )
        if (glasses) {
            strokeCircle(c, -12.5f, -45f, 10f, 0xFF5A4A42.toInt(), 2.6f)
            strokeCircle(c, 12.5f, -45f, 10f, 0xFF5A4A42.toInt(), 2.6f)
            line(c, -2.5f, -45f, 2.5f, -45f, 0xFF5A4A42.toInt(), 2.4f)
        }
        if (mustache) {
            oval(c, -15f, -31f, -1f, -23f, 0xFFDDE0E6.toInt())
            oval(c, 1f, -31f, 15f, -23f, 0xFFDDE0E6.toInt())
        }
        c.restore()
    }

    // ================= 身体 =================

    private fun drawEyeGlyph(c: Canvas) {
        // 眼白
        path.reset()
        path.moveTo(-92f, 4f)
        path.cubicTo(-52f, -56f, 52f, -56f, 92f, 4f)
        path.cubicTo(52f, 60f, -52f, 60f, -92f, 4f)
        path.close()
        fill.color = 0xFFFFFFFF.toInt()
        c.drawPath(path, fill)
        stroke.color = 0xFF5B4034.toInt()
        stroke.strokeWidth = 7f
        c.drawPath(path, stroke)
        // 虹膜、瞳孔、高光
        circle(c, 2f, 2f, 36f, 0xFF8A5A32.toInt())
        circle(c, 2f, 2f, 30f, 0xFFB47A45.toInt())
        circle(c, 2f, 2f, 19f, 0xFF2A211C.toInt())
        circle(c, -10f, -10f, 10f, 0xE6FFFFFF.toInt())
        circle(c, 16f, 16f, 5f, 0x99FFFFFF.toInt())
        // 睫毛
        for (i in 0 until 4) {
            val x = -52f + i * 31f
            line(c, x, -34f + i * 6f, x - 10f, -50f + i * 7f, 0xFF5B4034.toInt(), 6f)
        }
    }

    private fun drawEarGlyph(c: Canvas) {
        path.reset()
        path.moveTo(4f, -86f)
        path.cubicTo(62f, -96f, 90f, -40f, 74f, 6f)
        path.cubicTo(60f, 44f, 30f, 62f, -8f, 86f)
        path.cubicTo(-42f, 104f, -88f, 78f, -80f, 24f)
        path.cubicTo(-74f, -22f, -44f, -76f, 4f, -86f)
        path.close()
        fill.color = SKIN
        c.drawPath(path, fill)
        stroke.color = SKIN_LINE
        stroke.strokeWidth = 6f
        c.drawPath(path, stroke)
        // 耳廓内线
        stroke.color = SKIN_DARK
        stroke.strokeWidth = 6.5f
        path.reset()
        path.moveTo(12f, -50f)
        path.cubicTo(44f, -40f, 46f, 2f, 20f, 26f)
        path.cubicTo(4f, 42f, -16f, 48f, -30f, 40f)
        c.drawPath(path, stroke)
        path.reset()
        path.moveTo(44f, -8f)
        path.cubicTo(42f, 16f, 26f, 46f, 4f, 58f)
        c.drawPath(path, stroke)
        // 高光
        oval(c, -58f, -40f, -36f, 22f, 0x55FFFFFF)
    }

    private fun drawNoseGlyph(c: Canvas) {
        path.reset()
        path.moveTo(-16f, -80f)
        path.cubicTo(16f, -86f, 32f, -40f, 32f, -8f)
        path.cubicTo(54f, 12f, 66f, 38f, 52f, 60f)
        path.cubicTo(38f, 80f, 0f, 86f, -18f, 78f)
        path.cubicTo(-48f, 68f, -58f, 36f, -36f, 14f)
        path.cubicTo(-24f, -4f, -24f, -30f, -16f, -80f)
        path.close()
        fill.color = SKIN
        c.drawPath(path, fill)
        stroke.color = SKIN_LINE
        stroke.strokeWidth = 6f
        c.drawPath(path, stroke)
        oval(c, -6f, -60f, 10f, -22f, 0x88FFFFFF.toInt())
        oval(c, -30f, 46f, -10f, 62f, 0xFFA9734F.toInt())
        oval(c, 12f, 46f, 32f, 62f, 0xFFA9734F.toInt())
        // 小鼻尖高光
        circle(c, 30f, 34f, 7f, 0x66FFFFFF)
    }

    private fun drawMouthGlyph(c: Canvas) {
        // 嘴唇外轮廓
        path.reset()
        path.moveTo(-86f, 0f)
        path.cubicTo(-58f, -52f, -20f, -34f, 0f, -24f)
        path.cubicTo(20f, -34f, 58f, -52f, 86f, 0f)
        path.cubicTo(58f, 64f, -58f, 64f, -86f, 0f)
        path.close()
        fill.color = 0xFFE85C64.toInt()
        c.drawPath(path, fill)
        stroke.color = 0xFFC6444D.toInt()
        stroke.strokeWidth = 6f
        c.drawPath(path, stroke)
        // 口腔
        oval(c, -54f, -8f, 54f, 46f, 0xFF7A2A30.toInt())
        // 牙齿
        round(c, -42f, -4f, 42f, 16f, 7f, WHITE)
        // 舌头
        oval(c, -26f, 22f, 26f, 42f, 0xFFF58C9E.toInt())
        // 下唇高光
        oval(c, -22f, 48f, 22f, 56f, 0x66FFFFFF)
    }

    private fun drawHandGlyph(c: Canvas) {
        // 手掌（先深色描边再填肤色）
        round(c, -46f, -6f, 46f, 78f, 28f, SKIN_LINE)
        round(c, -42f, -3f, 42f, 74f, 25f, SKIN)
        // 四根手指
        val fx = floatArrayOf(-31f, -10f, 11f, 31f)
        val fy = floatArrayOf(-68f, -82f, -78f, -64f)
        for (i in 0 until 4) {
            line(c, fx[i], 4f, fx[i], fy[i], SKIN_LINE, 25f)
            circle(c, fx[i], fy[i], 12.5f, SKIN_LINE)
            line(c, fx[i], 6f, fx[i], fy[i], SKIN, 19f)
            circle(c, fx[i], fy[i], 9.5f, SKIN)
        }
        // 大拇指
        line(c, -36f, 34f, -74f, 8f, SKIN_LINE, 26f)
        circle(c, -74f, 8f, 13f, SKIN_LINE)
        line(c, -36f, 34f, -74f, 8f, SKIN, 19f)
        circle(c, -74f, 8f, 9.5f, SKIN)
        // 掌心纹
        stroke.color = 0x66D9A47F
        stroke.strokeWidth = 3.5f
        oval.set(-22f, 16f, 20f, 54f)
        // 高光
        oval(c, -24f, 24f, -6f, 50f, 0x55FFFFFF)
    }

    private fun drawFootGlyph(c: Canvas) {
        // 脚掌
        path.reset()
        path.moveTo(-18f, -34f)
        path.cubicTo(22f, -42f, 46f, -10f, 38f, 30f)
        path.cubicTo(32f, 62f, 12f, 86f, -16f, 82f)
        path.cubicTo(-48f, 76f, -56f, 40f, -44f, 10f)
        path.cubicTo(-38f, -8f, -34f, -28f, -18f, -34f)
        path.close()
        fill.color = SKIN_LINE
        c.drawPath(path, fill)
        path.reset()
        path.moveTo(-18f, -31f)
        path.cubicTo(18f, -38f, 42f, -8f, 34f, 30f)
        path.cubicTo(28f, 58f, 10f, 81f, -16f, 77f)
        path.cubicTo(-44f, 71f, -52f, 38f, -40f, 10f)
        path.cubicTo(-34f, -6f, -31f, -25f, -18f, -31f)
        path.close()
        fill.color = SKIN
        c.drawPath(path, fill)
        // 五个脚趾
        circle(c, 2f, -46f, 16f, SKIN_LINE)
        circle(c, -27f, -54f, 12f, SKIN_LINE)
        circle(c, -47f, -45f, 10.5f, SKIN_LINE)
        circle(c, -60f, -30f, 9f, SKIN_LINE)
        circle(c, -68f, -12f, 8f, SKIN_LINE)
        circle(c, 2f, -46f, 12.5f, SKIN)
        circle(c, -27f, -54f, 9f, SKIN)
        circle(c, -47f, -45f, 7.5f, SKIN)
        circle(c, -60f, -30f, 6.2f, SKIN)
        circle(c, -68f, -12f, 5.4f, SKIN)
        // 脚心高光
        oval(c, -14f, 4f, 10f, 46f, 0x55FFFFFF)
    }

    // ================= 食物 =================

    private fun drawBread(c: Canvas) {
        // 吐司外形
        round(c, -76f, -40f, 76f, 82f, 28f, 0xFFD18F45.toInt())
        circle(c, -40f, -50f, 38f, 0xFFD18F45.toInt())
        circle(c, 40f, -50f, 38f, 0xFFD18F45.toInt())
        // 内瓤
        round(c, -62f, -32f, 62f, 68f, 20f, 0xFFFBE3B0.toInt())
        circle(c, -32f, -38f, 26f, 0xFFFBE3B0.toInt())
        circle(c, 32f, -38f, 26f, 0xFFFBE3B0.toInt())
        // 气孔与高光
        circle(c, -30f, 10f, 5f, 0x55D9A45C)
        circle(c, 34f, 28f, 4f, 0x55D9A45C)
        circle(c, 18f, -16f, 3.5f, 0x55D9A45C)
        oval(c, -48f, 26f, -30f, 48f, 0x55FFFFFF)
        face(c, 0f, 12f, eyeDx = 20f, eyeY = -4f, eyeR = 5f, smileW = 17f, smileY = 13f)
    }

    private fun drawEgg(c: Canvas) {
        oval(c, -84f, -60f, 84f, 64f, 0xFFE6D9C2.toInt())
        oval(c, -80f, -56f, 80f, 60f, WHITE)
        // 不规则蛋白边
        circle(c, 50f, 14f, 30f, WHITE)
        circle(c, -58f, 20f, 22f, WHITE)
        // 蛋黄
        circle(c, 6f, 0f, 36f, 0xFFE9A91F.toInt())
        circle(c, 6f, 0f, 32f, 0xFFFFC83D.toInt())
        oval(c, -12f, -22f, 6f, -8f, 0xAAFFFFFF.toInt())
        circle(c, -4f, -14f, 4f, 0xCCFFFFFF.toInt())
    }

    private fun drawMilk(c: Canvas) {
        // 屋顶
        path.reset()
        path.moveTo(-48f, -18f)
        path.lineTo(0f, -84f)
        path.lineTo(48f, -18f)
        path.close()
        fill.color = 0xFFE3F1FF.toInt()
        c.drawPath(path, fill)
        stroke.color = BLUE_D
        stroke.strokeWidth = 5f
        c.drawPath(path, stroke)
        // 盒身
        round(c, -48f, -20f, 48f, 84f, 8f, WHITE)
        strokeRound(c, -48f, -20f, 48f, 84f, 8f, BLUE_D, 5f)
        // 蓝色标签
        round(c, -36f, 18f, 36f, 62f, 10f, 0xFF6FB7F0.toInt())
        textPaint.textSize = 24f
        textPaint.color = 0xFFFFFFFF.toInt()
        c.drawText("MILK", 0f, 47f, textPaint)
        // 高光与顶部小盖
        oval(c, -40f, -6f, -30f, 34f, 0x66FFFFFF)
        round(c, -10f, -78f, 10f, -64f, 4f, BLUE)
    }

    private fun drawWater(c: Canvas) {
        // 玻璃杯
        path.reset()
        path.moveTo(-60f, -66f)
        path.lineTo(60f, -66f)
        path.lineTo(46f, 76f)
        path.lineTo(-46f, 76f)
        path.close()
        fill.color = 0x33BFE8FF.toInt()
        c.drawPath(path, fill)
        stroke.color = 0xFF7FBFE0.toInt()
        stroke.strokeWidth = 6f
        c.drawPath(path, stroke)
        // 水
        path.reset()
        path.moveTo(-52f, -12f)
        path.quadTo(-28f, -24f, -6f, -12f)
        path.quadTo(18f, 0f, 40f, -12f)
        path.lineTo(52f, -12f)
        path.lineTo(41f, 68f)
        path.lineTo(-41f, 68f)
        path.close()
        fill.color = 0xFF6EC6F5.toInt()
        c.drawPath(path, fill)
        oval(c, 18f, 6f, 28f, 16f, 0x99FFFFFF.toInt())
        circle(c, -26f, 32f, 5f, 0x88FFFFFF.toInt())
        // 玻璃高光
        line(c, -38f, -48f, -30f, 40f, 0x88FFFFFF.toInt(), 6f)
    }

    private fun drawRice(c: Canvas) {
        // 碗脚
        round(c, -26f, 62f, 26f, 82f, 8f, 0xFF3E86C4.toInt())
        // 米饭堆
        circle(c, -32f, -14f, 30f, 0xFFE6DCC6.toInt())
        circle(c, 0f, -26f, 34f, 0xFFE6DCC6.toInt())
        circle(c, 34f, -14f, 30f, 0xFFE6DCC6.toInt())
        circle(c, -32f, -16f, 27f, WHITE)
        circle(c, 0f, -28f, 31f, WHITE)
        circle(c, 34f, -16f, 27f, WHITE)
        circle(c, -12f, -40f, 6f, 0xFFEFE8D8.toInt())
        circle(c, 20f, -32f, 5f, 0xFFEFE8D8.toInt())
        // 碗
        path.reset()
        path.moveTo(-82f, 2f)
        path.lineTo(82f, 2f)
        path.cubicTo(78f, 54f, 46f, 76f, 0f, 76f)
        path.cubicTo(-46f, 76f, -78f, 54f, -82f, 2f)
        path.close()
        fill.color = 0xFF5AA9E6.toInt()
        c.drawPath(path, fill)
        stroke.color = BLUE_D
        stroke.strokeWidth = 5f
        c.drawPath(path, stroke)
        // 碗口
        oval(c, -82f, -8f, 82f, 18f, 0xFF7FC0F0.toInt())
        oval(c, -66f, -2f, 66f, 12f, 0xFF4C93CE.toInt())
        // 碗身高光
        oval(c, -58f, 22f, -42f, 52f, 0x66FFFFFF)
    }

    private fun drawCake(c: Canvas, t: Float) {
        // 盘子
        oval(c, -92f, 54f, 92f, 88f, 0xFFD9DEE6.toInt())
        oval(c, -80f, 58f, 80f, 82f, WHITE)
        // 蛋糕胚
        round(c, -68f, 6f, 68f, 70f, 14f, 0xFFF7D9A8.toInt())
        strokeRound(c, -68f, 6f, 68f, 70f, 14f, 0xFFD9A86B.toInt(), 4.5f)
        // 奶油夹层
        round(c, -66f, 36f, 66f, 46f, 5f, 0xFFFFF4E4.toInt())
        // 糖霜
        round(c, -72f, -14f, 72f, 22f, 18f, 0xFFFF9FBC.toInt())
        for (i in 0 until 5) {
            circle(c, -56f + i * 28f, 22f, 13f, 0xFFFF9FBC.toInt())
        }
        // 蜡烛
        round(c, -6f, -56f, 6f, -10f, 4f, 0xFFFFF4E4.toInt())
        line(c, 0f, -56f, 0f, -64f, 0xFF6B4A35.toInt(), 3.5f)
        // 烛火
        val flick = 2.5f * kotlin.math.sin(t * 9f)
        oval(c, -9f, -84f + flick, 9f, -62f, 0xFFFFB13B.toInt())
        oval(c, -4f, -77f + flick, 4f, -65f, 0xFFFFF1A8.toInt())
        // 高光
        oval(c, -54f, 24f, -40f, 46f, 0x55FFFFFF)
    }

    private fun drawCookie(c: Canvas) {
        circle(c, 0f, 0f, 76f, 0xFFC98A47.toInt())
        circle(c, 0f, 0f, 70f, 0xFFE3A962.toInt())
        val chips = floatArrayOf(
            -32f, -28f, 11f, 18f, -40f, 10f, 38f, -22f, 10f,
            -18f, 24f, 9f, 34f, 28f, 10f, 0f, 0f, 8f, -4f, -52f, 8f
        )
        for (i in 0 until chips.size / 3) {
            circle(c, chips[i * 3], chips[i * 3 + 1], chips[i * 3 + 2] + 1.5f, 0xFF7A4A22.toInt())
            circle(c, chips[i * 3] - 1f, chips[i * 3 + 1] - 1.5f, chips[i * 3 + 2], 0xFF5D3416.toInt())
        }
        oval(c, -50f, -50f, -32f, -32f, 0x55FFFFFF)
        // 小表情
        circle(c, -18f, 2f, 4.2f, INK)
        circle(c, 18f, 2f, 4.2f, INK)
        stroke.color = INK
        stroke.strokeWidth = 4.2f
        oval.set(-12f, 8f, 12f, 26f)
        c.drawArc(oval, 24f, 132f, false, stroke)
    }

    private fun drawCandy(c: Canvas) {
        // 糖纸两端
        path.reset()
        path.moveTo(-42f, -8f)
        path.lineTo(-92f, -40f)
        path.lineTo(-82f, 0f)
        path.lineTo(-92f, 40f)
        path.lineTo(-42f, 8f)
        path.close()
        fill.color = 0xFFFFB1C9.toInt()
        c.drawPath(path, fill)
        stroke.color = PINK_D
        stroke.strokeWidth = 5f
        c.drawPath(path, stroke)
        path.reset()
        path.moveTo(42f, -8f)
        path.lineTo(92f, -40f)
        path.lineTo(82f, 0f)
        path.lineTo(92f, 40f)
        path.lineTo(42f, 8f)
        path.close()
        fill.color = 0xFFFFB1C9.toInt()
        c.drawPath(path, fill)
        stroke.color = PINK_D
        stroke.strokeWidth = 5f
        c.drawPath(path, stroke)
        // 糖果身
        oval(c, -50f, -36f, 50f, 36f, PINK_D)
        oval(c, -48f, -32f, 48f, 32f, 0xFFFF7FA8.toInt())
        // 斜条纹
        stroke.color = 0x66FFFFFF
        stroke.strokeWidth = 7f
        line(c, -24f, -24f, -6f, 24f, 0x66FFFFFF, 7f)
        line(c, 4f, -30f, 22f, 26f, 0x66FFFFFF, 7f)
        oval(c, -32f, -24f, -12f, -8f, 0x99FFFFFF.toInt())
    }

    private fun drawIceCream(c: Canvas) {
        // 蛋筒
        path.reset()
        path.moveTo(-46f, 6f)
        path.lineTo(0f, 92f)
        path.lineTo(46f, 6f)
        path.close()
        fill.color = 0xFFE2A45C.toInt()
        c.drawPath(path, fill)
        stroke.color = 0xFFB97B36.toInt()
        stroke.strokeWidth = 5f
        c.drawPath(path, stroke)
        // 华夫格
        line(c, -28f, 22f, 18f, 68f, 0x99B97B36.toInt(), 4f)
        line(c, 28f, 22f, -18f, 68f, 0x99B97B36.toInt(), 4f)
        line(c, -38f, 12f, 8f, 58f, 0x66B97B36.toInt(), 3.5f)
        line(c, 38f, 12f, -8f, 58f, 0x66B97B36.toInt(), 3.5f)
        // 冰淇淋球
        circle(c, 0f, -24f, 50f, PINK_D)
        circle(c, 0f, -26f, 46f, 0xFFFFB7CE.toInt())
        // 奶油边
        for (i in 0 until 5) {
            val x = -36f + i * 18f
            circle(c, x, 16f + (i % 2) * 5f, 12f, 0xFFFFB7CE.toInt())
        }
        // 樱桃
        circle(c, 0f, -72f, 12f, 0xFFC23E37.toInt())
        circle(c, -3f, -75f, 4f, 0x99FFFFFF.toInt())
        stroke.color = 0xFF5C8A3A.toInt()
        stroke.strokeWidth = 5f
        path.reset()
        path.moveTo(2f, -82f)
        path.quadTo(12f, -96f, 24f, -94f)
        c.drawPath(path, stroke)
        // 高光
        oval(c, -30f, -52f, -12f, -30f, 0x88FFFFFF.toInt())
    }

    private fun drawJuice(c: Canvas) {
        // 吸管
        line(c, 22f, -24f, 52f, -88f, 0xFFD94A4A.toInt(), 10f)
        line(c, 22f, -24f, 52f, -88f, 0xFFFF8A7A.toInt(), 5f)
        // 杯身
        path.reset()
        path.moveTo(-58f, -44f)
        path.lineTo(58f, -44f)
        path.lineTo(46f, 80f)
        path.lineTo(-46f, 80f)
        path.close()
        fill.color = WHITE
        c.drawPath(path, fill)
        stroke.color = 0xFFE0D6C4.toInt()
        stroke.strokeWidth = 6f
        c.drawPath(path, stroke)
        // 果汁
        path.reset()
        path.moveTo(-52f, -12f)
        path.lineTo(52f, -12f)
        path.lineTo(42f, 72f)
        path.lineTo(-42f, 72f)
        path.close()
        fill.color = 0xFFFFB44D.toInt()
        c.drawPath(path, fill)
        // 橙子片
        circle(c, 46f, -48f, 26f, 0xFFE38A1E.toInt())
        circle(c, 46f, -48f, 22f, 0xFFFFC457.toInt())
        circle(c, 46f, -48f, 4f, 0xFFFFE7B0.toInt())
        for (i in 0 until 6) {
            val a = i * Math.PI / 3.0
            line(
                c, 46f, -48f,
                (46 + Math.cos(a) * 20).toFloat(), (-48 + Math.sin(a) * 20).toFloat(),
                0xFFFFE7B0.toInt(), 3f
            )
        }
        // 高光与气泡
        oval(c, -40f, 0f, -30f, 44f, 0x77FFFFFF)
        circle(c, 18f, 28f, 5f, 0x88FFFFFF.toInt())
        circle(c, -8f, 46f, 3.5f, 0x66FFFFFF)
    }

    // ================= 交通工具 =================

    private fun drawCar(c: Canvas) {
        // 车身
        round(c, -90f, -6f, 90f, 56f, 24f, RED)
        // 车顶
        path.reset()
        path.moveTo(-54f, 0f)
        path.quadTo(-40f, -50f, -6f, -50f)
        path.lineTo(36f, -50f)
        path.quadTo(56f, -46f, 68f, 0f)
        path.close()
        fill.color = 0xFFF06055.toInt()
        c.drawPath(path, fill)
        // 车窗
        round(c, -38f, -40f, -4f, -4f, 8f, 0xFFBFE6FF.toInt())
        round(c, 6f, -40f, 50f, -4f, 8f, 0xFFBFE6FF.toInt())
        // 车身高光与车灯
        oval(c, -72f, 8f, -38f, 20f, 0x55FFFFFF)
        circle(c, 80f, 22f, 8f, 0xFFFFE08C.toInt())
        circle(c, -82f, 22f, 6f, 0xFFFFE08C.toInt())
        // 车轮
        for (wx in floatArrayOf(-54f, 54f)) {
            circle(c, wx, 58f, 23f, DARK)
            circle(c, wx, 58f, 12f, GREY)
            circle(c, wx, 58f, 5f, DARK)
        }
    }

    private fun drawBus(c: Canvas) {
        // 车身
        round(c, -92f, -50f, 92f, 58f, 20f, YELLOW_D)
        round(c, -88f, -48f, 88f, 54f, 18f, YELLOW)
        // 车窗
        for (i in 0 until 4) {
            round(c, -76f + i * 38f, -34f, -48f + i * 38f, 4f, 6f, BLUE_L)
        }
        // 车身腰线
        round(c, -88f, 14f, 88f, 24f, 5f, 0xFFF0B429.toInt())
        // 车灯
        circle(c, 80f, 38f, 7f, 0xFFFFF4C2.toInt())
        circle(c, -82f, 38f, 6f, 0xFFFF8A7A.toInt())
        // 车轮
        for (wx in floatArrayOf(-56f, 56f)) {
            circle(c, wx, 58f, 22f, DARK)
            circle(c, wx, 58f, 11f, GREY)
            circle(c, wx, 58f, 4.5f, DARK)
        }
    }

    private fun drawBike(c: Canvas) {
        // 车轮
        for (wx in floatArrayOf(-58f, 58f)) {
            strokeCircle(c, wx, 42f, 34f, DARK, 8f)
            strokeCircle(c, wx, 42f, 25f, 0x66C8D0DA.toInt(), 4f)
            circle(c, wx, 42f, 6f, DARK)
        }
        // 车架
        stroke.color = 0xFF3D8BD9.toInt()
        stroke.strokeWidth = 8f
        path.reset()
        path.moveTo(-58f, 42f)
        path.lineTo(-10f, 42f)
        path.lineTo(-24f, -6f)
        path.lineTo(-58f, 42f)
        path.moveTo(-10f, 42f)
        path.lineTo(34f, -8f)
        path.lineTo(-24f, -6f)
        path.moveTo(34f, -8f)
        path.lineTo(58f, 42f)
        path.moveTo(34f, -8f)
        path.lineTo(46f, -34f)
        c.drawPath(path, stroke)
        // 车座与车把
        round(c, -38f, -22f, -8f, -10f, 6f, DARK)
        line(c, 38f, -36f, 58f, -32f, DARK, 8f)
        // 脚踏
        circle(c, -10f, 42f, 9f, DARK)
        circle(c, -10f, 42f, 4f, GREY)
    }

    private fun drawTrain(c: Canvas, t: Float) {
        // 烟囱
        round(c, -56f, -66f, -30f, -22f, 7f, 0xFF2F6DB5.toInt())
        round(c, -62f, -74f, -24f, -62f, 5f, 0xFF2F6DB5.toInt())
        // 烟雾
        val puff = (t * 20f) % 22f
        circle(c, -48f, -88f - puff * 0.4f, 12f - puff * 0.15f, 0xCCFFFFFF.toInt())
        circle(c, -68f, -92f, 9f, 0x99FFFFFF.toInt())
        // 车头锅炉
        round(c, -78f, -22f, 46f, 46f, 18f, 0xFF2F6DB5.toInt())
        round(c, -74f, -18f, 42f, 42f, 15f, 0xFF4C9FE8.toInt())
        // 驾驶室
        round(c, 30f, -62f, 88f, 46f, 12f, 0xFF2F6DB5.toInt())
        round(c, 34f, -58f, 84f, 42f, 10f, 0xFF4C9FE8.toInt())
        round(c, 44f, -46f, 74f, -6f, 7f, BLUE_L)
        // 前灯
        circle(c, 78f, 12f, 10f, 0xFFFFE08C.toInt())
        circle(c, 78f, 12f, 5f, 0xFFFFF8D6.toInt())
        // 装饰带
        round(c, -74f, 16f, 42f, 26f, 5f, 0xFFFFD257.toInt())
        // 车轮
        for (wx in floatArrayOf(-52f, -8f, 56f)) {
            circle(c, wx, 58f, 18f, DARK)
            circle(c, wx, 58f, 9f, GREY)
            circle(c, wx, 58f, 4f, DARK)
        }
        // 轨道
        line(c, -96f, 78f, 96f, 78f, 0xFF7A6A5A.toInt(), 6f)
    }

    private fun drawPlane(c: Canvas, t: Float) {
        // 尾翼
        path.reset()
        path.moveTo(44f, -12f)
        path.lineTo(74f, -66f)
        path.lineTo(90f, -62f)
        path.lineTo(76f, -10f)
        path.close()
        fill.color = 0xFF4C9FE8.toInt()
        c.drawPath(path, fill)
        // 机身
        round(c, -84f, -22f, 78f, 26f, 24f, 0xFFF4FAFF.toInt())
        strokeRound(c, -84f, -22f, 78f, 26f, 24f, 0xFF7FB6E6.toInt(), 5f)
        // 机头
        circle(c, 70f, 2f, 22f, 0xFFF4FAFF.toInt())
        strokeCircle(c, 70f, 2f, 22f, 0xFF7FB6E6.toInt(), 5f)
        // 机翼
        path.reset()
        path.moveTo(-14f, 14f)
        path.lineTo(28f, 66f)
        path.lineTo(54f, 66f)
        path.lineTo(26f, 12f)
        path.close()
        fill.color = 0xFF6FB7F0.toInt()
        c.drawPath(path, fill)
        stroke.color = 0xFF4C93CE.toInt()
        stroke.strokeWidth = 4f
        c.drawPath(path, stroke)
        // 舷窗
        for (i in 0 until 4) {
            circle(c, -52f + i * 26f, -2f, 6.5f, 0xFFBFE6FF.toInt())
            strokeCircle(c, -52f + i * 26f, -2f, 6.5f, 0xFF4C93CE.toInt(), 2.2f)
        }
        // 机头驾驶窗
        round(c, 58f, -14f, 80f, 0f, 6f, 0xFF7FC0F0.toInt())
        // 小气流
        val w = 6f * kotlin.math.sin(t * 2.2f)
        line(c, -86f + w, 44f, -58f + w, 44f, 0x88FFFFFF.toInt(), 5f)
        line(c, -74f - w, 58f, -46f - w, 58f, 0x66FFFFFF.toInt(), 5f)
    }

    private fun drawBoat(c: Canvas, t: Float) {
        // 船帆（右）
        path.reset()
        path.moveTo(6f, -76f)
        path.lineTo(6f, 4f)
        path.lineTo(70f, 4f)
        path.close()
        fill.color = WHITE
        c.drawPath(path, fill)
        stroke.color = 0xFFD9C9A8.toInt()
        stroke.strokeWidth = 5f
        c.drawPath(path, stroke)
        // 船帆（左）
        path.reset()
        path.moveTo(-8f, -54f)
        path.lineTo(-8f, 4f)
        path.lineTo(-58f, 4f)
        path.close()
        fill.color = YELLOW_L
        c.drawPath(path, fill)
        stroke.color = YELLOW_D
        stroke.strokeWidth = 4.5f
        c.drawPath(path, stroke)
        // 桅杆与旗
        line(c, 0f, -82f, 0f, 16f, WOOD_D, 7f)
        path.reset()
        path.moveTo(0f, -86f)
        path.lineTo(26f, -78f)
        path.lineTo(0f, -68f)
        path.close()
        fill.color = RED
        c.drawPath(path, fill)
        // 船身
        path.reset()
        path.moveTo(-88f, 12f)
        path.lineTo(88f, 12f)
        path.lineTo(62f, 56f)
        path.lineTo(-62f, 56f)
        path.close()
        fill.color = RED
        c.drawPath(path, fill)
        stroke.color = RED_D
        stroke.strokeWidth = 5f
        c.drawPath(path, stroke)
        round(c, -70f, 22f, 70f, 32f, 4f, WHITE)
        // 水波
        stroke.color = 0xFF54A5EE.toInt()
        stroke.strokeWidth = 6f
        for (i in 0 until 2) {
            val y = 74f + i * 12f
            val dx = 6f * kotlin.math.sin(t * 2f + i).toFloat()
            path.reset()
            path.moveTo(-88f + dx, y)
            path.quadTo(-66f + dx, y - 8f, -44f + dx, y)
            path.quadTo(-22f + dx, y + 8f, 0f + dx, y)
            path.quadTo(22f + dx, y - 8f, 44f + dx, y)
            path.quadTo(66f + dx, y + 8f, 88f + dx, y)
            c.drawPath(path, stroke)
        }
    }

    // ================= 学习用品 =================

    private fun drawBook(c: Canvas) {
        // 书页
        round(c, 50f, -64f, 70f, 64f, 6f, 0xFFE9E2D2.toInt())
        line(c, 58f, -50f, 58f, 50f, 0xFFCFC5B0.toInt(), 2.5f)
        // 封面
        round(c, -70f, -76f, 62f, 72f, 12f, 0xFF2F6DB5.toInt())
        round(c, -64f, -70f, 56f, 66f, 9f, 0xFF4C8FE8.toInt())
        // 书脊
        round(c, -70f, -76f, -52f, 72f, 10f, 0xFF2F6DB5.toInt())
        line(c, -54f, -64f, -54f, 60f, 0x55FFFFFF.toInt(), 4f)
        // 封面装饰
        starPath(-4f, 0f, 24f, 11f)
        fill.color = 0xFFFFE08C.toInt()
        c.drawPath(path, fill)
        round(c, -34f, 38f, 34f, 48f, 4f, 0x99FFFFFF.toInt())
        // 书签
        path.reset()
        path.moveTo(28f, -76f)
        path.lineTo(46f, -76f)
        path.lineTo(46f, -34f)
        path.lineTo(37f, -44f)
        path.lineTo(28f, -34f)
        path.close()
        fill.color = 0xFFFF8A7A.toInt()
        c.drawPath(path, fill)
    }

    private fun drawPen(c: Canvas) {
        c.save()
        c.rotate(-28f)
        // 笔身
        round(c, -15f, -44f, 15f, 58f, 9f, 0xFF23509E.toInt())
        round(c, -13f, -40f, 13f, 56f, 8f, 0xFF3D6FD9.toInt())
        // 笔帽
        round(c, -17f, -86f, 17f, -46f, 11f, 0xFF1B3F82.toInt())
        // 笔夹
        round(c, 15f, -78f, 23f, -34f, 4f, 0xFFEFC14E.toInt())
        // 金环
        round(c, -15f, 50f, 15f, 60f, 4f, 0xFFEFC14E.toInt())
        // 笔尖
        path.reset()
        path.moveTo(-13f, 60f)
        path.lineTo(13f, 60f)
        path.lineTo(0f, 92f)
        path.close()
        fill.color = 0xFFEFC14E.toInt()
        c.drawPath(path, fill)
        path.reset()
        path.moveTo(-4f, 80f)
        path.lineTo(4f, 80f)
        path.lineTo(0f, 92f)
        path.close()
        fill.color = INK
        c.drawPath(path, fill)
        // 高光
        oval(c, -8f, -30f, -2f, 34f, 0x55FFFFFF)
        c.restore()
    }

    private fun drawPencil(c: Canvas) {
        c.save()
        c.rotate(-18f)
        // 橡皮
        round(c, -14f, -90f, 14f, -58f, 6f, 0xFFFF9FB2.toInt())
        round(c, -14f, -66f, 14f, -54f, 2f, 0xFFB8C4D6.toInt())
        // 笔杆
        round(c, -14f, -56f, 14f, 62f, 3f, 0xFFD9A21F.toInt())
        round(c, -12f, -54f, 8f, 62f, 2f, YELLOW)
        line(c, 2f, -52f, 2f, 60f, 0x88C8912A.toInt(), 3f)
        // 削出的木头
        path.reset()
        path.moveTo(-14f, 62f)
        path.lineTo(14f, 62f)
        path.lineTo(0f, 90f)
        path.close()
        fill.color = 0xFFF3D9B1.toInt()
        c.drawPath(path, fill)
        // 笔芯
        path.reset()
        path.moveTo(-4.5f, 81f)
        path.lineTo(4.5f, 81f)
        path.lineTo(0f, 92f)
        path.close()
        fill.color = INK
        c.drawPath(path, fill)
        c.restore()
    }

    private fun drawBag(c: Canvas) {
        // 背带 / 提手
        stroke.color = 0xFFD96B3B.toInt()
        stroke.strokeWidth = 10f
        path.reset()
        path.moveTo(-20f, -44f)
        path.quadTo(0f, -78f, 20f, -44f)
        c.drawPath(path, stroke)
        // 包身
        round(c, -64f, -40f, 64f, 80f, 30f, 0xFFC9582F.toInt())
        round(c, -60f, -36f, 60f, 76f, 27f, 0xFFF58C5B.toInt())
        // 翻盖
        path.reset()
        path.moveTo(-60f, -22f)
        path.quadTo(0f, -52f, 60f, -22f)
        path.lineTo(60f, -4f)
        path.quadTo(0f, 14f, -60f, -4f)
        path.close()
        fill.color = 0xFFFFA679.toInt()
        c.drawPath(path, fill)
        // 前袋
        round(c, -40f, 22f, 40f, 66f, 14f, 0xFFE87A48.toInt())
        round(c, -34f, 28f, 34f, 60f, 10f, 0xFFFFA679.toInt())
        // 拉链扣
        circle(c, 0f, 4f, 7f, 0xFFEFC14E.toInt())
        circle(c, 0f, 4f, 3f, 0xFFB8891F.toInt())
        // 高光
        oval(c, -46f, -24f, -34f, 18f, 0x55FFFFFF)
    }

    private fun drawRuler(c: Canvas) {
        c.save()
        c.rotate(-18f)
        round(c, -94f, -26f, 94f, 26f, 9f, 0xFFD9A21F.toInt())
        round(c, -94f, -22f, 94f, 22f, 8f, 0xFFF8D66B.toInt())
        // 刻度
        for (i in 0 until 10) {
            val x = -78f + i * 17.5f
            val h = if (i % 2 == 0) 20f else 12f
            line(c, x, -22f, x, -22f + h, 0xFF7A5A1A.toInt(), 3f)
        }
        // 圆孔
        circle(c, 80f, 0f, 7f, 0xFFFBE9C8.toInt())
        strokeCircle(c, 80f, 0f, 7f, 0xFFB8891F.toInt(), 2.5f)
        c.restore()
    }

    private fun drawCrayon(c: Canvas) {
        c.save()
        c.rotate(24f)
        // 笔身包装
        round(c, -18f, -34f, 18f, 68f, 6f, 0xFF3F9850.toInt())
        round(c, -16f, -32f, 16f, 66f, 5f, 0xFF5CBB69.toInt())
        // 标签
        round(c, -16f, -6f, 16f, 40f, 2f, 0xFF9AD9A2.toInt())
        line(c, -16f, 6f, 16f, 6f, 0xFF3F9850.toInt(), 5f)
        line(c, -16f, 30f, 16f, 30f, 0xFF3F9850.toInt(), 5f)
        // 蜡笔尖
        path.reset()
        path.moveTo(-17f, -34f)
        path.lineTo(17f, -34f)
        path.lineTo(0f, -88f)
        path.close()
        fill.color = 0xFF5CBB69.toInt()
        c.drawPath(path, fill)
        stroke.color = 0xFF3F9850.toInt()
        stroke.strokeWidth = 4f
        c.drawPath(path, stroke)
        // 顶部斜口
        line(c, -9f, -58f, 9f, -52f, 0xFF3F9850.toInt(), 4f)
        // 底部
        round(c, -18f, 62f, 18f, 72f, 4f, 0xFF3F9850.toInt())
        oval(c, -10f, -20f, -4f, 50f, 0x55FFFFFF)
        c.restore()
    }

    // ================= 家居 =================

    private fun drawCup(c: Canvas, t: Float) {
        // 把手
        stroke.color = BLUE_D
        stroke.strokeWidth = 16f
        oval.set(44f, 2f, 84f, 46f)
        c.drawArc(oval, -70f, 140f, false, stroke)
        oval.set(46f, 4f, 82f, 44f)
        stroke.color = 0xFF6FB7F0.toInt()
        stroke.strokeWidth = 10f
        c.drawArc(oval, -70f, 140f, false, stroke)
        // 杯身
        round(c, -62f, -34f, 52f, 70f, 16f, BLUE_D)
        round(c, -60f, -32f, 50f, 68f, 14f, 0xFF6FB7F0.toInt())
        // 杯口
        oval(c, -60f, -42f, 50f, -22f, BLUE_D)
        oval(c, -54f, -39f, 44f, -25f, 0xFF9FD4F7.toInt())
        // 高光
        oval(c, -48f, -14f, -36f, 44f, 0x66FFFFFF)
        // 热气
        val w = 4f * kotlin.math.sin(t * 2.4f).toFloat()
        stroke.color = 0x88FFFFFF.toInt()
        stroke.strokeWidth = 5f
        path.reset()
        path.moveTo(-26f, -56f)
        path.quadTo(-34f + w, -68f, -24f, -80f)
        path.quadTo(-16f - w, -90f, -24f, -98f)
        c.drawPath(path, stroke)
        path.reset()
        path.moveTo(8f, -54f)
        path.quadTo(0f + w, -66f, 10f, -78f)
        path.quadTo(18f - w, -88f, 10f, -96f)
        c.drawPath(path, stroke)
    }

    private fun drawSpoon(c: Canvas) {
        c.save()
        c.rotate(-26f)
        // 勺柄
        round(c, -10f, -8f, 10f, 88f, 9f, 0xFF9FB0C4.toInt())
        round(c, -8f, -8f, 8f, 86f, 7f, 0xFFDCE6F0.toInt())
        // 勺头
        oval(c, -36f, -84f, 36f, 2f, 0xFF9FB0C4.toInt())
        oval(c, -32f, -80f, 32f, 0f, 0xFFE9F1F8.toInt())
        oval(c, -22f, -68f, 10f, -14f, 0x99FFFFFF.toInt())
        oval(c, -10f, -44f, 16f, -10f, 0x66A9BAD0.toInt())
        // 柄高光
        oval(c, -4f, 8f, 2f, 62f, 0x88FFFFFF.toInt())
        c.restore()
    }

    private fun drawBed(c: Canvas) {
        // 床腿
        round(c, -88f, 46f, -72f, 74f, 4f, WOOD_D)
        round(c, 72f, 46f, 88f, 74f, 4f, WOOD_D)
        // 床头板
        round(c, -94f, -64f, -68f, 52f, 10f, WOOD_D)
        round(c, -90f, -58f, -72f, 48f, 8f, WOOD)
        // 床垫
        round(c, -78f, -6f, 90f, 34f, 12f, 0xFFE9E2D2.toInt())
        round(c, -76f, -4f, 88f, 30f, 10f, WHITE)
        // 枕头
        round(c, -70f, -30f, -14f, 6f, 14f, 0xFFDCEEFF.toInt())
        // 被子
        round(c, -6f, -12f, 90f, 38f, 16f, PINK_D)
        round(c, -4f, -10f, 88f, 34f, 14f, PINK)
        round(c, 4f, -2f, 80f, 16f, 6f, PINK_L)
        // 被面小星星
        starPath(40f, 12f, 9f, 4f)
        fill.color = WHITE
        c.drawPath(path, fill)
        // 高光
        oval(c, -62f, -22f, -40f, -12f, 0x88FFFFFF.toInt())
    }

    private fun drawDoor(c: Canvas) {
        // 门框
        round(c, -64f, -88f, 64f, 86f, 12f, WOOD_D)
        // 门板
        round(c, -56f, -80f, 56f, 84f, 8f, WOOD)
        // 上方玻璃
        round(c, -38f, -64f, 38f, -16f, 10f, 0xFFBFE6FF.toInt())
        strokeRound(c, -38f, -64f, 38f, -16f, 10f, WOOD_D, 4f)
        oval(c, -28f, -56f, -8f, -40f, 0x66FFFFFF)
        // 下方面板
        round(c, -38f, 2f, 38f, 64f, 10f, 0xFFD8A26C.toInt())
        strokeRound(c, -38f, 2f, 38f, 64f, 10f, WOOD_D, 4f)
        // 门把手
        circle(c, 38f, 16f, 10f, 0xFFF2C14E.toInt())
        circle(c, 36f, 14f, 4f, 0xFFFFF1C2.toInt())
        circle(c, 38f, 16f, 10f, 0x00000000)
        strokeCircle(c, 38f, 16f, 10f, 0xFFB8891F.toInt(), 3f)
        // 门槛
        round(c, -70f, 80f, 70f, 92f, 4f, 0xFF7A5A3A.toInt())
    }

    private fun drawClock(c: Canvas) {
        // 闹钟双耳
        circle(c, -52f, -72f, 18f, 0xFF3E86C4.toInt())
        circle(c, 52f, -72f, 18f, 0xFF3E86C4.toInt())
        // 外壳
        circle(c, 0f, 4f, 82f, 0xFF2F6DB5.toInt())
        circle(c, 0f, 4f, 76f, 0xFF5AA9E6.toInt())
        // 表盘
        circle(c, 0f, 4f, 64f, 0xFFFFFDF7.toInt())
        // 刻度
        for (i in 0 until 12) {
            val a = Math.toRadians(i * 30.0 - 90.0)
            val r1 = if (i % 3 == 0) 46f else 52f
            val r2 = 58f
            line(
                c, (Math.cos(a) * r1).toFloat(), (4 + Math.sin(a) * r1).toFloat(),
                (Math.cos(a) * r2).toFloat(), (4 + Math.sin(a) * r2).toFloat(),
                if (i % 3 == 0) INK else 0xFF8C95A3.toInt(), if (i % 3 == 0) 5f else 3f
            )
        }
        // 指针（10:10 可爱角度）
        line(c, 0f, 4f, 0f, -30f, INK, 7f)
        line(c, 0f, 4f, 26f, 18f, INK, 9f)
        circle(c, 0f, 4f, 7f, RED)
        circle(c, 0f, 4f, 3f, 0xFFFFD0CC.toInt())
        // 玻璃高光
        stroke.color = 0x55FFFFFF
        stroke.strokeWidth = 6f
        oval.set(-48f, -44f, 30f, 30f)
        c.drawArc(oval, 190f, 70f, false, stroke)
    }

    // ================= 自然 =================

    private fun drawSunGlyph(c: Canvas, t: Float, react: Float) {
        // 光芒
        stroke.color = 0xFFF5A623.toInt()
        stroke.strokeWidth = 9f
        for (i in 0 until 12) {
            val a = i * Math.PI / 6.0 + kotlin.math.sin(t * 1.2f) * 0.04
            val r1 = 70f
            val r2 = 94f + 4f * kotlin.math.sin(t * 2.4f + i).toFloat()
            c.drawLine(
                (Math.cos(a) * r1).toFloat(), (Math.sin(a) * r1).toFloat(),
                (Math.cos(a) * r2).toFloat(), (Math.sin(a) * r2).toFloat(), stroke
            )
        }
        circle(c, 0f, 0f, 62f, 0xFFE9A91F.toInt())
        circle(c, 0f, 0f, 56f, 0xFFFFD257.toInt())
        oval(c, -36f, -40f, -10f, -16f, 0x66FFFFFF)
        face(c, 0f, 4f, eyeDx = 19f, eyeY = -6f, eyeR = 5.2f, smileW = 17f, smileY = 15f, react = react)
    }

    private fun drawMoon(c: Canvas, t: Float, react: Float) {
        // 圆月减去偏移圆得到月牙
        path.reset()
        path.addCircle(0f, 0f, 80f, Path.Direction.CW)
        path2.reset()
        path2.addCircle(32f, -16f, 66f, Path.Direction.CW)
        val p = Path()
        p.op(path, path2, Path.Op.DIFFERENCE)
        stroke.color = 0xFFD9A21F.toInt()
        stroke.strokeWidth = 8f
        c.drawPath(p, stroke)
        fill.color = 0xFFFFE082.toInt()
        c.drawPath(p, fill)
        // 月牙上的睡脸
        stroke.color = 0xFF8A6A2A.toInt()
        stroke.strokeWidth = 4.5f
        oval.set(-46f, -18f, -28f, -4f)
        c.drawArc(oval, 200f, 140f, false, stroke)
        oval.set(-28f, 10f, -8f, 28f)
        c.drawArc(oval, 24f, 132f, false, stroke)
        oval(c, -50f, 28f, -36f, 38f, 0x66FF8F80)
        // 星星
        val tw = 1f + 0.12f * kotlin.math.sin(t * 3f).toFloat()
        starPath(56f, -44f, 14f * tw, 6.5f * tw, 4, -90f)
        fill.color = 0xFFFFD257.toInt()
        c.drawPath(path, fill)
        starPath(50f, 44f, 11f, 5f, 4, -90f)
        fill.color = 0xFFFFE9A8.toInt()
        c.drawPath(path, fill)
    }

    private fun drawCloudGlyph(c: Canvas, react: Float) {
        // 云朵外形（描边色打底，再画白色）
        val puffs = floatArrayOf(-42f, 12f, 34f, 0f, 20f, 44f, 44f, 6f, 32f, -16f, -18f, 38f, 20f, -18f, 40f)
        for (i in 0 until 5) {
            circle(c, puffs[i * 3], puffs[i * 3 + 1], puffs[i * 3 + 2] + 5f, 0xFF9CC6E6.toInt())
        }
        round(c, -74f, 12f, 74f, 58f, 23f, 0xFF9CC6E6.toInt())
        for (i in 0 until 5) {
            circle(c, puffs[i * 3], puffs[i * 3 + 1], puffs[i * 3 + 2], WHITE)
        }
        round(c, -74f, 12f, 74f, 52f, 20f, WHITE)
        oval(c, -46f, -8f, -20f, 10f, 0x66FFFFFF)
        face(c, 0f, 14f, eyeDx = 19f, eyeY = -4f, eyeR = 5f, smileW = 16f, smileY = 14f, react = react)
    }

    private fun drawRainGlyph(c: Canvas, t: Float) {
        // 雨云
        val puffs = floatArrayOf(-40f, -22f, 30f, 0f, -34f, 42f, 44f, -36f, 28f, -14f, -34f, 34f, 18f, -54f, 34f)
        for (i in 0 until 5) {
            circle(c, puffs[i * 3], puffs[i * 3 + 1], puffs[i * 3 + 2] + 5f, 0xFF6F9EC9.toInt())
        }
        round(c, -70f, -38f, 66f, 0f, 20f, 0xFF6F9EC9.toInt())
        for (i in 0 until 5) {
            circle(c, puffs[i * 3], puffs[i * 3 + 1], puffs[i * 3 + 2], 0xFFA9CFEF.toInt())
        }
        round(c, -70f, -38f, 66f, -6f, 18f, 0xFFA9CFEF.toInt())
        face(c, -4f, -22f, eyeDx = 16f, eyeY = -4f, eyeR = 4.5f, smileW = 13f, smileY = 12f)
        // 雨滴（下落循环）
        val xs = floatArrayOf(-54f, -20f, 16f, 50f, -2f)
        for (i in 0 until 5) {
            val phase = ((t * 1.6f + i * 0.33f) % 1f)
            val y = 12f + phase * 58f
            val a = (200f * (1f - phase * 0.35f)).toInt().coerceIn(0, 255)
            drop(c, xs[i], y, 10f, (a shl 24) or 0x54A5EE)
        }
    }

    private fun drawSnowGlyph(c: Canvas) {
        // 雪地底影
        oval(c, -80f, 62f, 80f, 90f, 0x6699D4F5.toInt())
        // 六角雪花
        stroke.color = 0xFF6FB7F0.toInt()
        stroke.strokeWidth = 10f
        for (i in 0 until 6) {
            val a = Math.toRadians(i * 60.0 - 90.0)
            val bx = (Math.cos(a) * 78).toFloat()
            val by = (Math.sin(a) * 78).toFloat()
            c.drawLine(0f, 0f, bx, by, stroke)
            // 分叉
            val bx2 = (Math.cos(a) * 48).toFloat()
            val by2 = (Math.sin(a) * 48).toFloat()
            for (side in intArrayOf(-1, 1)) {
                val a2 = a + side * Math.PI / 4.0
                c.drawLine(
                    bx2, by2,
                    bx2 + (Math.cos(a2) * 24).toFloat(), by2 + (Math.sin(a2) * 24).toFloat(), stroke
                )
            }
            circle(c, bx, by, 9f, 0xFF9FD4F7.toInt())
        }
        circle(c, 0f, 0f, 20f, 0xFFBFE6FF.toInt())
        strokeCircle(c, 0f, 0f, 20f, 0xFF6FB7F0.toInt(), 5f)
        circle(c, -5f, -6f, 6f, 0xCCFFFFFF.toInt())
    }

    private fun drawTreeGlyph(c: Canvas) {
        // 树干
        round(c, -18f, 6f, 18f, 90f, 9f, WOOD_D)
        round(c, -14f, 10f, 8f, 90f, 8f, WOOD)
        // 树冠
        circle(c, 0f, -34f, 58f, GREEN_D)
        circle(c, -46f, -6f, 42f, GREEN_D)
        circle(c, 46f, -8f, 42f, GREEN_D)
        circle(c, 0f, -36f, 54f, GREEN)
        circle(c, -44f, -8f, 38f, GREEN)
        circle(c, 44f, -10f, 38f, GREEN)
        // 亮部
        circle(c, -16f, -50f, 26f, GREEN_L)
        circle(c, -44f, -18f, 16f, GREEN_L)
        circle(c, 34f, -28f, 14f, 0xAA8AD892.toInt())
        // 小果子
        circle(c, 24f, -18f, 8f, RED)
        circle(c, -22f, -6f, 7f, 0xFFFFD257.toInt())
        oval(c, -38f, -66f, -16f, -52f, 0x55FFFFFF)
    }

    private fun drawFlowerGlyph(c: Canvas) {
        // 花茎
        stroke.color = GREEN_D
        stroke.strokeWidth = 10f
        path.reset()
        path.moveTo(0f, 88f)
        path.quadTo(-6f, 40f, 0f, 2f)
        c.drawPath(path, stroke)
        // 叶子
        oval(c, -38f, 36f, -2f, 58f, GREEN)
        oval(c, 2f, 52f, 38f, 72f, GREEN)
        line(c, -34f, 46f, -6f, 48f, GREEN_D, 3.5f)
        line(c, 6f, 62f, 34f, 62f, GREEN_D, 3.5f)
        // 花瓣
        val cx = 0f
        val cy = -26f
        for (i in 0 until 6) {
            val a = Math.toRadians(i * 60.0 - 90.0)
            val px = cx + (Math.cos(a) * 42).toFloat()
            val py = cy + (Math.sin(a) * 42).toFloat()
            circle(c, px, py, 30f, PINK_D)
            circle(c, px, py, 26f, 0xFFFF9FB8.toInt())
        }
        circle(c, cx, cy, 38f, 0xFFFFF2D6.toInt())
        circle(c, cx, cy, 28f, 0xFFFFD257.toInt())
        circle(c, cx - 8f, cy - 8f, 8f, 0x88FFFFFF.toInt())
        face(c, cx, cy + 4f, eyeDx = 12f, eyeY = -4f, eyeR = 4f, smileW = 11f, smileY = 10f)
    }

    // ================= 玩具 =================

    private fun drawBall(c: Canvas) {
        // 沙滩球：圆形 + 白色条纹
        circle(c, 0f, 0f, 80f, 0xFFC23E37.toInt())
        circle(c, 0f, 0f, 75f, 0xFFE8574D.toInt())
        path.reset()
        path.addCircle(0f, 0f, 75f, Path.Direction.CW)
        c.save()
        c.clipPath(path)
        // 三条白色弧带
        for (ang in floatArrayOf(28f, 90f, 152f)) {
            c.save()
            c.rotate(ang)
            oval(c, -22f, -96f, 22f, 96f, WHITE)
            c.restore()
        }
        // 两侧色块
        c.restore()
        strokeCircle(c, 0f, 0f, 77f, 0xFFA8322C.toInt(), 5f)
        circle(c, 2f, 0f, 15f, WHITE)
        // 高光
        oval(c, -54f, -56f, -22f, -30f, 0x66FFFFFF)
    }

    private fun drawKite(c: Canvas, t: Float) {
        // 风筝尾巴 + 蝴蝶结
        stroke.color = 0xFF8C6A4A.toInt()
        stroke.strokeWidth = 4.5f
        val sway = 8f * kotlin.math.sin(t * 2.6f).toFloat()
        path.reset()
        path.moveTo(0f, 78f)
        path.quadTo(-10f + sway * 0.5f, 88f, 4f + sway, 98f)
        c.drawPath(path, stroke)
        val bowPts = floatArrayOf(2f, 86f, 8f, 94f)
        for (i in 0 until 2) {
            val bx = bowPts[i * 2]
            val by = bowPts[i * 2 + 1]
            circle(c, bx - 8f, by, 7f, PINK)
            circle(c, bx + 8f, by, 7f, PINK)
            circle(c, bx, by, 4f, PINK_D)
        }
        // 菱形风筝
        path.reset()
        path.moveTo(0f, -88f)
        path.lineTo(66f, -12f)
        path.lineTo(0f, 80f)
        path.lineTo(-66f, -12f)
        path.close()
        fill.color = 0xFF7FC8F5.toInt()
        c.drawPath(path, fill)
        stroke.color = 0xFF3E86C4.toInt()
        stroke.strokeWidth = 5f
        c.drawPath(path, stroke)
        // 十字骨架
        line(c, 0f, -88f, 0f, 80f, 0xFF3E86C4.toInt(), 4f)
        line(c, -66f, -12f, 66f, -12f, 0xFF3E86C4.toInt(), 4f)
        // 彩色三角块
        path.reset()
        path.moveTo(0f, -88f)
        path.lineTo(66f, -12f)
        path.lineTo(0f, -12f)
        path.close()
        fill.color = 0xFFFFD257.toInt()
        c.drawPath(path, fill)
        path.reset()
        path.moveTo(-66f, -12f)
        path.lineTo(0f, -12f)
        path.lineTo(0f, 80f)
        path.close()
        fill.color = 0xFFF58CAB.toInt()
        c.drawPath(path, fill)
        // 表情
        face(c, 0f, -4f, eyeDx = 16f, eyeY = -8f, eyeR = 5f, smileW = 15f, smileY = 14f, lineColor = 0xFF2F4A5E.toInt())
    }

    private fun drawBalloonGlyph(c: Canvas, t: Float) {
        val sway = 5f * kotlin.math.sin(t * 2.2f).toFloat()
        // 绳
        stroke.color = 0x883F4A5E.toInt()
        stroke.strokeWidth = 4f
        path.reset()
        path.moveTo(0f, 40f)
        path.cubicTo(-16f + sway, 58f, 14f + sway, 76f, sway, 100f)
        c.drawPath(path, stroke)
        // 气球结
        path.reset()
        path.moveTo(-12f, 36f)
        path.lineTo(12f, 36f)
        path.lineTo(0f, 52f)
        path.close()
        fill.color = RED_D
        c.drawPath(path, fill)
        // 气球身
        oval(c, -58f, -88f, 58f, 44f, RED_D)
        oval(c, -54f, -84f, 54f, 40f, 0xFFF25B52.toInt())
        oval(c, -34f, -64f, -10f, -34f, 0x99FFFFFF.toInt())
        circle(c, -34f, -18f, 7f, 0xCCFFFFFF.toInt())
        // 小表情
        face(c, 0f, -8f, eyeDx = 16f, eyeY = -6f, eyeR = 4.6f, smileW = 14f, smileY = 12f, lineColor = 0xFF6B2420.toInt())
        // 高光星点
        circle(c, 56f, -62f, 6f, 0xCCFFFFFF.toInt())
        starPath(-58f, -70f, 10f, 4.5f, 4)
        fill.color = 0xFFFFE08C.toInt()
        c.drawPath(path, fill)
    }

    private fun drawDoll(c: Canvas) {
        // 头发后层
        circle(c, 0f, -44f, 40f, 0xFF7A4E2A.toInt())
        circle(c, -44f, -24f, 17f, 0xFF7A4E2A.toInt())
        circle(c, 44f, -24f, 17f, 0xFF7A4E2A.toInt())
        // 裙子
        path.reset()
        path.moveTo(-26f, 4f)
        path.lineTo(26f, 4f)
        path.lineTo(50f, 72f)
        path.lineTo(-50f, 72f)
        path.close()
        fill.color = PINK_D
        c.drawPath(path, fill)
        path.reset()
        path.moveTo(-24f, 6f)
        path.lineTo(24f, 6f)
        path.lineTo(46f, 68f)
        path.lineTo(-46f, 68f)
        path.close()
        fill.color = PINK
        c.drawPath(path, fill)
        round(c, -50f, 62f, 50f, 74f, 5f, PINK_L)
        // 腿与小鞋
        line(c, -14f, 72f, -14f, 88f, SKIN_LINE, 15f)
        line(c, 14f, 72f, 14f, 88f, SKIN_LINE, 15f)
        line(c, -14f, 72f, -14f, 86f, SKIN, 11f)
        line(c, 14f, 72f, 14f, 86f, SKIN, 11f)
        oval(c, -28f, 82f, -2f, 96f, 0xFF7A4E2A.toInt())
        oval(c, 2f, 82f, 28f, 96f, 0xFF7A4E2A.toInt())
        // 手臂
        line(c, -24f, 14f, -48f, 42f, SKIN_LINE, 16f)
        line(c, 24f, 14f, 48f, 42f, SKIN_LINE, 16f)
        line(c, -24f, 14f, -48f, 42f, SKIN, 12f)
        line(c, 24f, 14f, 48f, 42f, SKIN, 12f)
        // 头
        circle(c, 0f, -44f, 36f, SKIN_LINE)
        circle(c, 0f, -44f, 33f, SKIN)
        // 刘海
        path.reset()
        path.moveTo(-33f, -46f)
        path.cubicTo(-34f, -84f, 34f, -84f, 33f, -46f)
        path.cubicTo(24f, -62f, 10f, -66f, 0f, -56f)
        path.cubicTo(-12f, -66f, -26f, -60f, -33f, -46f)
        path.close()
        fill.color = 0xFF7A4E2A.toInt()
        c.drawPath(path, fill)
        // 蝴蝶结
        circle(c, -34f, -64f, 9f, PINK)
        circle(c, 34f, -64f, 9f, PINK)
        circle(c, 0f, -70f, 7f, YELLOW)
        // 五官
        face(c, 0f, -42f, eyeDx = 13f, eyeY = -3f, eyeR = 4.2f, smileW = 11f, smileY = 10f)
        // 裙子小装饰
        circle(c, 0f, 22f, 5f, WHITE)
        circle(c, 0f, 36f, 5f, WHITE)
    }

    private fun drawRobot(c: Canvas, t: Float) {
        // 天线
        line(c, 0f, -78f, 0f, -96f, GREY_D, 6f)
        val blink = 0.6f + 0.4f * kotlin.math.sin(t * 4f).toFloat()
        circle(c, 0f, -98f, 10f, 0xFFC23E37.toInt())
        circle(c, 0f, -98f, 10f, ((255 * 0.55f + 255 * 0.45f * blink).toInt() shl 24) or 0xFF7A7A)
        // 手臂
        round(c, -82f, -8f, -56f, 46f, 12f, GREY_D)
        round(c, 56f, -8f, 82f, 46f, 12f, GREY_D)
        round(c, -80f, -4f, -58f, 42f, 10f, GREY)
        round(c, 58f, -4f, 80f, 42f, 10f, GREY)
        circle(c, -69f, 48f, 13f, BLUE)
        circle(c, 69f, 48f, 13f, BLUE)
        // 腿
        round(c, -36f, 52f, -12f, 84f, 8f, GREY_D)
        round(c, 12f, 52f, 36f, 84f, 8f, GREY_D)
        round(c, -42f, 80f, -6f, 96f, 8f, DARK)
        round(c, 6f, 80f, 42f, 96f, 8f, DARK)
        // 身体
        round(c, -56f, -14f, 56f, 60f, 16f, GREY_D)
        round(c, -52f, -10f, 52f, 56f, 14f, 0xFFDCE4EE.toInt())
        // 胸口按钮
        round(c, -30f, 2f, 30f, 40f, 10f, 0xFFB8C4D6.toInt())
        circle(c, -14f, 20f, 8f, RED)
        circle(c, 2f, 20f, 8f, YELLOW)
        circle(c, 18f, 20f, 8f, GREEN)
        // 头
        round(c, -48f, -84f, 48f, -22f, 16f, GREY_D)
        round(c, -44f, -80f, 44f, -26f, 14f, 0xFFE6EDF5.toInt())
        // 耳朵
        round(c, -58f, -62f, -46f, -42f, 5f, GREY_D)
        round(c, 46f, -62f, 58f, -42f, 5f, GREY_D)
        // 眼睛
        circle(c, -18f, -52f, 9f, 0xFF3E86C4.toInt())
        circle(c, 18f, -52f, 9f, 0xFF3E86C4.toInt())
        circle(c, -18f, -52f, 4.5f, 0xFF9FD4F7.toInt())
        circle(c, 18f, -52f, 4.5f, 0xFF9FD4F7.toInt())
        // 嘴巴（说话灯条）
        val mouthW = 20f + 4f * kotlin.math.sin(t * 6f).toFloat()
        round(c, -mouthW, -40f, mouthW, -33f, 3f, 0xFF3E86C4.toInt())
    }
}
