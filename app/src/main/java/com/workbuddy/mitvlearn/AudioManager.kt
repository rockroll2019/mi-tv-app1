package com.workbuddy.mitvlearn

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper

/**
 * 本地音频管理器：从 assets/audio 播放 MP3，支持延时串联与播放回调。
 */
class AudioManager(private val context: Context) {
    private var player: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())

    fun play(name: String, onComplete: (() -> Unit)? = null) {
        stop()
        try {
            val afd = context.assets.openFd("audio/$name.mp3")
            player = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                prepare()
                setOnCompletionListener {
                    onComplete?.invoke()
                    releasePlayer()
                }
                start()
            }
        } catch (e: Exception) {
            onComplete?.invoke()
        }
    }

    /** 先播放 first，延时 delayMs 后再播放 second。 */
    fun playSequence(first: String, delayMs: Long, second: String, onComplete: (() -> Unit)? = null) {
        play(first) {
            handler.postDelayed({ play(second, onComplete) }, delayMs)
        }
    }

    fun stop() {
        handler.removeCallbacksAndMessages(null)
        releasePlayer()
    }

    private fun releasePlayer() {
        player?.let {
            try { if (it.isPlaying) it.stop() } catch (_: Exception) {}
            try { it.release() } catch (_: Exception) {}
        }
        player = null
    }

    fun release() = stop()
}
