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
 * 童谣（歌曲）首页：
 *  - 顶部品牌 + 星星、老师开场卡、听歌进度（已听完 n / 总数）
 *  - 童谣卡片网格（每行最多 5 首，每页最多 10 首；不足一行时卡片自适应铺满）
 *  - 按确定进入播放页（SongPlayerActivity），首次听完一首记一颗星
 */
class SongHomeActivity : Activity() {

    companion object {
        private const val COLUMNS = 5
        private const val PAGE_SIZE = 10
        private const val PREF_LAST = "last_song_index"
    }

    private lateinit var starsChip: TextView
    private lateinit var progressText: TextView
    private lateinit var doneTag: TextView
    private lateinit var segments: LinearLayout
    private lateinit var rowTop: LinearLayout
    private lateinit var rowBottom: LinearLayout
    private lateinit var pagerBar: LinearLayout
    private lateinit var pagerPrev: TextView
    private lateinit var pagerNext: TextView
    private lateinit var pagerInfo: TextView

    private val songs: List<Song> get() = Songs.list
    private val tone: Tone = Tones.jade
    private val cards = mutableListOf<View>()
    private var focusIndex = 0
    private var page = 0
    private var pageCount = 1
    private var firstResume = true

    private fun prefs() = getSharedPreferences("progress", Context.MODE_PRIVATE)

    private fun doneKey(id: String) = "song_done_$id"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_song_home)
        DisplaySettings.apply(this)

        pageCount = ((songs.size + PAGE_SIZE - 1) / PAGE_SIZE).coerceAtLeast(1)
        focusIndex = prefs().getInt(PREF_LAST, 0).coerceIn(0, (songs.size - 1).coerceAtLeast(0))

        styleStatic()
        setupPager()
    }

    override fun onResume() {
        super.onResume()
        DisplaySettings.apply(this)
        refresh(focusCard = !firstResume)
        if (firstResume) {
            firstResume = false
            if (songs.isEmpty()) return
            val target = cards.getOrNull(focusIndex) ?: cards.firstOrNull() ?: return
            target.post { if (!isFinishing && !target.isFocused) target.requestFocus() }
        }
    }

    private fun styleStatic() {
        starsChip = findViewById(R.id.starsChip)
        starsChip.background = roundBg(Palette.amberSoft, 15f)

        findViewById<TextView>(R.id.heroTag).apply {
            setTextColorInt(tone.deep)
            setBgKeepPadding(roundBg(tone.soft, 8f))
        }
        findViewById<LinearLayout>(R.id.heroCard).apply {
            setBgKeepPadding(roundBg(Palette.card, 20f, Palette.line, 1.2f))
            elevation = dpf(3f)
        }
        findViewById<LinearLayout>(R.id.progressCard).apply {
            setBgKeepPadding(roundBg(Palette.card, 18f, Palette.line, 1.2f))
            elevation = dpf(2f)
        }

        progressText = findViewById(R.id.progressText)
        doneTag = findViewById(R.id.doneTag)
        segments = findViewById(R.id.progressSegments)
        rowTop = findViewById(R.id.levelRowTop)
        rowBottom = findViewById(R.id.levelRowBottom)
        pagerBar = findViewById(R.id.pagerBar)
        pagerPrev = findViewById(R.id.pagerPrev)
        pagerNext = findViewById(R.id.pagerNext)
        pagerInfo = findViewById(R.id.pagerInfo)
    }

    // ---------------- 分页 ----------------

    private fun setupPager() {
        pagerPrev.setOnClickListener { goPage(page - 1) }
        pagerNext.setOnClickListener { goPage(page + 1) }
        val upKey = View.OnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_DPAD_UP && event.action == KeyEvent.ACTION_DOWN) {
                focusCard()
                true
            } else false
        }
        pagerPrev.setOnKeyListener(upKey)
        pagerNext.setOnKeyListener(upKey)
    }

    private fun goPage(target: Int) {
        val next = target.coerceIn(0, pageCount - 1)
        if (next == page) return
        val keepNext = pagerNext.isFocused
        val keepPrev = pagerPrev.isFocused
        page = next
        focusIndex = page * PAGE_SIZE
        refresh(focusCard = false)
        val stay = when {
            keepNext -> if (pagerNext.isFocusable) pagerNext else if (pagerPrev.isFocusable) pagerPrev else null
            keepPrev -> if (pagerPrev.isFocusable) pagerPrev else if (pagerNext.isFocusable) pagerNext else null
            else -> null
        }
        if (stay != null) stay.requestFocus() else focusCard()
    }

    private fun applyPager() {
        page = page.coerceIn(0, pageCount - 1)
        pagerBar.visibility = if (pageCount > 1) View.VISIBLE else View.GONE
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
        val normal = roundBg(Palette.white, 16f, tone.main, 1.4f, 150)
        val focused = roundBg(tone.main, 16f)
        btn.makePressable(
            normalBg = normal, focusBg = focused,
            focusScale = 1.05f, normalElev = dpf(1f), focusElev = dpf(8f)
        ) { f -> btn.setTextColorInt(if (f) Palette.white else tone.deep) }
        val f = btn.isFocused
        btn.setTextColorInt(if (f) Palette.white else tone.deep)
    }

    // ---------------- 进度与卡片 ----------------

    private fun buildSegments() {
        segments.removeAllViews()
        songs.forEach { _ ->
            val seg = View(this)
            val lp = LinearLayout.LayoutParams(0, dp(8), 1f)
            lp.setMargins(dp(3), 0, dp(3), 0)
            seg.layoutParams = lp
            segments.addView(seg)
        }
    }

    private fun refresh(focusCard: Boolean) {
        val p = prefs()
        starsChip.text = "★ ${p.getInt("stars", 0)}"
        val doneFlags = songs.map { p.getBoolean(doneKey(it.id), false) }
        val doneCount = doneFlags.count { it }
        progressText.text = "$doneCount / ${songs.size} 首"
        doneTag.text = "已听完 $doneCount 首"

        if (segments.childCount != songs.size) buildSegments()
        for (i in 0 until segments.childCount) {
            val done = doneFlags.getOrElse(i) { false }
            val current = !done && (i == 0 || doneFlags[i - 1])
            segments.getChildAt(i).background = roundBg(
                when {
                    done -> tone.main
                    current -> withAlpha(tone.main, 70)
                    else -> 0xFFEAE3D6.toInt()
                }, 4f
            )
        }

        applyPager()
        buildGrid(doneFlags, focusCard)
    }

    private fun focusCard() {
        val target = cards.firstOrNull { it.tag == focusIndex } ?: cards.firstOrNull()
        target?.requestFocus()
    }

    private fun buildGrid(doneFlags: List<Boolean>, focusGrid: Boolean) {
        rowTop.removeAllViews()
        rowBottom.removeAllViews()
        cards.clear()
        if (songs.isEmpty()) return

        val start = page * PAGE_SIZE
        val end = (start + PAGE_SIZE).coerceAtMost(songs.size)
        val localCount = (end - start).coerceAtLeast(0)
        val hasSecondRow = localCount > COLUMNS
        rowBottom.visibility = if (hasSecondRow) View.VISIBLE else View.GONE

        val focusSafe = focusIndex.coerceIn(0, songs.size - 1)
        for (local in 0 until localCount) {
            val index = start + local
            val done = doneFlags.getOrElse(index) { false }
            val card = buildSongCard(index, local, songs[index], done)
            (if (local < COLUMNS) rowTop else rowBottom).addView(card)
            cards.add(card)
        }
        // 满一行（超过 5 首）时补空位保持列宽一致；不足一行时卡片自适应铺满
        if (hasSecondRow) {
            for (row in listOf(rowTop, rowBottom)) {
                val used = row.childCount
                for (i in used until COLUMNS) {
                    row.addView(View(this), LinearLayout.LayoutParams(0, dp(1), 1f).apply {
                        setMargins(dp(5), 0, dp(5), 0)
                    })
                }
            }
        }

        if (focusGrid) {
            val target = cards.firstOrNull { it.tag == focusSafe } ?: cards.firstOrNull()
            target?.post {
                if (!isFinishing && !target.hasFocus()) target.requestFocus()
            }
        }
    }

    private fun buildSongCard(index: Int, localIndex: Int, song: Song, done: Boolean): View {
        val card = LinearLayout(this).apply {
            id = View.generateViewId()
            tag = index
            isFocusable = true
            isClickable = true
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(0, dp(214), 1f).apply {
                setMargins(dp(5), 0, dp(5), 0)
            }
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        val numChip = TextView(this).apply {
            text = "第 ${index + 1} 首"
            textSize = 11.5f
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(tone.deep)
            setBgKeepPadding(roundBg(tone.soft, 8f))
            setPadding(dp(8), dp(3), dp(8), dp(3))
        }
        topRow.addView(numChip)
        topRow.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))

        val statusChip = TextView(this).apply {
            text = if (done) "已听完" else "待听"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(8), dp(3), dp(8), dp(3))
        }
        topRow.addView(statusChip)
        card.addView(topRow)

        val tile = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(112)
            ).apply { topMargin = dp(8) }
        }
        val tileInner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
            setPadding(dp(8), dp(4), dp(8), dp(4))
        }
        val titleView = TextView(this).apply {
            text = song.title
            textSize = when {
                song.title.length <= 5 -> 25f
                song.title.length <= 7 -> 22f
                else -> 19f
            }
            typeface = Typeface.DEFAULT_BOLD
            setTextColorInt(Palette.ink)
            gravity = Gravity.CENTER
            setSingleLine(true)
        }
        tileInner.addView(titleView)

        val subView = TextView(this).apply {
            text = song.subtitle
            textSize = 13f
            setTextColorInt(tone.deep)
            gravity = Gravity.CENTER
            setSingleLine(true)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) }
        }
        tileInner.addView(subView)
        tile.addView(tileInner)
        card.addView(tile)

        val infoView = TextView(this).apply {
            text = "${fmtDuration(song.durationMs)} · ${song.lines.size} 句 · 纸艺小剧场"
            textSize = 12.5f
            setTextColorInt(Palette.ink3)
            gravity = Gravity.CENTER
            setSingleLine(true)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        }
        card.addView(infoView)

        fun applyCardStyle(focused: Boolean) {
            if (focused) {
                card.setBgKeepPadding(roundBg(tone.main, 22f, tone.deep, 2f))
                card.elevation = dpf(11f)
                card.scaleX = 1.03f
                card.scaleY = 1.03f
                tile.setBgKeepPadding(roundBg(Palette.white, 16f))
                titleView.setTextColorInt(tone.deep)
                subView.setTextColorInt(withAlpha(tone.deep, 190))
                infoView.setTextColorInt(withAlpha(Palette.white, 225))
                numChip.setTextColorInt(tone.deep)
                numChip.setBgKeepPadding(roundBg(withAlpha(Palette.white, 230), 8f))
                statusChip.setTextColorInt(tone.deep)
                statusChip.setBgKeepPadding(
                    roundBg(withAlpha(Palette.white, if (done) 235 else 200), 8f)
                )
            } else {
                card.setBgKeepPadding(roundBg(Palette.card, 22f, Palette.line, 1.2f))
                card.elevation = dpf(2f)
                card.scaleX = 1f
                card.scaleY = 1f
                tile.setBgKeepPadding(roundBg(tone.soft, 16f, withAlpha(tone.main, 46), 1.3f))
                titleView.setTextColorInt(Palette.ink)
                subView.setTextColorInt(tone.deep)
                infoView.setTextColorInt(Palette.ink3)
                numChip.setTextColorInt(tone.deep)
                numChip.setBgKeepPadding(roundBg(tone.soft, 8f))
                if (done) {
                    statusChip.setTextColorInt(Tones.jade.deep)
                    statusChip.setBgKeepPadding(roundBg(Tones.jade.soft, 8f))
                } else {
                    statusChip.setTextColorInt(Palette.ink3)
                    statusChip.setBgKeepPadding(roundBg(0xFFF2EDE3.toInt(), 8f))
                }
            }
        }
        applyCardStyle(false)

        card.setOnFocusChangeListener { _, hasFocus ->
            applyCardStyle(hasFocus)
            if (hasFocus) focusIndex = index
        }
        card.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> {
                    val target = if (localIndex >= COLUMNS) cards.getOrNull(localIndex - COLUMNS) else null
                    if (target != null) {
                        target.requestFocus()
                        true
                    } else false
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    val below = cards.getOrNull(localIndex + COLUMNS)
                    when {
                        below != null -> {
                            below.requestFocus()
                            true
                        }
                        pagerBar.visibility == View.VISIBLE && pagerNext.isFocusable -> {
                            pagerNext.requestFocus()
                            true
                        }
                        pagerBar.visibility == View.VISIBLE && pagerPrev.isFocusable -> {
                            pagerPrev.requestFocus()
                            true
                        }
                        else -> false
                    }
                }
                else -> false
            }
        }
        card.setOnClickListener { openSong(index) }
        return card
    }

    private fun fmtDuration(ms: Long): String {
        val total = ((ms + 500L) / 1000L).toInt()
        return "%d:%02d".format(total / 60, total % 60)
    }

    private fun openSong(index: Int) {
        prefs().edit().putInt(PREF_LAST, index).apply()
        startActivity(Intent(this, SongPlayerActivity::class.java).apply {
            putExtra(SongPlayerActivity.EXTRA_INDEX, index)
        })
    }
}
