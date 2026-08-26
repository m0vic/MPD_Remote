package com.example.mpdremote

import android.os.Looper
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.SimpleBasePlayer
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.runBlocking

class MpdPlayer(
    private val mpdClient: MpdClient
) : SimpleBasePlayer(Looper.getMainLooper()) {

    private var playing = false

    private val mpdMediaItem =
        MediaItemData.Builder("mpd-current")
            .setMediaItem(
                MediaItem.Builder()
                    .setMediaId("mpd-current")
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle("MPD Remote")
                            .setArtist("KM9 MPD")
                            .build()
                    )
                    .build()
            )
            .build()

    override fun handleSetPlayWhenReady(
        playWhenReady: Boolean
    ): ListenableFuture<*> {

        Log.d("MPDREMOTE", "Media3 playWhenReady=$playWhenReady")
        Log.d(
            "MPDREMOTE",
            "Player state changed: playWhenReady=$playWhenReady"
        )

        playing = playWhenReady

        Thread {
            runBlocking {
                if (playWhenReady) {
                    Log.d("MPDREMOTE", "MPD PLAY requested")
                    mpdClient.sendMpdCommand("play")
                } else {
                    Log.d("MPDREMOTE", "MPD PAUSE requested")
                        mpdClient.sendMpdCommand("pause 1")
                    }
                }

        }.start()
        Log.d(
            "MPDREMOTE",
            "invalidateState() called"
        )
        invalidateState()

        return Futures.immediateVoidFuture()
    }

    override fun handleStop(): ListenableFuture<*> {

        Log.d("MPDREMOTE", "Media3 STOP requested")

        Thread {
            runBlocking {
                mpdClient.sendMpdCommand("stop")
            }
        }.start()

        playing = false
        invalidateState()

        return Futures.immediateVoidFuture()
    }

    override fun getState(): State {
        val state = State.Builder()
            .setAvailableCommands(
                Player.Commands.Builder()
                    .addAllCommands()
                    .build()
            )
            .setPlaylist(listOf(mpdMediaItem))
            .setCurrentMediaItemIndex(0)
            .setPlayWhenReady(
                playing,
                Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST
            )
            .setPlaybackState(Player.STATE_READY)
            .setIsLoading(false)
            .build()

        Log.d(
            "MPDREMOTE",
            "STATE playing=$playing commands=${state.availableCommands}"
        )

        return state
    }

    fun startIdlePlaybackState() {
        playing = true
        invalidateState()
    }

    override fun handleRelease(): ListenableFuture<*> {
        Log.d("MPDREMOTE", "MpdPlayer RELEASE")

        return Futures.immediateVoidFuture()
    }

    override fun handleSeek(
        mediaItemIndex: Int,
        positionMs: Long,
        seekCommand: Int
    ): ListenableFuture<*> {

        Log.d("MPDREMOTE", "Media3 SEEK command=$seekCommand")

        if (
            seekCommand == Player.COMMAND_SEEK_TO_NEXT ||
            seekCommand == Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM
        ) {
            Log.d("MPDREMOTE", "MPD NEXT requested")

            Thread {
                runBlocking {
                    mpdClient.sendMpdCommand("next")
                }
            }.start()
        }

        return Futures.immediateVoidFuture()
    }

}