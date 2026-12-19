package com.workbuddy.mitvlearn

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var totalStars: TextView

    private data class Module(
        val glyph: String,
        val title: String,
        val subtitle: String,
        val tone: Tone,
        val target: Class<*>?,
        val preview: List<String> = emptyList()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<FrameLayout>(R.id.brandMark).apply {
            background = roundBg(Palette.brand, 18f)
            elevation = dpf(6f)
        }

        totalStars = findViewById(R.id.totalStars)
        totalStars.background = roundBg(Palette.amberSoft, 18f)

        val row = findViewById<LinearLayout>(R.id.cardRow)
        val modules = listOf(
            Module("识", "识字", "认字 · 笔顺 · 闯关", Tones.brand, LiteracyHomeActivity::class.java,
                preview = Lessons.list.map { it.char }),
            Module("A", "英语", "字母 · 单词", Tones.indigo, null),
            Module("曲", "歌曲", "儿歌 · 律动", Tones.jade, null),
            Module("设", "设置", "音量 · 亮度", Tones.amber, null)
        )
        modules.forEach { row.addView(buildModuleCard(it)) }
        row.post { if (row.childCount > 0) row.getChildAt(0).requestFocus() }
    }

    override fun onResume() {
        super.onResume()
        val stars = getSharedPreferences("progress", MODE_PRIVATE).getInt("stars", 0)
        totalStars.text = "★ $stars"
    }

    private fun buildModuleCard(m: Module): View {
        val card = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                setMargins(dp(9), 0, dp(9), 0)
            }
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // 顶行：图标方块 + 箭头
        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        val iconBox = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))
            background = roundBg(m.tone.soft, 17f)
        }
        val icon = TextView(this).apply {
            text = m.glyph
            textSize = 27f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(m.tone.main)
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        iconBox.addView(icon)
        topRow.addView(iconBox)
        topRow.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        val arrow = TextView(this).apply {
            text = "→"
            textSize = 20f
            setTextColorInt(Palette.ink3)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        topRow.addView(arrow)
        content.addView(topRow)

        // 中部预览
        val previewBox = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        if (m.preview.isNotEmpty()) {
            val previewRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER
                )
            }
            m.preview.forEachIndexed { i, ch ->
                val lesson = Lessons.list.getOrNull(i)
                val soft = lesson?.tint?.soft ?: m.tone.soft
                val deep = lesson?.tint?.deep ?: m.tone.deep
                previewRow.addView(TextView(this).apply {
                    text = ch
                    textSize = 19f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColorInt(deep)
                    gravity = Gravity.CENTER
                    setBgKeepPadding(roundBg(soft, 12f, withAlpha(deep, 46), 1.4f))
                    val lp = LinearLayout.LayoutParams(dp(40), dp(40))
                    lp.setMargins(if (i == 0) 0 else dp(6), 0, 0, 0)
                    layoutParams = lp
                })
            }
            previewBox.addView(previewRow)
        } else {
            previewBox.addView(TextView(this).apply {
                text = "敬请期待"
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColorInt(m.tone.deep)
                setBgKeepPadding(roundBg(m.tone.soft, 14f))
                setPadding(dp(16), dp(7), dp(16), dp(7))
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER
                )
            })
        }
        content.addView(previewBox)

        content.addView(TextView(this).apply {
            text = m.title
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(Palette.ink)
        })

        content.addView(TextView(this).apply {
            text = m.subtitle
            textSize = 15f
            setTextColorInt(Palette.ink2)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(4) }
        })

        card.addView(content)

        val normal = roundBg(Palette.card, 26f, Palette.line, 1.2f)
        val focused = roundBg(Palette.card, 26f, m.tone.main, 2.6f)
        card.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.04f, normalElev = dpf(3f), focusElev = dpf(18f)
        ) { hasFocus ->
            iconBox.background = roundBg(if (hasFocus) m.tone.main else m.tone.soft, 17f)
            icon.setTextColorInt(if (hasFocus) Palette.white else m.tone.main)
            arrow.setTextColorInt(if (hasFocus) m.tone.main else Palette.ink3)
            arrow.animate().translationX(if (hasFocus) dpf(6f) else 0f).setDuration(120).start()
        }

        card.setOnClickListener {
            if (m.target != null) {
                startActivity(Intent(this, m.target))
            } else {
                Toast.makeText(this, "「${m.title}」正在准备中，敬请期待", Toast.LENGTH_SHORT).show()
            }
        }
        return card
    }
}
