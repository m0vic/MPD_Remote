package com.example.mpdremote

import androidx.media3.common.ForwardingSimpleBasePlayer
import androidx.media3.common.Player
import androidx.media3.common.SimpleBasePlayer

class MpdHttpPlayer(
    player: Player
) : ForwardingSimpleBasePlayer(player) {

    override fun getState(): SimpleBasePlayer.State {
        val state = super.getState()

        val commands = state.availableCommands
            .buildUpon()
            .add(Player.COMMAND_SEEK_TO_NEXT)
            .add(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
            .build()

        return state.buildUpon()
            .setAvailableCommands(commands)
            .build()
    }
}