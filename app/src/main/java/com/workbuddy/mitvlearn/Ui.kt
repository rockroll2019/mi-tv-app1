package com.workbuddy.mitvlearn

import android.content.Context
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.TextView

/** 设计令牌：色板与统一视觉规则集中维护。 */
object Palette {
    val ink = 0xFF1F2430.toInt()
    val ink2 = 0xFF5C6376.toInt()
    val ink3 = 0xFF9AA1B2.toInt()
    val card = 0xFFFFFFFF.toInt()
    val line = 0xFFE9E3D8.toInt()

    val brand = 0xFFE8563A.toInt()
    val brandDeep = 0xFFC9452A.toInt()
    val brandSoft = 0xFFFDECE7.toInt()

    val jade = 0xFF1FA37E.toInt()
    val jadeDeep = 0xFF178665.toInt()
    val jadeSoft = 0xFFE3F4EE.toInt()

    val indigo = 0xFF4868E0.toInt()
    val indigoDeep = 0xFF3A56C4.toInt()
    val indigoSoft = 0xFFE9EEFC.toInt()

    val amber = 0xFFE8A33D.toInt()
    val amberDeep = 0xFFC98524.toInt()
    val amberSoft = 0xFFFCF2E0.toInt()

    val rose = 0xFFE05572.toInt()
    val roseDeep = 0xFFC5405C.toInt()
    val roseSoft = 0xFFFCEBEF.toInt()

    val white = 0xFFFFFFFF.toInt()
}

/** 一组语义色：底色 / 主色 / 深色。 */
data class Tone(val soft: Int, val main: Int, val deep: Int)

object Tones {
    val brand = Tone(Palette.brandSoft, Palette.brand, Palette.brandDeep)
    val jade = Tone(Palette.jadeSoft, Palette.jade, Palette.jadeDeep)
    val indigo = Tone(Palette.indigoSoft, Palette.indigo, Palette.indigoDeep)
    val amber = Tone(Palette.amberSoft, Palette.amber, Palette.amberDeep)
    val rose = Tone(Palette.roseSoft, Palette.rose, Palette.roseDeep)
    val slate = Tone(0xFFF1EFEA.toInt(), 0xFF6B7280.toInt(), 0xFF4B5563.toInt())
}

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()
fun Context.dpf(v: Float): Float = v * resources.displayMetrics.density

/** 构造圆角背景；可选描边（颜色与宽度）。 */
fun Context.roundBg(
    color: Int,
    radiusDp: Float,
    strokeColor: Int? = null,
    strokeDp: Float = 0f,
    strokeAlpha: Int = 255
): GradientDrawable = GradientDrawable().apply {
    shape = GradientDrawable.RECTANGLE
    cornerRadius = dpf(radiusDp)
    setColor(color)
    if (strokeColor != null && strokeDp > 0f) {
        setStroke(dpf(strokeDp).toInt().coerceAtLeast(1), withAlpha(strokeColor, strokeAlpha))
    }
}

fun withAlpha(color: Int, alpha: Int): Int =
    (color and 0x00FFFFFF) or ((alpha.coerceIn(0, 255)) shl 24)

/** 替换背景但保留原有 padding。 */
fun View.setBgKeepPadding(d: Drawable?) {
    val l = paddingLeft; val t = paddingTop; val r = paddingRight; val b = paddingBottom
    background = d
    setPadding(l, t, r, b)
}

/**
 * 统一的焦点交互绑定：缩放 + 抬升 + 背景切换。
 * normalBg / focusBg 不同可表达「选中变实心」等强状态。
 */
fun View.makePressable(
    normalBg: Drawable,
    focusBg: Drawable? = null,
    normalScale: Float = 1f,
    focusScale: Float = 1.04f,
    normalElev: Float = 0f,
    focusElev: Float = 10f,
    onFocus: ((Boolean) -> Unit)? = null
) {
    isFocusable = true
    isClickable = true
    setBgKeepPadding(normalBg)
    elevation = normalElev
    setOnFocusChangeListener { v, f ->
        v.setBgKeepPadding(if (f && focusBg != null) focusBg else normalBg)
        v.elevation = if (f) focusElev else normalElev
        val s = if (f) focusScale else normalScale
        v.scaleX = s
        v.scaleY = s
        onFocus?.invoke(f)
    }
}

/** 按压反馈（TV 上用于确定键点击瞬间的轻微回弹）。 */
fun View.bounceOnClick() {
    animate().scaleX(0.97f).scaleY(0.97f).setDuration(70).withEndAction {
        val focused = isFocused
        val s = if (focused) 1.05f else 1f
        animate().scaleX(s).scaleY(s).setDuration(90)
    }
}

fun TextView.setTextColorInt(color: Int) = setTextColor(color)

fun Context.pillBg(tone: Tone, radiusDp: Float = 14f): GradientDrawable =
    roundBg(tone.soft, radiusDp)
