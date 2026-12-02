package com.ressoclone.app.ui.download

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ressoclone.app.data.local.TrackEntity
import com.ressoclone.app.data.repository.MusicRepository
import com.ressoclone.app.domain.usecase.IsTrackDownloaded
import com.ressoclone.app.domain.usecase.ToggleDownload
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val toggleDownload: ToggleDownload,
    private val isTrackDownloaded: IsTrackDownloaded
) : ViewModel() {

    private val _downloadedTracks = MutableStateFlow(emptyList<TrackEntity>())
    val downloadedTracks: StateFlow<List<TrackEntity>> = _downloadedTracks.asStateFlow()

    init {
        musicRepository.getDownloadedTracksFlow().collect { tracks ->
            _downloadedTracks.value = tracks
        }
    }

    fun toggle(trackId: String) {
        viewModelScope.launch {
            toggleDownload.invoke(trackId).collect { isDownloaded ->
                // Refresh list
            }
        }
    }

    fun isDownloaded(trackId: String): StateFlow<Boolean> {
        return isTrackDownloaded.invoke(trackId).stateIn(
            viewModelScope,
            start = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )
    }
}

data class TrackEntityUi(
    val id: String,
    val title: String,
    val artist: String,
    val coverUrl: String?,
    val durationMs: Long
)
