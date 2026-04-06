package com.bassfrequency.haptic.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.bassfrequency.haptic.MainActivity
import com.bassfrequency.haptic.R
import com.bassfrequency.haptic.domain.model.HapticMode
import com.bassfrequency.haptic.domain.repository.AudioRepository
import com.bassfrequency.haptic.domain.repository.HapticRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Foreground service that keeps the audio analysis + haptic feedback pipeline running
 * when the app is moved to the background.
 *
 * Start with [ACTION_START], stop with [ACTION_STOP].
 */
@AndroidEntryPoint
class HapticForegroundService : LifecycleService() {

    @Inject lateinit var audioRepository: AudioRepository
    @Inject lateinit var hapticRepository: HapticRepository

    private var hapticMode = HapticMode.STRONG

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        when (intent?.action) {
            ACTION_START -> {
                hapticMode = intent.getStringExtra(EXTRA_MODE)
                    ?.let { runCatching { HapticMode.valueOf(it) }.getOrDefault(HapticMode.STRONG) }
                    ?: HapticMode.STRONG
                startForeground(NOTIFICATION_ID, buildNotification())
                beginAnalysis()
            }
            ACTION_STOP -> {
                hapticRepository.cancel()
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun beginAnalysis() {
        lifecycleScope.launch {
            audioRepository.startMicrophoneCapture()
        }
        lifecycleScope.launch {
            audioRepository.bandMagnitudes.collect { bands ->
                hapticRepository.vibrate(bands, hapticMode)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        audioRepository.stopCapture()
        hapticRepository.cancel()
    }

    override fun onBind(intent: Intent): IBinder? = super.onBind(intent)

    private fun buildNotification(): Notification {
        val mainIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(this, HapticForegroundService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this, 1, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("Haptic feedback is running")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stopPending)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Haptic Service",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Keeps haptic feedback running in the background"
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        const val ACTION_START = "com.bassfrequency.haptic.START"
        const val ACTION_STOP  = "com.bassfrequency.haptic.STOP"
        const val EXTRA_MODE   = "haptic_mode"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "haptic_channel"

        fun startIntent(context: Context, mode: HapticMode = HapticMode.STRONG): Intent =
            Intent(context, HapticForegroundService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_MODE, mode.name)
            }

        fun stopIntent(context: Context): Intent =
            Intent(context, HapticForegroundService::class.java).apply {
                action = ACTION_STOP
            }
    }
}
