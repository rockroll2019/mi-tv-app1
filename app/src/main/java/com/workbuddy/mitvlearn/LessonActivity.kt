package com.workbuddy.mitvlearn

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class LessonActivity : Activity() {

    private companion object {
        const val MODE_LEARN = 0
        const val MODE_QUIZ = 1
        const val SPLIT_DELAY_MS = 5000L
        const val NEXT_DELAY_MS = 700L
    }

    private lateinit var audio: AudioManager
    private val handler = Handler(Looper.getMainLooper())

    private var index = 0
    private lateinit var lesson: Lesson
    private var mode = MODE_LEARN
    private var modeInitialized = false
    private var stars = 0
    private var advancing = false
    /** 闯关模式是否已揭示图片注解（家长按过「答对了」）。 */
    private var quizRevealed = false
    /** 递增令牌：任一模式/阶段切换后，旧的延时回调自动失效。 */
    private var stageToken = 0

    private lateinit var pet: PetView
    private lateinit var crumb: TextView
    private lateinit var modeSwitch: LinearLayout
    private lateinit var segLearn: TextView
    private lateinit var segQuiz: TextView
    private lateinit var starChip: FrameLayout
    private lateinit var starsText: TextView
    private lateinit var bubbleBox: FrameLayout
    private lateinit var bubbleTag: TextView
    private lateinit var bubble: TextView
    private lateinit var splitRow: LinearLayout
    private lateinit var centerStage: FrameLayout
    private lateinit var centerCard: FrameLayout
    private lateinit var centerGlyph: GlyphView
    private lateinit var centerPinyin: TextView
    private lateinit var pinyinPill: TextView
    private lateinit var glyph: GlyphView
    private lateinit var scene: SceneView
    private lateinit var structChip: TextView
    private lateinit var breakLabel: TextView
    private lateinit var breakRow: LinearLayout
    private lateinit var tipLabel: TextView
    private lateinit var tipText: TextView
    private lateinit var learnBar: LinearLayout
    private lateinit var quizBar: LinearLayout
    private lateinit var btnHome: TextView
    private lateinit var btnHomeQuiz: TextView
    private lateinit var btnReplay: TextView
    private lateinit var btnStrokes: TextView
    private lateinit var btnStartQuiz: TextView
    private lateinit var btnLearnNext: TextView
    private lateinit var btnCorrect: TextView
    private lateinit var btnWrong: TextView
    private lateinit var btnRetry: TextView
    private lateinit var btnNext: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lesson)
        DisplaySettings.apply(this)

        index = intent.getIntExtra("index", 0).coerceIn(0, Lessons.list.size - 1)
        audio = AudioManager(this)
        stars = getSharedPreferences("progress", Context.MODE_PRIVATE).getInt("stars", 0)

        bindViews()
        styleStatic()
        updateStars(false)
        loadLesson(index)
        // 首页选择的模式作为本关起始模式；进入关卡后仍可用顶部开关自由切换
        val initialMode = if (intent.getIntExtra("mode", MODE_LEARN) == MODE_QUIZ) MODE_QUIZ else MODE_LEARN
        setMode(initialMode, if (initialMode == MODE_QUIZ) btnCorrect else btnReplay)
    }

    // ---------------- 绑定与样式 ----------------

    private fun bindViews() {
        pet = findViewById(R.id.pet)
        crumb = findViewById(R.id.crumb)
        modeSwitch = findViewById(R.id.modeSwitch)
        segLearn = findViewById(R.id.segLearn)
        segQuiz = findViewById(R.id.segQuiz)
        starChip = findViewById(R.id.starChip)
        starsText = findViewById(R.id.starsText)
        bubbleBox = findViewById(R.id.bubbleBox)
        bubbleTag = findViewById(R.id.bubbleTag)
        bubble = findViewById(R.id.bubble)
        splitRow = findViewById(R.id.splitRow)
        centerStage = findViewById(R.id.centerStage)
        centerCard = findViewById(R.id.centerCard)
        centerGlyph = findViewById(R.id.centerGlyph)
        centerPinyin = findViewById(R.id.centerPinyin)
        pinyinPill = findViewById(R.id.pinyinPill)
        glyph = findViewById(R.id.glyph)
        scene = findViewById(R.id.scene)
        structChip = findViewById(R.id.structChip)
        breakLabel = findViewById(R.id.breakLabel)
        breakRow = findViewById(R.id.breakRow)
        tipLabel = findViewById(R.id.tipLabel)
        tipText = findViewById(R.id.tipText)
        learnBar = findViewById(R.id.learnBar)
        quizBar = findViewById(R.id.quizBar)
        btnHome = findViewById(R.id.btnHome)
        btnHomeQuiz = findViewById(R.id.btnHomeQuiz)
        btnReplay = findViewById(R.id.btnReplay)
        btnStrokes = findViewById(R.id.btnStrokes)
        btnStartQuiz = findViewById(R.id.btnStartQuiz)
        btnLearnNext = findViewById(R.id.btnLearnNext)
        btnCorrect = findViewById(R.id.btnCorrect)
        btnWrong = findViewById(R.id.btnWrong)
        btnRetry = findViewById(R.id.btnRetry)
        btnNext = findViewById(R.id.btnNext)
    }

    private fun styleStatic() {
        // 顶部分段模式切换
        val trackNormal = roundBg(Palette.white, 23f, Palette.line, 1.4f)
        val trackFocus = roundBg(Palette.white, 23f, Palette.indigo, 2.4f)
        modeSwitch.makePressable(
            normalBg = trackNormal, focusBg = trackFocus,
            focusScale = 1.03f, normalElev = dpf(2f), focusElev = dpf(7f)
        )
        modeSwitch.setOnClickListener { toggleMode() }
        modeSwitch.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT -> { setMode(MODE_LEARN); true }
                KeyEvent.KEYCODE_DPAD_RIGHT -> { setMode(MODE_QUIZ); true }
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> { toggleMode(); true }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    (if (mode == MODE_LEARN) btnStartQuiz else btnCorrect).requestFocus()
                    true
                }
                else -> false
            }
        }

        starChip.background = roundBg(Palette.amberSoft, 18f)
        starsText.setTextColorInt(Palette.amberDeep)

        findViewById<FrameLayout>(R.id.charCard).apply {
            setBgKeepPadding(roundBg(Palette.card, 28f, Palette.line, 1.2f))
            elevation = dpf(5f)
        }
        findViewById<FrameLayout>(R.id.secretCard).apply {
            setBgKeepPadding(roundBg(Palette.card, 28f, Palette.line, 1.2f))
            elevation = dpf(5f)
        }
        centerCard.setBgKeepPadding(roundBg(Palette.card, 28f, Palette.line, 1.2f))
        centerCard.elevation = dpf(5f)

        styleSecondary(btnHome)
        styleSecondary(btnHomeQuiz)
        styleSecondary(btnReplay)
        styleSecondary(btnStrokes)
        stylePrimary(btnStartQuiz)
        styleQuizButton(btnCorrect, Tones.jade)
        styleQuizButton(btnWrong, Tones.rose)
        styleQuizButton(btnRetry, Tones.amber)
        styleQuizButton(btnNext, Tones.indigo)
        styleQuizButton(btnLearnNext, Tones.indigo)

        btnHome.setOnClickListener { goHome() }
        btnHomeQuiz.setOnClickListener { goHome() }
        btnReplay.setOnClickListener { replayAudio() }
        btnStrokes.setOnClickListener { playStrokeDemo() }
        btnStartQuiz.setOnClickListener { setMode(MODE_QUIZ) }
        btnLearnNext.setOnClickListener { advanceNext() }
        btnCorrect.setOnClickListener { respond("correct") }
        btnWrong.setOnClickListener { respond("wrong") }
        btnRetry.setOnClickListener { respond("retry") }
        btnNext.setOnClickListener { advanceNext() }
    }

    /** 未聚焦白底灰边；方向键聚焦 → 实心蓝底白字（与首页一致的焦点规则）。 */
    private fun styleSecondary(btn: TextView) {
        val normal = roundBg(Palette.white, 18f, Palette.line, 1.4f)
        val focused = roundBg(Palette.indigo, 18f, Palette.indigoDeep, 2f)
        btn.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.04f, normalElev = dpf(2f), focusElev = dpf(10f)
        ) { f -> btn.setTextColorInt(if (f) Palette.white else Palette.ink) }
        btn.setTextColorInt(Palette.ink)
        btn.nextFocusUpId = R.id.modeSwitch
    }

    private fun stylePrimary(btn: TextView) {
        val normal = roundBg(Palette.white, 18f, Palette.indigo, 1.8f)
        val focused = roundBg(Palette.indigo, 18f, Palette.indigoDeep, 2f)
        btn.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.04f, normalElev = dpf(2f), focusElev = dpf(12f)
        ) { f -> btn.setTextColorInt(if (f) Palette.white else Palette.indigoDeep) }
        btn.setTextColorInt(Palette.indigoDeep)
        btn.nextFocusUpId = R.id.modeSwitch
    }

    private fun styleQuizButton(btn: TextView, tone: Tone) {
        val normal = roundBg(tone.soft, 18f, withAlpha(tone.main, 46), 1.4f)
        // 焦点态统一为品牌蓝实心 + 白字，远看也能一眼判断当前选中项
        val focused = roundBg(Palette.indigo, 18f, Palette.indigoDeep, 2f)
        btn.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.04f, normalElev = dpf(2f), focusElev = dpf(10f)
        ) { f -> btn.setTextColorInt(if (f) Palette.white else tone.deep) }
        btn.setTextColorInt(tone.deep)
        btn.nextFocusUpId = R.id.modeSwitch
    }

    private fun updateStars(pulse: Boolean) {
        starsText.text = "★ $stars"
        if (pulse) {
            starChip.animate().scaleX(1.28f).scaleY(1.28f).setDuration(130).withEndAction {
                starChip.animate().scaleX(1f).scaleY(1f).setDuration(200).start()
            }.start()
        }
    }

    // ---------------- 关卡数据与右侧可视化 ----------------

    private fun loadLesson(i: Int) {
        index = i
        lesson = Lessons.list[i]
        advancing = false
        // 记录最后停留的关卡：首页「全部通关」时用它显示/进入上次的关卡
        getSharedPreferences("progress", Context.MODE_PRIVATE)
            .edit().putInt("last_index", i).apply()
        applyMeta()
    }

    private fun applyMeta() {
        crumb.text = "识字 · 第 ${index + 1} 关 / ${Lessons.list.size}"

        pinyinPill.text = lesson.pinyin
        pinyinPill.setTextColorInt(lesson.tint.deep)
        pinyinPill.setBgKeepPadding(roundBg(lesson.tint.soft, 14f))
        centerPinyin.text = lesson.pinyin
        centerPinyin.setTextColorInt(lesson.tint.deep)
        centerPinyin.setBgKeepPadding(roundBg(lesson.tint.soft, 14f))

        glyph.setLesson(lesson)
        centerGlyph.setLesson(lesson)
        scene.setScene(lesson.shape)

        structChip.text = "${lesson.structure} · ${lesson.strokeCount} 笔"
        structChip.setTextColorInt(lesson.tint.deep)
        structChip.setBgKeepPadding(roundBg(lesson.tint.soft, 11f))

        tipText.text = lesson.mnemonic
        buildBreakdown(lesson)
    }

    private fun buildBreakdown(l: Lesson) {
        breakRow.removeAllViews()
        l.breakdown.forEachIndexed { i, part ->
            if (i > 0) breakRow.addView(signView("+"))
            breakRow.addView(partChip(part, l.tint))
        }
        breakRow.addView(signView("="))
        breakRow.addView(partChip(l.char, Tones.brand))
    }

    private fun partChip(text: String, tone: Tone): TextView = TextView(this).apply {
        this.text = text
        textSize = 17f
        typeface = Typeface.DEFAULT_BOLD
        setTextColorInt(tone.deep)
        setBgKeepPadding(roundBg(tone.soft, 10f, withAlpha(tone.main, 50), 1.2f))
        setPadding(dp(9), dp(4), dp(9), dp(4))
        gravity = Gravity.CENTER
    }

    private fun signView(s: String): TextView = TextView(this).apply {
        text = s
        textSize = 14f
        typeface = Typeface.DEFAULT_BOLD
        setTextColorInt(Palette.ink3)
        setPadding(dp(5), 0, dp(5), 0)
        gravity = Gravity.CENTER
    }

    // ---------------- 模式切换 ----------------

    private fun toggleMode() {
        setMode(if (mode == MODE_LEARN) MODE_QUIZ else MODE_LEARN)
    }

    /**
     * 切换模式并渲染：
     *  - 学习模式：居中大字讲解+笔顺 → 停留 5 秒 → 汉字移至左侧并显示图片注解
     *  - 闯关模式：隐藏拼音与拆解（防止直接看答案），老师提问后逐笔书写
     * 切换后焦点自动落到该模式的主操作按钮，保证「切换即就绪」。
     */
    private fun setMode(target: Int, focusTarget: View? = null, silent: Boolean = false) {
        if (modeInitialized && target == mode) {
            focusTarget?.post { focusTarget.requestFocus() }
            return
        }
        modeInitialized = true
        mode = target
        renderModeSwitch()
        if (target == MODE_LEARN) {
            showLearn(playAudio = !silent)
        } else {
            showQuiz()
        }
        val ft = focusTarget ?: if (target == MODE_LEARN) btnReplay else btnCorrect
        ft.post { ft.requestFocus() }
    }

    private fun renderModeSwitch() {
        val learn = mode == MODE_LEARN
        // 当前模式：实心蓝底白字（与首页模式卡「已选」同色）
        segLearn.setBgKeepPadding(roundBg(if (learn) Palette.indigo else 0x00000000, 19f))
        segQuiz.setBgKeepPadding(roundBg(if (!learn) Palette.indigo else 0x00000000, 19f))
        segLearn.setTextColorInt(if (learn) Palette.white else Palette.ink2)
        segQuiz.setTextColorInt(if (!learn) Palette.white else Palette.ink2)
    }

    // ---------------- 学习模式：居中讲解 → 左移 + 图片注解 ----------------

    private fun showLearn(playAudio: Boolean) {
        applyMeta()
        learnBar.visibility = View.VISIBLE
        quizBar.visibility = View.GONE
        pinyinPill.visibility = View.VISIBLE
        centerPinyin.visibility = View.VISIBLE
        breakLabel.visibility = View.VISIBLE
        breakRow.visibility = View.VISIBLE
        tipLabel.text = "记忆小提示"
        if (playAudio) pet.play(PetView.Action.TALK, 7200L) else pet.play(PetView.Action.IDLE)
        enterLearnStageA(playAudio)
    }

    /**
     * 阶段 A：汉字居中放大，老师讲解的同时逐笔书写；
     * 书写完成后停留 5 秒，再进入阶段 B（汉字移到左侧 + 右侧显示图片注解）。
     */
    private fun enterLearnStageA(playAudio: Boolean) {
        val token = ++stageToken
        centerStage.animate().cancel()
        splitRow.animate().cancel()

        splitRow.visibility = View.GONE
        centerStage.visibility = View.VISIBLE
        centerStage.alpha = 1f
        centerStage.translationX = 0f
        centerStage.scaleX = 1f
        centerStage.scaleY = 1f

        // 居中卡保持正方形：边长 = 舞台高度
        centerStage.post {
            if (token != stageToken) return@post
            val side = centerStage.height
            if (side > 0 && centerCard.layoutParams.width != side) {
                centerCard.layoutParams = centerCard.layoutParams.apply { width = side }
                centerCard.requestLayout()
            }
        }

        setBubble("老师讲解", learnBubbleText(), Tones.jade)
        centerGlyph.prepareWrite()
        if (playAudio) audio.play(lesson.audio) else audio.stop()

        centerGlyph.playStrokes(480) {
            if (token != stageToken || mode != MODE_LEARN) return@playStrokes
            handler.postDelayed({
                if (token != stageToken || mode != MODE_LEARN) return@postDelayed
                enterLearnStageB(animate = true)
            }, SPLIT_DELAY_MS)
        }
    }

    /**
     * 阶段 B：汉字移到左侧，右侧图片注解（纸艺场景 + 字形拆解 + 记忆提示）淡入。
     */
    private fun enterLearnStageB(animate: Boolean) {
        stageToken++
        splitRow.visibility = View.VISIBLE
        glyph.showChar()

        if (!animate) {
            centerStage.visibility = View.GONE
            splitRow.alpha = 1f
            scene.showImmediately()
            return
        }

        // 居中大字向左滑出并缩小淡出，同步显示左字卡与右图卡
        splitRow.alpha = 0f
        splitRow.animate().alpha(1f).setDuration(380).start()
        val shift = -centerStage.width * 0.27f
        centerStage.animate()
            .alpha(0f)
            .translationX(shift)
            .scaleX(0.74f)
            .scaleY(0.74f)
            .setDuration(360)
            .withEndAction {
                centerStage.visibility = View.GONE
                centerStage.translationX = 0f
                centerStage.scaleX = 1f
                centerStage.scaleY = 1f
            }
            .start()
        scene.popUp()
    }

    /**
     * 闯关模式：先在居中米字格逐笔书写汉字（不显示拼音、拆解与图片），
     * 写完后朗读「小朋友，这个字读什么呢？」，等家长按「答对了」才揭示图片注解，
     * 避免小朋友只认图片不认汉字。
     */
    private fun showQuiz() {
        applyMeta()
        learnBar.visibility = View.GONE
        quizBar.visibility = View.VISIBLE
        applyQuizQuestionState()

        setBubble("老师提问", "小朋友，这个字读什么呢？", Tones.indigo)
        pet.play(PetView.Action.IDLE)
        audio.stop()
        val token = resetQuizCenter()
        startQuizWriteAndPrompt(token)
    }

    /** 闯关「未揭示答案」时的右侧与提示状态：隐藏拼音、拆解与图片。 */
    private fun applyQuizQuestionState() {
        pinyinPill.visibility = View.INVISIBLE
        breakLabel.visibility = View.INVISIBLE
        breakRow.visibility = View.INVISIBLE
        tipLabel.text = "小提示"
        structChip.text = "想一想 · 这个字念什么？"
        structChip.setTextColorInt(Palette.indigoDeep)
        structChip.setBgKeepPadding(roundBg(Palette.indigoSoft, 11f))
    }

    /** 回到「居中书写、未揭示答案」的初始状态，返回本次阶段令牌。 */
    private fun resetQuizCenter(): Int {
        val token = ++stageToken
        quizRevealed = false
        centerStage.animate().cancel()
        splitRow.animate().cancel()
        splitRow.visibility = View.GONE
        centerStage.visibility = View.VISIBLE
        centerStage.alpha = 1f
        centerStage.translationX = 0f
        centerStage.scaleX = 1f
        centerStage.scaleY = 1f
        centerPinyin.visibility = View.INVISIBLE
        centerGlyph.prepareWrite()

        // 居中卡保持正方形：边长 = 舞台高度
        centerStage.post {
            if (token != stageToken) return@post
            val side = centerStage.height
            if (side > 0 && centerCard.layoutParams.width != side) {
                centerCard.layoutParams = centerCard.layoutParams.apply { width = side }
                centerCard.requestLayout()
            }
        }
        return token
    }

    /** 居中逐笔书写，写完后再朗读提问。 */
    private fun startQuizWriteAndPrompt(token: Int) {
        centerGlyph.playStrokes(520) {
            if (token != stageToken || mode != MODE_QUIZ || quizRevealed) return@playStrokes
            pet.play(PetView.Action.TALK, 3600L)
            audio.play("quiz_prompt")
        }
    }

    /** 家长按「答对了」后才把汉字移到左侧，并展示右侧图片与字形拆解。 */
    private fun revealQuizAnswer() {
        val token = ++stageToken
        quizRevealed = true
        pinyinPill.visibility = View.VISIBLE
        breakLabel.visibility = View.VISIBLE
        breakRow.visibility = View.VISIBLE
        tipLabel.text = "记忆小提示"
        splitRow.visibility = View.VISIBLE
        splitRow.alpha = 0f
        splitRow.animate().alpha(1f).setDuration(380).start()
        glyph.showChar()

        val shift = -centerStage.width * 0.27f
        centerStage.animate()
            .alpha(0f)
            .translationX(shift)
            .scaleX(0.74f)
            .scaleY(0.74f)
            .setDuration(360)
            .withEndAction {
                if (token == stageToken) {
                    centerStage.visibility = View.GONE
                    centerStage.translationX = 0f
                    centerStage.scaleX = 1f
                    centerStage.scaleY = 1f
                }
            }
            .start()
        scene.popUp()
    }

    private fun learnBubbleText(): CharSequence {
        val prefix = "「${lesson.char}」${lesson.pinyin}"
        val s = SpannableString("$prefix  ${lesson.meaning}")
        s.setSpan(ForegroundColorSpan(Palette.brand), 0, prefix.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        s.setSpan(StyleSpan(Typeface.BOLD), 0, prefix.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        s.setSpan(RelativeSizeSpan(1.12f), 0, prefix.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        return s
    }

    private fun setBubble(tag: String, text: CharSequence, tone: Tone) {
        bubbleTag.text = tag
        bubbleTag.setTextColorInt(tone.deep)
        bubbleTag.setBgKeepPadding(roundBg(tone.soft, 10f))
        bubble.text = text
        bubbleBox.setBgKeepPadding(roundBg(0xFAFFFFFF.toInt(), 24f, tone.main, 1.6f))
    }

    // ---------------- 学习模式操作 ----------------

    /** 再听一遍：回到居中阶段，重新讲解 + 笔顺 → 5 秒后左移出图注。 */
    private fun replayAudio() {
        setBubble("老师讲解", learnBubbleText(), Tones.jade)
        enterLearnStageA(playAudio = true)
    }

    /** 看笔顺：同样在居中舞台重播笔顺，随后回到左字右图。 */
    private fun playStrokeDemo() {
        setBubble("老师讲解", learnBubbleText(), Tones.jade)
        enterLearnStageA(playAudio = false)
    }

    private fun goHome() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        })
        finish()
    }

    // ---------------- 闯关模式回应 ----------------

    private fun respond(kind: String) {
        when (kind) {
            "correct" -> {
                if (quizRevealed) {
                    btnNext.requestFocus()
                    return
                }
                val prefs = getSharedPreferences("progress", Context.MODE_PRIVATE)
                stars = prefs.getInt("stars", 0) + 1
                prefs.edit()
                    .putInt("stars", stars)
                    .putBoolean("done_${lesson.char}", true)
                    .apply()
                updateStars(true)
                setBubble("回答正确", "答对了，太棒了！", Tones.jade)
                structChip.text = "答对啦 · 记住这个字"
                structChip.setTextColorInt(Palette.jadeDeep)
                structChip.setBgKeepPadding(roundBg(Palette.jadeSoft, 11f))
                revealQuizAnswer()
                pet.play(PetView.Action.CORRECT, 3000L)
                playEffect("correct")
                audio.play("fb_correct")
                btnNext.post { btnNext.requestFocus() }
            }
            "wrong" -> {
                setBubble("再想一想", "答错了，没关系，我们再来一次。", Tones.rose)
                pet.play(PetView.Action.WRONG, 3000L)
                playEffect("wrong")
                audio.play("fb_wrong")
                btnCorrect.post { btnCorrect.requestFocus() }
            }
            "retry" -> {
                setBubble("鼓励一下", "再来一次吧，你可以的。", Tones.amber)
                pet.play(PetView.Action.RETRY, 2400L)
                playEffect("retry")
                applyQuizQuestionState()
                val token = resetQuizCenter()
                audio.play("fb_retry") {
                    if (token == stageToken && mode == MODE_QUIZ && !quizRevealed) {
                        startQuizWriteAndPrompt(token)
                    }
                }
                btnCorrect.post { btnCorrect.requestFocus() }
            }
            "next" -> advanceNext()
        }
    }

    /**
     * 进入下一关：
     *  - 闯关模式：下一关继续闯关，焦点回到「答对了」
     *  - 学习模式：下一关继续学习（讲解 + 笔顺），焦点留在「下一关」方便连续学习
     * 不等待提示音播放完成，固定短延时后切换，避免音频回调异常导致按钮无响应。
     */
    private fun advanceNext() {
        if (advancing) return
        advancing = true
        setBubble("真棒", "真棒，我们进入下一关。", Tones.indigo)
        pet.play(PetView.Action.NEXT, 2400L)
        playEffect("next")
        audio.play("fb_next")
        val keepMode = mode
        handler.postDelayed({
            if (isFinishing || isDestroyed) return@postDelayed
            if (index + 1 < Lessons.list.size) {
                loadLesson(index + 1)
                // 下一关沿用当前模式：闯关进来就继续闯关，学习进来就继续学习
                modeInitialized = false
                setMode(keepMode, if (keepMode == MODE_QUIZ) btnCorrect else btnLearnNext)
            } else {
                finish()
            }
        }, NEXT_DELAY_MS)
    }

    private fun playEffect(kind: String) {
        val (freq, dur, freq2) = when (kind) {
            "correct" -> Triple(880f, 120, 1320f)
            "wrong" -> Triple(330f, 180, 262f)
            "retry" -> Triple(523f, 100, 659f)
            else -> Triple(659f, 110, 880f)
        }
        Thread {
            try {
                val sampleRate = 44100
                val total = (sampleRate * dur * 2 / 1000)
                val buf = ShortArray(total)
                for (i in 0 until total) {
                    val t = i.toFloat() / sampleRate
                    val f = if (i < total / 2) freq else freq2
                    buf[i] = (kotlin.math.sin(2 * kotlin.math.PI * f * t) * 6000).toInt().toShort()
                }
                val track = android.media.AudioTrack(
                    android.media.AudioManager.STREAM_MUSIC, sampleRate,
                    android.media.AudioFormat.CHANNEL_OUT_MONO,
                    android.media.AudioFormat.ENCODING_PCM_16BIT,
                    buf.size, android.media.AudioTrack.MODE_STATIC
                )
                track.write(buf, 0, buf.size)
                track.play()
                Thread.sleep(dur * 2L + 100)
                track.release()
            } catch (_: Exception) {
            }
        }.start()
    }

    override fun onResume() {
        super.onResume()
        DisplaySettings.apply(this)
    }

    // ---------------- 返回键 ----------------

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // 返回键统一回到识字首页，不再强制切换模式
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            finish()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        super.onDestroy()
        stageToken++
        handler.removeCallbacksAndMessages(null)
        audio.release()
    }
}
