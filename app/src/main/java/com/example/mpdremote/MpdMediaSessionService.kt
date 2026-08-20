package com.example.mpdremote

import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import android.util.Log

class MpdMediaSessionService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()

        Log.d("MPDREMOTE", "MediaSessionService STARTED")

        val player = MpdPlayer(
            MpdClient()
        )

        mediaSession = MediaSession.Builder(
            this,
            player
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
        mediaSession?.release()
        super.onDestroy()
    }
}