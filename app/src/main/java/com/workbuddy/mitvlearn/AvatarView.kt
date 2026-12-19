package com.workbuddy.mitvlearn

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.max
import kotlin.math.min

/** 圆形头像：中心裁切 + 白色描边环 + 轻投影。 */
class AvatarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val bitmap: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.teacher_avatar)
    private val src = Rect()
    private val dst = RectF()
    private val clipPath = Path()
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x16000000 }
    private val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val density = resources.displayMetrics.density

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val cx = w / 2f; val cy = h / 2f
        val r = min(w, h) / 2f

        // 轻投影
        canvas.drawCircle(cx, cy + 2f * density, r - density, fillPaint)

        // 圆形裁切绘制头像（中心裁切）
        clipPath.reset()
        clipPath.addCircle(cx, cy, r, Path.Direction.CW)
        canvas.save()
        canvas.clipPath(clipPath)

        val bw = bitmap.width.toFloat(); val bh = bitmap.height.toFloat()
        val scale = max(w / bw, h / bh)
        val cropW = (w / scale).toInt().coerceAtMost(bitmap.width)
        val cropH = (h / scale).toInt().coerceAtMost(bitmap.height)
        val sx = ((bitmap.width - cropW) / 2).coerceAtLeast(0)
        val sy = ((bitmap.height - cropH) / 2).coerceAtLeast(0)
        src.set(sx, sy, sx + cropW, sy + cropH)
        dst.set(0f, 0f, w, h)
        canvas.drawBitmap(bitmap, src, dst, bmpPaint)
        canvas.restore()

        // 白色描边 + 极淡墨线外圈
        ringPaint.strokeWidth = 3f * density
        ringPaint.color = Color.WHITE
        canvas.drawCircle(cx, cy, r - ringPaint.strokeWidth / 2f, ringPaint)
        ringPaint.strokeWidth = 1.2f * density
        ringPaint.color = 0x22000000
        canvas.drawCircle(cx, cy, r - ringPaint.strokeWidth / 2f, ringPaint)
    }
}
