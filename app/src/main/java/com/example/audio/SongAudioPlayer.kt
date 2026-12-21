package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import com.example.R

class SongAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared = false
    private var isLooping = true
    private var isMuted = false
    private var playbackSpeed = 1.0f
    private var onCompletionListener: (() -> Unit)? = null

    private fun ensurePlayer(): MediaPlayer? {
        if (mediaPlayer != null) return mediaPlayer
        return runCatching {
            val afd = appContext.resources.openRawResourceFd(R.raw.song_main)
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                this.isLooping = this@SongAudioPlayer.isLooping
                prepare()
                val vol = if (isMuted) 0f else 1f
                setVolume(vol, vol)
                applySpeed(this, playbackSpeed)
                setOnCompletionListener {
                    if (!this@SongAudioPlayer.isLooping) {
                        onCompletionListener?.invoke()
                    }
                }
                isPrepared = true
            }
        }.getOrNull()?.also { mediaPlayer = it }
    }

    private fun applySpeed(player: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val params = PlaybackParams().apply {
                    this.speed = speed.coerceIn(0.5f, 2.0f)
                }
                val wasPlaying = player.isPlaying
                player.playbackParams = params
                if (!wasPlaying) {
                    player.pause()
                }
            }
        }
    }

    fun setOnSongCompleted(listener: () -> Unit) {
        onCompletionListener = listener
    }

    fun play(): Boolean {
        val player = ensurePlayer() ?: return false
        return runCatching {
            if (!player.isPlaying) {
                player.start()
            }
            true
        }.getOrDefault(false)
    }

    fun pause() {
        mediaPlayer?.let { player ->
            runCatching {
                if (player.isPlaying) {
                    player.pause()
                }
            }
        }
    }

    fun seekTo(positionMs: Long) {
        val player = ensurePlayer() ?: return
        runCatching {
            val clamped = positionMs.coerceIn(0L, player.duration.toLong().coerceAtLeast(0L))
            player.seekTo(clamped.toInt())
        }
    }

    fun setLooping(loop: Boolean) {
        isLooping = loop
        mediaPlayer?.isLooping = loop
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
        val vol = if (muted) 0f else 1f
        mediaPlayer?.setVolume(vol, vol)
    }

    fun setSpeed(speed: Float) {
        playbackSpeed = speed
        mediaPlayer?.let { applySpeed(it, speed) }
    }

    fun getCurrentPositionMs(): Long {
        return mediaPlayer?.let { player ->
            if (isPrepared) runCatching { player.currentPosition.toLong() }.getOrDefault(0L) else 0L
        } ?: 0L
    }

    fun getDurationMs(): Long {
        val player = ensurePlayer() ?: return 0L
        return if (isPrepared) runCatching { player.duration.toLong() }.getOrDefault(0L) else 0L
    }

    fun isActuallyPlaying(): Boolean {
        return mediaPlayer?.let { runCatching { it.isPlaying }.getOrDefault(false) } ?: false
    }

    fun release() {
        mediaPlayer?.let { player ->
            runCatching {
                if (player.isPlaying) player.stop()
                player.release()
            }
        }
        mediaPlayer = null
        isPrepared = false
    }
}
