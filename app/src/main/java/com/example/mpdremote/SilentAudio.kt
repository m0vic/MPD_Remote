package com.example.mpdremote

import android.media.AudioFormat
import android.media.AudioTrack

object SilentAudio {

    fun play() {

        val sampleRate = 44100
        val durationMs = 500

        val samples = sampleRate * durationMs / 1000

        val silence = ShortArray(samples)

        val track = AudioTrack.Builder()
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(
                        AudioFormat.ENCODING_PCM_16BIT
                    )
                    .setChannelMask(
                        AudioFormat.CHANNEL_OUT_MONO
                    )
                    .build()
            )
            .setBufferSizeInBytes(
                silence.size * 2
            )
            .build()

        track.play()

        track.write(
            silence,
            0,
            silence.size
        )

        track.stop()
        track.release()
    }
}