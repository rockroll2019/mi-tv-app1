package com.workbuddy.mitvlearn

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * 古诗词 / 蒙学关卡页（两者共用，按 category 区分）：
 *  - 学习模式：标题 + 作者朝代 + 逐字拼音诗文，自动逐行朗读（当前行高亮），
 *    读完停留；底部「回首页 / 听解读 / 去闯关 / 再读一遍」。
 *  - 闯关模式：一行一题；提示开 → 显示整行并先读前两字（前两字高亮），孩子接后半句；
 *    提示关 → 只显示整行，不读提示；家长按键「再来一次 / 答错了 / 答对了 / 下一句」；
 *    最后一行答对 → 整关完成加星、记已学会，按钮变「下一关 / 回首页」。
 *  - 听解读：按解读段显示原文 + 拼音 + 讲解文字并自动连播；↑↓ 换段、确定重听、返回退回原状态；
 *    无解读的篇目按钮置灰并提示「本关暂无解读」。
 *  - 顶部「提示：开/关」支持在关卡内一键切换并持久化。
 */
class ClassicsLessonActivity : Activity() {

    private companion object {
        const val MODE_LEARN = 0
        const val MODE_QUIZ = 1
        const val Q_QUESTION = 0
        const val Q_CORRECT = 1
        const val Q_END = 2
        const val PREF_MODE = ClassicsHomeActivity.PREF_MODE
        const val PREF_HINT = ClassicsHomeActivity.PREF_HINT
        const val READ_GAP_MS = 320L
        const val ADVANCE_GAP_MS = 550L
    }

    private lateinit var audioVoice: AudioManager
    private lateinit var audioSfx: AudioManager
    private val handler = Handler(Looper.getMainLooper())

    private var index = 0
    private var category = ClassicCategory.POEM
    private var catKey = ClassicsHomeActivity.CAT_POEM
    private var lessons: List<ClassicLesson> = emptyList()
    private lateinit var lesson: ClassicLesson
    private var tone: Tone = Tones.amber

    private var mode = MODE_LEARN
    private var modeInitialized = false
    private var inExplain = false
    private var stageToken = 0
    private var hintSeq = 0
    private var stars = 0

    // 学习模式
    private var learnLine = -1
    private var learnDone = false

    // 闯关模式
    private var quizLine = 0
    private var quizState = Q_QUESTION
    private var quizWrong = false
    private var endStatusText = ""

    // 听解读
    private var explainIndex = 0

    private lateinit var starChip: FrameLayout
    private lateinit var starsText: TextView
    private lateinit var pageTitle: TextView
    private lateinit var pageSub: TextView
    private lateinit var crumb: TextView
    private lateinit var modeGroup: LinearLayout
    private lateinit var modeSwitch: LinearLayout
    private lateinit var segLearn: TextView
    private lateinit var segQuiz: TextView
    private lateinit var hintToggle: TextView
    private lateinit var lessonTitle: TextView
    private lateinit var lessonByline: TextView
    private lateinit var poemBox: LinearLayout
    private lateinit var explainScroll: ScrollView
    private lateinit var explainBox: LinearLayout
    private lateinit var explainTag: TextView
    private lateinit var explainIndexText: TextView
    private lateinit var explainState: TextView
    private lateinit var explainLines: LinearLayout
    private lateinit var explainCard: LinearLayout
    private lateinit var explainText: TextView
    private lateinit var endBanner: TextView
    private lateinit var statusBox: LinearLayout
    private lateinit var statusTag: TextView
    private lateinit var statusText: TextView
    private lateinit var learnBar: LinearLayout
    private lateinit var quizBar: LinearLayout
    private lateinit var explainBar: LinearLayout
    private lateinit var btnLearnHome: TextView
    private lateinit var btnLearnExplain: TextView
    private lateinit var btnStartQuiz: TextView
    private lateinit var btnReplay: TextView
    private lateinit var btnQuizHome: TextView
    private lateinit var btnQuizExplain: TextView
    private lateinit var btnQuizRetry: TextView
    private lateinit var btnQuizWrong: TextView
    private lateinit var btnQuizRight: TextView
    private lateinit var btnQuizNext: TextView

    private fun prefs() = getSharedPreferences("progress", Context.MODE_PRIVATE)
    private fun doneKey() = "classic_done_${lesson.id}"
    private fun hintOn(): Boolean = prefs().getBoolean(PREF_HINT, true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_classics_lesson)
        DisplaySettings.apply(this)

        category = if (intent.getStringExtra(ClassicsHomeActivity.EXTRA_CATEGORY) == ClassicsHomeActivity.CAT_MENGXUE) {
            ClassicCategory.MENGXUE
        } else {
            ClassicCategory.POEM
        }
        catKey = if (category == ClassicCategory.MENGXUE) ClassicsHomeActivity.CAT_MENGXUE else ClassicsHomeActivity.CAT_POEM
        lessons = ClassicLessons.list(category)
        index = intent.getIntExtra("index", 0).coerceIn(0, lessons.size - 1)
        lesson = lessons[index]
        tone = if (category == ClassicCategory.MENGXUE) Tones.rose else Tones.amber

        audioVoice = AudioManager(this)
        audioSfx = AudioManager(this)
        stars = prefs().getInt("stars", 0)

        bindViews()
        styleStatic()
        updateStars(false)
        applyMeta()

        val initialMode = if (intent.getIntExtra("mode", MODE_LEARN) == MODE_QUIZ) MODE_QUIZ else MODE_LEARN
        setMode(initialMode, if (initialMode == MODE_QUIZ) btnQuizRight else btnReplay, force = true)
    }

    // ---------------- 绑定与静态样式 ----------------

    private fun bindViews() {
        starChip = findViewById(R.id.starChip)
        starsText = findViewById(R.id.starsText)
        pageTitle = findViewById(R.id.pageTitle)
        pageSub = findViewById(R.id.pageSub)
        crumb = findViewById(R.id.crumb)
        modeGroup = findViewById(R.id.modeGroup)
        modeSwitch = findViewById(R.id.modeSwitch)
        segLearn = findViewById(R.id.segLearn)
        segQuiz = findViewById(R.id.segQuiz)
        hintToggle = findViewById(R.id.hintToggle)
        lessonTitle = findViewById(R.id.lessonTitle)
        lessonByline = findViewById(R.id.lessonByline)
        poemBox = findViewById(R.id.poemBox)
        explainScroll = findViewById(R.id.explainScroll)
        explainBox = findViewById(R.id.explainBox)
        explainTag = findViewById(R.id.explainTag)
        explainIndexText = findViewById(R.id.explainIndex)
        explainState = findViewById(R.id.explainState)
        explainLines = findViewById(R.id.explainLines)
        explainCard = findViewById(R.id.explainCard)
        explainText = findViewById(R.id.explainText)
        endBanner = findViewById(R.id.endBanner)
        statusBox = findViewById(R.id.statusBox)
        statusTag = findViewById(R.id.statusTag)
        statusText = findViewById(R.id.statusText)
        learnBar = findViewById(R.id.learnBar)
        quizBar = findViewById(R.id.quizBar)
        explainBar = findViewById(R.id.explainBar)
        btnLearnHome = findViewById(R.id.btnLearnHome)
        btnLearnExplain = findViewById(R.id.btnLearnExplain)
        btnStartQuiz = findViewById(R.id.btnStartQuiz)
        btnReplay = findViewById(R.id.btnReplay)
        btnQuizHome = findViewById(R.id.btnQuizHome)
        btnQuizExplain = findViewById(R.id.btnQuizExplain)
        btnQuizRetry = findViewById(R.id.btnQuizRetry)
        btnQuizWrong = findViewById(R.id.btnQuizWrong)
        btnQuizRight = findViewById(R.id.btnQuizRight)
        btnQuizNext = findViewById(R.id.btnQuizNext)
    }

    private fun styleStatic() {
        val stage = findViewById<FrameLayout>(R.id.stage)
        stage.setBgKeepPadding(roundBg(Palette.white, 26f, Palette.line, 1.2f))
        stage.clipToOutline = true
        stage.elevation = dpf(4f)

        starChip.background = roundBg(Palette.amberSoft, 18f)
        starsText.setTextColorInt(Palette.amberDeep)

        // 模式切换胶囊
        val trackNormal = roundBg(Palette.white, 22f, Palette.line, 1.4f)
        val trackFocus = roundBg(Palette.white, 22f, tone.main, 2.4f)
        modeSwitch.makePressable(
            normalBg = trackNormal, focusBg = trackFocus,
            focusScale = 1.03f, normalElev = dpf(2f), focusElev = dpf(7f)
        )
        modeSwitch.setOnClickListener { toggleMode() }
        modeSwitch.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    setMode(MODE_LEARN, btnReplay)
                    true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    hintToggle.requestFocus()
                    true
                }
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                    toggleMode()
                    true
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    defaultBarFocus().requestFocus()
                    true
                }
                else -> false
            }
        }

        // 提示开关（关卡内一键切换，与首页共用持久化）
        hintToggle.setOnFocusChangeListener { _, _ -> styleHintToggle() }
        hintToggle.setOnClickListener { toggleHint() }
        hintToggle.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    modeSwitch.requestFocus()
                    true
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    defaultBarFocus().requestFocus()
                    true
                }
                else -> false
            }
        }
        styleHintToggle()

        // 解读区样式
        explainTag.setTextColorInt(tone.deep)
        explainTag.setBgKeepPadding(roundBg(tone.soft, 10f))
        explainCard.setBgKeepPadding(roundBg(tone.soft, 14f, withAlpha(tone.main, 60), 1.2f))
        explainIndexText.setTextColorInt(Palette.ink2)

        // 结束横幅
        endBanner.setBgKeepPadding(roundBg(tone.main, 24f, tone.deep, 3f))
        endBanner.setTextColorInt(Palette.white)
        endBanner.elevation = dpf(14f)

        // 听解读按键提示胶囊
        listOf(
            findViewById<TextView>(R.id.explainHint1),
            findViewById<TextView>(R.id.explainHint2),
            findViewById<TextView>(R.id.explainHint3)
        ).forEach { tv ->
            tv.setTextColorInt(Palette.ink2)
            tv.setBgKeepPadding(roundBg(0xFFF1EBE0.toInt(), 15f, Palette.line, 1.2f))
        }

        // 底部按键
        styleSecondary(btnLearnHome)
        styleExplainButton(btnLearnExplain)
        stylePrimary(btnStartQuiz)
        styleSecondary(btnReplay)
        styleSecondary(btnQuizHome)
        styleExplainButton(btnQuizExplain)
        styleQuizButton(btnQuizRetry, Tones.amber, true)
        styleQuizButton(btnQuizWrong, Tones.rose, true)
        styleQuizButton(btnQuizRight, Tones.jade, true)
        styleQuizButton(btnQuizNext, Tones.indigo, true)

        btnLearnHome.setOnClickListener { goHome() }
        btnQuizHome.setOnClickListener { goHome() }
        btnLearnExplain.setOnClickListener { enterExplain() }
        btnQuizExplain.setOnClickListener { enterExplain() }
        btnStartQuiz.setOnClickListener { setMode(MODE_QUIZ, btnQuizRight) }
        btnReplay.setOnClickListener { if (mode == MODE_LEARN) playLearnFrom(0) }
        btnQuizRetry.setOnClickListener { respond("retry") }
        btnQuizWrong.setOnClickListener { respond("wrong") }
        btnQuizRight.setOnClickListener { respond("correct") }
        btnQuizNext.setOnClickListener { onQuizNextClick() }
    }

    private fun styleSecondary(btn: TextView) {
        val normal = roundBg(Palette.white, 18f, Palette.line, 1.4f)
        val focused = roundBg(tone.main, 18f, tone.deep, 2f)
        btn.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.04f, normalElev = dpf(2f), focusElev = dpf(10f)
        ) { f -> btn.setTextColorInt(if (f) Palette.white else Palette.ink) }
        btn.setTextColorInt(Palette.ink)
        btn.scaleX = 1f
        btn.scaleY = 1f
        btn.nextFocusUpId = R.id.modeSwitch
    }

    private fun stylePrimary(btn: TextView) {
        val normal = roundBg(Palette.white, 18f, tone.main, 1.8f)
        val focused = roundBg(tone.main, 18f, tone.deep, 2f)
        btn.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.04f, normalElev = dpf(2f), focusElev = dpf(12f)
        ) { f -> btn.setTextColorInt(if (f) Palette.white else tone.deep) }
        btn.setTextColorInt(tone.deep)
        btn.scaleX = 1f
        btn.scaleY = 1f
        btn.nextFocusUpId = R.id.modeSwitch
    }

    /** 听解读按钮：有解读用次级样式；无解读置灰但仍可聚焦点击，点击提示「本关暂无解读」。 */
    private fun styleExplainButton(btn: TextView) {
        if (lesson.explains.isNotEmpty()) {
            styleSecondary(btn)
            return
        }
        val normal = roundBg(0xFFF1EBE0.toInt(), 18f, Palette.line, 1.2f)
        val focused = roundBg(0xFFE7E0D2.toInt(), 18f, Palette.ink3, 1.6f)
        btn.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.04f, normalElev = dpf(2f), focusElev = dpf(8f)
        ) { f -> btn.setTextColorInt(if (f) Palette.ink else withAlpha(Palette.ink3, 200)) }
        btn.setTextColorInt(withAlpha(Palette.ink3, 200))
        btn.scaleX = 1f
        btn.scaleY = 1f
        btn.nextFocusUpId = R.id.modeSwitch
    }

    private fun styleQuizButton(btn: TextView, t: Tone, enabled: Boolean) {
        if (!enabled) {
            btn.isFocusable = false
            btn.isClickable = false
            btn.setBgKeepPadding(roundBg(0xFFF1EBE0.toInt(), 18f))
            btn.setTextColorInt(withAlpha(Palette.ink3, 170))
            btn.scaleX = 1f
            btn.scaleY = 1f
            btn.elevation = 0f
            return
        }
        btn.isFocusable = true
        btn.isClickable = true
        val normal = roundBg(t.soft, 18f, withAlpha(t.main, 46), 1.4f)
        val focused = roundBg(tone.main, 18f, tone.deep, 2f)
        btn.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.04f, normalElev = dpf(2f), focusElev = dpf(10f)
        ) { f -> btn.setTextColorInt(if (f) Palette.white else t.deep) }
        btn.setTextColorInt(t.deep)
        btn.scaleX = 1f
        btn.scaleY = 1f
        btn.nextFocusUpId = R.id.modeSwitch
    }

    private fun styleHintToggle() {
        val on = hintOn()
        val focused = hintToggle.isFocused
        hintToggle.text = if (on) "提示：开" else "提示：关"
        val bg = when {
            focused -> roundBg(tone.main, 20f, tone.deep, 2f)
            on -> roundBg(tone.soft, 20f, tone.main, 1.6f)
            else -> roundBg(0xFFF1EBE0.toInt(), 20f, Palette.line, 1.4f)
        }
        hintToggle.setBgKeepPadding(bg)
        hintToggle.setTextColorInt(
            when {
                focused -> Palette.white
                on -> tone.deep
                else -> Palette.ink2
            }
        )
        val s = if (focused) 1.05f else 1f
        hintToggle.scaleX = s
        hintToggle.scaleY = s
        hintToggle.elevation = dpf(if (focused) 8f else 2f)
    }

    private fun updateStars(pulse: Boolean) {
        starsText.text = "★ $stars"
        if (pulse) {
            starChip.animate().scaleX(1.28f).scaleY(1.28f).setDuration(130).withEndAction {
                starChip.animate().scaleX(1f).scaleY(1f).setDuration(200).start()
            }.start()
        }
    }

    private fun applyMeta() {
        val isPoem = category == ClassicCategory.POEM
        pageTitle.text = if (isPoem) "古诗词乐园" else "蒙学乐园"
        pageSub.text = if (isPoem) "读诗文 · 听解读 · 亲子闯关" else "读经典 · 听解读 · 亲子闯关"
        crumb.text = (if (isPoem) "古诗词" else "蒙学") + " · 第 ${index + 1} 关 / ${lessons.size}"
        lessonTitle.text = lesson.title
        lessonByline.text = listOf(lesson.author, lesson.dynasty)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
            .ifBlank { "经典诵读" }
    }

    private fun setStatus(tag: String, text: String, t: Tone) {
        statusTag.text = tag
        statusTag.setTextColorInt(t.deep)
        statusTag.setBgKeepPadding(roundBg(t.soft, 10f))
        statusText.text = text
        statusText.setTextColorInt(Palette.ink)
        statusBox.setBgKeepPadding(roundBg(0xFAFFFFFF.toInt(), 18f, t.main, 1.4f))
    }

    // ---------------- 模式切换 ----------------

    private fun defaultBarFocus(): View = when {
        mode == MODE_LEARN -> btnReplay
        quizState == Q_CORRECT || quizState == Q_END -> btnQuizNext
        else -> btnQuizRight
    }

    private fun toggleMode() {
        setMode(if (mode == MODE_LEARN) MODE_QUIZ else MODE_LEARN)
    }

    private fun setMode(target: Int, focusTarget: View? = null, force: Boolean = false) {
        if (!force && modeInitialized && target == mode) {
            focusTarget?.let { ft -> ft.post { ft.requestFocus() } }
            return
        }
        modeInitialized = true
        mode = target
        inExplain = false
        renderModeSwitch()
        if (target == MODE_LEARN) startLearnFlow() else startQuizFlow()
        val ft = focusTarget ?: if (target == MODE_LEARN) btnReplay else btnQuizRight
        ft.post { if (!isFinishing && !isDestroyed) ft.requestFocus() }
    }

    private fun renderModeSwitch() {
        val learn = mode == MODE_LEARN
        segLearn.setBgKeepPadding(roundBg(if (learn) tone.main else 0x00000000, 18f))
        segQuiz.setBgKeepPadding(roundBg(if (!learn) tone.main else 0x00000000, 18f))
        segLearn.setTextColorInt(if (learn) Palette.white else Palette.ink2)
        segQuiz.setTextColorInt(if (!learn) Palette.white else Palette.ink2)
    }

    // ---------------- 诗句绘制 ----------------

    /**
     * 构造一行：每个汉字上方为拼音、下方为汉字，行中按 midPunctAfter 插逗号，行末带句读。
     */
    private fun buildLineRow(
        line: ClassicLine,
        hanziSp: Float,
        pinyinSp: Float,
        hanziColor: Int,
        pinyinColor: Int,
        highlightPrefix: Boolean,
        prefixColor: Int,
        prefixBg: Int,
        rowBg: Int?,
        rowPadV: Int,
        rowPadH: Int
    ): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(2), 0, dp(2)) }
            setPadding(dp(rowPadH), dp(rowPadV), dp(rowPadH), dp(rowPadV))
            if (rowBg != null) setBgKeepPadding(roundBg(rowBg, 14f))
        }

        fun addChar(i: Int) {
            val ch = line.text[i].toString()
            val isPrefix = highlightPrefix && i < 2
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(
                    dp(if (isPrefix) 5 else 2), dp(if (isPrefix) 1 else 0),
                    dp(if (isPrefix) 5 else 2), dp(if (isPrefix) 1 else 0)
                )
                if (isPrefix) setBgKeepPadding(roundBg(prefixBg, 10f))
            }
            cell.addView(TextView(this@ClassicsLessonActivity).apply {
                text = line.pinyin.getOrElse(i) { "" }
                textSize = pinyinSp
                includeFontPadding = false
                gravity = Gravity.CENTER
                setTextColorInt(if (isPrefix) prefixColor else pinyinColor)
            })
            cell.addView(TextView(this@ClassicsLessonActivity).apply {
                text = ch
                textSize = hanziSp
                typeface = Typeface.DEFAULT_BOLD
                includeFontPadding = false
                gravity = Gravity.CENTER
                setTextColorInt(if (isPrefix) prefixColor else hanziColor)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(2) }
            })
            row.addView(cell)
        }

        fun addPunct(p: String) {
            if (p.isBlank()) return
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(dp(1), 0, dp(1), 0)
            }
            // 空拼音占位，让标点与汉字底部对齐
            cell.addView(TextView(this@ClassicsLessonActivity).apply {
                text = " "
                textSize = pinyinSp
                includeFontPadding = false
            })
            cell.addView(TextView(this@ClassicsLessonActivity).apply {
                text = p
                textSize = hanziSp * 0.82f
                typeface = Typeface.DEFAULT_BOLD
                includeFontPadding = false
                gravity = Gravity.CENTER
                setTextColorInt(hanziColor)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(2) }
            })
            row.addView(cell)
        }

        val n = line.text.length
        for (i in 0 until n) {
            addChar(i)
            if (line.midPunctAfter > 0 && i + 1 == line.midPunctAfter) addPunct("，")
        }
        addPunct(line.punct)
        return row
    }

    /** 把 count 行按单列或两列均衡放进容器（≤4 行单列，>4 行两列）。 */
    private fun addRowsBalanced(container: LinearLayout, count: Int, rowAt: (Int) -> View) {
        container.removeAllViews()
        if (count <= 0) return
        if (count <= 4) {
            for (k in 0 until count) container.addView(rowAt(k))
            return
        }
        val outer = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val half = (count + 1) / 2
        val colA = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val colB = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        for (k in 0 until count) (if (k < half) colA else colB).addView(rowAt(k))
        outer.addView(colA)
        outer.addView(colB)
        container.addView(outer)
    }

    // ---------------- 学习模式 ----------------

    private fun startLearnFlow() {
        ++stageToken
        hintSeq++
        inExplain = false
        audioVoice.stop()
        audioSfx.stop()
        handler.removeCallbacksAndMessages(null)
        endBanner.visibility = View.GONE
        explainScroll.visibility = View.GONE
        poemBox.visibility = View.VISIBLE
        poemBox.translationX = 0f
        statusBox.visibility = View.VISIBLE
        learnBar.visibility = View.VISIBLE
        quizBar.visibility = View.GONE
        explainBar.visibility = View.GONE
        modeGroup.visibility = View.VISIBLE
        quizLine = 0
        quizState = Q_QUESTION
        quizWrong = false
        btnQuizNext.text = "下一句"
        playLearnFrom(0)
    }

    private fun playLearnFrom(start: Int) {
        handler.removeCallbacksAndMessages(null)
        val tk = ++stageToken
        audioVoice.stop()
        learnDone = false
        endBanner.visibility = View.GONE
        stepLearn(start, tk)
    }

    private fun stepLearn(i: Int, tk: Int) {
        if (tk != stageToken || i < 0 || i >= lesson.lines.size) return
        learnLine = i
        renderLearnPoem()
        setStatus("第 ${i + 1} / ${lesson.lines.size} 句", "正在朗读：${lesson.lines[i].text}", tone)
        audioVoice.play(lesson.lines[i].readAudio) {
            if (tk != stageToken) return@play
            if (i + 1 < lesson.lines.size) {
                handler.postDelayed({
                    if (tk == stageToken) stepLearn(i + 1, tk)
                }, READ_GAP_MS)
            } else {
                learnDone = true
                renderLearnPoem()
                setStatus("朗读完成", "可以跟着读一遍，或按「去闯关」试一试。", Tones.jade)
            }
        }
    }

    private fun renderLearnPoem() {
        val n = lesson.lines.size
        addRowsBalanced(poemBox, n) { i -> buildLearnRow(i) }
    }

    private fun buildLearnRow(i: Int): View {
        val line = lesson.lines[i]
        // 朗读完成后不再高亮最后一行，避免看起来像还在读
        val active = i == learnLine && !learnDone
        val alpha = if (learnDone) 1f else 0.55f
        val hanziColor = if (active) tone.deep else withAlpha(Palette.ink, (255 * alpha).toInt())
        val pinyinColor = if (active) tone.deep else withAlpha(Palette.ink2, (255 * alpha).toInt())
        return buildLineRow(
            line = line,
            hanziSp = 26f,
            pinyinSp = 11.5f,
            hanziColor = hanziColor,
            pinyinColor = pinyinColor,
            highlightPrefix = false,
            prefixColor = tone.deep,
            prefixBg = tone.soft,
            rowBg = if (active) tone.soft else null,
            rowPadV = 4,
            rowPadH = 8
        )
    }

    // ---------------- 闯关模式 ----------------

    private fun startQuizFlow() {
        ++stageToken
        hintSeq++
        inExplain = false
        audioVoice.stop()
        audioSfx.stop()
        handler.removeCallbacksAndMessages(null)
        learnBar.visibility = View.GONE
        quizBar.visibility = View.VISIBLE
        explainBar.visibility = View.GONE
        explainScroll.visibility = View.GONE
        poemBox.visibility = View.VISIBLE
        poemBox.translationX = 0f
        statusBox.visibility = View.VISIBLE
        modeGroup.visibility = View.VISIBLE
        endBanner.visibility = View.GONE
        quizLine = 0
        quizState = Q_QUESTION
        quizWrong = false
        applyQuizControls()
        renderQuizVisual()
        playHintSoon(260L)
    }

    private fun applyQuizControls() {
        val interactive = quizState == Q_QUESTION
        styleQuizButton(btnQuizRight, Tones.jade, interactive)
        styleQuizButton(btnQuizWrong, Tones.rose, interactive)
        styleQuizButton(btnQuizRetry, Tones.amber, interactive)
        val nextEnabled = quizState == Q_CORRECT || quizState == Q_END
        styleQuizButton(btnQuizNext, Tones.indigo, nextEnabled)
        btnQuizNext.text = if (quizState == Q_END) {
            if (index + 1 < lessons.size) "下一关 ›" else "回首页"
        } else {
            "下一句"
        }
    }

    private fun renderQuizVisual() {
        poemBox.removeAllViews()
        val line = lesson.lines.getOrNull(quizLine) ?: return
        val total = lesson.lines.size
        when (quizState) {
            Q_QUESTION -> {
                endBanner.visibility = View.GONE
                poemBox.addView(
                    buildLineRow(
                        line = line,
                        hanziSp = 42f,
                        pinyinSp = 15f,
                        hanziColor = Palette.ink,
                        pinyinColor = Palette.ink2,
                        highlightPrefix = hintOn(),
                        prefixColor = tone.deep,
                        prefixBg = tone.soft,
                        rowBg = null,
                        rowPadV = 6,
                        rowPadH = 12
                    )
                )
                if (quizWrong) {
                    setStatus(
                        "第 ${quizLine + 1} / $total 句",
                        if (hintOn()) "没关系，再听一次前两个字。" else "没关系，再读一遍这一句。",
                        Tones.rose
                    )
                } else {
                    setStatus(
                        "第 ${quizLine + 1} / $total 句",
                        if (hintOn()) "先听前两个字，请接下去。" else "请读这一句，家长判对错。",
                        tone
                    )
                }
            }
            Q_CORRECT -> {
                endBanner.visibility = View.GONE
                poemBox.addView(
                    buildLineRow(
                        line = line,
                        hanziSp = 42f,
                        pinyinSp = 15f,
                        hanziColor = Tones.jade.deep,
                        pinyinColor = Tones.jade.deep,
                        highlightPrefix = false,
                        prefixColor = Tones.jade.deep,
                        prefixBg = Tones.jade.soft,
                        rowBg = Tones.jade.soft,
                        rowPadV = 6,
                        rowPadH = 12
                    )
                )
                setStatus("答对啦", "真棒！按「下一句」继续。", Tones.jade)
            }
            Q_END -> {
                poemBox.addView(
                    buildLineRow(
                        line = line,
                        hanziSp = 42f,
                        pinyinSp = 15f,
                        hanziColor = Tones.jade.deep,
                        pinyinColor = Tones.jade.deep,
                        highlightPrefix = false,
                        prefixColor = Tones.jade.deep,
                        prefixBg = Tones.jade.soft,
                        rowBg = Tones.jade.soft,
                        rowPadV = 6,
                        rowPadH = 12
                    )
                )
                endBanner.visibility = View.VISIBLE
                endBanner.text = "★ 太棒了！"
                setStatus("本关完成", endStatusText, Tones.amber)
            }
        }
    }

    /** 延迟播放当前题的前两字提示；用 hintSeq 保证切题 / 作答 / 关提示后旧任务失效。 */
    private fun playHintSoon(delayMs: Long = 240L) {
        val seq = ++hintSeq
        if (!hintOn()) {
            audioVoice.stop()
            return
        }
        val line = lesson.lines.getOrNull(quizLine) ?: return
        handler.postDelayed({
            if (seq == hintSeq && !inExplain && mode == MODE_QUIZ && quizState == Q_QUESTION) {
                audioVoice.play(line.hintAudio)
            }
        }, delayMs)
    }

    private fun shakePoem() {
        poemBox.animate().cancel()
        poemBox.translationX = 0f
        val d = dp(12).toFloat()
        poemBox.animate().translationX(d).setDuration(55).withEndAction {
            poemBox.animate().translationX(-d).setDuration(80).withEndAction {
                poemBox.animate().translationX(d * 0.6f).setDuration(70).withEndAction {
                    poemBox.animate().translationX(0f).setDuration(70).start()
                }.start()
            }.start()
        }.start()
    }

    private fun respond(kind: String) {
        if (mode != MODE_QUIZ || inExplain) return
        when (kind) {
            "correct" -> {
                if (quizState != Q_QUESTION) return
                hintSeq++
                audioVoice.stop()
                if (quizLine == lesson.lines.size - 1) {
                    completeLesson()
                } else {
                    quizState = Q_CORRECT
                    quizWrong = false
                    audioVoice.play("fb_correct")
                    applyQuizControls()
                    renderQuizVisual()
                    btnQuizNext.post { if (!isFinishing && !isDestroyed) btnQuizNext.requestFocus() }
                }
            }
            "wrong" -> {
                if (quizState != Q_QUESTION) return
                val seq = ++hintSeq
                audioVoice.stop()
                quizWrong = true
                renderQuizVisual()
                shakePoem()
                audioVoice.play("fb_wrong") {
                    // 反馈语音读完后再重播前两字提示（提示关闭时不重播）
                    if (seq == hintSeq && !inExplain && mode == MODE_QUIZ &&
                        quizState == Q_QUESTION && hintOn()
                    ) {
                        playHintSoon(140L)
                    }
                }
            }
            "retry" -> {
                if (quizState != Q_QUESTION) return
                hintSeq++
                audioVoice.stop()
                quizWrong = false
                renderQuizVisual()
                if (hintOn()) playHintSoon(160L)
            }
        }
    }

    private fun advanceNext() {
        if (quizState != Q_CORRECT) return
        quizLine += 1
        quizState = Q_QUESTION
        quizWrong = false
        poemBox.translationX = 0f
        applyQuizControls()
        renderQuizVisual()
        playHintSoon()
        btnQuizRight.post { if (!isFinishing && !isDestroyed) btnQuizRight.requestFocus() }
    }

    private fun completeLesson() {
        quizState = Q_END
        quizWrong = false
        hintSeq++
        audioVoice.stop()
        audioVoice.play("fb_correct")

        val p = prefs()
        val wasDone = p.getBoolean(doneKey(), false)
        val ed = p.edit().putInt("last_cl_index_$catKey", index)
        if (!wasDone) {
            ed.putBoolean(doneKey(), true).putInt("stars", stars + 1)
            stars += 1
        }
        ed.apply()
        updateStars(!wasDone)

        endStatusText = if (wasDone) {
            "复习完成！「${lesson.title}」读得真好。"
        } else {
            "获得 1 颗星！「${lesson.title}」读得真好。"
        }
        applyQuizControls()
        renderQuizVisual()
        endBanner.scaleX = 0.6f
        endBanner.scaleY = 0.6f
        endBanner.alpha = 0f
        endBanner.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(220).start()
        btnQuizNext.post { if (!isFinishing && !isDestroyed) btnQuizNext.requestFocus() }
    }

    private fun onQuizNextClick() {
        when (quizState) {
            Q_CORRECT -> advanceNext()
            Q_END -> {
                if (index + 1 < lessons.size) {
                    prefs().edit().putInt("last_cl_index_$catKey", index + 1).apply()
                    startActivity(Intent(this, ClassicsLessonActivity::class.java).apply {
                        putExtra("index", index + 1)
                        putExtra("mode", MODE_QUIZ)
                        putExtra(ClassicsHomeActivity.EXTRA_CATEGORY, catKey)
                    })
                    finish()
                } else {
                    goHome()
                }
            }
        }
    }

    private fun toggleHint() {
        val next = !hintOn()
        prefs().edit().putBoolean(PREF_HINT, next).apply()
        styleHintToggle()
        if (inExplain) return
        if (mode == MODE_QUIZ && quizState == Q_QUESTION) {
            hintSeq++
            audioVoice.stop()
            quizWrong = false
            renderQuizVisual()
            if (next) playHintSoon(180L)
        }
    }

    // ---------------- 听解读 ----------------

    private fun enterExplain() {
        if (lesson.explains.isEmpty()) {
            Toast.makeText(this, "本关暂无解读", Toast.LENGTH_SHORT).show()
            return
        }
        inExplain = true
        hintSeq++
        ++stageToken
        handler.removeCallbacksAndMessages(null)
        audioVoice.stop()
        audioSfx.stop()
        endBanner.visibility = View.GONE
        poemBox.translationX = 0f
        modeGroup.visibility = View.GONE
        learnBar.visibility = View.GONE
        quizBar.visibility = View.GONE
        explainBar.visibility = View.VISIBLE
        poemBox.visibility = View.GONE
        statusBox.visibility = View.GONE
        explainScroll.visibility = View.VISIBLE
        explainIndex = 0
        explainScroll.post { if (!isFinishing && !isDestroyed) explainScroll.requestFocus() }
        playExplain(0)
    }

    private fun playExplain(i: Int) {
        if (!inExplain) return
        val seg = lesson.explains.getOrNull(i) ?: return
        explainIndex = i
        val tk = ++stageToken
        audioVoice.stop()
        renderExplain(seg)
        if (seg.audio.isNotBlank()) {
            explainState.text = "正在播放…"
            audioVoice.play(seg.audio) {
                if (tk != stageToken || !inExplain) return@play
                onExplainSegmentDone(i, tk)
            }
        } else {
            explainState.text = "本段暂无语音"
            handler.postDelayed({ if (tk == stageToken && inExplain) onExplainSegmentDone(i, tk) }, 3200L)
        }
    }

    private fun onExplainSegmentDone(i: Int, tk: Int) {
        if (i + 1 < lesson.explains.size) {
            explainState.text = "读完啦，接着下一段…"
            handler.postDelayed({
                if (tk == stageToken && inExplain) playExplain(i + 1)
            }, ADVANCE_GAP_MS)
        } else {
            explainState.text = "本段读完，按确定重听"
        }
    }

    private fun renderExplain(seg: ClassicExplain) {
        explainIndexText.text = "第 ${explainIndex + 1} / ${lesson.explains.size} 段"
        val count = seg.toLine - seg.fromLine + 1
        addRowsBalanced(explainLines, count) { k ->
            val idx = (seg.fromLine + k).coerceIn(0, lesson.lines.size - 1)
            buildExplainRow(idx)
        }
        explainText.text = seg.text.ifBlank { "这一段没有文字讲解，可以只听声音。" }
        explainScroll.scrollTo(0, 0)
    }

    private fun buildExplainRow(i: Int): View {
        return buildLineRow(
            line = lesson.lines[i],
            hanziSp = 20f,
            pinyinSp = 9f,
            hanziColor = Palette.ink,
            pinyinColor = withAlpha(tone.deep, 230),
            highlightPrefix = false,
            prefixColor = tone.deep,
            prefixBg = tone.soft,
            rowBg = null,
            rowPadV = 2,
            rowPadH = 6
        )
    }

    private fun moveExplain(delta: Int) {
        if (!inExplain) return
        val next = (explainIndex + delta).coerceIn(0, lesson.explains.size - 1)
        if (next == explainIndex) replayExplain() else playExplain(next)
    }

    private fun replayExplain() {
        if (!inExplain) return
        playExplain(explainIndex)
    }

    private fun exitExplain() {
        if (!inExplain) return
        inExplain = false
        hintSeq++
        ++stageToken
        handler.removeCallbacksAndMessages(null)
        audioVoice.stop()
        audioSfx.stop()
        explainScroll.visibility = View.GONE
        modeGroup.visibility = View.VISIBLE
        explainBar.visibility = View.GONE
        poemBox.visibility = View.VISIBLE
        statusBox.visibility = View.VISIBLE
        if (mode == MODE_LEARN) {
            quizBar.visibility = View.GONE
            learnBar.visibility = View.VISIBLE
            renderLearnPoem()
            if (learnDone) {
                setStatus("朗读完成", "可以跟着读一遍，或按「去闯关」试一试。", Tones.jade)
            } else {
                setStatus("已暂停", "按「再读一遍」从头开始朗读。", tone)
            }
            btnReplay.post { if (!isFinishing && !isDestroyed) btnReplay.requestFocus() }
        } else {
            learnBar.visibility = View.GONE
            quizBar.visibility = View.VISIBLE
            quizWrong = false
            applyQuizControls()
            renderQuizVisual()
            val ft = if (quizState == Q_CORRECT || quizState == Q_END) btnQuizNext else btnQuizRight
            ft.post { if (!isFinishing && !isDestroyed) ft.requestFocus() }
        }
    }

    // ---------------- 按键与生命周期 ----------------

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (inExplain) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                when (event.keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        moveExplain(-1)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        moveExplain(1)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                        replayExplain()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> return true
                }
            } else if (event.action == KeyEvent.ACTION_UP) {
                when (event.keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
                    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER,
                    KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (inExplain) exitExplain() else goHome()
    }

    override fun onPause() {
        super.onPause()
        hintSeq++
        ++stageToken
        handler.removeCallbacksAndMessages(null)
        if (::audioVoice.isInitialized) audioVoice.stop()
        if (::audioSfx.isInitialized) audioSfx.stop()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        if (::audioVoice.isInitialized) audioVoice.release()
        if (::audioSfx.isInitialized) audioSfx.release()
        super.onDestroy()
    }

    private fun goHome() {
        if (::audioVoice.isInitialized) audioVoice.stop()
        if (::audioSfx.isInitialized) audioSfx.stop()
        finish()
    }
}
