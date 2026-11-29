package com.example.mpdremote

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import androidx.tv.material3.ExperimentalTvMaterial3Api
import android.content.ComponentName
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement

class MainActivity : ComponentActivity() {

    private lateinit var controllerFuture: ListenableFuture<MediaController>

    override fun onDestroy() {
        MediaController.releaseFuture(controllerFuture)
        super.onDestroy()
    }

    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        startService(
            Intent(this, MpdMediaSessionService::class.java)
        )

        val sessionToken = SessionToken(
            this,
            ComponentName(
                this,
                MpdMediaSessionService::class.java
            )
        )

        controllerFuture = MediaController.Builder(
            this,
            sessionToken
        ).buildAsync()
        setContent {
            val state by MpdState.state.collectAsState()

            Column(
                modifier = Modifier.padding(32.dp)
            ) {
                Text(
                    text = "MPD Remote",
                    color = Color.White,
                    fontSize = 28.sp
                )

                Text(
                    text = "MPD state: $state",
                    color = when (state) {
                        "play" -> Color.Green
                        "pause" -> Color.Yellow
                        "disconnected" -> Color.Red
                        else -> Color.White
                    },
                    fontSize = 20.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 24.dp)
                ) {
                    Button(
                        colors = ButtonDefaults.colors(
                            containerColor = Color(0xFFD3D3D3),
                            contentColor = Color.Black,
                            focusedContainerColor = Color(0xFF1976D2),
                            focusedContentColor = Color.White
                        ),
                        enabled = state in listOf("play", "pause"),
                        onClick = {
                            if (controllerFuture.isDone &&
                                !controllerFuture.isCancelled
                            ) {
                                runCatching {
                                    controllerFuture.get().seekToPrevious()
                                }
                            }
                        }
                    ) {
                        Text("Previous")
                    }

                    Button(
                        colors = ButtonDefaults.colors(
                            containerColor = Color(0xFFD3D3D3),
                            contentColor = Color.Black,
                            focusedContainerColor = Color(0xFF1976D2),
                            focusedContentColor = Color.White
                        ),
                        enabled = state in listOf("play", "pause", "stop"),
                        onClick = {
                            if (controllerFuture.isDone &&
                                !controllerFuture.isCancelled
                            ) {
                                val controller = runCatching {
                                    controllerFuture.get()
                                }.getOrNull()

                                controller?.let {
                                    if (state == "play") {
                                        it.pause()
                                    } else {
                                        it.play()
                                    }
                                }
                            }
                        }
                    )
                    {
                        Text(
                            if (state == "play") "Pause" else "Play"
                        )
                    }
                        Button(
                        colors = ButtonDefaults.colors(
                            containerColor = Color(0xFFD3D3D3),
                            contentColor = Color.Black,
                            focusedContainerColor = Color(0xFF1976D2),
                            focusedContentColor = Color.White
                        ),
                        enabled = state in listOf("play", "pause"),
                        onClick = {
                            if (controllerFuture.isDone &&
                                !controllerFuture.isCancelled
                            ) {
                                runCatching {
                                    controllerFuture.get().seekToNext()
                                }
                            }
                        }
                    ) {
                        Text("Next")
                    }

                }
            }
        }
    }
}