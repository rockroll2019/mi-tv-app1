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
 *  - 开场气泡收窄，右侧「当前进度关卡」卡：按确定直接进入第一个还没学的关卡；
 *    全部通关后显示并进入上一次关闭时停留的关卡
 *  - 先选择「学习模式 / 闯关模式」再进关卡；方向键聚焦的卡片/按钮统一蓝色高亮
 *  - 关卡每页 10 关（2 行 × 5 列），底部有 上一页 / 下一页
 */
class LiteracyHomeActivity : Activity() {

    companion object {
        const val MODE_LEARN = 0
        const val MODE_QUIZ = 1
        private const val COLUMNS = 5
        private const val PAGE_SIZE = 10
    }

    private lateinit var audio: AudioManager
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
    private lateinit var jumpChar: TextView

    private lateinit var modeLearn: LinearLayout
    private lateinit var modeQuiz: LinearLayout
    private lateinit var modeLearnIcon: FrameLayout
    private lateinit var modeQuizIcon: FrameLayout
    private lateinit var modeLearnIconText: TextView
    private lateinit var modeQuizIconText: TextView
    private lateinit var modeLearnTitle: TextView
    private lateinit var modeQuizTitle: TextView
    private lateinit var modeLearnSub: TextView
    private lateinit var modeQuizSub: TextView
    private lateinit var checkLearn: TextView
    private lateinit var checkQuiz: TextView

    private lateinit var pagerPrev: TextView
    private lateinit var pagerNext: TextView
    private lateinit var pagerInfo: TextView

    private var selectedMode = MODE_LEARN
    private var focusIndex = 0
    private var page = 0
    private var pageCount = 1
    private var firstResume = true
    private val cards = mutableListOf<View>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_literacy_home)
        DisplaySettings.apply(this)
        audio = AudioManager(this)

        // 开场：第一句 → 延时 6 秒 → 第二句
        audio.playSequence("intro_01", 6000L, "intro_02")

        selectedMode = getSharedPreferences("progress", Context.MODE_PRIVATE)
            .getInt("home_mode", MODE_LEARN)
            .let { if (it == MODE_QUIZ) MODE_QUIZ else MODE_LEARN }

        pageCount = ((Lessons.list.size + PAGE_SIZE - 1) / PAGE_SIZE).coerceAtLeast(1)

        styleStatic()
        setupProgressJump()
        setupModeCards()
        setupPager()
        buildSegments()
    }

    override fun onResume() {
        super.onResume()
        DisplaySettings.apply(this)
        refresh(focusGrid = !firstResume)
        if (firstResume) {
            firstResume = false
            val target = if (selectedMode == MODE_QUIZ) modeQuiz else modeLearn
            target.post { target.requestFocus() }
        }
    }

    private fun styleStatic() {
        starsChip = findViewById(R.id.starsChip)
        starsChip.background = roundBg(Palette.amberSoft, 15f)

        findViewById<LinearLayout>(R.id.heroCard).apply {
            setBgKeepPadding(roundBg(Palette.card, 20f, Palette.line, 1.2f))
            elevation = dpf(3f)
        }
        findViewById<TextView>(R.id.heroTag).apply {
            setBgKeepPadding(roundBg(Palette.jadeSoft, 8f))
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

        progressJump = findViewById(R.id.progressJump)
        jumpTag = findViewById(R.id.jumpTag)
        jumpTitle = findViewById(R.id.jumpTitle)
        jumpSub = findViewById(R.id.jumpSub)
        jumpTile = findViewById(R.id.jumpTile)
        jumpChar = findViewById(R.id.jumpChar)

        modeLearn = findViewById(R.id.modeLearn)
        modeQuiz = findViewById(R.id.modeQuiz)
        modeLearnIcon = findViewById(R.id.modeLearnIcon)
        modeQuizIcon = findViewById(R.id.modeQuizIcon)
        modeLearnIconText = findViewById(R.id.modeLearnIconText)
        modeQuizIconText = findViewById(R.id.modeQuizIconText)
        modeLearnTitle = findViewById(R.id.modeLearnTitle)
        modeQuizTitle = findViewById(R.id.modeQuizTitle)
        modeLearnSub = findViewById(R.id.modeLearnSub)
        modeQuizSub = findViewById(R.id.modeQuizSub)
        checkLearn = findViewById(R.id.checkLearn)
        checkQuiz = findViewById(R.id.checkQuiz)

        pagerPrev = findViewById(R.id.pagerPrev)
        pagerNext = findViewById(R.id.pagerNext)
        pagerInfo = findViewById(R.id.pagerInfo)
    }

    // ---------------- 当前进度快捷卡 ----------------

    private fun setupProgressJump() {
        progressJump.setOnFocusChangeListener { _, hasFocus ->
            styleJumpCard(hasFocus)
        }
        progressJump.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN && event.action == KeyEvent.ACTION_DOWN) {
                val target = if (selectedMode == MODE_QUIZ) modeQuiz else modeLearn
                target.requestFocus()
                true
            } else false
        }
        progressJump.setOnClickListener {
            val target = continueIndex()
            openLesson(target, selectedMode)
        }
        styleJumpCard(false)
    }

    /** 第一个还没学会的关卡；全部通关后回到上一次停留的关卡。 */
    private fun continueIndex(): Int {
        val prefs = getSharedPreferences("progress", Context.MODE_PRIVATE)
        val firstUndone = Lessons.list.indices.firstOrNull {
            !prefs.getBoolean("done_${Lessons.list[it].char}", false)
        }
        if (firstUndone != null) return firstUndone
        return prefs.getInt("last_index", Lessons.list.size - 1)
            .coerceIn(0, Lessons.list.size - 1)
    }

    private fun styleJumpCard(focused: Boolean) {
        val bg = if (focused) {
            roundBg(Palette.indigo, 18f, Palette.indigoDeep, 2f)
        } else {
            roundBg(Palette.indigoSoft, 18f, Palette.indigo, 1.6f, 110)
        }
        progressJump.setBgKeepPadding(bg)
        progressJump.elevation = dpf(if (focused) 11f else 3f)
        val s = if (focused) 1.02f else 1f
        progressJump.scaleX = s
        progressJump.scaleY = s

        jumpTag.setTextColorInt(if (focused) withAlpha(Palette.white, 215) else Palette.indigoDeep)
        jumpTitle.setTextColorInt(if (focused) Palette.white else Palette.ink)
        jumpSub.setTextColorInt(if (focused) withAlpha(Palette.white, 225) else Palette.ink2)
        jumpTile.setBgKeepPadding(roundBg(Palette.white, 14f))
        jumpChar.setTextColorInt(Palette.indigoDeep)
    }

    private fun updateJumpCard(doneFlags: List<Boolean>) {
        val allDone = doneFlags.isNotEmpty() && doneFlags.all { it }
        val idx = continueIndex()
        val lesson = Lessons.list[idx]
        jumpTag.text = if (allDone) "全部通关" else "当前进度"
        jumpTitle.text = "第 ${idx + 1} 关 · ${lesson.char}"
        jumpSub.text = if (allDone) "按确定复习上次停留关卡" else "按确定直接继续这一关"
        jumpChar.text = lesson.char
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
        // 上下键：上 → 当前进度卡；下 → 关卡网格（避免焦点搜索在不同电视固件上的差异）
        val keyListener = View.OnKeyListener { _, keyCode, event ->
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
                else -> false
            }
        }
        modeLearn.setOnKeyListener(keyListener)
        modeQuiz.setOnKeyListener(keyListener)
        styleModeCards(null)
    }

    private fun focusLevelCard() {
        val target = cards.firstOrNull { it.tag == focusIndex } ?: cards.firstOrNull()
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
    }

    /**
     * 模式卡样式：
     *  - 方向键聚焦：实心蓝底白字（最醒目）
     *  - 已选中但未聚焦：浅蓝底 + 蓝描边
     *  - 未选中：白底灰描边
     */
    private fun styleOneMode(
        card: View, icon: View, iconText: TextView, title: TextView, sub: TextView, check: TextView,
        selected: Boolean, focused: Boolean
    ) {
        val bg = when {
            focused -> roundBg(Palette.indigo, 15f, Palette.indigoDeep, 2f)
            selected -> roundBg(Palette.indigoSoft, 15f, Palette.indigo, 1.8f)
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
            selected -> roundBg(Palette.indigo, 11f)
            else -> roundBg(0xFFEDE7DC.toInt(), 11f)
        }
        icon.setBgKeepPadding(iconBg)
        iconText.setTextColorInt(when {
            focused -> Palette.indigoDeep
            selected -> Palette.white
            else -> Palette.ink2
        })
        title.setTextColorInt(when {
            focused -> Palette.white
            selected -> Palette.indigoDeep
            else -> Palette.ink
        })
        sub.setTextColorInt(when {
            focused -> withAlpha(Palette.white, 220)
            selected -> withAlpha(Palette.indigoDeep, 205)
            else -> Palette.ink3
        })
        check.visibility = if (selected) View.VISIBLE else View.INVISIBLE
        check.setTextColorInt(if (focused) Palette.indigoDeep else Palette.indigoDeep)
        check.setBgKeepPadding(
            if (focused) roundBg(withAlpha(Palette.white, 240), 9f)
            else roundBg(Palette.white, 9f, withAlpha(Palette.indigo, 90), 1.2f)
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
        // 从分页按钮触发翻页时，翻页后焦点仍留在分页按钮上（到末页/首页按钮失效时落在另一个可用分页按钮）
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
            btn.setBgKeepPadding(roundBg(Palette.indigo, 16f))
            btn.elevation = dpf(8f)
            btn.scaleX = 1.05f
            btn.scaleY = 1.05f
            btn.setTextColorInt(Palette.white)
        } else {
            btn.setBgKeepPadding(roundBg(Palette.white, 16f, Palette.indigo, 1.4f, 150))
            btn.elevation = dpf(1f)
            btn.scaleX = 1f
            btn.scaleY = 1f
            btn.setTextColorInt(Palette.indigoDeep)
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
        val normal = roundBg(Palette.white, 16f, Palette.indigo, 1.4f, 150)
        val focused = roundBg(Palette.indigo, 16f)
        btn.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.05f, normalElev = dpf(1f), focusElev = dpf(8f)
        ) { f -> btn.setTextColorInt(if (f) Palette.white else Palette.indigoDeep) }
        // 翻页后焦点可能仍停在该按钮上（不会再次触发焦点变化回调），这里补一次聚焦样式
        applyPagerFocusStyle(btn)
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
        updateJumpCard(doneFlags)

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

        applyPager()
        buildGrid(doneFlags, focusGrid)
    }

    private fun buildGrid(doneFlags: List<Boolean>, focusGrid: Boolean) {
        rowTop.removeAllViews()
        rowBottom.removeAllViews()
        cards.clear()

        val start = page * PAGE_SIZE
        val end = (start + PAGE_SIZE).coerceAtMost(Lessons.list.size)
        val localCount = (end - start).coerceAtLeast(0)
        val currentIndex = doneFlags.indexOfFirst { !it }
            .let { if (it < 0) Lessons.list.size - 1 else it }

        val rows = listOf(rowTop, rowBottom)
        for (local in 0 until localCount) {
            val index = start + local
            val done = doneFlags.getOrElse(index) { false }
            val isCurrent = index == currentIndex && !done
            val card = buildLevelCard(index, local, Lessons.list[index], done, isCurrent)
            rows[local / COLUMNS].addView(card)
            cards.add(card)
        }
        // 若某行不满 5 个，用占位视图保持列宽一致
        rows.forEach { row ->
            val used = row.childCount
            for (i in used until COLUMNS) {
                row.addView(View(this), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
            }
        }

        val currentInPage = cards.getOrNull(currentIndex - start) ?: cards.firstOrNull()
        modeLearn.nextFocusDownId = currentInPage?.id ?: View.NO_ID
        modeQuiz.nextFocusDownId = modeLearn.nextFocusDownId

        if (focusGrid) {
            val target = cards.firstOrNull { it.tag == focusIndex } ?: cards.firstOrNull()
            target?.post { if (!isFinishing && !modeLearn.hasFocus() && !modeQuiz.hasFocus()) target.requestFocus() }
        }
    }

    private fun buildLevelCard(
        index: Int, localIndex: Int, lesson: Lesson, done: Boolean, current: Boolean
    ): View {
        val card = LinearLayout(this).apply {
            id = View.generateViewId()
            tag = index
            isFocusable = true
            isClickable = true
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }
            setPadding(dp(6), dp(4), dp(6), dp(4))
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
            setTextColorInt(lesson.tint.deep)
            setBgKeepPadding(roundBg(lesson.tint.soft, 8f))
            setPadding(dp(7), dp(2), dp(7), dp(2))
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
            val tone = when {
                done -> Tones.jade
                current -> Tones.indigo
                else -> null
            }
            setTextColorInt(tone?.deep ?: Palette.ink3)
            setBgKeepPadding(roundBg(tone?.soft ?: 0xFFF2EDE3.toInt(), 8f))
            setPadding(dp(6), dp(2), dp(6), dp(2))
        }
        topRow.addView(statusChip)
        card.addView(topRow)

        val tile = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(50), dp(50)).apply {
                topMargin = dp(3)
                bottomMargin = dp(1)
            }
            background = roundBg(lesson.tint.soft, 15f, withAlpha(lesson.tint.main, 46), 1.3f)
        }
        val tileText = TextView(this).apply {
            text = lesson.char
            textSize = 28f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(Palette.ink)
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        tile.addView(tileText)
        card.addView(tile)

        val pinyin = TextView(this).apply {
            text = lesson.pinyin
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(lesson.tint.deep)
            gravity = Gravity.CENTER
        }
        card.addView(pinyin)

        // 焦点样式：聚焦 → 整卡实心蓝底白字（与首页模式卡、关卡内按钮同一规则）
        fun applyCardStyle(focused: Boolean) {
            if (focused) {
                card.setBgKeepPadding(roundBg(Palette.indigo, 20f, Palette.indigoDeep, 2f))
                card.elevation = dpf(10f)
                card.scaleX = 1.02f
                card.scaleY = 1.02f
                tile.setBgKeepPadding(roundBg(Palette.white, 15f))
                tileText.setTextColorInt(Palette.indigoDeep)
                pinyin.setTextColorInt(Palette.white)
                numChip.setTextColorInt(Palette.indigoDeep)
                numChip.setBgKeepPadding(roundBg(withAlpha(Palette.white, 225), 8f))
                statusChip.setTextColorInt(Palette.indigoDeep)
                statusChip.setBgKeepPadding(roundBg(withAlpha(Palette.white, 200), 8f))
            } else {
                card.setBgKeepPadding(roundBg(Palette.card, 20f, Palette.line, 1.2f))
                card.elevation = dpf(2f)
                card.scaleX = 1f
                card.scaleY = 1f
                tile.setBgKeepPadding(roundBg(lesson.tint.soft, 15f, withAlpha(lesson.tint.main, 46), 1.3f))
                tileText.setTextColorInt(Palette.ink)
                pinyin.setTextColorInt(lesson.tint.deep)
                numChip.setTextColorInt(lesson.tint.deep)
                numChip.setBgKeepPadding(roundBg(lesson.tint.soft, 8f))
                val tone = when {
                    done -> Tones.jade
                    current -> Tones.indigo
                    else -> null
                }
                statusChip.setTextColorInt(tone?.deep ?: Palette.ink3)
                statusChip.setBgKeepPadding(roundBg(tone?.soft ?: 0xFFF2EDE3.toInt(), 8f))
            }
        }
        applyCardStyle(false)

        card.setOnFocusChangeListener { _, hasFocus ->
            applyCardStyle(hasFocus)
            if (hasFocus) focusIndex = index
        }
        // 显式接管上下键：
        //  - 第二行按上 → 正上方同列卡片；第一行按上 → 当前模式卡
        //  - 按 ↓ 优先去同列下方卡片，没有则落到分页按钮（可用时）
        card.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> {
                    val target = if (localIndex >= COLUMNS) cards.getOrNull(localIndex - COLUMNS)
                    else if (selectedMode == MODE_QUIZ) modeQuiz else modeLearn
                    if (target != null) { target.requestFocus(); true } else false
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    val below = cards.getOrNull(localIndex + COLUMNS)
                    when {
                        below != null -> { below.requestFocus(); true }
                        pagerNext.isFocusable -> { pagerNext.requestFocus(); true }
                        pagerPrev.isFocusable -> { pagerPrev.requestFocus(); true }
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
        startActivity(Intent(this, LessonActivity::class.java).apply {
            putExtra("index", index)
            putExtra("mode", mode)
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        audio.release()
    }
}
