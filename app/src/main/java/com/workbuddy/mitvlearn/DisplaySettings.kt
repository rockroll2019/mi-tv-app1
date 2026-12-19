package com.workbuddy.mitvlearn

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout

/**
 * 应用内「护眼亮度」：
 *  - 实测该电视（Android 6.0.1 / MIUI TV）会忽略窗口级 screenBrightness，也不允许普通应用改系统亮度；
 *    因此采用应用内遮罩压暗（content 上方叠加一层不拦截按键的半透明黑膜），无需任何系统权限。
 *  - 只作用于「宝宝识字」自身界面，退出应用后电视保持原样。
 *  - 100% 表示不压暗（保持电视原亮度）；10% 最暗（最高压暗 MAX_DIM）。
 */
object DisplaySettings {
    private const val PREFS = "app_settings"
    private const val KEY_BRIGHTNESS = "brightness"
    private const val TAG_DIM = "app_dim_overlay"

    /** 最暗时叠加的黑色不透明度：0.58 → 画面约为原亮度的 42%。 */
    private const val MAX_DIM = 0.58f

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** 应用内亮度档位（0.1..1.0），默认 1.0（不压暗）。 */
    fun brightness(c: Context): Float =
        prefs(c).getFloat(KEY_BRIGHTNESS, 1f).coerceIn(0.1f, 1f)

    fun setBrightness(c: Context, value: Float) {
        prefs(c).edit().putFloat(KEY_BRIGHTNESS, value.coerceIn(0.1f, 1f)).apply()
    }

    /** 把当前亮度应用到 Activity（各页面 onCreate / onResume 调用）。 */
    fun apply(activity: Activity) {
        val decor = activity.window.decorView as? ViewGroup ?: return
        var overlay = decor.findViewWithTag<View>(TAG_DIM)
        if (overlay == null) {
            overlay = View(activity).apply {
                tag = TAG_DIM
                isFocusable = false
                isClickable = false
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            decor.addView(
                overlay,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
        }
        val alpha = ((1f - brightness(activity)) * MAX_DIM).coerceIn(0f, MAX_DIM)
        if (alpha <= 0.004f) {
            overlay.visibility = View.GONE
        } else {
            overlay.visibility = View.VISIBLE
            overlay.setBackgroundColor(Color.argb((alpha * 255f + 0.5f).toInt(), 0, 0, 0))
        }
    }
}
