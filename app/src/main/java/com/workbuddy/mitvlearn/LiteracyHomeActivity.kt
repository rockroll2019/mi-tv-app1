package com.workbuddy.mitvlearn

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class LiteracyHomeActivity : Activity() {

    private lateinit var audio: AudioManager
    private lateinit var starsChip: TextView
    private lateinit var progressText: TextView
    private lateinit var learnedTag: TextView
    private lateinit var segments: LinearLayout
    private lateinit var grid: LinearLayout
    private var focusIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_literacy_home)
        audio = AudioManager(this)

        // 开场：第一句 → 延时 6 秒 → 第二句
        audio.playSequence("intro_01", 6000L, "intro_02")

        styleStatic()
        buildSegments()
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun styleStatic() {
        findViewById<FrameLayout>(R.id.brandMark).apply {
            background = roundBg(Palette.brand, 16f)
            elevation = dpf(5f)
        }
        starsChip = findViewById(R.id.starsChip)
        starsChip.background = roundBg(Palette.amberSoft, 17f)

        findViewById<LinearLayout>(R.id.heroCard).apply {
            setBgKeepPadding(roundBg(Palette.card, 26f, Palette.line, 1.2f))
            elevation = dpf(4f)
        }
        findViewById<TextView>(R.id.heroTag).apply {
            setBgKeepPadding(roundBg(Palette.jadeSoft, 10f))
            setTextColorInt(Palette.jadeDeep)
        }
        findViewById<LinearLayout>(R.id.progressCard).apply {
            setBgKeepPadding(roundBg(Palette.card, 24f, Palette.line, 1.2f))
            elevation = dpf(3f)
        }
        progressText = findViewById(R.id.progressText)
        learnedTag = findViewById(R.id.learnedTag)
        segments = findViewById(R.id.progressSegments)
        grid = findViewById(R.id.levelGrid)
    }

    private fun buildSegments() {
        segments.removeAllViews()
        Lessons.list.forEach { _ ->
            val seg = View(this)
            val lp = LinearLayout.LayoutParams(0, dp(8), 1f)
            lp.setMargins(dp(4), 0, dp(4), 0)
            seg.layoutParams = lp
            segments.addView(seg)
        }
    }

    private fun refresh() {
        val prefs = getSharedPreferences("progress", Context.MODE_PRIVATE)
        val stars = prefs.getInt("stars", 0)
        starsChip.text = "★ $stars"

        val doneFlags = Lessons.list.map { prefs.getBoolean("done_${it.char}", false) }
        val doneCount = doneFlags.count { it }
        progressText.text = "$doneCount / ${Lessons.list.size} 关"
        learnedTag.text = "已学会 $doneCount 关"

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

        buildGrid(doneFlags)
    }

    private fun buildGrid(doneFlags: List<Boolean>) {
        grid.removeAllViews()
        val currentIndex = doneFlags.indexOfFirst { !it }.let { if (it < 0) Lessons.list.size - 1 else it }
        Lessons.list.forEachIndexed { index, lesson ->
            val done = doneFlags.getOrElse(index) { false }
            val card = buildLevelCard(index, lesson, done, index == currentIndex && !done)
            grid.addView(card)
        }
        val target = focusIndex.coerceIn(0, grid.childCount - 1)
        grid.getChildAt(target).post { grid.getChildAt(target).requestFocus() }
    }

    private fun buildLevelCard(index: Int, lesson: Lesson, done: Boolean, current: Boolean): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                setMargins(dp(9), 0, dp(9), 0)
            }
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        topRow.addView(TextView(this).apply {
            text = "第 ${index + 1} 关"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(lesson.tint.deep)
            setBgKeepPadding(roundBg(lesson.tint.soft, 11f))
            setPadding(dp(11), dp(4), dp(11), dp(4))
        })

        topRow.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))

        val statusTone = when {
            done -> Tones.jade
            current -> Tones.indigo
            else -> Tone(0xFFF2EDE3.toInt(), Palette.ink3, Palette.ink3)
        }
        val statusText = when {
            done -> "已学会"
            current -> "进行中"
            else -> "未开始"
        }
        topRow.addView(TextView(this).apply {
            text = statusText
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(if (done || current) statusTone.deep else Palette.ink3)
            setBgKeepPadding(roundBg(statusTone.soft, 11f))
            setPadding(dp(11), dp(4), dp(11), dp(4))
        })
        card.addView(topRow)

        val tile = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(96), dp(96)).apply {
                topMargin = dp(10)
                bottomMargin = dp(8)
            }
            background = roundBg(lesson.tint.soft, 24f, withAlpha(lesson.tint.main, 46), 1.5f)
        }
        tile.addView(TextView(this).apply {
            text = lesson.char
            textSize = 50f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(Palette.ink)
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        })
        card.addView(tile)

        card.addView(TextView(this).apply {
            text = lesson.pinyin
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(lesson.tint.deep)
        })

        val normal = roundBg(Palette.card, 26f, Palette.line, 1.2f)
        val focused = roundBg(Palette.card, 26f, lesson.tint.main, 2.6f)
        card.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.03f, normalElev = dpf(3f), focusElev = dpf(16f)
        ) { hasFocus ->
            if (hasFocus) focusIndex = index
        }
        card.setOnClickListener {
            startActivity(Intent(this, LessonActivity::class.java).apply { putExtra("index", index) })
        }
        return card
    }

    override fun onDestroy() {
        super.onDestroy()
        audio.release()
    }
}
