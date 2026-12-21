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
 * 古诗词 / 蒙学首页（两者共用，按 category 参数区分，结构与「英语乐园」一致）：
 *  - 顶部老师开场卡 + 右侧当前进度快捷进入卡
 *  - 模式选择：学习模式 / 闯关模式 / 闯关提示开关（读前两字 ↔ 不提示）
 *  - 关卡网格（每页最多 10 关，2 行 × 5 列）+ 分页
 */
class ClassicsHomeActivity : Activity() {

    companion object {
        const val EXTRA_CATEGORY = "category"
        const val CAT_POEM = "poem"
        const val CAT_MENGXUE = "mengxue"

        const val MODE_LEARN = 0
        const val MODE_QUIZ = 1
        const val PREF_MODE = "cl_home_mode"
        const val PREF_HINT = "cl_hint_on"
        private const val COLUMNS = 5
        private const val PAGE_SIZE = 10
    }

    private lateinit var starsChip: TextView
    private lateinit var progressText: TextView
    private lateinit var learnedTag: TextView
    private lateinit var segments: LinearLayout
    private lateinit var rowTop: LinearLayout
    private lateinit var rowBottom: LinearLayout

    private lateinit var progressJump: LinearLayout
    private lateinit var jumpTag: TextView
    private lateinit var jumpTitle: TextView
    private lateinit var jumpSub: TextView
    private lateinit var jumpTile: FrameLayout
    private lateinit var jumpWord: TextView

    private lateinit var modeLearn: LinearLayout
    private lateinit var modeQuiz: LinearLayout
    private lateinit var hintCard: LinearLayout
    private lateinit var modeLearnIcon: FrameLayout
    private lateinit var modeQuizIcon: FrameLayout
    private lateinit var hintIcon: FrameLayout
    private lateinit var modeLearnIconText: TextView
    private lateinit var modeQuizIconText: TextView
    private lateinit var hintIconText: TextView
    private lateinit var modeLearnTitle: TextView
    private lateinit var modeQuizTitle: TextView
    private lateinit var hintTitle: TextView
    private lateinit var modeLearnSub: TextView
    private lateinit var modeQuizSub: TextView
    private lateinit var hintSub: TextView
    private lateinit var checkLearn: TextView
    private lateinit var checkQuiz: TextView
    private lateinit var hintState: TextView

    private lateinit var pagerPrev: TextView
    private lateinit var pagerNext: TextView
    private lateinit var pagerInfo: TextView

    private var category = ClassicCategory.POEM
    private var catKey = CAT_POEM
    private var lessons: List<ClassicLesson> = emptyList()
    private var tone: Tone = Tones.amber

    private var selectedMode = MODE_LEARN
    private var focusIndex = 0
    private var page = 0
    private var pageCount = 1
    private var firstResume = true
    private var lastTopFocus: View? = null
    private val cards = mutableListOf<View>()

    private fun prefs() = getSharedPreferences("progress", Context.MODE_PRIVATE)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_classics_home)
        DisplaySettings.apply(this)

        category = if (intent.getStringExtra(EXTRA_CATEGORY) == CAT_MENGXUE) {
            ClassicCategory.MENGXUE
        } else {
            ClassicCategory.POEM
        }
        catKey = if (category == ClassicCategory.MENGXUE) CAT_MENGXUE else CAT_POEM
        lessons = ClassicLessons.list(category)
        tone = if (category == ClassicCategory.MENGXUE) Tones.rose else Tones.amber

        selectedMode = prefs().getInt(PREF_MODE, MODE_LEARN)
            .let { if (it == MODE_QUIZ) MODE_QUIZ else MODE_LEARN }
        pageCount = ((lessons.size + PAGE_SIZE - 1) / PAGE_SIZE).coerceAtLeast(1)

        applyCategoryTexts()
        styleStatic()
        setupProgressJump()
        setupModeCards()
        setupPager()
        buildSegments()
        styleModeCards(null)
    }

    private fun applyCategoryTexts() {
        findViewById<TextView>(R.id.homeTitle).text =
            if (category == ClassicCategory.POEM) "古诗词乐园" else "蒙学乐园"
        findViewById<TextView>(R.id.homeSubtitle).text =
            if (category == ClassicCategory.POEM) "读诗文 · 听解读 · 亲子闯关" else "读经典 · 听解读 · 亲子闯关"
        findViewById<TextView>(R.id.heroTag).apply {
            text = if (category == ClassicCategory.POEM) "古诗老师 · 开场" else "蒙学老师 · 开场"
            setTextColorInt(tone.deep)
            setBgKeepPadding(roundBg(tone.soft, 8f))
        }
        findViewById<TextView>(R.id.heroHeadline).text =
            if (category == ClassicCategory.POEM) "一首小诗，读三遍就会啦。" else "读一读经典，懂礼貌，知规矩。"
        findViewById<TextView>(R.id.heroSub).text =
            if (category == ClassicCategory.POEM) "每关带拼音和解读：先听一听，再跟着读。"
            else "三字经 · 弟子规 · 小儿语，每关一小节。"
    }

    override fun onResume() {
        super.onResume()
        DisplaySettings.apply(this)
        refresh(focusGrid = !firstResume)
        styleModeCards(currentlyFocusedModeCard())
        if (firstResume) {
            firstResume = false
            val target = if (selectedMode == MODE_QUIZ) modeQuiz else modeLearn
            target.post { target.requestFocus() }
        }
    }

    private fun hintOn(): Boolean = prefs().getBoolean(PREF_HINT, true)

    private fun styleStatic() {
        starsChip = findViewById(R.id.starsChip)
        starsChip.background = roundBg(Palette.amberSoft, 15f)

        findViewById<LinearLayout>(R.id.heroCard).apply {
            setBgKeepPadding(roundBg(Palette.card, 20f, Palette.line, 1.2f))
            elevation = dpf(3f)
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

        progressJump = findViewById(R.id.progressJump)
        jumpTag = findViewById(R.id.jumpTag)
        jumpTitle = findViewById(R.id.jumpTitle)
        jumpSub = findViewById(R.id.jumpSub)
        jumpTile = findViewById(R.id.jumpTile)
        jumpWord = findViewById(R.id.jumpWord)

        modeLearn = findViewById(R.id.modeLearn)
        modeQuiz = findViewById(R.id.modeQuiz)
        hintCard = findViewById(R.id.hintCard)
        modeLearnIcon = findViewById(R.id.modeLearnIcon)
        modeQuizIcon = findViewById(R.id.modeQuizIcon)
        hintIcon = findViewById(R.id.hintIcon)
        modeLearnIconText = findViewById(R.id.modeLearnIconText)
        modeQuizIconText = findViewById(R.id.modeQuizIconText)
        hintIconText = findViewById(R.id.hintIconText)
        modeLearnTitle = findViewById(R.id.modeLearnTitle)
        modeQuizTitle = findViewById(R.id.modeQuizTitle)
        hintTitle = findViewById(R.id.hintTitle)
        modeLearnSub = findViewById(R.id.modeLearnSub)
        modeQuizSub = findViewById(R.id.modeQuizSub)
        hintSub = findViewById(R.id.hintSub)
        checkLearn = findViewById(R.id.checkLearn)
        checkQuiz = findViewById(R.id.checkQuiz)
        hintState = findViewById(R.id.hintState)

        pagerPrev = findViewById(R.id.pagerPrev)
        pagerNext = findViewById(R.id.pagerNext)
        pagerInfo = findViewById(R.id.pagerInfo)
    }

    // ---------------- 当前进度快捷卡 ----------------

    private fun setupProgressJump() {
        progressJump.setOnFocusChangeListener { _, hasFocus -> styleJumpCard(hasFocus) }
        progressJump.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    val target = lastTopFocus ?: if (selectedMode == MODE_QUIZ) modeQuiz else modeLearn
                    target.requestFocus()
                    true
                }
                // 进度卡在右上角：左右分别回到模式卡最左 / 提示卡最右，避免按右键无反应
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    modeLearn.requestFocus()
                    true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    hintCard.requestFocus()
                    true
                }
                else -> false
            }
        }
        progressJump.setOnClickListener {
            openLesson(continueIndex(), selectedMode)
        }
        styleJumpCard(false)
    }

    /** 第一个还没学会的关卡；全部通关后回到上一次停留的关卡。 */
    private fun continueIndex(): Int {
        val p = prefs()
        val firstUndone = lessons.indices.firstOrNull { !p.getBoolean(doneKey(lessons[it].id), false) }
        if (firstUndone != null) return firstUndone
        return p.getInt("last_cl_index_$catKey", lessons.size - 1).coerceIn(0, lessons.size - 1)
    }

    private fun doneKey(id: String) = "classic_done_$id"

    private fun styleJumpCard(focused: Boolean) {
        val bg = if (focused) {
            roundBg(tone.main, 18f, tone.deep, 2f)
        } else {
            roundBg(tone.soft, 18f, tone.main, 1.6f, 110)
        }
        progressJump.setBgKeepPadding(bg)
        progressJump.elevation = dpf(if (focused) 11f else 3f)
        val s = if (focused) 1.02f else 1f
        progressJump.scaleX = s
        progressJump.scaleY = s

        jumpTag.setTextColorInt(if (focused) withAlpha(Palette.white, 215) else tone.deep)
        jumpTitle.setTextColorInt(if (focused) Palette.white else Palette.ink)
        jumpSub.setTextColorInt(if (focused) withAlpha(Palette.white, 225) else Palette.ink2)
        jumpTile.setBgKeepPadding(roundBg(Palette.white, 14f))
        jumpWord.setTextColorInt(tone.deep)
    }

    private fun updateJumpCard(doneFlags: List<Boolean>) {
        val allDone = doneFlags.isNotEmpty() && doneFlags.all { it }
        val idx = continueIndex()
        val lesson = lessons[idx]
        jumpTag.text = if (allDone) "全部通关" else "当前进度"
        jumpTitle.text = "第 ${idx + 1} 关 · ${lesson.title}"
        jumpSub.text = if (allDone) "按确定复习上次停留关卡" else "按确定直接继续这一关"
        jumpWord.text = "${lesson.lines.size} 句"
    }

    // ---------------- 模式 / 提示选择 ----------------

    private fun setupModeCards() {
        modeLearn.setOnClickListener { selectMode(MODE_LEARN) }
        modeQuiz.setOnClickListener { selectMode(MODE_QUIZ) }
        hintCard.setOnClickListener { toggleHint() }

        val focusListener = View.OnFocusChangeListener { v, hasFocus ->
            if (hasFocus) lastTopFocus = v
            styleModeCards(if (hasFocus) v else currentlyFocusedModeCard())
        }
        modeLearn.setOnFocusChangeListener(focusListener)
        modeQuiz.setOnFocusChangeListener(focusListener)
        hintCard.setOnFocusChangeListener(focusListener)

        val keyListener = View.OnKeyListener { v, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@OnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> {
                    progressJump.requestFocus()
                    true
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    focusLevelCard()
                    true
                }
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    when (v.id) {
                        R.id.modeQuiz -> modeLearn.requestFocus()
                        R.id.hintCard -> modeQuiz.requestFocus()
                    }
                    true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    when (v.id) {
                        R.id.modeLearn -> modeQuiz.requestFocus()
                        R.id.modeQuiz -> hintCard.requestFocus()
                    }
                    true
                }
                else -> false
            }
        }
        modeLearn.setOnKeyListener(keyListener)
        modeQuiz.setOnKeyListener(keyListener)
        hintCard.setOnKeyListener(keyListener)
    }

    private fun focusLevelCard() {
        val target = cards.firstOrNull { it.tag == focusIndex } ?: cards.firstOrNull()
        target?.requestFocus()
    }

    private fun currentlyFocusedModeCard(): View? = when {
        modeLearn.isFocused -> modeLearn
        modeQuiz.isFocused -> modeQuiz
        hintCard.isFocused -> hintCard
        else -> null
    }

    private fun selectMode(mode: Int) {
        if (selectedMode == mode) return
        selectedMode = mode
        prefs().edit().putInt(PREF_MODE, mode).apply()
        styleModeCards(currentlyFocusedModeCard())
    }

    private fun toggleHint() {
        val next = !hintOn()
        prefs().edit().putBoolean(PREF_HINT, next).apply()
        styleModeCards(currentlyFocusedModeCard())
    }

    private fun styleModeCards(focused: View?) {
        val learnSelected = selectedMode == MODE_LEARN
        styleOneMode(
            modeLearn, modeLearnIcon, modeLearnIconText, modeLearnTitle, modeLearnSub, checkLearn,
            learnSelected, focused === modeLearn
        )
        styleOneMode(
            modeQuiz, modeQuizIcon, modeQuizIconText, modeQuizTitle, modeQuizSub, checkQuiz,
            !learnSelected, focused === modeQuiz
        )
        styleHintCard(focused === hintCard)
    }

    private fun styleOneMode(
        card: View, icon: View, iconText: TextView, title: TextView, sub: TextView, check: TextView,
        selected: Boolean, focused: Boolean
    ) {
        val bg = when {
            focused -> roundBg(tone.main, 15f, tone.deep, 2f)
            selected -> roundBg(tone.soft, 15f, tone.main, 1.8f)
            else -> roundBg(Palette.card, 15f, Palette.line, 1.2f)
        }
        card.setBgKeepPadding(bg)
        card.elevation = dpf(when {
            focused -> 11f
            selected -> 4f
            else -> 2f
        })
        val scale = if (focused) 1.02f else 1f
        card.scaleX = scale
        card.scaleY = scale

        val iconBg = when {
            focused -> roundBg(withAlpha(Palette.white, 238), 11f)
            selected -> roundBg(tone.main, 11f)
            else -> roundBg(0xFFEDE7DC.toInt(), 11f)
        }
        icon.setBgKeepPadding(iconBg)
        iconText.setTextColorInt(when {
            focused -> tone.deep
            selected -> Palette.white
            else -> Palette.ink2
        })
        title.setTextColorInt(when {
            focused -> Palette.white
            selected -> tone.deep
            else -> Palette.ink
        })
        sub.setTextColorInt(when {
            focused -> withAlpha(Palette.white, 220)
            selected -> withAlpha(tone.deep, 205)
            else -> Palette.ink3
        })
        check.visibility = if (selected) View.VISIBLE else View.INVISIBLE
        check.setTextColorInt(tone.deep)
        check.setBgKeepPadding(
            if (focused) roundBg(withAlpha(Palette.white, 240), 9f)
            else roundBg(Palette.white, 9f, withAlpha(tone.main, 90), 1.2f)
        )
    }

    /** 提示开关卡：开启=主题浅色选中态；关闭=白底未选态；聚焦一律主题实心白字。 */
    private fun styleHintCard(focused: Boolean) {
        val on = hintOn()
        val bg = when {
            focused -> roundBg(tone.main, 15f, tone.deep, 2f)
            on -> roundBg(tone.soft, 15f, tone.main, 1.8f)
            else -> roundBg(Palette.card, 15f, Palette.line, 1.2f)
        }
        hintCard.setBgKeepPadding(bg)
        hintCard.elevation = dpf(when {
            focused -> 11f
            on -> 4f
            else -> 2f
        })
        val scale = if (focused) 1.02f else 1f
        hintCard.scaleX = scale
        hintCard.scaleY = scale

        hintIcon.setBgKeepPadding(
            when {
                focused -> roundBg(withAlpha(Palette.white, 238), 11f)
                on -> roundBg(tone.main, 11f)
                else -> roundBg(0xFFEDE7DC.toInt(), 11f)
            }
        )
        hintIconText.setTextColorInt(
            when {
                focused -> tone.deep
                on -> Palette.white
                else -> Palette.ink2
            }
        )
        hintTitle.setTextColorInt(
            when {
                focused -> Palette.white
                on -> tone.deep
                else -> Palette.ink
            }
        )
        hintSub.text = if (on) "开启：先读前两个字" else "关闭：只显示整句，不提示"
        hintSub.setTextColorInt(
            when {
                focused -> withAlpha(Palette.white, 220)
                on -> withAlpha(tone.deep, 205)
                else -> Palette.ink3
            }
        )
        hintState.text = if (on) "开启" else "关闭"
        hintState.setTextColorInt(
            when {
                focused -> tone.deep
                on -> tone.deep
                else -> Palette.ink2
            }
        )
        hintState.setBgKeepPadding(
            when {
                focused -> roundBg(withAlpha(Palette.white, 240), 9f)
                on -> roundBg(Palette.white, 9f, withAlpha(tone.main, 90), 1.2f)
                else -> roundBg(0xFFF1EBE0.toInt(), 9f, Palette.line, 1.2f)
            }
        )
    }

    // ---------------- 分页 ----------------

    private fun setupPager() {
        pagerPrev.setOnClickListener { goPage(page - 1) }
        pagerNext.setOnClickListener { goPage(page + 1) }
        val upKey = View.OnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_DPAD_UP && event.action == KeyEvent.ACTION_DOWN) {
                focusLevelCard()
                true
            } else false
        }
        pagerPrev.setOnKeyListener(upKey)
        pagerNext.setOnKeyListener(upKey)
    }

    private fun goPage(target: Int) {
        val next = target.coerceIn(0, pageCount - 1)
        if (next == page) return
        val keepNext = pagerNext.isFocused
        val keepPrev = pagerPrev.isFocused
        page = next
        focusIndex = page * PAGE_SIZE
        refresh(focusGrid = false)
        val stay = when {
            keepNext -> if (pagerNext.isFocusable) pagerNext else if (pagerPrev.isFocusable) pagerPrev else null
            keepPrev -> if (pagerPrev.isFocusable) pagerPrev else if (pagerNext.isFocusable) pagerNext else null
            else -> null
        }
        if (stay != null) {
            stay.requestFocus()
            applyPagerFocusStyle(stay)
        } else {
            focusLevelCard()
        }
    }

    private fun applyPagerFocusStyle(btn: TextView) {
        if (!btn.isFocusable) return
        if (btn.isFocused) {
            btn.setBgKeepPadding(roundBg(tone.main, 16f))
            btn.elevation = dpf(8f)
            btn.scaleX = 1.05f
            btn.scaleY = 1.05f
            btn.setTextColorInt(Palette.white)
        } else {
            btn.setBgKeepPadding(roundBg(Palette.white, 16f, tone.main, 1.4f, 150))
            btn.elevation = dpf(1f)
            btn.scaleX = 1f
            btn.scaleY = 1f
            btn.setTextColorInt(tone.deep)
        }
    }

    private fun applyPager() {
        page = page.coerceIn(0, pageCount - 1)
        pagerInfo.text = "第 ${page + 1} / $pageCount 页"
        stylePagerButton(pagerPrev, enabled = page > 0)
        stylePagerButton(pagerNext, enabled = page < pageCount - 1)
    }

    private fun stylePagerButton(btn: TextView, enabled: Boolean) {
        if (!enabled) {
            btn.isFocusable = false
            btn.isClickable = false
            btn.setBgKeepPadding(roundBg(0xFFF1EBE0.toInt(), 16f))
            btn.setTextColorInt(withAlpha(Palette.ink3, 170))
            btn.scaleX = 1f
            btn.scaleY = 1f
            btn.elevation = 0f
            return
        }
        btn.isFocusable = true
        btn.isClickable = true
        val normal = roundBg(Palette.white, 16f, tone.main, 1.4f, 150)
        val focused = roundBg(tone.main, 16f)
        btn.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.05f, normalElev = dpf(1f), focusElev = dpf(8f)
        ) { f -> btn.setTextColorInt(if (f) Palette.white else tone.deep) }
        applyPagerFocusStyle(btn)
    }

    // ---------------- 进度与关卡卡片 ----------------

    private fun buildSegments() {
        segments.removeAllViews()
        lessons.forEach { _ ->
            val seg = View(this)
            val lp = LinearLayout.LayoutParams(0, dp(8), 1f)
            lp.setMargins(dp(3), 0, dp(3), 0)
            seg.layoutParams = lp
            segments.addView(seg)
        }
    }

    private fun refresh(focusGrid: Boolean) {
        val p = prefs()
        val stars = p.getInt("stars", 0)
        starsChip.text = "★ $stars"

        val doneFlags = lessons.map { p.getBoolean(doneKey(it.id), false) }
        val doneCount = doneFlags.count { it }
        progressText.text = "$doneCount / ${lessons.size} 关"
        learnedTag.text = "已学会 $doneCount 关"
        updateJumpCard(doneFlags)

        for (i in 0 until segments.childCount) {
            val done = doneFlags.getOrElse(i) { false }
            val current = !done && (i == 0 || doneFlags[i - 1])
            val color = when {
                done -> tone.main
                current -> withAlpha(tone.main, 70)
                else -> 0xFFEAE3D6.toInt()
            }
            segments.getChildAt(i).background = roundBg(color, 4f)
        }

        applyPager()
        buildGrid(doneFlags, focusGrid)
    }

    private fun buildGrid(doneFlags: List<Boolean>, focusGrid: Boolean) {
        rowTop.removeAllViews()
        rowBottom.removeAllViews()
        cards.clear()

        val start = page * PAGE_SIZE
        val end = (start + PAGE_SIZE).coerceAtMost(lessons.size)
        val localCount = (end - start).coerceAtLeast(0)
        val currentIndex = doneFlags.indexOfFirst { !it }
            .let { if (it < 0) lessons.size - 1 else it }

        val hasSecondRow = localCount > COLUMNS
        rowBottom.visibility = if (hasSecondRow) View.VISIBLE else View.GONE

        for (local in 0 until localCount) {
            val index = start + local
            val done = doneFlags.getOrElse(index) { false }
            val isCurrent = index == currentIndex && !done
            val card = buildLevelCard(index, local, lessons[index], done, isCurrent)
            (if (local < COLUMNS) rowTop else rowBottom).addView(card)
            cards.add(card)
        }
        // 空位占位，保持单卡宽度与其他列一致
        val topUsed = rowTop.childCount
        for (i in topUsed until COLUMNS) {
            rowTop.addView(View(this), LinearLayout.LayoutParams(0, dp(1), 1f).apply {
                setMargins(dp(4), 0, dp(4), 0)
            })
        }
        if (hasSecondRow) {
            val bottomUsed = rowBottom.childCount
            for (i in bottomUsed until COLUMNS) {
                rowBottom.addView(View(this), LinearLayout.LayoutParams(0, dp(1), 1f).apply {
                    setMargins(dp(4), 0, dp(4), 0)
                })
            }
        }

        val currentInPage = cards.getOrNull(currentIndex - start) ?: cards.firstOrNull()
        val downId = currentInPage?.id ?: View.NO_ID
        modeLearn.nextFocusDownId = downId
        modeQuiz.nextFocusDownId = downId
        hintCard.nextFocusDownId = downId

        if (focusGrid) {
            val target = cards.firstOrNull { it.tag == focusIndex } ?: cards.firstOrNull()
            target?.post {
                if (!isFinishing && !modeLearn.hasFocus() && !modeQuiz.hasFocus() && !hintCard.hasFocus()) {
                    target.requestFocus()
                }
            }
        }
    }

    private fun buildLevelCard(
        index: Int, localIndex: Int, lesson: ClassicLesson, done: Boolean, current: Boolean
    ): View {
        val card = LinearLayout(this).apply {
            id = View.generateViewId()
            tag = index
            isFocusable = true
            isClickable = true
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(0, dp(116), 1f).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }
            setPadding(dp(9), dp(8), dp(9), dp(8))
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        val numChip = TextView(this).apply {
            text = "第 ${index + 1} 关"
            textSize = 10.5f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(tone.deep)
            setBgKeepPadding(roundBg(tone.soft, 8f))
            setPadding(dp(6), dp(2), dp(6), dp(2))
        }
        topRow.addView(numChip)
        topRow.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))

        val statusText = when {
            done -> "已学会"
            current -> "进行中"
            else -> "未开始"
        }
        val statusChip = TextView(this).apply {
            text = statusText
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            val st = when {
                done -> Tones.jade
                current -> tone
                else -> null
            }
            setTextColorInt(st?.deep ?: Palette.ink3)
            setBgKeepPadding(roundBg(st?.soft ?: 0xFFF2EDE3.toInt(), 8f))
            setPadding(dp(6), dp(2), dp(6), dp(2))
        }
        topRow.addView(statusChip)
        card.addView(topRow)

        val tile = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(54)
            ).apply { topMargin = dp(5) }
            background = roundBg(tone.soft, 15f, withAlpha(tone.main, 46), 1.3f)
        }
        val titleView = TextView(this).apply {
            text = lesson.title
            textSize = when {
                lesson.title.length <= 4 -> 17f
                lesson.title.length <= 6 -> 15f
                else -> 13.5f
            }
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(Palette.ink)
            gravity = Gravity.CENTER
            maxLines = 2
            setLineSpacing(0f, 0.95f)
            setPadding(dp(3), 0, dp(3), 0)
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        tile.addView(titleView)
        card.addView(tile)

        val byline = listOf(lesson.author, lesson.dynasty).filter { it.isNotBlank() }
            .joinToString(" · ").ifBlank { "经典诵读" }
        val authorView = TextView(this).apply {
            text = byline
            textSize = 12.5f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(tone.deep)
            gravity = Gravity.CENTER
            setSingleLine(true)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(4) }
        }
        card.addView(authorView)

        fun applyCardStyle(focused: Boolean) {
            if (focused) {
                card.setBgKeepPadding(roundBg(tone.main, 20f, tone.deep, 2f))
                card.elevation = dpf(10f)
                card.scaleX = 1.03f
                card.scaleY = 1.03f
                tile.setBgKeepPadding(roundBg(Palette.white, 15f))
                titleView.setTextColorInt(tone.deep)
                authorView.setTextColorInt(Palette.white)
                numChip.setTextColorInt(tone.deep)
                numChip.setBgKeepPadding(roundBg(withAlpha(Palette.white, 225), 8f))
                statusChip.setTextColorInt(tone.deep)
                statusChip.setBgKeepPadding(roundBg(withAlpha(Palette.white, 200), 8f))
            } else {
                card.setBgKeepPadding(roundBg(Palette.card, 20f, Palette.line, 1.2f))
                card.elevation = dpf(2f)
                card.scaleX = 1f
                card.scaleY = 1f
                tile.setBgKeepPadding(roundBg(tone.soft, 15f, withAlpha(tone.main, 46), 1.3f))
                titleView.setTextColorInt(Palette.ink)
                authorView.setTextColorInt(tone.deep)
                numChip.setTextColorInt(tone.deep)
                numChip.setBgKeepPadding(roundBg(tone.soft, 8f))
                val st = when {
                    done -> Tones.jade
                    current -> tone
                    else -> null
                }
                statusChip.setTextColorInt(st?.deep ?: Palette.ink3)
                statusChip.setBgKeepPadding(roundBg(st?.soft ?: 0xFFF2EDE3.toInt(), 8f))
            }
        }
        applyCardStyle(false)

        card.setOnFocusChangeListener { _, hasFocus ->
            applyCardStyle(hasFocus)
            if (hasFocus) focusIndex = index
        }
        card.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> {
                    val target = if (localIndex >= COLUMNS) cards.getOrNull(localIndex - COLUMNS)
                    else lastTopFocus ?: (if (selectedMode == MODE_QUIZ) modeQuiz else modeLearn)
                    if (target != null) {
                        target.requestFocus()
                        true
                    } else false
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    val below = cards.getOrNull(localIndex + COLUMNS)
                    when {
                        below != null -> {
                            below.requestFocus()
                            true
                        }
                        pagerNext.isFocusable -> {
                            pagerNext.requestFocus()
                            true
                        }
                        pagerPrev.isFocusable -> {
                            pagerPrev.requestFocus()
                            true
                        }
                        else -> false
                    }
                }
                else -> false
            }
        }
        card.setOnClickListener { openLesson(index, selectedMode) }
        return card
    }

    private fun openLesson(index: Int, mode: Int) {
        prefs().edit().putInt("last_cl_index_$catKey", index).apply()
        startActivity(Intent(this, ClassicsLessonActivity::class.java).apply {
            putExtra("index", index)
            putExtra("mode", mode)
            putExtra(EXTRA_CATEGORY, catKey)
        })
    }
}
