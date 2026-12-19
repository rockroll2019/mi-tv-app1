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
 * 英语关卡页：学习模式（单词认读 + 6 秒跟读可跳过 + 情景短剧）
 * 与闯关模式（只显示英文和图片，不显示中文；家长用遥控器判定 答对/答错/下一关）。
 *
 * 复用识字页的整体框架（小黑猫、模式切换、星星、底部按钮与蓝色焦点规则）。
 */
class EnglishLessonActivity : Activity() {

    private companion object {
        const val MODE_LEARN = 0
        const val MODE_QUIZ = 1
        const val COUNTDOWN_MS = 6000L
        const val NEXT_DELAY_MS = 700L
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
    private var quizRevealed = false
    private var advancing = false

    private lateinit var pet: PetView
    private lateinit var crumb: TextView
    private lateinit var modeSwitch: LinearLayout
    private lateinit var segLearn: TextView
    private lateinit var segQuiz: TextView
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
    private lateinit var btnHome: TextView
    private lateinit var btnHomeQuiz: TextView
    private lateinit var btnReplay: TextView
    private lateinit var btnStartQuiz: TextView
    private lateinit var btnLearnNext: TextView
    private lateinit var btnCorrect: TextView
    private lateinit var btnWrong: TextView
    private lateinit var btnRetry: TextView
    private lateinit var btnNext: TextView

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

    // ---------------- 绑定与样式 ----------------

    private fun bindViews() {
        pet = findViewById(R.id.pet)
        crumb = findViewById(R.id.crumb)
        modeSwitch = findViewById(R.id.modeSwitch)
        segLearn = findViewById(R.id.segLearn)
        segQuiz = findViewById(R.id.segQuiz)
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
        btnHome = findViewById(R.id.btnHome)
        btnHomeQuiz = findViewById(R.id.btnHomeQuiz)
        btnReplay = findViewById(R.id.btnReplay)
        btnStartQuiz = findViewById(R.id.btnStartQuiz)
        btnLearnNext = findViewById(R.id.btnLearnNext)
        btnCorrect = findViewById(R.id.btnCorrect)
        btnWrong = findViewById(R.id.btnWrong)
        btnRetry = findViewById(R.id.btnRetry)
        btnNext = findViewById(R.id.btnNext)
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
                KeyEvent.KEYCODE_DPAD_RIGHT -> { setMode(MODE_QUIZ, btnCorrect); true }
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> { toggleMode(); true }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    (if (mode == MODE_LEARN) btnReplay else btnCorrect).requestFocus()
                    true
                }
                else -> false
            }
        }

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
        stylePrimary(btnStartQuiz)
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

    /** 延时任务统一带令牌校验：切模式 / 重播 / 下一关后旧回调自动失效。 */
    private fun after(tk: Int, delayMs: Long, action: () -> Unit) {
        handler.postDelayed({
            if (tk == stageToken && !isFinishing && !isDestroyed) action()
        }, delayMs)
    }

    // ---------------- 模式切换 ----------------

    private fun toggleMode() {
        setMode(if (mode == MODE_LEARN) MODE_QUIZ else MODE_LEARN)
    }

    private fun setMode(target: Int, focusTarget: View? = null, force: Boolean = false) {
        if (!force && modeInitialized && target == mode) {
            focusTarget?.post { focusTarget.requestFocus() }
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
        quizRevealed = false
        advancing = false
        audioVoice.stop()
        audioSfx.stop()
        pet.play(PetView.Action.IDLE)
        learnBar.visibility = View.VISIBLE
        quizBar.visibility = View.GONE
        stageView.showWord(showZh = true, quiz = false)
        setBubble("今日单词", lesson.word, lesson.translation, Tones.indigo)
        pet.play(PetView.Action.TALK, 6000L)
        audioSfx.play("en_sfx_chime")
        after(tk, 420) {
            stageView.pulseWord()
            audioVoice.play(lesson.wordAudioEn) {
                if (tk != stageToken) return@play
                after(tk, 160) {
                    stageView.pulseWord()
                    audioVoice.play(lesson.wordAudioZh) {
                        if (tk != stageToken) return@play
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

    // ---------------- 闯关模式 ----------------

    private fun startQuizFlow() {
        val tk = ++stageToken
        countdownActive = false
        skipAvailable = false
        skipKeyConsumed = false
        quizRevealed = false
        advancing = false
        audioVoice.stop()
        audioSfx.stop()
        pet.play(PetView.Action.IDLE)
        learnBar.visibility = View.GONE
        quizBar.visibility = View.VISIBLE
        stageView.showWord(showZh = false, quiz = true)
        setBubble("老师提问", "What's this word?", "小朋友，这个单词怎么读呢？", Tones.indigo)
        pet.play(PetView.Action.TALK, 3800L)
        audioSfx.play("en_sfx_chime")
        after(tk, 420) { audioVoice.play("en_quiz_prompt") }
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
        if (mode != MODE_QUIZ) return
        if (quizRevealed) {
            btnNext.requestFocus()
            return
        }
        quizRevealed = true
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
        btnNext.post { btnNext.requestFocus() }

        audioVoice.play("en_fb_correct") {
            if (tk != stageToken) return@play
            after(tk, 230) { playWordThenDrama(tk) }
        }
    }

    private fun playWordThenDrama(tk: Int) {
        if (tk != stageToken) return
        stageView.pulseWord()
        audioVoice.play(lesson.wordAudioEn) {
            if (tk != stageToken) return@play
            after(tk, 160) {
                stageView.pulseWord()
                audioVoice.play(lesson.wordAudioZh) {
                    if (tk != stageToken) return@play
                    after(tk, 280) {
                        if (tk != stageToken) return@after
                        audioSfx.play("en_sfx_whoosh")
                        stageView.startDissolve()
                        setBubble("Story", lesson.titleEn, lesson.titleZh, Tones.amber)
                        after(tk, EnglishStageView.DISSOLVE_MS + 30) { startDrama(tk) }
                    }
                }
            }
        }
    }

    private fun onWrong() {
        if (mode != MODE_QUIZ) return
        if (quizRevealed) {
            btnNext.requestFocus()
            return
        }
        setBubble("再想一想", "Try again!", "答错了，没关系，我们再来一次。", Tones.rose)
        stageView.shakeWord()
        pet.play(PetView.Action.WRONG, 3000L)
        playEffect("wrong")
        audioVoice.play("en_fb_wrong")
        btnCorrect.post { btnCorrect.requestFocus() }
    }

    private fun onRetry() {
        if (mode != MODE_QUIZ) return
        quizRevealed = false
        countdownActive = false
        skipAvailable = false
        val tk = ++stageToken
        audioVoice.stop()
        audioSfx.stop()
        stageView.showWord(showZh = false, quiz = true)
        setBubble("老师提问", "What's this word?", "小朋友，这个单词怎么读呢？", Tones.indigo)
        pet.play(PetView.Action.RETRY, 2400L)
        playEffect("retry")
        audioVoice.play("en_fb_retry") {
            if (tk != stageToken) return@play
            after(tk, 180) {
                if (tk == stageToken) audioVoice.play("en_quiz_prompt")
            }
        }
        btnCorrect.post { btnCorrect.requestFocus() }
    }

    // ---------------- 短剧时间轴（与 EnglishStageView 视觉时间点对应） ----------------

    private fun startDrama(tk: Int) {
        if (tk != stageToken) return
        stageView.startDrama()
        val l1 = lesson.lines[0]
        val l2 = lesson.lines[1]
        val l3 = lesson.lines[2]

        // 标题
        setBubble("Story", lesson.titleEn, lesson.titleZh, Tones.amber)
        after(tk, 350) { audioVoice.play(lesson.titleAudio) }

        // 台词 1：This is an apple.
        after(tk, 2250) { setBubble("Lucy", l1.en, l1.zh, Tones.indigo, zhAlpha = 0.32f) }
        after(tk, 2350) { audioVoice.play(l1.enAudio) }
        after(tk, 4550) {
            revealZhLine()
            audioVoice.play(l1.zhAudio)
        }

        // 台词 2：Yum! I am eating an apple.（同时苹果掉落、露西接住咬一口）
        after(tk, 6650) { setBubble("Lucy", l2.en, l2.zh, Tones.rose, zhAlpha = 0.32f) }
        after(tk, 7350) { audioSfx.play("en_sfx_thud") }
        after(tk, 7750) { audioSfx.play("en_sfx_crunch") }
        after(tk, 8300) { audioVoice.play(l2.enAudio) }
        after(tk, 12100) {
            revealZhLine()
            audioVoice.play(l2.zhAudio)
        }

        // 台词 3：I like apples.
        after(tk, 16650) { setBubble("Lucy", l3.en, l3.zh, Tones.indigo, zhAlpha = 0.32f) }
        after(tk, 16750) { audioVoice.play(l3.enAudio) }
        after(tk, 19050) {
            revealZhLine()
            audioVoice.play(l3.zhAudio)
        }

        // 收尾：回扣单词 apple / 苹果
        after(tk, 21150) { setBubble("学会了", lesson.word, lesson.translation, Tones.jade) }
        after(tk, 21200) { audioVoice.play(lesson.wordAudioEn) }
        after(tk, 22600) { audioVoice.play(lesson.wordAudioZh) }
        after(tk, EnglishStageView.DRAMA_DURATION) { onDramaEnd(tk) }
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
                setBubble("全部完成", "apple", "第一关完成啦！更多英语关卡正在准备中。", Tones.jade)
                audioSfx.play("en_sfx_chime")
                pet.play(PetView.Action.CORRECT, 2600L)
                if (keepMode == MODE_QUIZ) btnHomeQuiz.post { btnHomeQuiz.requestFocus() }
                else btnReplay.post { btnReplay.requestFocus() }
            }
        }
    }

    private fun goHome() {
        startActivity(Intent(this, MainActivity::class.java).apply {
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
    }

    override fun onDestroy() {
        super.onDestroy()
        stageToken++
        handler.removeCallbacksAndMessages(null)
        audioVoice.release()
        audioSfx.release()
    }
}
