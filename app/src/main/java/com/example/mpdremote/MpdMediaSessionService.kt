package com.example.mpdremote

import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import android.util.Log
import android.content.Intent
import androidx.media3.session.DefaultMediaNotificationProvider
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Notification
import androidx.core.app.NotificationCompat

class MpdMediaSessionService : MediaSessionService() {
    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            "mpd_remote",
            "MPD Remote",
            NotificationManager.IMPORTANCE_LOW
        )

        val manager = getSystemService(
            NotificationManager::class.java
        )

        manager.createNotificationChannel(channel)
    }
    private var mediaSession: MediaSession? = null
    private var player: MpdPlayer? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        setMediaNotificationProvider(
            DefaultMediaNotificationProvider(this)
        )
        startForeground(
            1001,
            createNotification()
        )
        Log.d("MPDREMOTE", "MediaSessionService STARTED")

        player = MpdPlayer(
            MpdClient()
        )

        mediaSession = MediaSession.Builder(
            this,
            player!!
        )
            .setId("MPD Remote")
            .build()
    }

    override fun onGetSession(
        controllerInfo: MediaSession.ControllerInfo
    ): MediaSession? {

        Log.d(
            "MPDREMOTE",
            "onGetSession from ${controllerInfo.packageName}"
        )

        return mediaSession
    }
    override fun onDestroy() {
        Log.d("MPDREMOTE", "MediaSessionService DESTROYED")
        Log.d("MPDREMOTE", "session=$mediaSession")
        mediaSession?.release()
        player?.release()

        super.onDestroy()
    }
    override fun onTaskRemoved(rootIntent: Intent?) {
        Log.d("MPDREMOTE", "MediaSessionService TASK REMOVED")
    }
    override fun onUpdateNotification(
        session: MediaSession,
        startInForegroundRequired: Boolean
    ) {
        Log.d(
            "MPDREMOTE",
            "NOTIFICATION update foreground=$startInForegroundRequired"
        )

        super.onUpdateNotification(
            session,
            startInForegroundRequired
        )
    }
    override fun isPlaybackOngoing(): Boolean {
        Log.d("MPDREMOTE", "isPlaybackOngoing called")
        return true
    }
    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, "mpd_remote")
            .setContentTitle("MPD Remote")
            .setContentText("MPD control active")
            // 1. Use a dedicated notification icon
            .setSmallIcon(R.drawable.ic_stat_mpd_player)
            // 2. Set visibility to public for lock screen access
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            // 3. Optional: Add a category for better system handling
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }
}