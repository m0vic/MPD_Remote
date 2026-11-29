package com.example.mpdremote

import androidx.media3.common.ForwardingSimpleBasePlayer
import androidx.media3.common.Player
import androidx.media3.common.SimpleBasePlayer
import com.google.common.util.concurrent.ListenableFuture
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi

@OptIn(UnstableApi::class)
class MpdHttpPlayer(
    private val player: Player
) : ForwardingSimpleBasePlayer(player) {

    override fun handleSetPlayWhenReady(
        playWhenReady: Boolean
    ): ListenableFuture<*> {
        if (playWhenReady && !player.playWhenReady) {
            player.volume = 0f
        }

        return super.handleSetPlayWhenReady(playWhenReady)
    }

    override fun getState(): SimpleBasePlayer.State {
        val state = super.getState()

        val commands = state.availableCommands
            .buildUpon()
            .add(COMMAND_SEEK_TO_NEXT)
            .add(COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
            .add(COMMAND_SEEK_TO_PREVIOUS)
            .add(COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
            .build()

        return state.buildUpon()
            .setAvailableCommands(commands)
            .build()
    }
}