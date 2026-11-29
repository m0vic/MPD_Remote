package com.example.mpdremote

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {

            Log.d("MPDREMOTE", "BOOT_COMPLETED received")

            try {
                context.startForegroundService(
                    Intent(
                        context,
                        MpdMediaSessionService::class.java
                    )
                )
            } catch (e: Exception) {
                Log.e("MPDREMOTE", "Boot autostart failed", e)
            }
        }
    }
}