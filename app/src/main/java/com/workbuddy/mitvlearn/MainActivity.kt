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

    /** 正方形模块卡的基准边长与卡间距（dp）。 */
    private val maxSideDp = 158
    private val gapDp = 16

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
        DisplaySettings.apply(this)

        totalStars = findViewById(R.id.totalStars)
        totalStars.background = roundBg(Palette.amberSoft, 18f)

        val row = findViewById<LinearLayout>(R.id.cardRow)
        val modules = listOf(
            Module("识", "识字", "认字 · 笔顺 · 闯关", Tones.brand, LiteracyHomeActivity::class.java,
                preview = Lessons.list.take(4).map { it.char }),
            Module("A", "英语", "情景单词 · 磨耳朵", Tones.indigo, EnglishLessonActivity::class.java),
            Module("曲", "歌曲", "儿歌 · 律动", Tones.jade, null),
            Module("设", "设置", "护眼亮度", Tones.amber, SettingsActivity::class.java)
        )
        modules.forEach { row.addView(buildModuleCard(it)) }
        row.post { layoutSquareCards(row, modules.size) }
    }

    /**
     * 正方形卡片自适应排布：基准 158dp；类别增多时自动缩小，
     * 保证一行能容纳更多大类（当前 4 个，最多可容 6 个而无需改布局）。
     */
    private fun layoutSquareCards(row: LinearLayout, count: Int) {
        val avail = row.width
        if (avail <= 0 || count == 0) return
        val gap = dp(gapDp)
        val side = minOf(dp(maxSideDp), (avail - gap * count) / count)
        if (side <= 0) return
        for (i in 0 until row.childCount) {
            val v = row.getChildAt(i)
            val lp = v.layoutParams as LinearLayout.LayoutParams
            if (lp.width != side || lp.height != side) {
                lp.width = side
                lp.height = side
                v.layoutParams = lp
            }
        }
        row.getChildAt(0).post { row.getChildAt(0).requestFocus() }
    }

    override fun onResume() {
        super.onResume()
        DisplaySettings.apply(this)
        val stars = getSharedPreferences("progress", MODE_PRIVATE).getInt("stars", 0)
        totalStars.text = "★ $stars"
    }

    private fun buildModuleCard(m: Module): View {
        val side = dp(maxSideDp)
        val card = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(side, side).apply {
                setMargins(dp(gapDp / 2), 0, dp(gapDp / 2), 0)
            }
            setPadding(dp(14), dp(12), dp(14), dp(12))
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
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
            background = roundBg(m.tone.soft, 13f)
        }
        val icon = TextView(this).apply {
            text = m.glyph
            textSize = 21f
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
            textSize = 16f
            setTextColorInt(Palette.ink3)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        topRow.addView(arrow)
        content.addView(topRow)

        // 弹性留白
        content.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))

        content.addView(TextView(this).apply {
            text = m.title
            textSize = 21f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(Palette.ink)
        })

        content.addView(TextView(this).apply {
            text = m.subtitle
            textSize = 12f
            setTextColorInt(Palette.ink2)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(2) }
        })

        // 底部：已有内容的小字预览，或「敬请期待」胶囊
        if (m.preview.isNotEmpty()) {
            val previewRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(8) }
            }
            m.preview.forEachIndexed { i, ch ->
                val lesson = Lessons.list.getOrNull(i)
                val soft = lesson?.tint?.soft ?: m.tone.soft
                val deep = lesson?.tint?.deep ?: m.tone.deep
                previewRow.addView(TextView(this).apply {
                    text = ch
                    textSize = 13f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColorInt(deep)
                    gravity = Gravity.CENTER
                    setBgKeepPadding(roundBg(soft, 8f, withAlpha(deep, 46), 1.2f))
                    val lp = LinearLayout.LayoutParams(dp(28), dp(28))
                    lp.setMargins(if (i == 0) 0 else dp(5), 0, 0, 0)
                    layoutParams = lp
                })
            }
            content.addView(previewRow)
        } else {
            content.addView(TextView(this).apply {
                text = if (m.target != null) "已开放" else "敬请期待"
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setTextColorInt(m.tone.deep)
                setBgKeepPadding(roundBg(m.tone.soft, 11f))
                setPadding(dp(10), dp(4), dp(10), dp(4))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(8) }
            })
        }

        card.addView(content)

        val normal = roundBg(Palette.card, 22f, Palette.line, 1.2f)
        val focused = roundBg(Palette.card, 22f, m.tone.main, 2.6f)
        card.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.05f, normalElev = dpf(3f), focusElev = dpf(18f)
        ) { hasFocus ->
            iconBox.background = roundBg(if (hasFocus) m.tone.main else m.tone.soft, 13f)
            icon.setTextColorInt(if (hasFocus) Palette.white else m.tone.main)
            arrow.setTextColorInt(if (hasFocus) m.tone.main else Palette.ink3)
            arrow.animate().translationX(if (hasFocus) dpf(5f) else 0f).setDuration(120).start()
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
