package com.workbuddy.mitvlearn

import android.app.Activity
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.roundToInt

/**
 * 设置页：护眼亮度（应用内压暗，无需系统权限，只作用于本应用）。
 * 遥控器：← → 调节亮度，返回键回到主界面。
 */
class SettingsActivity : Activity() {

    private lateinit var brightnessSlider: LevelSlider
    private lateinit var brightnessValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val btnBack = findViewById<TextView>(R.id.btnBack)
        val cardBrightness = findViewById<LinearLayout>(R.id.cardBrightness)
        val iconBrightness = findViewById<FrameLayout>(R.id.iconBrightness)
        val iconBrightnessText = findViewById<TextView>(R.id.iconBrightnessText)
        val tipTag = findViewById<TextView>(R.id.tipTag)
        brightnessSlider = findViewById(R.id.brightnessSlider)
        brightnessValue = findViewById(R.id.brightnessValue)

        // 返回首页按钮
        btnBack.makePressable(
            normalBg = roundBg(Palette.card, 14f, Palette.line, 1.2f),
            focusBg = roundBg(Palette.indigo, 14f),
            focusScale = 1.05f, normalElev = dpf(1f), focusElev = dpf(6f)
        ) { focused ->
            btnBack.setTextColorInt(if (focused) Palette.white else Palette.ink2)
        }
        btnBack.setOnClickListener { finish() }

        // 小提示卡样式
        tipTag.background = roundBg(Palette.amberSoft, 8f)
        tipTag.setTextColorInt(Palette.amberDeep)
        findViewById<LinearLayout>(R.id.tipCard).apply {
            setBgKeepPadding(roundBg(withAlpha(Palette.card, 170), 16f, Palette.line, 1.2f))
        }

        // 亮度：10 档（10% ~ 100%）
        val step = (DisplaySettings.brightness(this) * 10f).roundToInt().coerceIn(1, 10)
        brightnessSlider.max = 9
        brightnessSlider.tone = Tones.amber
        brightnessSlider.value = step - 1
        brightnessValue.text = "${step * 10}%"
        brightnessSlider.onChange = { index ->
            val percent = (index + 1) * 10
            DisplaySettings.setBrightness(this, percent / 100f)
            DisplaySettings.apply(this)
            brightnessValue.text = "$percent%"
        }
        brightnessSlider.setOnFocusChangeListener { _, focused ->
            styleCard(cardBrightness, focused)
            styleIcon(iconBrightness, iconBrightnessText, focused)
        }
        styleCard(cardBrightness, false)
        styleIcon(iconBrightness, iconBrightnessText, false)

        brightnessSlider.post { brightnessSlider.requestFocus() }
    }

    override fun onResume() {
        super.onResume()
        DisplaySettings.apply(this)
    }

    private fun styleCard(card: LinearLayout, focused: Boolean) {
        card.background = roundBg(
            Palette.card, 22f,
            if (focused) Palette.indigo else Palette.line,
            if (focused) 2.6f else 1.2f
        )
        card.elevation = if (focused) dpf(10f) else dpf(3f)
        val s = if (focused) 1.02f else 1f
        card.scaleX = s
        card.scaleY = s
    }

    private fun styleIcon(box: FrameLayout, label: TextView, focused: Boolean) {
        box.background = roundBg(if (focused) Palette.indigo else Tones.amber.soft, 15f)
        label.setTextColorInt(if (focused) Palette.white else Tones.amber.deep)
    }
}
