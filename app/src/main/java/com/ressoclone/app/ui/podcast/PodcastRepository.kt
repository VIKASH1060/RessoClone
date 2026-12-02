package com.ressoclone.app.ui.podcast

import com.ressoclone.app.data.model.Podcast
import com.ressoclone.app.data.model.PodcastEpisode
import kotlinx.coroutines.flow.Flow

interface PodcastRepository {
    fun getPodcasts(): Flow<List<Podcast>>
    fun getGenres(): Flow<List<PodcastGenre>>
    fun getCharts(): Flow<List<Podcast>>
    fun getEpisodes(podcastId: String): Flow<List<PodcastEpisode>>
    fun getContinueListening(): Flow<List<PodcastEpisode>>
    fun getMyShows(): Flow<List<Podcast>>
    fun getDownloads(): Flow<List<PodcastEpisode>>
    fun toggleEpisodeDownload(episodeId: String): Flow<Boolean>
}
