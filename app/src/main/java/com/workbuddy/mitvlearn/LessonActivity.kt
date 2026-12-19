package com.workbuddy.mitvlearn

import android.app.Activity
import android.content.Context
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
    }

    private lateinit var audio: AudioManager
    private val handler = Handler(Looper.getMainLooper())

    private var index = 0
    private lateinit var lesson: Lesson
    private var mode = MODE_LEARN
    private var modeInitialized = false
    private var stars = 0
    private var advancing = false

    private lateinit var crumb: TextView
    private lateinit var modeSwitch: LinearLayout
    private lateinit var segLearn: TextView
    private lateinit var segQuiz: TextView
    private lateinit var starChip: FrameLayout
    private lateinit var starsText: TextView
    private lateinit var bubbleBox: FrameLayout
    private lateinit var bubbleTag: TextView
    private lateinit var bubble: TextView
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
    private lateinit var btnReplay: TextView
    private lateinit var btnStrokes: TextView
    private lateinit var btnStartQuiz: TextView
    private lateinit var btnCorrect: TextView
    private lateinit var btnWrong: TextView
    private lateinit var btnRetry: TextView
    private lateinit var btnNext: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lesson)

        index = intent.getIntExtra("index", 0).coerceIn(0, Lessons.list.size - 1)
        audio = AudioManager(this)
        stars = getSharedPreferences("progress", Context.MODE_PRIVATE).getInt("stars", 0)

        bindViews()
        styleStatic()
        updateStars(false)
        loadLesson(index)
        setMode(MODE_LEARN, btnReplay)
    }

    // ---------------- 绑定与样式 ----------------

    private fun bindViews() {
        crumb = findViewById(R.id.crumb)
        modeSwitch = findViewById(R.id.modeSwitch)
        segLearn = findViewById(R.id.segLearn)
        segQuiz = findViewById(R.id.segQuiz)
        starChip = findViewById(R.id.starChip)
        starsText = findViewById(R.id.starsText)
        bubbleBox = findViewById(R.id.bubbleBox)
        bubbleTag = findViewById(R.id.bubbleTag)
        bubble = findViewById(R.id.bubble)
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
        btnReplay = findViewById(R.id.btnReplay)
        btnStrokes = findViewById(R.id.btnStrokes)
        btnStartQuiz = findViewById(R.id.btnStartQuiz)
        btnCorrect = findViewById(R.id.btnCorrect)
        btnWrong = findViewById(R.id.btnWrong)
        btnRetry = findViewById(R.id.btnRetry)
        btnNext = findViewById(R.id.btnNext)
    }

    private fun styleStatic() {
        // 顶部分段模式切换
        val trackNormal = roundBg(Palette.white, 23f, Palette.line, 1.4f)
        val trackFocus = roundBg(Palette.white, 23f, Palette.brand, 2.2f)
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

        styleSecondary(btnReplay)
        styleSecondary(btnStrokes)
        stylePrimary(btnStartQuiz)
        styleQuizButton(btnCorrect, Tones.jade)
        styleQuizButton(btnWrong, Tones.rose)
        styleQuizButton(btnRetry, Tones.amber)
        styleQuizButton(btnNext, Tones.indigo)

        btnReplay.setOnClickListener { replayAudio() }
        btnStrokes.setOnClickListener { playStrokeDemo() }
        btnStartQuiz.setOnClickListener { setMode(MODE_QUIZ) }
        btnCorrect.setOnClickListener { respond("correct") }
        btnWrong.setOnClickListener { respond("wrong") }
        btnRetry.setOnClickListener { respond("retry") }
        btnNext.setOnClickListener { respond("next") }
    }

    private fun styleSecondary(btn: TextView) {
        val normal = roundBg(Palette.white, 18f, Palette.line, 1.4f)
        val focused = roundBg(Palette.ink, 18f)
        btn.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.04f, normalElev = dpf(2f), focusElev = dpf(10f)
        ) { f -> btn.setTextColorInt(if (f) Palette.white else Palette.ink) }
        btn.setTextColorInt(Palette.ink)
        btn.nextFocusUpId = R.id.modeSwitch
    }

    private fun stylePrimary(btn: TextView) {
        val normal = roundBg(Palette.indigo, 18f, Palette.indigoDeep, 1.5f)
        val focused = roundBg(Palette.indigo, 18f, Palette.ink, 2.4f)
        btn.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.04f, normalElev = dpf(4f), focusElev = dpf(14f)
        )
        btn.setTextColorInt(Palette.white)
        btn.nextFocusUpId = R.id.modeSwitch
    }

    private fun styleQuizButton(btn: TextView, tone: Tone) {
        val normal = roundBg(tone.soft, 18f, withAlpha(tone.main, 46), 1.4f)
        val focused = roundBg(tone.main, 18f)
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
        applyMeta()
    }

    private fun applyMeta() {
        crumb.text = "识字 · 第 ${index + 1} 关 / ${Lessons.list.size}"
        pinyinPill.text = lesson.pinyin
        pinyinPill.setTextColorInt(lesson.tint.deep)
        pinyinPill.setBgKeepPadding(roundBg(lesson.tint.soft, 14f))

        glyph.setLesson(lesson)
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
        textSize = 19f
        typeface = Typeface.DEFAULT_BOLD
        setTextColorInt(tone.deep)
        setBgKeepPadding(roundBg(tone.soft, 11f, withAlpha(tone.main, 50), 1.2f))
        setPadding(dp(12), dp(5), dp(12), dp(5))
        gravity = Gravity.CENTER
    }

    private fun signView(s: String): TextView = TextView(this).apply {
        text = s
        textSize = 15f
        typeface = Typeface.DEFAULT_BOLD
        setTextColorInt(Palette.ink3)
        setPadding(dp(7), 0, dp(7), 0)
        gravity = Gravity.CENTER
    }

    // ---------------- 模式切换 ----------------

    private fun toggleMode() {
        setMode(if (mode == MODE_LEARN) MODE_QUIZ else MODE_LEARN)
    }

    /**
     * 切换模式并渲染：
     *  - 学习模式：印刷体大字 + 拆解 + 记忆提示 + 讲解语音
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
        segLearn.setBgKeepPadding(roundBg(if (learn) Palette.jade else 0x00000000, 19f))
        segQuiz.setBgKeepPadding(roundBg(if (!learn) Palette.indigo else 0x00000000, 19f))
        segLearn.setTextColorInt(if (learn) Palette.white else Palette.ink2)
        segQuiz.setTextColorInt(if (!learn) Palette.white else Palette.ink2)
    }

    private fun showLearn(playAudio: Boolean) {
        applyMeta()
        learnBar.visibility = View.VISIBLE
        quizBar.visibility = View.GONE
        pinyinPill.visibility = View.VISIBLE
        breakLabel.visibility = View.VISIBLE
        breakRow.visibility = View.VISIBLE
        tipLabel.text = "记忆小提示"

        setBubble("老师讲解", learnBubbleText(), Tones.jade)
        glyph.showChar()
        scene.popUp()
        if (playAudio) audio.play(lesson.audio) else audio.stop()
    }

    private fun showQuiz() {
        learnBar.visibility = View.GONE
        quizBar.visibility = View.VISIBLE
        pinyinPill.visibility = View.INVISIBLE
        breakLabel.visibility = View.INVISIBLE
        breakRow.visibility = View.INVISIBLE
        tipLabel.text = "小提示"
        structChip.text = "想一想 · 这个字念什么？"
        structChip.setTextColorInt(Palette.indigoDeep)
        structChip.setBgKeepPadding(roundBg(Palette.indigoSoft, 11f))

        setBubble("老师提问", "小朋友，这个字是什么？", Tones.indigo)
        scene.showImmediately()
        glyph.prepareWrite()
        audio.stop()
        audio.play("quiz_prompt") {
            if (mode == MODE_QUIZ) glyph.playStrokes(520)
        }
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

    private fun replayAudio() {
        audio.play(lesson.audio)
    }

    private fun playStrokeDemo() {
        glyph.playStrokes(480)
    }

    // ---------------- 闯关模式回应 ----------------

    private fun respond(kind: String) {
        when (kind) {
            "correct" -> {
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
                glyph.showChar()
                playEffect("correct")
                audio.play("fb_correct")
            }
            "wrong" -> {
                setBubble("再想一想", "答错了，没关系，我们再来一次。", Tones.rose)
                playEffect("wrong")
                audio.play("fb_wrong")
            }
            "retry" -> {
                setBubble("鼓励一下", "再来一次吧，你可以的。", Tones.amber)
                playEffect("retry")
                glyph.prepareWrite()
                audio.play("fb_retry") {
                    if (mode == MODE_QUIZ) glyph.playStrokes(520)
                }
            }
            "next" -> {
                if (advancing) return
                advancing = true
                setBubble("真棒", "真棒，我们进入下一关。", Tones.indigo)
                playEffect("next")
                audio.play("fb_next") {
                    handler.postDelayed({
                        if (isFinishing || isDestroyed) return@postDelayed
                        if (index + 1 < Lessons.list.size) {
                            loadLesson(index + 1)
                            setMode(MODE_LEARN, btnReplay)
                        } else {
                            finish()
                        }
                    }, 260)
                }
            }
        }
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

    // ---------------- 返回键 ----------------

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && mode == MODE_QUIZ) {
            setMode(MODE_LEARN, btnReplay)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        audio.release()
    }
}
