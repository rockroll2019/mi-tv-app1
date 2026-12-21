package com.workbuddy.mitvlearn

import android.app.Activity
import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * 童谣播放页：全屏纸艺舞台 + 底部逐句字幕，播放位置驱动动画。
 *
 * 遥控器：
 *  - 确定：暂停 / 继续；听完后按确定直接进入下一首（末首回到歌单）
 *  - 左 / 右：上一首 / 下一首（循环）
 *  - 下：重听当前这首
 *  - 返回：回到童谣首页
 *
 * 播完：首次听完记「已听完」并加 1 颗星；停留 2 秒后自动连播下一首，末首自动回歌单。
 */
class SongPlayerActivity : Activity() {

    companion object {
        const val EXTRA_INDEX = "index"
        private const val AUTO_NEXT_MS = 2000L
        private const val PREF_LAST = "last_song_index"
        private val INK = SongStageView.C_INK
        private val PAPER_CARD = 0xFFFBF3DE.toInt()
    }

    private lateinit var stage: SongStageView
    private lateinit var titleChip: TextView
    private lateinit var overlayCard: LinearLayout
    private lateinit var overlayTitle: TextView
    private lateinit var overlaySub: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var mp: MediaPlayer? = null
    private var index = 0
    private var song: Song? = null
    private var playing = false
    private var paused = false
    private var completed = false
    private var newStar = false

    private val autoNext = Runnable {
        if (isFinishing || isDestroyed) return@Runnable
        advanceToNext()
    }

    private fun prefs() = getSharedPreferences("progress", Context.MODE_PRIVATE)

    private fun doneKey(id: String) = "song_done_$id"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_song_player)
        DisplaySettings.apply(this)

        stage = findViewById(R.id.stage)
        titleChip = findViewById(R.id.songTitle)
        overlayCard = findViewById(R.id.overlayCard)
        overlayTitle = findViewById(R.id.overlayTitle)
        overlaySub = findViewById(R.id.overlaySub)
        styleOverlays()

        if (Songs.list.isEmpty()) {
            finish()
            return
        }
        index = intent.getIntExtra(EXTRA_INDEX, 0).coerceIn(0, Songs.list.size - 1)
        stage.positionProvider = { currentPos() }
        loadSong(index)
    }

    override fun onResume() {
        super.onResume()
        DisplaySettings.apply(this)
        if (completed) {
            overlaySub.text = nextSubText(manual = true)
        } else if (playing && !paused) {
            // 窗口重新获得焦点时恢复刷新循环
            stage.setPlaying(false)
            stage.setPlaying(true)
        }
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(autoNext)
        if (isFinishing) return
        if (!completed) {
            pauseIfPlaying()
        } else {
            overlaySub.text = nextSubText(manual = true)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        stage.setPlaying(false)
        stopPlayer()
    }

    // ---------------- 样式 ----------------

    private fun styleOverlays() {
        titleChip.setBgKeepPadding(
            roundBg(withAlpha(PAPER_CARD, 228), 14f, withAlpha(INK, 56), 1.2f)
        )
        titleChip.elevation = dpf(3f)
        findViewById<TextView>(R.id.keyHint).apply {
            setBgKeepPadding(roundBg(withAlpha(PAPER_CARD, 200), 14f, withAlpha(INK, 42), 1.2f))
            elevation = dpf(2f)
        }
        overlayCard.setBgKeepPadding(
            roundBg(PAPER_CARD, 24f, withAlpha(INK, 78), 1.6f)
        )
        overlayCard.elevation = dpf(14f)
        overlayTitle.setTextColorInt(INK)
    }

    private fun showOverlay() {
        overlayCard.visibility = View.VISIBLE
    }

    private fun hideOverlay() {
        overlayCard.visibility = View.GONE
    }

    // ---------------- 播放控制 ----------------

    private fun currentPos(): Long {
        val p = mp ?: return 0L
        return try {
            p.currentPosition.toLong().coerceAtLeast(0L)
        } catch (_: Exception) {
            0L
        }
    }

    private fun loadSong(i: Int) {
        handler.removeCallbacks(autoNext)
        stopPlayer()
        val s = Songs.findByIndex(i) ?: return
        index = i
        song = s
        completed = false
        paused = false
        newStar = false
        hideOverlay()
        stage.setSong(s)
        titleChip.text = "${i + 1} / ${Songs.list.size} · ${s.title}"
        prefs().edit().putInt(PREF_LAST, i).apply()

        val p = MediaPlayer()
        try {
            val afd = assets.openFd("audio/${s.audio}.mp3")
            p.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            p.prepare()
            afd.close()
        } catch (e: Exception) {
            try { p.release() } catch (_: Exception) {}
            Toast.makeText(this, "音频加载失败，请稍后重试", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        p.setOnCompletionListener { if (mp === p) onSongCompleted() }
        p.setOnErrorListener { _, _, _ ->
            if (mp === p) {
                playing = false
                stage.setPlaying(false)
                Toast.makeText(this, "音频播放出错", Toast.LENGTH_SHORT).show()
                finish()
            }
            true
        }
        mp = p
        try {
            p.start()
        } catch (e: Exception) {
            stopPlayer()
            Toast.makeText(this, "音频播放失败，请稍后重试", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        playing = true
        stage.setPlaying(true)
        stage.refreshPosition()
    }

    private fun stopPlayer() {
        val p = mp
        mp = null
        playing = false
        if (p != null) {
            try { if (p.isPlaying) p.stop() } catch (_: Exception) {}
            try { p.release() } catch (_: Exception) {}
        }
    }

    private fun pauseIfPlaying() {
        if (!playing || completed || paused) return
        pausePlayback()
    }

    private fun pausePlayback() {
        val p = mp ?: return
        if (!playing || completed) return
        try { if (p.isPlaying) p.pause() } catch (_: Exception) {}
        paused = true
        stage.setPlaying(false)
        stage.refreshPosition()
        overlayTitle.setTextColorInt(INK)
        overlayTitle.text = "已暂停"
        overlaySub.text = "按确定继续播放"
        showOverlay()
    }

    private fun resumePlayback() {
        val p = mp ?: return
        if (!playing || completed) return
        try {
            p.start()
        } catch (_: Exception) {
            return
        }
        paused = false
        hideOverlay()
        stage.setPlaying(true)
    }

    private fun onSongCompleted() {
        completed = true
        paused = false
        playing = false
        stage.setPlaying(false)
        stage.refreshPosition()
        val s = song ?: return
        val p = prefs()
        newStar = !p.getBoolean(doneKey(s.id), false)
        if (newStar) {
            p.edit()
                .putBoolean(doneKey(s.id), true)
                .putInt("stars", p.getInt("stars", 0) + 1)
                .apply()
        }
        overlayTitle.setTextColorInt(Tones.jade.deep)
        overlayTitle.text = if (newStar) "听完啦！ ★ +1" else "听完啦！"
        overlaySub.text = nextSubText()
        showOverlay()
        handler.removeCallbacks(autoNext)
        handler.postDelayed(autoNext, AUTO_NEXT_MS)
    }

    private fun nextSubText(manual: Boolean = false): String {
        val next = Songs.findByIndex(index + 1)
        return when {
            next != null && manual -> "按确定继续听下一首：${next.title}"
            next != null -> "马上听下一首：${next.title}"
            manual -> "按确定回到歌单"
            else -> "全部听完啦，马上回到歌单"
        }
    }

    private fun onCenter() {
        when {
            song == null -> {}
            completed -> advanceToNext()
            paused -> resumePlayback()
            else -> pausePlayback()
        }
    }

    private fun advanceToNext() {
        handler.removeCallbacks(autoNext)
        val next = index + 1
        if (next < Songs.list.size) loadSong(next) else finish()
    }

    private fun switchSong(delta: Int) {
        if (Songs.list.size <= 1) return
        val n = Songs.list.size
        loadSong((index + delta + n) % n)
    }

    private fun restartSong() {
        if (song == null) return
        loadSong(index)
    }

    // ---------------- 按键 ----------------

    private fun isCenterKey(keyCode: Int): Boolean =
        keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
            keyCode == KeyEvent.KEYCODE_ENTER ||
            keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER ||
            keyCode == KeyEvent.KEYCODE_BUTTON_A

    private fun isHandledKey(keyCode: Int): Boolean =
        isCenterKey(keyCode) ||
            keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
            keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ||
            keyCode == KeyEvent.KEYCODE_DPAD_UP ||
            keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
            keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE ||
            keyCode == KeyEvent.KEYCODE_MEDIA_PLAY ||
            keyCode == KeyEvent.KEYCODE_MEDIA_PAUSE ||
            keyCode == KeyEvent.KEYCODE_MEDIA_NEXT ||
            keyCode == KeyEvent.KEYCODE_MEDIA_PREVIOUS ||
            keyCode == KeyEvent.KEYCODE_HEADSETHOOK

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            finish()
            return true
        }
        if (!isHandledKey(keyCode)) return super.onKeyDown(keyCode, event)
        // 长按重复只吞掉，不连续触发切歌 / 暂停
        if ((event?.repeatCount ?: 0) > 0) return true
        return when {
            isCenterKey(keyCode) || keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE ||
                keyCode == KeyEvent.KEYCODE_HEADSETHOOK -> {
                onCenter(); true
            }
            keyCode == KeyEvent.KEYCODE_MEDIA_PLAY -> {
                if (paused) resumePlayback(); true
            }
            keyCode == KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                pausePlayback(); true
            }
            keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                switchSong(-1); true
            }
            keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_MEDIA_NEXT -> {
                switchSong(1); true
            }
            keyCode == KeyEvent.KEYCODE_DPAD_DOWN -> {
                restartSong(); true
            }
            else -> true // DPAD_UP：吞掉，避免焦点乱跑
        }
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (isHandledKey(keyCode)) return true
        return super.onKeyUp(keyCode, event)
    }
}
