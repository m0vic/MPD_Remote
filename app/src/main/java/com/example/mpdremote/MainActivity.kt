package com.example.mpdremote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.tv.material3.Text
import androidx.compose.runtime.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.tv.material3.ExperimentalTvMaterial3Api
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.util.Log
import android.media.MediaMetadata
import android.content.Intent
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.MediaItem

class MainActivity : ComponentActivity() {
    private lateinit var mediaSession: MediaSession

    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

     /* audio player */
        val exoPlayer = ExoPlayer.Builder(this).build()

        exoPlayer.setMediaItem(
            MediaItem.fromUri("http://tvbox:8888")
        )

        exoPlayer.prepare()
        exoPlayer.play()
/* end player*/

        startService(
            Intent(this, MpdMediaSessionService::class.java)
        )
/*
        mediaSession = MediaSession(this, "MPD Remote").apply {
            setCallback(object : MediaSession.Callback() {

                override fun onPlay() {
                    Log.d("MPDREMOTE", "MediaSession onPlay()")

                    this@MainActivity.lifecycleScope.launch {
                        val status = readMpdStatus()
                        if (!status.contains("state: play")) {
                            sendMpdCommand("play")
                        }
                        refreshMediaSession()
                        Log.d("MPDREMOTE", "play callback finished")
                    }
                }

                override fun onPause() {
                    Log.d("MPDREMOTE", "MediaSession onPause()")
                    Log.d("MPDREMOTE", "onPause START ${System.currentTimeMillis()}")
                    this@MainActivity.lifecycleScope.launch {
                        val status = readMpdStatus()

                        if (status.contains("state: play")) {
                            sendMpdCommand("pause")
                            Log.d("MPDREMOTE", "pause sent")
                            Log.d("MPDREMOTE", "onPause END ${System.currentTimeMillis()}")
                        } else {
                            Log.d("MPDREMOTE", "already paused")
                            Log.d("MPDREMOTE", "onPause END ${System.currentTimeMillis()}")
                        }
                        refreshMediaSession()
                        Log.d("MPDREMOTE", "pause callback finished")
                    }
                }

                override fun onStop() {
                    Log.d("MPDREMOTE", "MediaSession onStop()")
                    this@MainActivity.lifecycleScope.launch {
                        sendMpdCommand("stop")
                        refreshMediaSession()
                    }
                }
            })

            setMetadata(
                MediaMetadata.Builder()
                    .putString(
                        MediaMetadata.METADATA_KEY_TITLE,
                        "MPD Remote"
                    )
                    .putString(
                        MediaMetadata.METADATA_KEY_ARTIST,
                        "KM9 MPD"
                    )
                    .build()
            )


            isActive = true
        }
*/
        setContent {
            var result by remember { mutableStateOf("Connecting to MPD...") }

            LaunchedEffect(Unit) {
                result = readMpdStatus()
            }

            Column(
                modifier = Modifier.padding(32.dp)
            ) {
                Text(
                    text = result,
                    color = Color.White,
                    fontSize = 20.sp
                )

                Button(
                    onClick = {
                        result = "Sending pause..."

                        lifecycleScope.launch {
                            Log.d("MPDREMOTE", "BUTTON PAUSE")
                            result = readMpdStatus()
                         //   refreshMediaSession()

                        }
                    }
                ) {
                    Text("Play / Pause")
                }
            }
        }
    }
    private suspend fun refreshMediaSession() {
        val text = readMpdStatus()

        val mpdState = text
            .substringAfter("MPD state: ", "unknown")
            .trim()

        val androidState = when (mpdState) {
            "play" -> PlaybackState.STATE_PLAYING
            "pause" -> PlaybackState.STATE_PAUSED
            else -> PlaybackState.STATE_STOPPED
        }

        val speed = if (mpdState == "play") 1.0f else 0.0f

        val playbackState = PlaybackState.Builder()
            .setActions(
                PlaybackState.ACTION_PLAY or
                        PlaybackState.ACTION_PAUSE or
                        PlaybackState.ACTION_PLAY_PAUSE or
                        PlaybackState.ACTION_STOP
            )
            .setState(
                androidState,
                0L,
                speed
            )
            .build()

        mediaSession.setPlaybackState(playbackState)
    }
    override fun onDestroy() {
        /*
        mediaSession.release()
         */
        super.onDestroy()
    }
}

suspend fun readMpdStatus(): String = withContext(Dispatchers.IO) {
    try {
        Socket().use { socket ->
            socket.connect(
                InetSocketAddress("192.168.1.3", 6600),
                3000
            )

            val input = socket.getInputStream().bufferedReader()
            val output = socket.getOutputStream().bufferedWriter()

            input.readLine() // OK MPD ...

            output.write("status\n")
            output.flush()

            var state = "unknown"

            while (true) {
                val line = input.readLine() ?: break

                if (line == "OK") break

                if (line.startsWith("state: ")) {
                    state = line.removePrefix("state: ")
                }
            }

            "MPD state: $state"
        }
    } catch (e: Exception) {
        "ERROR\n${e.javaClass.simpleName}: ${e.message}"
    }
}
suspend fun sendMpdCommand(command: String) = withContext(Dispatchers.IO) {
    Log.d("MPDREMOTE", "SEND COMMAND: $command")
    Socket().use { socket ->
        socket.connect(
            InetSocketAddress("192.168.1.3", 6600),
            3000
        )

        val input = socket.getInputStream().bufferedReader()
        val output = socket.getOutputStream().bufferedWriter()

        input.readLine()

        output.write("$command\n")
        output.flush()

        while (true) {
            val line = input.readLine() ?: break
            if (line == "OK" || line.startsWith("ACK")) break
        }
    }
}
