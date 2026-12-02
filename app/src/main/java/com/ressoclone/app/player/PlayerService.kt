package com.ressoclone.app.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.media.session.MediaButtonReceiver
import androidx.media.session.MediaSessionCompat
import com.ressoclone.app.R
import com.ressoclone.app.ui.MainActivity
import com.ressoclone.app.ui.lockscreen.LockScreenActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Foreground playback service.
 * Owns the [MediaSessionCompat] that drives:
 *  - the system lock screen / notification transport controls (feature: lock screen player)
 *  - Android Auto / Automotive (via AutoMediaBrowserService session hand-off)
 *  - headset / bluetooth media buttons
 */
@AndroidEntryPoint
class PlayerService : Service() {

    @Inject lateinit var playerManager: PlayerManager

    private lateinit var mediaSession: MediaSessionCompat
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val notificationManager: NotificationManager by lazy {
        getSystemService(NOTIFICATION_SERVICE) as NotificationManager
    }

    private val CHANNEL_ID = "resso_clone_playback"
    private val NOTIFICATION_ID = 1

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        setupMediaSession()
    }

    private fun setupMediaSession() {
        mediaSession = MediaSessionCompat(this, "RessoCloneSession").apply {
            flags = MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS or
                    MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS
            setSessionActivity(
                PendingIntent.getActivity(
                    this@PlayerService, 0,
                    Intent(this@PlayerService, LockScreenActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() { playerManager.resume() }
                override fun onPause() { playerManager.pause() }
                override fun onSkipToNext() { playerManager.next() }
                override fun onSkipToPrevious() { playerManager.previous() }
                override fun onSeekTo(pos: Long) { playerManager.seekTo(pos) }
                override fun onStop() {
                    playerManager.pause()
                    stopSelf()
                }
            })
            isActive = true
        }

        // Keep session metadata / playback state in sync with PlayerManager
        serviceScope.launch {
            launch {
                playerManager.currentTrack.collect { track ->
                    if (track != null) {
                        mediaSession.setMetadata(
                            MediaSessionCompat.Metadata.Builder()
                                .putLong(MediaSessionCompat.Metadata.METADATA_KEY_DURATION, track.durationMs)
                                .putString(MediaSessionCompat.Metadata.METADATA_KEY_TITLE, track.title)
                                .putString(MediaSessionCompat.Metadata.METADATA_KEY_ARTIST, track.artist)
                                .putString(MediaSessionCompat.Metadata.METADATA_KEY_ALBUM, track.album)
                                .build()
                        )
                    }
                    updateNotification()
                }
            }
            launch {
                playerManager.isPlaying.collect { playing ->
                    mediaSession.setPlaybackState(
                        android.support.v4.media.session.PlaybackStateCompat.Builder()
                            .setActions(
                                android.support.v4.media.session.PlaybackStateCompat.ACTION_PLAY or
                                android.support.v4.media.session.PlaybackStateCompat.ACTION_PAUSE or
                                android.support.v4.media.session.PlaybackStateCompat.ACTION_PLAY_PAUSE or
                                android.support.v4.media.session.PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
                                android.support.v4.media.session.PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS or
                                android.support.v4.media.session.PlaybackStateCompat.ACTION_SEEK_TO
                            )
                            .setState(
                                if (playing) android.support.v4.media.session.PlaybackStateCompat.STATE_PLAYING
                                else android.support.v4.media.session.PlaybackStateCompat.STATE_PAUSED,
                                playerManager.position.value,
                                1f
                            )
                            .build()
                    )
                    updateNotification()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Handle actions from widgets / media buttons / notification
        when (intent?.action) {
            "ACTION_TOGGLE_PLAYBACK" -> playerManager.togglePlayback()
            "ACTION_PLAY_PAUSE" -> playerManager.togglePlayback()
            "ACTION_NEXT" -> playerManager.next()
            "ACTION_PREVIOUS" -> playerManager.previous()
            MediaButtonReceiver.ACTION_MEDIA_EVENT -> {
                // forwarded key events are handled by the MediaSession callback
            }
            else -> { /* regular start: refresh notification */ }
        }
        startForeground(NOTIFICATION_ID, buildNotification())
        return START_STICKY
    }

    private fun updateNotification() {
        notificationManager.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val track = playerManager.currentTrack.value
        val contentPending = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        fun servicePending(action: String, requestCode: Int): PendingIntent =
            PendingIntent.getService(
                this, requestCode,
                Intent(this, PlayerService::class.java).apply { this.action = action },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        val isPlaying = playerManager.isPlaying.value

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(track?.title ?: "RessoClone")
            .setContentText(track?.artist ?: "")
            .setContentIntent(contentPending)
            .setLargeIcon(null)
            .setVisibility(Notification.VISIBILITY_PUBLIC) // show on lock screen
            .setShowWhen(false)
            .addAction(
                android.R.drawable.ic_media_previous, "Previous",
                servicePending("ACTION_PREVIOUS", 1)
            )
            .addAction(
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isPlaying) "Pause" else "Play",
                servicePending("ACTION_PLAY_PAUSE", 2)
            )
            .addAction(
                android.R.drawable.ic_media_next, "Next",
                servicePending("ACTION_NEXT", 3)
            )
            .setStyle(
                androidx.media.app.NotificationCompat.MediaStyle()
                    .setMediaSession(mediaSession.sessionToken)
                    .setShowActionsInCompactView(0, 1, 2)
            )
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent): IBinder? = null

    override fun onDestroy() {
        mediaSession.isActive = false
        mediaSession.release()
        serviceScope.cancel()
        stopForeground(true)
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "RessoClone Playback", NotificationManager.IMPORTANCE_LOW
            )
            channel.description = "Music playback notification channel"
            notificationManager.createNotificationChannel(channel)
        }
    }
}
