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

    /** 模块卡基准边长与卡间距（dp）；2 行 × 3 列自适应。 */
    private val maxSideDp = 172
    private val gapDp = 16
    private val columns = 3

    private data class Module(
        val glyph: String,
        val title: String,
        val subtitle: String,
        val tone: Tone,
        val target: Class<*>?,
        val preview: List<String> = emptyList(),
        val category: String? = null
    )

    private val cards = mutableListOf<View>()
    /** 记住最后聚焦的模块卡，返回主界面时恢复焦点；否则方向键会跳回第一张卡。 */
    private var lastFocusedIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        DisplaySettings.apply(this)

        totalStars = findViewById(R.id.totalStars)
        totalStars.background = roundBg(Palette.amberSoft, 18f)
        findViewById<TextView>(R.id.footerTag).text =
            "识字 ${Lessons.list.size} 关 · 英语 ${EnglishLessons.list.size} 关 · " +
                "古诗词 ${ClassicLessons.list(ClassicCategory.POEM).size} 关 · " +
                "蒙学 ${ClassicLessons.list(ClassicCategory.MENGXUE).size} 关 · " +
                "童谣 ${Songs.list.size} 首"

        val rowTop = findViewById<LinearLayout>(R.id.cardRowTop)
        val rowBottom = findViewById<LinearLayout>(R.id.cardRowBottom)
        val modules = listOf(
            Module("识", "识字", "认字 · 笔顺 · 闯关", Tones.brand, LiteracyHomeActivity::class.java,
                preview = Lessons.list.take(4).map { it.char }),
            Module("A", "英语", "情景单词 · 磨耳朵", Tones.indigo, EnglishHomeActivity::class.java),
            Module("诗", "古诗词", "唐诗名篇 · 听解读", Tones.amber, ClassicsHomeActivity::class.java,
                category = ClassicsHomeActivity.CAT_POEM),
            Module("蒙", "蒙学", "三字经 · 弟子规", Tones.rose, ClassicsHomeActivity::class.java,
                category = ClassicsHomeActivity.CAT_MENGXUE),
            Module("曲", "歌曲", "童谣 · 纸艺动画", Tones.jade, SongHomeActivity::class.java),
            Module("设", "设置", "护眼亮度", Tones.slate, SettingsActivity::class.java)
        )
        modules.forEachIndexed { i, m ->
            val card = buildModuleCard(m)
            cards.add(card)
            if (i < columns) rowTop.addView(card) else rowBottom.addView(card)
        }
        rowTop.post { layoutSquareCards(rowTop, rowBottom, modules.size) }
    }

    /**
     * 正方形卡片自适应排布：基准 172dp；两行共用同一边长，
     * 按可用宽高自动收缩，并显式串好上下左右焦点。
     */
    private fun layoutSquareCards(rowTop: LinearLayout, rowBottom: LinearLayout, count: Int) {
        val availW = rowTop.width
        val rowH = minOf(rowTop.height, rowBottom.height)
        if (availW <= 0 || rowH <= 0 || count == 0) return
        val gap = dp(gapDp)
        // 每张卡左右各留 gap/2 的外边距，共 gap
        val widthSide = (availW - gap * columns) / columns
        val side = minOf(dp(maxSideDp), widthSide, rowH).coerceAtLeast(dp(96))
        for (v in cards) {
            val lp = v.layoutParams as LinearLayout.LayoutParams
            lp.width = side
            lp.height = side
            lp.setMargins(gap / 2, 0, gap / 2, 0)
            v.layoutParams = lp
        }
        // 显式焦点导航：同行左右相连，两行上下对齐，边界不越界
        for (i in cards.indices) {
            val row = i / columns
            val col = i % columns
            val right = if (col < columns - 1) i + 1 else i
            val left = if (col > 0) i - 1 else i
            val down = if (row == 0) i + columns else i
            val up = if (row > 0) i - columns else i
            cards[i].nextFocusRightId = cards[right].id
            cards[i].nextFocusLeftId = cards[left].id
            cards[i].nextFocusDownId = cards[down].id
            cards[i].nextFocusUpId = cards[up].id
        }
        restoreCardFocus()
    }

    /** 焦点恢复到上次停留的模块卡（首次进入为第一张卡）。 */
    private fun restoreCardFocus() {
        val target = cards.getOrNull(lastFocusedIndex) ?: cards.firstOrNull() ?: return
        target.post {
            if (!isFinishing && !isDestroyed && !target.isFocused) target.requestFocus()
        }
    }

    override fun onResume() {
        super.onResume()
        DisplaySettings.apply(this)
        val stars = getSharedPreferences("progress", MODE_PRIVATE).getInt("stars", 0)
        totalStars.text = "★ $stars"
        restoreCardFocus()
    }

    private fun buildModuleCard(m: Module): View {
        val side = dp(maxSideDp)
        val card = FrameLayout(this).apply {
            id = View.generateViewId()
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
            setSingleLine(true)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(2) }
        })

        // 底部：已有内容的小字预览，或「已开放 / 敬请期待」胶囊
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
            if (hasFocus) {
                val i = cards.indexOf(card)
                if (i >= 0) lastFocusedIndex = i
            }
            iconBox.background = roundBg(if (hasFocus) m.tone.main else m.tone.soft, 13f)
            icon.setTextColorInt(if (hasFocus) Palette.white else m.tone.main)
            arrow.setTextColorInt(if (hasFocus) m.tone.main else Palette.ink3)
            arrow.animate().translationX(if (hasFocus) dpf(5f) else 0f).setDuration(120).start()
        }

        card.setOnClickListener {
            if (m.target != null) {
                val intent = Intent(this, m.target)
                if (m.category != null) intent.putExtra(ClassicsHomeActivity.EXTRA_CATEGORY, m.category)
                startActivity(intent)
            } else {
                Toast.makeText(this, "「${m.title}」正在准备中，敬请期待", Toast.LENGTH_SHORT).show()
            }
        }
        return card
    }
}
