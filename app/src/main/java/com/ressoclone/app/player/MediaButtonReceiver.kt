package com.ressoclone.app.player

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.view.KeyEvent

class MediaButtonReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val keyEvent: KeyEvent? = intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT)
        if (keyEvent == null || keyEvent.action != KeyEvent.ACTION_DOWN) return

        when (keyEvent.keyCode) {
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                // Toggle playback via service
                val svcIntent = Intent(context, PlayerService::class.java)
                context.startService(svcIntent)
            }
            KeyEvent.KEYCODE_MEDIA_NEXT -> { /* next */ }
            KeyEvent.KEYCODE_MEDIA_PREVIOUS -> { /* previous */ }
        }
    }
}
