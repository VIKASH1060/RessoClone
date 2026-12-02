package com.ressoclone.app.player

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class RessoFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d(TAG, "FCM message: ${remoteMessage.from}")
        // Handle notification payloads (new releases, social activity, etc.)
    }

    override fun onNewToken(token: String) {
        Log.d(TAG, "FCM token refreshed")
        // Send token to your backend if you add one
    }

    companion object {
        private const val TAG = "RessoFCM"
    }
}
