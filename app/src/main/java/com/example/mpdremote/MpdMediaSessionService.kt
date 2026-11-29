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
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.Player
import kotlinx.coroutines.runBlocking
import android.os.Handler
import android.os.Looper
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import android.media.AudioTrack
import android.media.AudioFormat
import android.media.AudioManager

@OptIn(UnstableApi::class)
class MpdMediaSessionService : MediaSessionService() {

    private fun primeMediaSession() {
        Thread {
            var track: AudioTrack? = null

            try {
                Log.d("MPDREMOTE", "PRIME: starting silent audio")

                val sampleRate = 44100
                val silence = ShortArray(sampleRate)

                track = AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    silence.size * 2,
                    AudioTrack.MODE_STATIC
                )

                val written = track.write(
                    silence, 0, silence.size
                )

                check(written == silence.size) {
                    "AudioTrack write failed: $written"
                }

                track.play()

                Thread.sleep(1200)

                Log.d("MPDREMOTE", "PRIME: silent audio completed")

            } catch (e: Exception) {
                Log.e("MPDREMOTE", "PRIME: failed", e)
            } finally {
                track?.release()
            }
        }.start()
    }

    private val idleClient = MpdClient()

    @Volatile
    private var idleMonitorRunning = false

    private var idleMonitorThread: Thread? = null
    private fun syncPlayerWithMpd(
        state: String,
        forceRestart: Boolean = false
    ) {
        Handler(Looper.getMainLooper()).post {
            if (!idleMonitorRunning) return@post
            val exo = exoPlayer ?: return@post

            Log.d(
                "MPDREMOTE",
                "SYNC: MPD=$state, " +
                        "playWhenReady=${exo.playWhenReady}, " +
                        "isPlaying=${exo.isPlaying}, " +
                        "playbackState=${exo.playbackState}"
            )
            when (state) {
                "play" -> {
                    if (forceRestart ||
                        !exo.playWhenReady ||
                        exo.playbackState == Player.STATE_IDLE
                    ) {
                        Log.d("MPDREMOTE", "SYNC: starting HTTP stream")

                        exo.stop()
                        exo.prepare()
                        exo.volume = 1f
                        exo.play()
                    }
                }

                "pause" -> {
                    if (exo.playWhenReady) {
                        Log.d("MPDREMOTE", "SYNC: pausing HTTP stream")

                        exo.pause()
                    }
                }

                "stop" -> {
                    Log.d("MPDREMOTE", "SYNC: stopping HTTP stream")

                    exo.pause()
                    exo.stop()
                }
            }
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            "mpd_remote",
            "MPD Player",
            NotificationManager.IMPORTANCE_LOW
        )

        val manager = getSystemService(
            NotificationManager::class.java
        )

        manager.createNotificationChannel(channel)
    }
    private var mediaSession: MediaSession? = null
    private var exoPlayer: ExoPlayer? = null
    private var player: MpdHttpPlayer? = null

    private val sessionCallback = object : MediaSession.Callback {

        override fun onPlayerInteractionFinished(
            session: MediaSession,
            controllerInfo: MediaSession.ControllerInfo,
            playerCommands: Player.Commands
        ) {
            if (playerCommands.contains(Player.COMMAND_STOP)) {
                Log.d("MPDREMOTE", "MPD STOP requested")

                Thread {
                    try {
                        runBlocking {
                            MpdClient().sendMpdCommand("stop")
                        }
                    } catch (e: Exception) {
                        Log.e("MPDREMOTE", "MPD STOP failed", e)
                    }
                }.start()
            }
            if (playerCommands.contains(Player.COMMAND_PLAY_PAUSE)) {
                if (player?.playWhenReady == true) {
                    Log.d(
                        "MPDREMOTE",
                        "MPD PLAY requested by ${controllerInfo.packageName}"
                    )

                    Thread {
                        try {
                            runBlocking {
                                MpdClient().sendMpdCommand("play")
                            }

//                            Thread.sleep(300)

                            syncPlayerWithMpd("play", forceRestart = true)
                        } catch (e: Exception) {
                            Log.e("MPDREMOTE", "MPD PLAY failed", e)

                            Handler(Looper.getMainLooper()).post {
                                exoPlayer?.pause()
                                exoPlayer?.volume = 1f
                            }
                        }
                    }.start()
                }
                else {
                    Log.d(
                        "MPDREMOTE",
                        "MPD PAUSE requested by ${controllerInfo.packageName}"
                    )

                    Thread {
                        try {
                            runBlocking {
                                MpdClient().sendMpdCommand("pause 1")
                            }
                        } catch (e: Exception) {
                            Log.e("MPDREMOTE", "MPD PAUSE failed", e)
                        }
                    }.start()
                }
            }
            if (
                playerCommands.contains(Player.COMMAND_SEEK_TO_NEXT) ||
                playerCommands.contains(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
            ) {
                Log.d("MPDREMOTE", "MPD NEXT requested")

                Thread {
                    try {
                        runBlocking {
                            MpdClient().sendMpdCommand("next")
                        }
                    } catch (e: Exception) {
                        Log.e("MPDREMOTE", "MPD NEXT failed", e)
                    }
                }.start()
            }
            if (
                playerCommands.contains(Player.COMMAND_SEEK_TO_PREVIOUS) ||
                playerCommands.contains(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
            ) {
                Log.d("MPDREMOTE", "MPD PREVIOUS requested")

                Thread {
                    try {
                        runBlocking {
                            MpdClient().sendMpdCommand("previous")
                        }
                    } catch (e: Exception) {
                        Log.e("MPDREMOTE", "MPD PREVIOUS failed", e)
                    }
                }.start()
            }
        }
        override fun onPlaybackResumption(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {

            Log.d(
                "MPDREMOTE",
                "onPlaybackResumption from ${controller.packageName}"
            )

            val mediaItem = MediaItem.Builder()
                .setMediaId("mpd-current")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("MPD Player")
                        .setArtist("KM9 MPD")
                        .build()
                )
                .build()

            val result = MediaSession.MediaItemsWithStartPosition(
                listOf(mediaItem),
                0,
                0L
            )

            return Futures.immediateFuture(result)
        }
    }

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

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(1000, 3000, 500, 1000)
            .build()

        exoPlayer = ExoPlayer.Builder(this)
            .setLoadControl(loadControl)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .build().apply {
            setMediaItem(
                MediaItem.Builder()
                    .setUri("http://tvbox:8888")
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle("MPD HTTP Player")
                            .setArtist("KM9 MPD")
                            .build()
                    )
                    .build()
            )
        }

        player = MpdHttpPlayer(exoPlayer!!)

        mediaSession = MediaSession.Builder(
            this,
            player!!
        )
            .setId("MPD Remote")
            .setCallback(sessionCallback)
            .build()
        // player?.startIdlePlaybackState()
        primeMediaSession()

        idleMonitorRunning = true

        idleMonitorThread = Thread {
            while (idleMonitorRunning) {
                try {
                    Log.d("MPDREMOTE", "MPD idle monitor connecting")

                    runBlocking {
                        var lastStatus = ""

                        idleClient.watchPlayerEvents { event ->
                            Log.d("MPDREMOTE", "MPD EVENT: $event")

                            val status = runBlocking {
                                MpdClient().readMpdStatus()
                            }

                            if (status.startsWith("MPD state: ") &&
                                status != lastStatus
                            ) {
                                Log.d(
                                    "MPDREMOTE",
                                    "MPD STATE CHANGED: $lastStatus -> $status"
                                )

                                lastStatus = status

                                val state = status.removePrefix("MPD state: ")

                                MpdState.update(state)

                                syncPlayerWithMpd(state)
                            }
                        }
                    }
                } catch (e: Exception) {
                    if (!idleMonitorRunning) break
                    MpdState.update("disconnected")

                    Log.w("MPDREMOTE", "MPD idle disconnected: ${e.message}")
                }

                if (!idleMonitorRunning) break

                Log.d("MPDREMOTE", "MPD idle reconnect in 5 seconds")

                try {
                    Thread.sleep(5000)
                } catch (e: InterruptedException) {
                    break
                }
            }
            Log.d("MPDREMOTE", "MPD idle monitor stopped")
        }.also { it.start() }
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
        idleMonitorRunning = false
        MpdState.update("unknown")
        idleClient.stopWatching()
        idleMonitorThread?.interrupt()
        idleMonitorThread = null
        mediaSession?.release()
        player?.release()
        mediaSession = null
        player = null
        exoPlayer = null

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
            .setContentTitle("MPD PlayerMPD Player")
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