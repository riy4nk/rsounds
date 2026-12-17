package com.rsounds.app

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null
    private var player: ExoPlayer? = null
    private val timerHandler = Handler(Looper.getMainLooper())
    private var timerRunnable: Runnable? = null
    private var timerDeadlineMs: Long = 0L

    override fun onCreate() {
        super.onCreate()
        activeService = this
        val exoPlayer = ExoPlayer.Builder(this).build()
        player = exoPlayer
        mediaSession = MediaSession.Builder(this, exoPlayer).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    private fun scheduleSleepTimer(minutes: Int) {
        cancelSleepTimer()
        val durationMs = minutes.coerceIn(1, 720) * 60_000L
        timerDeadlineMs = SystemClock.elapsedRealtime() + durationMs
        val task = Runnable {
            player?.pause()
            timerRunnable = null
            timerDeadlineMs = 0L
        }
        timerRunnable = task
        timerHandler.postDelayed(task, durationMs)
    }

    private fun cancelSleepTimer() {
        timerRunnable?.let(timerHandler::removeCallbacks)
        timerRunnable = null
        timerDeadlineMs = 0L
    }

    override fun onDestroy() {
        cancelSleepTimer()
        if (activeService === this) activeService = null
        mediaSession?.release()
        mediaSession = null
        player?.release()
        player = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        private var activeService: PlaybackService? = null

        fun startSleepTimer(minutes: Int): Boolean {
            val service = activeService ?: return false
            if (minutes !in 1..720) return false
            service.scheduleSleepTimer(minutes)
            return true
        }

        fun cancelSleepTimer(): Boolean {
            val service = activeService ?: return false
            service.cancelSleepTimer()
            return true
        }

        fun sleepTimerRemainingSeconds(): Long {
            val service = activeService ?: return 0L
            if (service.timerDeadlineMs <= 0L) return 0L
            return ((service.timerDeadlineMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L) + 999L) / 1000L
        }
    }
}
