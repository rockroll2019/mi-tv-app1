package com.workbuddy.mitvlearn

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.min

class LessonActivity : Activity() {
    private lateinit var audio: AudioManager
    private lateinit var lesson: Lesson
    private var index = 0
    private var mode = 0 // 0=学习, 1=闯关

    private lateinit var bubble: TextView
    private lateinit var stroke: StrokeView
    private lateinit var popup: PopupView
    private lateinit var buttons: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lesson)
        index = intent.getIntExtra("index", 0).coerceIn(0, Lessons.list.size - 1)
        lesson = Lessons.list[index]
        audio = AudioManager(this)

        bubble = findViewById(R.id.bubble)
        buttons = findViewById(R.id.buttonRow)

        val panel = findViewById<android.widget.FrameLayout>(R.id.charPanel)
        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT
            )
            gravity = Gravity.CENTER_VERTICAL
        }
        stroke = StrokeView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
        }
        popup = PopupView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
            alpha = 0f
        }
        inner.addView(stroke); inner.addView(popup)
        panel.addView(inner)

        enterLearnMode()
    }

    private fun showLearn() {
        stroke.setChar(lesson.char)
        popup.setShape(lesson.shape)
        buttons.visibility = View.GONE
        bubble.text = "「${lesson.char}」${lesson.pinyin}\n${lesson.meaning}"
        popup.alpha = 1f
        popup.popUp()
        audio.play(lesson.audio)
    }

    private fun showQuiz() {
        stroke.setChar(lesson.char)
        popup.alpha = 0f
        popup.reset()
        buttons.visibility = View.VISIBLE
        bubble.text = "小朋友，这个字是什么？"
        audio.play("quiz_prompt")
        listOf(R.id.btnCorrect, R.id.btnWrong, R.id.btnRetry, R.id.btnNext).forEach { id ->
            findViewById<View>(id).apply {
                isFocusable = true; isClickable = true
                setOnFocusChangeListener { v, f ->
                    v.scaleX = if (f) 1.06f else 1f; v.scaleY = if (f) 1.06f else 1f
                    if (v is android.widget.FrameLayout) {
                        v.foreground = if (f) getDrawable(R.drawable.focus_ring) else null
                    }
                }
            }
        }
        findViewById<View>(R.id.btnCorrect).setOnClickListener { respond("correct", "答对了，太棒了！", "fb_correct") }
        findViewById<View>(R.id.btnWrong).setOnClickListener { respond("wrong", "答错了，没关系，我们再来一次。", "fb_wrong") }
        findViewById<View>(R.id.btnRetry).setOnClickListener { respond("retry", "再来一次吧，你可以的。", "fb_retry") }
        findViewById<View>(R.id.btnNext).setOnClickListener { respond("next", "真棒，我们进入下一关。", "fb_next") }
        val firstBtn = findViewById<View>(R.id.btnCorrect)
        firstBtn.post { firstBtn.requestFocus() }
    }

    private fun respond(kind: String, text: String, audioName: String) {
        bubble.text = text
        playEffect(kind)
        audio.play(audioName)
        if (kind == "correct") {
            val prefs = getSharedPreferences("progress", Context.MODE_PRIVATE)
            prefs.edit().putInt("stars", prefs.getInt("stars", 0) + 1).apply()
        }
        if (kind == "next") {
            if (index + 1 < Lessons.list.size) {
                index += 1
                lesson = Lessons.list[index]
                enterLearnMode()
            } else {
                finish()
            }
        }
    }

    private fun playEffect(kind: String) {
        val (freq, dur, freq2) = when (kind) {
            "correct" -> Triple(880f, 120, 1320f)
            "wrong" -> Triple(330f, 180, 247f)
            else -> Triple(523f, 100, 659f)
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
                track.write(buf, 0, buf.size); track.play()
                Thread.sleep(dur * 2L + 100)
                track.release()
            } catch (_: Exception) {}
        }.start()
    }

    private fun enterLearnMode() { mode = 0; showLearn() }
    private fun enterQuizMode() { mode = 1; showQuiz() }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_RIGHT -> { if (mode == 0) { enterQuizMode(); return true } }
            KeyEvent.KEYCODE_DPAD_LEFT -> { if (mode == 1) { enterLearnMode(); return true } }
            KeyEvent.KEYCODE_BACK -> { if (mode == 1) { enterLearnMode(); return true } }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() { super.onDestroy(); audio.release() }
}
