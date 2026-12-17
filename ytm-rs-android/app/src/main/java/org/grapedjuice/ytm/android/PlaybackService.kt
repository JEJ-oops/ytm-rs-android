package org.grapedjuice.ytm.android

import android.app.Service
import android.content.Intent
import android.os.IBinder

/** Placeholder for the Android foreground media playback service. */
class PlaybackService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
}
