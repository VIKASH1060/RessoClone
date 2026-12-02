package com.ressoclone.app.ui.deeplink

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ressoclone.app.ui.MainActivity

class DeepLinkActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val intent = intent
        val action = intent.action
        val data = intent.data

        if (action == Intent.ACTION_VIEW && data != null) {
            val path = data.path ?: ""
            val host = data.host ?: ""

            // Determine destination based on URL path
            val destination = when {
                path.contains("/playlist") -> "playlist"
                path.contains("/track") -> "player"
                path.contains("/album") -> "album"
                path.contains("/artist") -> "artist"
                path.contains("/chart") -> "charts"
                path.contains("/radio") -> "radio"
                path.contains("/mix") -> "mix"
                path.contains("/show") -> "podcasts"
                path.contains("/episode") -> "podcasts"
                else -> "home"
            }

            // Extract ID from path
            val id = path.substringAfterLast("/")

            // Navigate to main activity with deep link data
            val mainIntent = Intent(this, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = this@DeepLinkActivity.intent.data
                putExtra("deep_link_destination", destination)
                putExtra("deep_link_id", id)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(mainIntent)
        }

        finish()
    }
}
