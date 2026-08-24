package com.example.mpdremote

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.util.Log

class BootActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(
            "MPDREMOTE",
            "BootActivity onCreate"
        )

        val serviceIntent = Intent(
            this,
            MpdMediaSessionService::class.java
        )

        startForegroundService(serviceIntent)

        Log.d(
            "MPDREMOTE",
            "Foreground service start requested from BootActivity"
        )

        finish()
    }
}
