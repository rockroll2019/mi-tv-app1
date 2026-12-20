package com.workbuddy.mitvlearn

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/**
 * 英语关卡页：
 *  - 学习模式：单词卡（英文 + 中文 + 代码绘制图片）→ 英文朗读 →（翻译开启时）中文翻译 →
 *    3 秒跟读倒计时（按确定可跳过）→ 消散转场 → 果园短剧（逐句严格排队朗读，不抢读）。
 *    翻译关闭时：只朗读英文（标题 / 单词 / 短剧英文台词），中文文字仍显示但不朗读。
 *  - 闯关模式：只显示英文和图片；中文提问「<中文释义>用英语怎么读呢？」；
 *    家长用遥控器判定 答错了 / 答对了；答对后播放短剧但只朗读中文部分，
 *    每句中文读完追问「用英语怎么说呢？」，然后冻结动画等待家长按「下一句」继续。
 */
class EnglishLessonActivity : Activity() {

    private companion object {
        const val MODE_LEARN = 0
        const val MODE_QUIZ = 1
        /** 朗读后跟读等待时长（秒数缩短为 3 秒）。 */
        const val COUNTDOWN_MS = 3000L
        const val NEXT_DELAY_MS = 700L
        const val PREF_TRANS = "en_translate"

        // 闯关短剧各句之后的冻结时间点（毫秒，与 EnglishStageView 时间轴对应）
        const val QUIZ_PAUSE_1 = 6350L
        const val QUIZ_PAUSE_2 = 13000L
        const val QUIZ_PAUSE_3 = 20900L

        // 闯关阶段
        const val QUIZ_STAGE_QUESTION = 0
        const val QUIZ_STAGE_TRANSITION = 1
        const val QUIZ_STAGE_DRAMA = 2
        const val QUIZ_STAGE_END = 3
        const val QUIZ_STAGE_FINISHED = 4
    }

    private lateinit var audioVoice: AudioManager
    private lateinit var audioSfx: AudioManager
    private val handler = Handler(Looper.getMainLooper())

    private var index = 0
    private lateinit var lesson: EnglishLesson
    private var mode = MODE_LEARN
    private var modeInitialized = false
    private var stars = 0
    private var stageToken = 0
    private var countdownActive = false
    private var skipAvailable = false
    private var skipKeyConsumed = false // 已拦截「确定」按下：其抬起事件也一并吞掉，避免误触发焦点按钮
    private var advancing = false
    private var quizStage = QUIZ_STAGE_QUESTION

    // 短剧朗读/暂停控制
    private var dramaSpeechDone = false
    private var dramaTimeDone = false
    private var quizDramaPaused = false      // 动画已定格 + 提问已读完，可响应「下一句」
    private var quizDramaFrozen = false      // 动画已在预设时间点定格
    private var quizAskDone = false          // 本段「用英语怎么说呢？」已读完
    private var quizDramaSegment = 0
    private var quizDramaTimeDone = false
    private var quizDramaVoiceDone = false

    private lateinit var pet: PetView
    private lateinit var crumb: TextView
    private lateinit var modeSwitch: LinearLayout
    private lateinit var segLearn: TextView
    private lateinit var segQuiz: TextView
    private lateinit var transToggle: TextView
    private lateinit var starChip: FrameLayout
    private lateinit var starsText: TextView
    private lateinit var enBadge: FrameLayout
    private lateinit var enBadgeText: TextView
    private lateinit var bubbleBox: FrameLayout
    private lateinit var bubbleTag: TextView
    private lateinit var bubbleEn: TextView
    private lateinit var bubbleZh: TextView
    private lateinit var stage: FrameLayout
    private lateinit var stageView: EnglishStageView
    private lateinit var learnBar: LinearLayout
    private lateinit var quizBar: LinearLayout
    private lateinit var quizDramaBar: LinearLayout
    private lateinit var quizDramaHint: TextView
    private lateinit var btnHome: TextView
    private lateinit var btnHomeQuiz: TextView
    private lateinit var btnReplay: TextView
    private lateinit var btnStartQuiz: TextView
    private lateinit var btnLearnNext: TextView
    private lateinit var btnCorrect: TextView
    private lateinit var btnWrong: TextView
    private lateinit var btnRetry: TextView
    private lateinit var btnNext: TextView
    private lateinit var btnQuizNext: TextView
    private lateinit var btnDramaHome: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_english_lesson)
        DisplaySettings.apply(this)

        index = intent.getIntExtra("index", 0)
            .coerceIn(0, (EnglishLessons.list.size - 1).coerceAtLeast(0))
        lesson = EnglishLessons.list[index]
        audioVoice = AudioManager(this)
        audioSfx = AudioManager(this)
        stars = getSharedPreferences("progress", Context.MODE_PRIVATE).getInt("stars", 0)

        bindViews()
        styleStatic()
        updateStars(false)
        applyMeta()

        val initialMode = if (intent.getIntExtra("mode", MODE_LEARN) == MODE_QUIZ) MODE_QUIZ else MODE_LEARN
        setMode(initialMode, if (initialMode == MODE_QUIZ) btnCorrect else btnReplay, force = true)
    }

    // ---------------- 翻译开关 ----------------

    private fun translationOn(): Boolean =
        getSharedPreferences("progress", Context.MODE_PRIVATE).getBoolean(PREF_TRANS, true)

    private fun toggleTranslation() {
        val next = !translationOn()
        getSharedPreferences("progress", Context.MODE_PRIVATE).edit()
            .putBoolean(PREF_TRANS, next).apply()
    }

    private fun styleTransToggle() {
        val on = translationOn()
        val focused = transToggle.isFocused
        transToggle.text = if (on) "翻译：开" else "翻译：关"
        val bg = when {
            focused -> roundBg(Palette.indigo, 20f, Palette.indigoDeep, 2f)
            on -> roundBg(Palette.jadeSoft, 20f, Palette.jade, 1.6f)
            else -> roundBg(0xFFF1EBE0.toInt(), 20f, Palette.line, 1.4f)
        }
        transToggle.setBgKeepPadding(bg)
        transToggle.setTextColorInt(
            when {
                focused -> Palette.white
                on -> Palette.jadeDeep
                else -> Palette.ink2
            }
        )
        val s = if (focused) 1.05f else 1f
        transToggle.scaleX = s
        transToggle.scaleY = s
        transToggle.elevation = dpf(if (focused) 8f else 2f)
    }

    // ---------------- 绑定与样式 ----------------

    private fun bindViews() {
        pet = findViewById(R.id.pet)
        crumb = findViewById(R.id.crumb)
        modeSwitch = findViewById(R.id.modeSwitch)
        segLearn = findViewById(R.id.segLearn)
        segQuiz = findViewById(R.id.segQuiz)
        transToggle = findViewById(R.id.transToggle)
        starChip = findViewById(R.id.starChip)
        starsText = findViewById(R.id.starsText)
        enBadge = findViewById(R.id.enBadge)
        enBadgeText = findViewById(R.id.enBadgeText)
        bubbleBox = findViewById(R.id.bubbleBox)
        bubbleTag = findViewById(R.id.bubbleTag)
        bubbleEn = findViewById(R.id.bubbleEn)
        bubbleZh = findViewById(R.id.bubbleZh)
        stage = findViewById(R.id.stage)
        stageView = findViewById(R.id.stageView)
        learnBar = findViewById(R.id.learnBar)
        quizBar = findViewById(R.id.quizBar)
        quizDramaBar = findViewById(R.id.quizDramaBar)
        quizDramaHint = findViewById(R.id.quizDramaHint)
        btnHome = findViewById(R.id.btnHome)
        btnHomeQuiz = findViewById(R.id.btnHomeQuiz)
        btnReplay = findViewById(R.id.btnReplay)
        btnStartQuiz = findViewById(R.id.btnStartQuiz)
        btnLearnNext = findViewById(R.id.btnLearnNext)
        btnCorrect = findViewById(R.id.btnCorrect)
        btnWrong = findViewById(R.id.btnWrong)
        btnRetry = findViewById(R.id.btnRetry)
        btnNext = findViewById(R.id.btnNext)
        btnQuizNext = findViewById(R.id.btnQuizNext)
        btnDramaHome = findViewById(R.id.btnDramaHome)
        // 短剧动画在帧循环内到达预设时间点时精确定格，通知业务层切换提示
        stageView.onPausePoint = { freezeQuizDrama() }
    }

    private fun styleStatic() {
        // 顶部模式切换（与识字页一致）
        val trackNormal = roundBg(Palette.white, 22f, Palette.line, 1.4f)
        val trackFocus = roundBg(Palette.white, 22f, Palette.indigo, 2.4f)
        modeSwitch.makePressable(
            normalBg = trackNormal, focusBg = trackFocus,
            focusScale = 1.03f, normalElev = dpf(2f), focusElev = dpf(7f)
        )
        modeSwitch.setOnClickListener { toggleMode() }
        modeSwitch.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT -> { setMode(MODE_LEARN, btnReplay); true }
                KeyEvent.KEYCODE_DPAD_RIGHT -> { transToggle.requestFocus(); true }
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> { toggleMode(); true }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    (if (mode == MODE_LEARN) btnReplay else btnCorrect).requestFocus()
                    true
                }
                else -> false
            }
        }

        // 翻译开关：位于模式切换右侧，点击/确定切换；中文文字始终显示，关闭后只影响朗读
        transToggle.setOnFocusChangeListener { _, _ -> styleTransToggle() }
        transToggle.setOnClickListener {
            toggleTranslation()
            styleTransToggle()
        }
        transToggle.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> { modeSwitch.requestFocus(); true }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    (if (mode == MODE_LEARN) btnReplay else btnCorrect).requestFocus()
                    true
                }
                else -> false
            }
        }
        styleTransToggle()

        starChip.background = roundBg(Palette.amberSoft, 18f)
        starsText.setTextColorInt(Palette.amberDeep)

        enBadge.background = roundBg(Palette.indigo, 50f, Palette.indigoDeep, 2f)
        enBadge.elevation = dpf(4f)
        enBadgeText.setTextColorInt(Palette.white)

        stage.background = roundBg(Palette.white, 26f, Palette.line, 1.2f)
        stage.clipToOutline = true
        stage.elevation = dpf(4f)

        styleSecondary(btnHome)
        styleSecondary(btnHomeQuiz)
        styleSecondary(btnReplay)
        styleSecondary(btnDramaHome)
        stylePrimary(btnStartQuiz)
        stylePrimary(btnQuizNext)
        styleQuizButton(btnCorrect, Tones.jade)
        styleQuizButton(btnWrong, Tones.rose)
        styleQuizButton(btnRetry, Tones.amber)
        styleQuizButton(btnNext, Tones.indigo)
        styleQuizButton(btnLearnNext, Tones.indigo)

        btnHome.setOnClickListener { goHome() }
        btnHomeQuiz.setOnClickListener { goHome() }
        btnReplay.setOnClickListener { replayLearn() }
        btnStartQuiz.setOnClickListener { setMode(MODE_QUIZ, btnCorrect) }
        btnLearnNext.setOnClickListener { advanceNext() }
        btnCorrect.setOnClickListener { respond("correct") }
        btnWrong.setOnClickListener { respond("wrong") }
        btnRetry.setOnClickListener { respond("retry") }
        btnNext.setOnClickListener { advanceNext() }
        btnQuizNext.setOnClickListener { onQuizNextClick() }
        btnDramaHome.setOnClickListener { goHome() }
    }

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

    private fun applyMeta() {
        crumb.text = "英语 · 第 ${index + 1} 关 / ${EnglishLessons.list.size}"
    }

    private fun setBubble(tag: String, en: String, zh: String, tone: Tone, zhAlpha: Float = 1f) {
        bubbleTag.text = tag
        bubbleTag.setTextColorInt(tone.deep)
        bubbleTag.setBgKeepPadding(roundBg(tone.soft, 10f))
        bubbleEn.text = en
        bubbleEn.visibility = if (en.isEmpty()) View.GONE else View.VISIBLE
        bubbleZh.animate().cancel()
        bubbleZh.text = zh
        bubbleZh.visibility = if (zh.isEmpty()) View.GONE else View.VISIBLE
        bubbleZh.alpha = zhAlpha
        bubbleBox.setBgKeepPadding(roundBg(0xFAFFFFFF.toInt(), 24f, tone.main, 1.6f))
    }

    private fun revealZhLine() {
        bubbleZh.animate().alpha(1f).setDuration(160).start()
    }

    /** 延时任务统一带令牌校验：切模式 / 重播 / 下一关 / 短剧暂停后旧回调自动失效。 */
    private fun after(tk: Int, delayMs: Long, action: () -> Unit) {
        handler.postDelayed({
            if (tk == stageToken && !isFinishing && !isDestroyed) action()
        }, delayMs)
    }

    /** 相对短剧时间轴的延时：到达短剧绝对时间 absMs（虚拟时钟）时执行。 */
    private fun afterAbs(tk: Int, absMs: Long, action: () -> Unit) {
        val cur = stageView.dramaTimeMs()
        after(tk, (absMs - cur).coerceAtLeast(0L)) { action() }
    }

    // ---------------- 模式切换 ----------------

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
        renderModeSwitch()
        if (target == MODE_LEARN) startLearnFlow() else startQuizFlow()
        val ft = focusTarget ?: if (target == MODE_LEARN) btnReplay else btnCorrect
        ft.post { ft.requestFocus() }
    }

    private fun renderModeSwitch() {
        val learn = mode == MODE_LEARN
        segLearn.setBgKeepPadding(roundBg(if (learn) Palette.indigo else 0x00000000, 18f))
        segQuiz.setBgKeepPadding(roundBg(if (!learn) Palette.indigo else 0x00000000, 18f))
        segLearn.setTextColorInt(if (learn) Palette.white else Palette.ink2)
        segQuiz.setTextColorInt(if (!learn) Palette.white else Palette.ink2)
    }

    // ---------------- 学习模式 ----------------

    private fun startLearnFlow() {
        val tk = ++stageToken
        countdownActive = false
        skipAvailable = false
        skipKeyConsumed = false
        quizStage = QUIZ_STAGE_QUESTION
        advancing = false
        dramaSpeechDone = false
        dramaTimeDone = false
        audioVoice.stop()
        audioSfx.stop()
        pet.play(PetView.Action.IDLE)
        learnBar.visibility = View.VISIBLE
        quizBar.visibility = View.GONE
        quizDramaBar.visibility = View.GONE
        stageView.showWord(lesson.word, lesson.translation, lesson.art, showZh = true, quiz = false)
        setBubble("今日单词", lesson.word, lesson.translation, Tones.indigo)
        pet.play(PetView.Action.TALK, 6000L)
        audioSfx.play("en_sfx_chime")
        after(tk, 420) {
            stageView.pulseWord()
            audioVoice.play(lesson.wordAudioEn) {
                if (tk != stageToken) return@play
                after(tk, 160) {
                    if (tk != stageToken) return@after
                    stageView.pulseWord()
                    if (translationOn()) {
                        audioVoice.play(lesson.wordAudioZh) {
                            if (tk == stageToken) startCountdown(tk)
                        }
                    } else {
                        // 翻译关闭：学习模式只朗读英文内容，中文文字仍显示
                        startCountdown(tk)
                    }
                }
            }
        }
    }

    private fun startCountdown(tk: Int) {
        if (tk != stageToken) return
        countdownActive = true
        skipAvailable = true
        stageView.startCountdown(COUNTDOWN_MS)
        setBubble("跟我读", lesson.word, "大声读一读，按确定键可以跳过", Tones.jade)
        after(tk, COUNTDOWN_MS) {
            if (tk == stageToken && countdownActive) {
                countdownActive = false
                skipAvailable = false
                stageView.stopCountdown()
                val ntk = ++stageToken
                enterDissolveToDrama(ntk)
            }
        }
    }

    private fun skipCountdown() {
        if (!countdownActive || !skipAvailable) return
        countdownActive = false
        skipAvailable = false
        stageView.stopCountdown()
        val tk = ++stageToken
        enterDissolveToDrama(tk)
    }

    private fun enterDissolveToDrama(tk: Int) {
        audioSfx.play("en_sfx_whoosh")
        stageView.startDissolve()
        setBubble("Story", lesson.titleEn, lesson.titleZh, Tones.amber)
        after(tk, EnglishStageView.DISSOLVE_MS + 30) {
            startDrama(tk)
        }
    }

    private fun replayLearn() {
        if (mode != MODE_LEARN) return
        startLearnFlow()
        btnReplay.post { btnReplay.requestFocus() }
    }

    // ---------------- 闯关模式：提问阶段 ----------------

    private fun startQuizFlow() {
        val tk = ++stageToken
        countdownActive = false
        skipAvailable = false
        skipKeyConsumed = false
        quizStage = QUIZ_STAGE_QUESTION
        advancing = false
        quizDramaPaused = false
        quizDramaFrozen = false
        quizAskDone = false
        quizDramaSegment = 0
        dramaSpeechDone = false
        dramaTimeDone = false
        audioVoice.stop()
        audioSfx.stop()
        pet.play(PetView.Action.IDLE)
        learnBar.visibility = View.GONE
        quizBar.visibility = View.VISIBLE
        quizDramaBar.visibility = View.GONE
        btnQuizNext.text = "下一句"
        stageView.showWord(lesson.word, lesson.translation, lesson.art, showZh = false, quiz = true)
        setBubble("老师提问", "What's this in English?", "${lesson.translation}用英语怎么读呢？", Tones.indigo)
        pet.play(PetView.Action.TALK, 3800L)
        audioSfx.play("en_sfx_chime")
        after(tk, 420) { audioVoice.play(lesson.quizPromptAudio) }
        btnCorrect.post { btnCorrect.requestFocus() }
    }

    private fun respond(kind: String) {
        when (kind) {
            "correct" -> onCorrect()
            "wrong" -> onWrong()
            "retry" -> onRetry()
        }
    }

    private fun onCorrect() {
        if (mode != MODE_QUIZ || quizStage != QUIZ_STAGE_QUESTION) return
        quizStage = QUIZ_STAGE_TRANSITION
        countdownActive = false
        skipAvailable = false
        val tk = ++stageToken

        val prefs = getSharedPreferences("progress", Context.MODE_PRIVATE)
        stars = prefs.getInt("stars", 0) + 1
        prefs.edit()
            .putInt("stars", stars)
            .putBoolean("en_done_${lesson.id}", true)
            .putInt("last_en_index", index)
            .apply()
        updateStars(true)

        setBubble("回答正确", "Great job!", "答对了，太棒了！", Tones.jade)
        stageView.revealChinese()
        audioSfx.play("en_sfx_chime")
        pet.play(PetView.Action.CORRECT, 3200L)
        playEffect("correct")

        audioVoice.play("en_fb_correct") {
            if (tk != stageToken) return@play
            after(tk, 230) { beginQuizDrama(tk) }
        }
    }

    private fun beginQuizDrama(tk: Int) {
        if (tk != stageToken) return
        quizBar.visibility = View.GONE
        quizDramaBar.visibility = View.VISIBLE
        btnQuizNext.text = "下一句"
        setQuizDramaHint("准备播放小短剧…")
        audioSfx.play("en_sfx_whoosh")
        stageView.startDissolve()
        setBubble("Story", lesson.titleEn, lesson.titleZh, Tones.amber)
        btnQuizNext.post { btnQuizNext.requestFocus() }
        after(tk, EnglishStageView.DISSOLVE_MS + 30) { startQuizDrama(tk) }
    }

    private fun onWrong() {
        if (mode != MODE_QUIZ || quizStage != QUIZ_STAGE_QUESTION) return
        setBubble("再想一想", "Try again!", "答错了，没关系，我们再来一次。", Tones.rose)
        stageView.shakeWord()
        pet.play(PetView.Action.WRONG, 3000L)
        playEffect("wrong")
        audioVoice.play("en_fb_wrong")
        btnCorrect.post { btnCorrect.requestFocus() }
    }

    private fun onRetry() {
        if (mode != MODE_QUIZ || quizStage != QUIZ_STAGE_QUESTION) return
        quizStage = QUIZ_STAGE_QUESTION
        countdownActive = false
        skipAvailable = false
        val tk = ++stageToken
        audioVoice.stop()
        audioSfx.stop()
        stageView.showWord(lesson.word, lesson.translation, lesson.art, showZh = false, quiz = true)
        setBubble("老师提问", "What's this in English?", "${lesson.translation}用英语怎么读呢？", Tones.indigo)
        pet.play(PetView.Action.RETRY, 2400L)
        playEffect("retry")
        audioVoice.play("en_fb_retry") {
            if (tk != stageToken) return@play
            after(tk, 180) {
                if (tk == stageToken) audioVoice.play(lesson.quizPromptAudio)
            }
        }
        btnCorrect.post { btnCorrect.requestFocus() }
    }

    // ---------------- 闯关模式：中文短剧 + 逐句暂停 ----------------

    private fun setQuizDramaHint(text: String) {
        quizDramaHint.text = text
    }

    private fun startQuizDrama(tk: Int) {
        if (tk != stageToken) return
        quizStage = QUIZ_STAGE_DRAMA
        quizDramaPaused = false
        quizDramaFrozen = false
        quizAskDone = false
        quizDramaSegment = 0
        quizDramaTimeDone = false
        quizDramaVoiceDone = false
        setQuizDramaHint("正在播放小短剧…")
        stageView.startDrama()
        pet.play(PetView.Action.IDLE)
        runQuizDramaSegment(tk, 0)
        btnQuizNext.post { btnQuizNext.requestFocus() }
    }

    /**
     * 播放第 seg 段（0..3）。每句只朗读中文，随后追问「用英语怎么说呢？」并请求在 pauseAtMs 冻结。
     * 时间点均为短剧绝对时间（毫秒）。
     */
    private fun runQuizDramaSegment(tk: Int, seg: Int) {
        if (tk != stageToken) return
        quizDramaFrozen = false
        quizAskDone = false
        val lines = lesson.lines
        when (seg) {
            0 -> quizNarrate(tk, lines[0], 2250L, 2350L, QUIZ_PAUSE_1)
            1 -> quizNarrate(tk, lines[1], 6650L, 6750L, QUIZ_PAUSE_2)
            2 -> quizNarrate(tk, lines[2], 16650L, 16750L, QUIZ_PAUSE_3)
            else -> {
                // 尾声：只朗读中文单词，随后短剧结束
                afterAbs(tk, 21150L) { setBubble("学会了", lesson.word, lesson.translation, Tones.jade) }
                afterAbs(tk, 21200L) {
                    audioVoice.play(lesson.wordAudioZh) {
                        if (tk != stageToken) return@play
                        quizDramaVoiceDone = true
                        maybeEndQuizDrama(tk)
                    }
                }
                afterAbs(tk, EnglishStageView.DRAMA_DURATION) {
                    quizDramaTimeDone = true
                    maybeEndQuizDrama(tk)
                }
            }
        }
    }

    private fun quizNarrate(tk: Int, line: EnglishLine, bubbleAtMs: Long, voiceAtMs: Long, pauseAtMs: Long) {
        afterAbs(tk, bubbleAtMs) {
            setBubble("旁白", line.en, line.zh, Tones.indigo, zhAlpha = 1f)
        }
        afterAbs(tk, voiceAtMs) {
            audioVoice.play(line.zhAudio) {
                if (tk != stageToken) return@play
                setBubble("用英语怎么说？", line.en, line.zh, Tones.jade, zhAlpha = 1f)
                audioVoice.play("zh_ask_sentence") {
                    if (tk != stageToken) return@play
                    quizAskDone = true
                    armQuizPauseIfReady()
                }
            }
        }
        // 动画由舞台帧循环按虚拟时钟在预设时间点精确定格（不受主线程消息延迟影响），
        // 提问读完（quizAskDone）后才允许按「下一句」继续，避免抢断提问。
        stageView.setPausePoint(pauseAtMs)
    }

    /** 在预设时间点冻结短剧动画（由舞台帧循环回调）。 */
    private fun freezeQuizDrama() {
        if (mode != MODE_QUIZ || quizStage != QUIZ_STAGE_DRAMA || quizDramaFrozen) return
        quizDramaFrozen = true
        stageView.pauseAnimation()
        setQuizDramaHint("请引导孩子说出这句英语，再按「下一句」继续")
        pet.play(PetView.Action.TALK, 1800L)
        armQuizPauseIfReady()
    }

    /** 动画已定格且「用英语怎么说呢？」已读完，才进入等待按键的暂停态。 */
    private fun armQuizPauseIfReady() {
        if (quizStage != QUIZ_STAGE_DRAMA) return
        if (!quizDramaFrozen || !quizAskDone || quizDramaPaused) return
        quizDramaPaused = true
        audioSfx.play("en_sfx_chime")
    }

    private fun onQuizNextClick() {
        if (mode != MODE_QUIZ) return
        when {
            quizStage == QUIZ_STAGE_END -> advanceNext()
            quizStage == QUIZ_STAGE_DRAMA && quizDramaPaused -> {
                quizDramaPaused = false
                quizDramaFrozen = false
                quizAskDone = false
                val ntk = ++stageToken
                stageView.resumeAnimation()
                setQuizDramaHint("正在播放小短剧…")
                quizDramaSegment += 1
                btnQuizNext.text = "下一句"
                btnQuizNext.post { btnQuizNext.requestFocus() }
                runQuizDramaSegment(ntk, quizDramaSegment)
            }
        }
    }

    private fun maybeEndQuizDrama(tk: Int) {
        if (tk != stageToken || quizStage != QUIZ_STAGE_DRAMA) return
        if (!quizDramaTimeDone || !quizDramaVoiceDone) return
        quizStage = QUIZ_STAGE_END
        quizDramaPaused = false
        setBubble("学会了", lesson.word, lesson.translation, Tones.jade)
        audioSfx.play("en_sfx_chime")
        pet.play(PetView.Action.CORRECT, 2800L)
        btnQuizNext.text = "下一关"
        setQuizDramaHint("小短剧看完了，按「下一关」继续")
        btnQuizNext.post { btnQuizNext.requestFocus() }
    }

    // ---------------- 学习模式：短剧时间轴（英文 + 可选中文翻译） ----------------

    private class VoiceCue(val atMs: Long, val name: String, val onStart: (() -> Unit)? = null)

    /**
     * 严格排队朗读：每条语音只有在「到达最早开始时间 atMs」且「上一条已播完」后才开始，
     * 根治固定时间点串行排程导致的上一句未完就切下一句的问题。
     */
    private fun scheduleVoices(tk: Int, cues: List<VoiceCue>, onDone: (() -> Unit)? = null) {
        var i = 0
        fun step() {
            if (tk != stageToken) return
            if (i >= cues.size) {
                onDone?.invoke()
                return
            }
            val cue = cues[i++]
            val start = {
                if (tk != stageToken) {
                    Unit
                } else {
                    cue.onStart?.invoke()
                    audioVoice.play(cue.name) {
                        if (tk == stageToken) step()
                    }
                }
            }
            val wait = (cue.atMs - stageView.dramaTimeMs()).coerceAtLeast(0L)
            if (wait <= 0L) start() else after(tk, wait) { start() }
        }
        step()
    }

    private fun startDrama(tk: Int) {
        if (tk != stageToken) return
        stageView.startDrama()
        dramaSpeechDone = false
        dramaTimeDone = false
        val l1 = lesson.lines[0]
        val l2 = lesson.lines[1]
        val l3 = lesson.lines[2]
        val trans = translationOn()
        // 翻译关闭：中文仍完整显示（不置灰等待朗读）
        val dimZh = if (trans) 0.32f else 1f

        // 标题
        setBubble("Story", lesson.titleEn, lesson.titleZh, Tones.amber)
        // 台词 1
        after(tk, 2250) { setBubble("Lucy", l1.en, l1.zh, Tones.indigo, zhAlpha = dimZh) }
        // 台词 2（苹果掉落、露西接住咬一口）
        after(tk, 6650) { setBubble("Lucy", l2.en, l2.zh, Tones.rose, zhAlpha = dimZh) }
        if (lesson.art.isFruit) {
            // 水果关：苹果/水果掉落与咬一口音效
            after(tk, 7350) { audioSfx.play("en_sfx_thud") }
            after(tk, 7750) { audioSfx.play("en_sfx_crunch") }
        } else {
            // 颜色 / 彩虹 / 动物：主体反应时的轻铃音
            after(tk, 6720) { if (tk == stageToken) audioSfx.play("en_sfx_chime") }
        }
        // 台词 3
        after(tk, 16650) { setBubble("Lucy", l3.en, l3.zh, Tones.indigo, zhAlpha = dimZh) }
        // 收尾回扣单词
        after(tk, 21150) { setBubble("学会了", lesson.word, lesson.translation, Tones.jade) }

        // 语音队列（到达最早时间 + 上一条播完才播下一条）
        val cues = mutableListOf<VoiceCue>()
        cues += VoiceCue(350, lesson.titleAudio)
        cues += VoiceCue(2350, l1.enAudio)
        if (trans) cues += VoiceCue(4550, l1.zhAudio) { revealZhLine() }
        cues += VoiceCue(8300, l2.enAudio)
        if (trans) cues += VoiceCue(12100, l2.zhAudio) { revealZhLine() }
        cues += VoiceCue(16750, l3.enAudio)
        if (trans) cues += VoiceCue(19050, l3.zhAudio) { revealZhLine() }
        cues += VoiceCue(21200, lesson.wordAudioEn)
        if (trans) cues += VoiceCue(22600, lesson.wordAudioZh)

        scheduleVoices(tk, cues) {
            dramaSpeechDone = true
            maybeFinishLearnDrama(tk)
        }
        after(tk, EnglishStageView.DRAMA_DURATION) {
            dramaTimeDone = true
            maybeFinishLearnDrama(tk)
        }
    }

    private fun maybeFinishLearnDrama(tk: Int) {
        if (tk != stageToken || mode != MODE_LEARN) return
        if (dramaSpeechDone && dramaTimeDone) onDramaEnd(tk)
    }

    private fun onDramaEnd(tk: Int) {
        if (tk != stageToken) return
        setBubble("学会了", lesson.word, lesson.translation, Tones.jade)
        audioSfx.play("en_sfx_chime")
        pet.play(PetView.Action.CORRECT, 2800L)
        if (mode == MODE_QUIZ) {
            btnNext.post { btnNext.requestFocus() }
        } else {
            btnLearnNext.post { btnLearnNext.requestFocus() }
        }
    }

    // ---------------- 下一关 / 回首页 ----------------

    private fun advanceNext() {
        if (advancing) return
        advancing = true
        val tk = ++stageToken
        countdownActive = false
        skipAvailable = false
        skipKeyConsumed = false
        setBubble("真棒", "Great!", "真棒，我们进入下一关。", Tones.indigo)
        pet.play(PetView.Action.NEXT, 2400L)
        playEffect("next")
        audioVoice.play("en_fb_next")
        val keepMode = mode
        after(tk, NEXT_DELAY_MS) {
            if (index + 1 < EnglishLessons.list.size) {
                index += 1
                lesson = EnglishLessons.list[index]
                advancing = false
                applyMeta()
                modeInitialized = false
                setMode(keepMode, if (keepMode == MODE_QUIZ) btnCorrect else btnLearnNext, force = true)
            } else {
                advancing = false
                setBubble("全部完成", lesson.word, "这一关完成啦！按「回首页」可以选其他关卡。", Tones.jade)
                audioSfx.play("en_sfx_chime")
                pet.play(PetView.Action.CORRECT, 2600L)
                if (keepMode == MODE_QUIZ) {
                    if (quizDramaBar.visibility == View.VISIBLE) {
                        quizStage = QUIZ_STAGE_FINISHED
                        btnQuizNext.text = "下一句"
                        setQuizDramaHint("这一关已经完成啦，按「回首页」返回英语乐园")
                        btnDramaHome.post { btnDramaHome.requestFocus() }
                    } else {
                        btnHomeQuiz.post { btnHomeQuiz.requestFocus() }
                    }
                } else {
                    btnReplay.post { btnReplay.requestFocus() }
                }
            }
        }
    }

    private fun goHome() {
        stageToken++
        audioVoice.stop()
        audioSfx.stop()
        startActivity(Intent(this, EnglishHomeActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        })
        finish()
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

    // ---------------- 按键 ----------------

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val isCenter = when (event.keyCode) {
            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER,
            KeyEvent.KEYCODE_BUTTON_A -> true
            else -> false
        }
        if (isCenter) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                // 重复按下（长按连发）直接吞掉
                if (skipKeyConsumed) return true
                if (countdownActive && skipAvailable) {
                    skipKeyConsumed = true
                    skipCountdown()
                    return true
                }
            } else if (event.action == KeyEvent.ACTION_UP && skipKeyConsumed) {
                skipKeyConsumed = false
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (skipKeyConsumed && (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER ||
                keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER || keyCode == KeyEvent.KEYCODE_BUTTON_A)) {
            skipKeyConsumed = false
            return true
        }
        return super.onKeyUp(keyCode, event)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            finish()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onResume() {
        super.onResume()
        DisplaySettings.apply(this)
        styleTransToggle()
    }

    override fun onDestroy() {
        super.onDestroy()
        stageToken++
        handler.removeCallbacksAndMessages(null)
        audioVoice.release()
        audioSfx.release()
    }
}
