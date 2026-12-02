package com.ressoclone.app.ui.auto

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.support.v4.media.MediaBrowserCompat
import android.support.v4.media.MediaDescriptionCompat
import androidx.media.MediaBrowserServiceCompat
import androidx.media.session.MediaSessionCompat
import com.ressoclone.app.data.model.Track
import com.ressoclone.app.data.repository.MusicRepository
import com.ressoclone.app.player.PlayerManager
import com.ressoclone.app.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

/**
 * Android Auto / Automotive media browsing (feature 11).
 *
 * Exposes a browsable media tree to Android Auto:
 *   root -> Featured / Charts / Playlists -> tracks
 * Playback is delegated to the shared [PlayerManager] singleton.
 */
@AndroidEntryPoint
class AutoMediaBrowserService : MediaBrowserServiceCompat() {

    @Inject lateinit var playerManager: PlayerManager
    @Inject lateinit var musicRepository: MusicRepository

    private lateinit var mediaSession: MediaSessionCompat

    override fun onCreate() {
        super.onCreate()
        mediaSession = MediaSessionCompat(this, "RessoCloneAuto").apply {
            flags = MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS or
                    MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS
            setSessionActivity(
                PendingIntent.getActivity(
                    this@AutoMediaBrowserService, 0,
                    Intent(this@AutoMediaBrowserService, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() { playerManager.resume() }
                override fun onPause() { playerManager.pause() }
                override fun onSkipToNext() { playerManager.next() }
                override fun onSkipToPrevious() { playerManager.previous() }
                override fun onSeekTo(pos: Long) { playerManager.seekTo(pos) }
                override fun onPlayFromMediaId(mediaId: String, extras: Bundle?) {
                    val track = loadTracks().firstOrNull { it.id == mediaId }
                    if (track != null) playerManager.play(track)
                }
            })
            isActive = true
        }
        sessionToken = mediaSession.sessionToken
    }

    override fun onGetRoot(
        clientPackageName: String,
        clientUid: Int,
        rootHints: Bundle?
    ): BrowserRoot = BrowserRoot(ROOT_ID, null)

    override fun onLoadChildren(
        parentId: String,
        result: Result<MutableList<MediaBrowserCompat.MediaItem>>
    ) {
        val tracks = runBlocking { loadTracks() }
        val items = mutableListOf<MediaBrowserCompat.MediaItem>()

        when (parentId) {
            ROOT_ID -> {
                items += categoryItem(CATEGORY_FEATURED, "Featured", "Handpicked for you")
                items += categoryItem(CATEGORY_CHARTS, "Charts", "Top tracks right now")
                items += categoryItem(CATEGORY_PLAYLISTS, "Playlists", "Your library")
            }
            CATEGORY_FEATURED -> {
                items += tracks.filter { it.genre != null }.take(20)
                    .map { playableItem(it) }
                if (items.isEmpty()) items += tracks.take(20).map { playableItem(it) }
            }
            CATEGORY_CHARTS -> {
                items += tracks.take(20).map { playableItem(it) }
            }
            CATEGORY_PLAYLISTS -> {
                items += tracks.filter { it.isDownloaded }.map { playableItem(it) }
                if (items.isEmpty()) items += tracks.take(10).map { playableItem(it) }
            }
        }
        result.sendResult(items)
    }

    override fun onDestroy() {
        mediaSession.isActive = false
        mediaSession.release()
        super.onDestroy()
    }

    private suspend fun loadTracks(): List<Track> {
        val featured = musicRepository.getFeaturedTracks().first()
        val charts = musicRepository.getCharts().first()
        return (featured + charts).distinctBy { it.id }
    }

    private fun categoryItem(id: String, title: String, subtitle: String): MediaBrowserCompat.MediaItem {
        val desc = MediaDescriptionCompat.Builder()
            .setMediaId(id)
            .setTitle(title)
            .setSubtitle(subtitle)
            .build()
        return MediaBrowserCompat.MediaItem(desc, MediaBrowserCompat.MediaItem.FLAG_BROWSABLE)
    }

    private fun playableItem(track: Track): MediaBrowserCompat.MediaItem {
        val desc = MediaDescriptionCompat.Builder()
            .setMediaId(track.id)
            .setTitle(track.title)
            .setSubtitle(track.artist)
            .setIconUri(track.coverUrl?.let { android.net.Uri.parse(it) })
            .build()
        return MediaBrowserCompat.MediaItem(desc, MediaBrowserCompat.MediaItem.FLAG_PLAYABLE)
    }

    companion object {
        const val ROOT_ID = "resso_root"
        const val CATEGORY_FEATURED = "category_featured"
        const val CATEGORY_CHARTS = "category_charts"
        const val CATEGORY_PLAYLISTS = "category_playlists"
    }
}
