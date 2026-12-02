package com.ressoclone.app.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ressoclone.app.data.model.Lyrics
import com.ressoclone.app.data.model.Track
import com.ressoclone.app.domain.usecase.GetLyrics
import com.ressoclone.app.domain.usecase.GetTrack
import com.ressoclone.app.player.PlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    val playerManager: PlayerManager,
    private val getTrack: GetTrack,
    private val getLyrics: GetLyrics
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                playerManager.currentTrack,
                playerManager.isPlaying,
                playerManager.position,
                playerManager.duration
            ) { track, isPlaying, position, duration ->
                _uiState.value.copy(
                    track = track,
                    isPlaying = isPlaying,
                    positionMs = position,
                    durationMs = duration
                )
            }.collect { state ->
                _uiState.value = state
            }
        }

        viewModelScope.launch {
            playerManager.currentTrack.collectLatest { track ->
                if (track != null) {
                    getTrack.invoke(track.id).collectLatest { fullTrack ->
                        if (fullTrack != null) {
                            _uiState.value = _uiState.value.copy(track = fullTrack)
                        }
                    }
                }
            }
        }
    }

    fun loadTrack(trackId: String) {
        if (trackId.isBlank()) return
        viewModelScope.launch {
            getTrack.invoke(trackId).collectLatest { track ->
                if (track != null) {
                    _uiState.value = _uiState.value.copy(track = track)
                    if (playerManager.currentTrack.value?.id != track.id) {
                        playerManager.play(track)
                    }
                }
            }
        }
    }

    fun togglePlayback() = playerManager.togglePlayback()
    fun next() = playerManager.next()
    fun previous() = playerManager.previous()
    fun seekTo(positionMs: Long) = playerManager.seekTo(positionMs)

    fun fetchLyrics() {
        val track = _uiState.value.track ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(lyricsLoading = true)
            getLyrics.invoke(track.artist, track.title).collectLatest { lyrics ->
                _uiState.value = _uiState.value.copy(lyrics = lyrics, lyricsLoading = false)
            }
        }
    }

    fun toggleLyrics() {
        val show = !_uiState.value.showLyrics
        _uiState.value = _uiState.value.copy(showLyrics = show)
        if (show && _uiState.value.lyrics == null) fetchLyrics()
    }
}

data class PlayerUiState(
    val track: Track? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val lyrics: Lyrics? = null,
    val lyricsLoading: Boolean = false,
    val showLyrics: Boolean = false
)
