package com.workbuddy.mitvlearn

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView

class LiteracyHomeActivity : Activity() {
    private lateinit var audio: AudioManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_literacy_home)
        audio = AudioManager(this)

        // 开场：第一句 → 延时 6 秒 → 第二句
        audio.playSequence("intro_01", 6000L, "intro_02")

        val prefs = getSharedPreferences("progress", Context.MODE_PRIVATE)
        val stars = prefs.getInt("stars", 0)
        findViewById<TextView>(R.id.stars).text = "★ $stars"

        val grid = findViewById<android.widget.LinearLayout>(R.id.levelGrid)
        Lessons.list.forEachIndexed { index, lesson ->
            val card = FrameLayout(this).apply {
                layoutParams = android.widget.LinearLayout.LayoutParams(0, 220, 1f).apply {
                    setMargins(12, 0, 12, 0)
                }
                background = getDrawable(R.drawable.glass_bg)
                isFocusable = true; isClickable = true
                setOnFocusChangeListener { v, f ->
                    v.scaleX = if (f) 1.06f else 1f; v.scaleY = if (f) 1.06f else 1f
                    foreground = if (f) getDrawable(R.drawable.focus_ring) else null
                }
                setOnClickListener {
                    startActivity(Intent(this@LiteracyHomeActivity, LessonActivity::class.java).apply {
                        putExtra("index", index)
                    })
                }
                addView(TextView(this@LiteracyHomeActivity).apply {
                    text = lesson.char
                    textSize = 96f
                    setTextColor(resources.getColor(R.color.text_dark))
                    gravity = Gravity.CENTER
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
                    )
                })
                addView(TextView(this@LiteracyHomeActivity).apply {
                    text = lesson.pinyin
                    textSize = 26f
                    setTextColor(resources.getColor(R.color.text_muted))
                    gravity = Gravity.CENTER or Gravity.BOTTOM
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = 16 }
                })
            }
            grid.addView(card)
        }
        if (grid.childCount > 0) grid.getChildAt(0).requestFocus()
    }

    override fun onDestroy() { super.onDestroy(); audio.release() }
}
