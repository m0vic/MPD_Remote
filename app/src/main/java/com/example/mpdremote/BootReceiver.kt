package com.example.mpdremote

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {

            Log.d(
                "MPDREMOTE",
                "BOOT_COMPLETED received"
            )

            try {
                val activityIntent = Intent(
                    context,
                    BootActivity::class.java
                )

                activityIntent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                )

                context.startActivity(activityIntent)

                Log.d(
                    "MPDREMOTE",
                    "BootActivity start requested"
                )

            } catch (e: Exception) {
                Log.e(
                    "MPDREMOTE",
                    "BootActivity start failed",
                    e
                )
            }
        }
    }
}