package com.workbuddy.mitvlearn

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/**
 * 识字乐园首页：
 *  - 先选择「学习模式 / 闯关模式」，再选关卡进入；进入关卡后默认使用所选模式
 *  - 10 关以 2 行 × 5 列展示，保持单屏不滚动
 */
class LiteracyHomeActivity : Activity() {

    companion object {
        const val MODE_LEARN = 0
        const val MODE_QUIZ = 1
        private const val COLUMNS = 5
    }

    private lateinit var audio: AudioManager
    private lateinit var starsChip: TextView
    private lateinit var progressText: TextView
    private lateinit var learnedTag: TextView
    private lateinit var segments: LinearLayout
    private lateinit var rowTop: LinearLayout
    private lateinit var rowBottom: LinearLayout

    private lateinit var modeLearn: LinearLayout
    private lateinit var modeQuiz: LinearLayout
    private lateinit var modeLearnIcon: FrameLayout
    private lateinit var modeQuizIcon: FrameLayout
    private lateinit var modeLearnTitle: TextView
    private lateinit var modeQuizTitle: TextView
    private lateinit var modeLearnSub: TextView
    private lateinit var modeQuizSub: TextView
    private lateinit var checkLearn: TextView
    private lateinit var checkQuiz: TextView

    private var selectedMode = MODE_LEARN
    private var focusIndex = 0
    private var firstResume = true
    private val cards = mutableListOf<View>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_literacy_home)
        audio = AudioManager(this)

        // 开场：第一句 → 延时 6 秒 → 第二句
        audio.playSequence("intro_01", 6000L, "intro_02")

        selectedMode = getSharedPreferences("progress", Context.MODE_PRIVATE)
            .getInt("home_mode", MODE_LEARN)
            .let { if (it == MODE_QUIZ) MODE_QUIZ else MODE_LEARN }

        styleStatic()
        setupModeCards()
        buildSegments()
    }

    override fun onResume() {
        super.onResume()
        refresh(focusGrid = !firstResume)
        if (firstResume) {
            firstResume = false
            val target = if (selectedMode == MODE_QUIZ) modeQuiz else modeLearn
            target.post { target.requestFocus() }
        }
    }

    private fun styleStatic() {
        findViewById<FrameLayout>(R.id.brandMark).apply {
            background = roundBg(Palette.brand, 14f)
            elevation = dpf(4f)
        }
        starsChip = findViewById(R.id.starsChip)
        starsChip.background = roundBg(Palette.amberSoft, 15f)

        findViewById<LinearLayout>(R.id.heroCard).apply {
            setBgKeepPadding(roundBg(Palette.card, 22f, Palette.line, 1.2f))
            elevation = dpf(3f)
        }
        findViewById<TextView>(R.id.heroTag).apply {
            setBgKeepPadding(roundBg(Palette.jadeSoft, 9f))
            setTextColorInt(Palette.jadeDeep)
        }
        findViewById<LinearLayout>(R.id.progressCard).apply {
            setBgKeepPadding(roundBg(Palette.card, 18f, Palette.line, 1.2f))
            elevation = dpf(2f)
        }
        progressText = findViewById(R.id.progressText)
        learnedTag = findViewById(R.id.learnedTag)
        segments = findViewById(R.id.progressSegments)
        rowTop = findViewById(R.id.levelRowTop)
        rowBottom = findViewById(R.id.levelRowBottom)

        modeLearn = findViewById(R.id.modeLearn)
        modeQuiz = findViewById(R.id.modeQuiz)
        modeLearnIcon = findViewById(R.id.modeLearnIcon)
        modeQuizIcon = findViewById(R.id.modeQuizIcon)
        modeLearnTitle = findViewById(R.id.modeLearnTitle)
        modeQuizTitle = findViewById(R.id.modeQuizTitle)
        modeLearnSub = findViewById(R.id.modeLearnSub)
        modeQuizSub = findViewById(R.id.modeQuizSub)
        checkLearn = findViewById(R.id.checkLearn)
        checkQuiz = findViewById(R.id.checkQuiz)
    }

    // ---------------- 模式选择 ----------------

    private fun setupModeCards() {
        modeLearn.setOnClickListener { selectMode(MODE_LEARN) }
        modeQuiz.setOnClickListener { selectMode(MODE_QUIZ) }
        val listener = View.OnFocusChangeListener { v, hasFocus ->
            styleModeCards(if (hasFocus) v else currentlyFocusedModeCard())
        }
        modeLearn.setOnFocusChangeListener(listener)
        modeQuiz.setOnFocusChangeListener(listener)
        // 明确接管「下」键：从模式选择直接落到关卡网格（避免焦点搜索在不同电视固件上的差异）
        val downKey = View.OnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN && event.action == KeyEvent.ACTION_DOWN) {
                focusLevelCard()
                true
            } else false
        }
        modeLearn.setOnKeyListener(downKey)
        modeQuiz.setOnKeyListener(downKey)
        styleModeCards(null)
    }

    private fun focusLevelCard() {
        val target = cards.getOrNull(focusIndex.coerceIn(0, (cards.size - 1).coerceAtLeast(0)))
            ?: cards.firstOrNull()
        target?.requestFocus()
    }

    private fun currentlyFocusedModeCard(): View? = when {
        modeLearn.isFocused -> modeLearn
        modeQuiz.isFocused -> modeQuiz
        else -> null
    }

    private fun selectMode(mode: Int) {
        if (selectedMode == mode) return
        selectedMode = mode
        getSharedPreferences("progress", Context.MODE_PRIVATE)
            .edit().putInt("home_mode", mode).apply()
        styleModeCards(currentlyFocusedModeCard())
        // 让「下」键直接落到关卡网格
        val target = cards.getOrNull(focusIndex) ?: cards.firstOrNull()
        modeLearn.nextFocusDownId = target?.id ?: View.NO_ID
        modeQuiz.nextFocusDownId = target?.id ?: View.NO_ID
    }

    private fun styleModeCards(focused: View?) {
        val learnSelected = selectedMode == MODE_LEARN
        styleOneMode(
            modeLearn, modeLearnIcon, modeLearnTitle, modeLearnSub, checkLearn,
            Tones.jade, learnSelected, focused === modeLearn
        )
        styleOneMode(
            modeQuiz, modeQuizIcon, modeQuizTitle, modeQuizSub, checkQuiz,
            Tones.indigo, !learnSelected, focused === modeQuiz
        )
    }

    private fun styleOneMode(
        card: View, icon: View, title: TextView, sub: TextView, check: TextView,
        tone: Tone, selected: Boolean, focused: Boolean
    ) {
        val bg = when {
            selected && focused -> roundBg(tone.soft, 15f, tone.main, 3f)
            selected -> roundBg(tone.soft, 15f, tone.main, 2f)
            focused -> roundBg(Palette.white, 15f, tone.main, 2.4f)
            else -> roundBg(Palette.card, 15f, Palette.line, 1.2f)
        }
        card.setBgKeepPadding(bg)
        card.elevation = dpf(when {
            focused -> 10f
            selected -> 5f
            else -> 2f
        })
        val scale = if (focused) 1.03f else 1f
        card.scaleX = scale
        card.scaleY = scale
        icon.setBgKeepPadding(roundBg(tone.main, 11f))
        title.setTextColorInt(if (selected) tone.deep else Palette.ink)
        sub.setTextColorInt(if (selected) withAlpha(tone.deep, 200) else Palette.ink3)
        check.visibility = if (selected) View.VISIBLE else View.INVISIBLE
        check.setTextColorInt(tone.deep)
        check.setBgKeepPadding(roundBg(Palette.white, 9f, withAlpha(tone.main, 90), 1.2f))
    }

    // ---------------- 进度与关卡网格 ----------------

    private fun buildSegments() {
        segments.removeAllViews()
        Lessons.list.forEach { _ ->
            val seg = View(this)
            val lp = LinearLayout.LayoutParams(0, dp(8), 1f)
            lp.setMargins(dp(3), 0, dp(3), 0)
            seg.layoutParams = lp
            segments.addView(seg)
        }
    }

    private fun refresh(focusGrid: Boolean) {
        val prefs = getSharedPreferences("progress", Context.MODE_PRIVATE)
        val stars = prefs.getInt("stars", 0)
        starsChip.text = "★ $stars"

        val doneFlags = Lessons.list.map { prefs.getBoolean("done_${it.char}", false) }
        val doneCount = doneFlags.count { it }
        progressText.text = "$doneCount / ${Lessons.list.size} 关"
        learnedTag.text = "已学会 $doneCount 关"

        for (i in 0 until segments.childCount) {
            val done = doneFlags.getOrElse(i) { false }
            val current = !done && (i == 0 || doneFlags[i - 1])
            val color = when {
                done -> Palette.jade
                current -> withAlpha(Palette.jade, 70)
                else -> 0xFFEAE3D6.toInt()
            }
            segments.getChildAt(i).background = roundBg(color, 4f)
        }

        buildGrid(doneFlags, focusGrid)
    }

    private fun buildGrid(doneFlags: List<Boolean>, focusGrid: Boolean) {
        rowTop.removeAllViews()
        rowBottom.removeAllViews()
        cards.clear()
        val currentIndex = doneFlags.indexOfFirst { !it }.let { if (it < 0) Lessons.list.size - 1 else it }

        val rows = listOf(rowTop, rowBottom)
        Lessons.list.forEachIndexed { index, lesson ->
            val done = doneFlags.getOrElse(index) { false }
            val isCurrent = index == currentIndex && !done
            val card = buildLevelCard(index, lesson, done, isCurrent)
            rows[index / COLUMNS].addView(card)
            cards.add(card)
        }
        // 若某行不满 5 个，用占位视图保持列宽一致
        rows.forEach { row ->
            val used = row.childCount
            for (i in used until COLUMNS) {
                row.addView(View(this), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
            }
        }

        val target = focusIndex.coerceIn(0, cards.size - 1)
        val focusCard = cards[target]
        val firstCard = cards.firstOrNull()
        modeLearn.nextFocusDownId = (cards.getOrNull(currentIndex) ?: firstCard)?.id ?: View.NO_ID
        modeQuiz.nextFocusDownId = modeLearn.nextFocusDownId

        if (focusGrid) {
            focusCard.post { if (!isFinishing && !modeLearn.hasFocus() && !modeQuiz.hasFocus()) focusCard.requestFocus() }
        }
    }

    private fun buildLevelCard(index: Int, lesson: Lesson, done: Boolean, current: Boolean): View {
        val card = LinearLayout(this).apply {
            id = View.generateViewId()
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }
            setPadding(dp(6), dp(5), dp(6), dp(5))
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        topRow.addView(TextView(this).apply {
            text = "第 ${index + 1} 关"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(lesson.tint.deep)
            setBgKeepPadding(roundBg(lesson.tint.soft, 8f))
            setPadding(dp(8), dp(3), dp(8), dp(3))
        })

        topRow.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))

        val statusTone = when {
            done -> Tones.jade
            current -> Tones.indigo
            else -> Tone(0xFFF2EDE3.toInt(), Palette.ink3, Palette.ink3)
        }
        val statusText = when {
            done -> "已学会"
            current -> "进行中"
            else -> "未开始"
        }
        topRow.addView(TextView(this).apply {
            text = statusText
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(if (done || current) statusTone.deep else Palette.ink3)
            setBgKeepPadding(roundBg(statusTone.soft, 8f))
            setPadding(dp(7), dp(3), dp(7), dp(3))
        })
        card.addView(topRow)

        val tile = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(56), dp(56)).apply {
                topMargin = dp(3)
                bottomMargin = dp(1)
            }
            background = roundBg(lesson.tint.soft, 16f, withAlpha(lesson.tint.main, 46), 1.3f)
        }
        tile.addView(TextView(this).apply {
            text = lesson.char
            textSize = 31f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(Palette.ink)
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        })
        card.addView(tile)

        card.addView(TextView(this).apply {
            text = lesson.pinyin
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(lesson.tint.deep)
            gravity = Gravity.CENTER
        })

        val normal = roundBg(Palette.card, 20f, Palette.line, 1.2f)
        val focused = roundBg(Palette.card, 20f, lesson.tint.main, 2.6f)
        card.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.005f, normalElev = dpf(2f), focusElev = dpf(10f)
        ) { hasFocus ->
            if (hasFocus) {
                focusIndex = index
                // 第一行向上回到模式卡；第二行向上交给 OnKeyListener 回到正上方同列卡片
                card.nextFocusUpId = if (index < COLUMNS) {
                    if (selectedMode == MODE_QUIZ) R.id.modeQuiz else R.id.modeLearn
                } else View.NO_ID
            }
        }
        // 显式接管上下键：保证「第二行按上 → 正上方同列卡片」「第一行按上 → 模式卡」「第一行按下 → 正下方同列卡片」
        card.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> {
                    val target = if (index >= COLUMNS) cards.getOrNull(index - COLUMNS)
                    else if (selectedMode == MODE_QUIZ) modeQuiz else modeLearn
                    if (target != null) { target.requestFocus(); true } else false
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    val target = cards.getOrNull(index + COLUMNS)
                    if (target != null) { target.requestFocus(); true } else false
                }
                else -> false
            }
        }
        card.setOnClickListener {
            startActivity(Intent(this, LessonActivity::class.java).apply {
                putExtra("index", index)
                putExtra("mode", selectedMode)
            })
        }
        return card
    }

    override fun onDestroy() {
        super.onDestroy()
        audio.release()
    }
}
