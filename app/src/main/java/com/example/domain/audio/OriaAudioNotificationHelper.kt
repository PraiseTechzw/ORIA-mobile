package com.example.domain.audio

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object OriaAudioNotificationHelper {
    const val CHANNEL_ID = "oria_audio_bible_playback"
    const val NOTIFICATION_ID = 4201
    const val ACTION_PLAY_PAUSE = "com.example.oria.AUDIO_PLAY_PAUSE"
    const val ACTION_PREV = "com.example.oria.AUDIO_PREV"
    const val ACTION_NEXT = "com.example.oria.AUDIO_NEXT"
    const val ACTION_STOP = "com.example.oria.AUDIO_STOP"

    @Volatile
    var activeServiceRef: ScriptureAudioService? = null

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Audio Bible Playback",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Ongoing playback controls for ORIA Audio Bible (device TTS)"
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun updateNotification(context: Context, state: AudioPlaybackState) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val active = state.isSpeaking || state.isPaused
        if (!active) {
            cancel(context)
            return
        }
        ensureChannel(context)

        val openAppIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        fun actionPendingIntent(action: String, code: Int): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                code,
                Intent(context, OriaAudioActionReceiver::class.java).setAction(action),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

        val subtitle = buildString {
            if (state.activeVerseNumber != null) append("Verse ${state.activeVerseNumber} · ")
            append(if (state.isPaused) "Paused" else "Device TTS")
        }

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(state.activeTitle.ifBlank { "ORIA Audio Bible" })
            .setContentText(subtitle)
            .setContentIntent(openAppIntent)
            .setOngoing(state.isSpeaking)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(0, "Prev", actionPendingIntent(ACTION_PREV, 1))
            .addAction(0, if (state.isSpeaking) "Pause" else "Play", actionPendingIntent(ACTION_PLAY_PAUSE, 2))
            .addAction(0, "Next", actionPendingIntent(ACTION_NEXT, 3))
            .addAction(0, "Stop", actionPendingIntent(ACTION_STOP, 4))
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notif)
        } catch (_: SecurityException) {
            // Permission revoked at runtime; ignore gracefully
        }
    }

    fun cancel(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
}

class OriaAudioActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val service = OriaAudioNotificationHelper.activeServiceRef ?: return
        when (intent.action) {
            OriaAudioNotificationHelper.ACTION_PLAY_PAUSE -> {
                if (service.state.value.isSpeaking) service.pause() else service.resume()
            }
            OriaAudioNotificationHelper.ACTION_PREV -> service.skipPrevious()
            OriaAudioNotificationHelper.ACTION_NEXT -> service.skipNext()
            OriaAudioNotificationHelper.ACTION_STOP -> {
                service.stop()
                OriaAudioNotificationHelper.cancel(context)
            }
        }
    }
}
