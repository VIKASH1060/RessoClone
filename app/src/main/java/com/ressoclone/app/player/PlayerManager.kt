package com.ressoclone.app.player

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.ressoclone.app.data.model.Track
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val handler = Handler(Looper.getMainLooper())

    val player: ExoPlayer by lazy {
        ExoPlayer.Builder(context).build().apply {
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _isPlaying.value = isPlaying
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_READY) {
                        _duration.value = duration.coerceAtLeast(0L)
                    }
                }
            })
        }
    }

    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack: StateFlow<Track?> = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _position = MutableStateFlow(0L)
    val position: StateFlow<Long> = _position.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration.asStateFlow()

    private val positionRunnable = object : Runnable {
        override fun run() {
            _position.value = player.currentPosition.coerceAtLeast(0L)
            val dur = player.duration
            if (dur > 0) _duration.value = dur
            handler.postDelayed(this, 500)
        }
    }

    init {
        handler.post(positionRunnable)
    }

    fun play(track: Track) {
        val url = track.audioUrl ?: return
        if (_currentTrack.value?.id != track.id) {
            player.setMediaItem(MediaItem.fromUri(url))
            player.prepare()
        }
        player.playWhenReady = true
        _currentTrack.value = track
        _duration.value = track.durationMs
    }

    fun pause() {
        player.playWhenReady = false
    }

    fun resume() {
        if (player.mediaItemCount > 0) player.playWhenReady = true
    }

    fun togglePlayback() {
        if (player.isPlaying) pause() else resume()
    }

    fun previous() {
        player.seekTo(0)
        _position.value = 0L
    }

    fun next() {
        // Single-track queue for now; seek to end to signal completion
        val dur = player.duration
        if (dur > 0) player.seekTo(dur)
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs)
        _position.value = positionMs
    }

    fun release() {
        handler.removeCallbacks(positionRunnable)
        player.release()
    }
}
