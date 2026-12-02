package com.ressoclone.app.ui.lockscreen

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.ressoclone.app.R
import com.ressoclone.app.player.PlayerManager
import coil.load
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Lock Screen Player (feature 1):
 * Full-screen playback controls shown while the device is locked and music is playing.
 * Backed by the shared PlayerManager singleton + a system MediaSession (see PlayerService).
 */
@AndroidEntryPoint
class LockScreenActivity : AppCompatActivity() {

    @Inject lateinit var playerManager: PlayerManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show over the keyguard and turn the screen on when launched
        setShowWhenLocked(true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setTurnScreenOn(true)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContentView(R.layout.activity_lock_screen)

        val albumArt: ImageView = findViewById(R.id.lock_album_art)
        val albumArtSmall: ImageView = findViewById(R.id.lock_album_art_small)
        val trackTitle: TextView = findViewById(R.id.lock_track_title)
        val trackArtist: TextView = findViewById(R.id.lock_track_artist)
        val btnPrev: ImageButton = findViewById(R.id.lock_btn_prev)
        val btnPlay: ImageButton = findViewById(R.id.lock_btn_play)
        val btnNext: ImageButton = findViewById(R.id.lock_btn_next)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    playerManager.currentTrack.collect { track ->
                        trackTitle.text = track?.title ?: getString(R.string.app_name)
                        trackArtist.text = track?.artist ?: ""
                        val cover = track?.coverUrl
                        if (cover != null) {
                            albumArt.load(cover)
                            albumArtSmall.load(cover)
                        }
                    }
                }
                launch {
                    playerManager.isPlaying.collect { isPlaying ->
                        btnPlay.setImageResource(
                            if (isPlaying) android.R.drawable.ic_media_pause
                            else android.R.drawable.ic_media_play
                        )
                    }
                }
            }
        }

        btnPrev.setOnClickListener { playerManager.previous() }
        btnPlay.setOnClickListener { playerManager.togglePlayback() }
        btnNext.setOnClickListener { playerManager.next() }

        // Media button intents (e.g. headset button while lock screen is showing)
        if (intent.action == "android.intent.action.MEDIA_BUTTON" ||
            intent.getBooleanExtra("media_button", false)
        ) {
            playerManager.togglePlayback()
        }
    }
}
