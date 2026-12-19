package com.workbuddy.mitvlearn

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val cards = listOf(
            R.id.cardLiteracy, R.id.cardEnglish, R.id.cardSong, R.id.cardSetting
        )
        cards.forEachIndexed { index, id ->
            val v = findViewById<View>(id)
            v.isFocusable = true
            v.setOnFocusChangeListener { view, hasFocus ->
                view.scaleX = if (hasFocus) 1.06f else 1.0f
                view.scaleY = if (hasFocus) 1.06f else 1.0f
                view.elevation = if (hasFocus) 8f else 0f
                if (view is android.widget.FrameLayout) {
                    view.foreground = if (hasFocus) getDrawable(R.drawable.focus_ring) else null
                }
            }
            v.setOnClickListener {
                when (index) {
                    0 -> startActivity(Intent(this, LiteracyHomeActivity::class.java))
                    else -> Unit // 英语/歌曲/设置占位
                }
            }
        }
        findViewById<View>(R.id.cardLiteracy).requestFocus()
    }
}
