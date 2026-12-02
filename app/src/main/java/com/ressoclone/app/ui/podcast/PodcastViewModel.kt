package com.ressoclone.app.ui.podcast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ressoclone.app.data.model.Podcast
import com.ressoclone.app.data.model.PodcastEpisode
import com.ressoclone.app.data.model.Track
import com.ressoclone.app.player.PlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Full podcasts (feature 9): shows, genres, charts, continue listening,
 * episode lists, downloads and playback.
 */
@HiltViewModel
class PodcastViewModel @Inject constructor(
    private val podcastRepository: PodcastRepository,
    private val playerManager: PlayerManager
) : ViewModel() {

    private val _podcasts = MutableStateFlow(emptyList<Podcast>())
    val podcasts: StateFlow<List<Podcast>> = _podcasts.asStateFlow()

    private val _charts = MutableStateFlow(emptyList<Podcast>())
    val charts: StateFlow<List<Podcast>> = _charts.asStateFlow()

    private val _genres = MutableStateFlow(emptyList<PodcastGenre>())
    val genres: StateFlow<List<PodcastGenre>> = _genres.asStateFlow()

    private val _continueListening = MutableStateFlow(emptyList<PodcastEpisode>())
    val continueListening: StateFlow<List<PodcastEpisode>> = _continueListening.asStateFlow()

    private val _downloads = MutableStateFlow(emptyList<PodcastEpisode>())
    val downloads: StateFlow<List<PodcastEpisode>> = _downloads.asStateFlow()

    private val _episodes = MutableStateFlow(emptyList<PodcastEpisode>())
    val episodes: StateFlow<List<PodcastEpisode>> = _episodes.asStateFlow()

    private val _selectedShow = MutableStateFlow<Podcast?>(null)
    val selectedShow: StateFlow<Podcast?> = _selectedShow.asStateFlow()

    init {
        viewModelScope.launch {
            podcastRepository.getPodcasts().first().let { _podcasts.value = it }
        }
        viewModelScope.launch {
            podcastRepository.getCharts().first().let { _charts.value = it }
        }
        viewModelScope.launch {
            podcastRepository.getGenres().first().let { _genres.value = it }
        }
        viewModelScope.launch {
            podcastRepository.getContinueListening().first().let { _continueListening.value = it }
        }
        viewModelScope.launch {
            podcastRepository.getDownloads().first().let { _downloads.value = it }
        }
    }

    fun loadEpisodes(podcastId: String) {
        viewModelScope.launch {
            _selectedShow.value = _podcasts.value.find { it.id == podcastId }
            podcastRepository.getEpisodes(podcastId).first().let { _episodes.value = it }
        }
    }

    fun playEpisode(episode: PodcastEpisode) {
        val track = Track(
            id = episode.id,
            title = episode.title,
            artist = _selectedShow.value?.publisher ?: "Podcast",
            album = _selectedShow.value?.title,
            coverUrl = episode.coverUrl ?: _selectedShow.value?.coverUrl,
            audioUrl = episode.audioUrl,
            durationMs = episode.durationMs
        )
        playerManager.play(track)
    }

    fun toggleDownload(episode: PodcastEpisode) {
        viewModelScope.launch {
            podcastRepository.toggleEpisodeDownload(episode.id).first()
            podcastRepository.getDownloads().first().let { _downloads.value = it }
        }
    }
}
