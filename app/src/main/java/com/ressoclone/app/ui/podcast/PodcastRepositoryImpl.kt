package com.ressoclone.app.ui.podcast

import com.ressoclone.app.data.model.Podcast
import com.ressoclone.app.data.model.PodcastEpisode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.awaitClose

class PodcastRepositoryImpl : PodcastRepository {

    private val podcasts = listOf(
        Podcast("p1", "The Daily News", "Daily news analysis", "https://picsum.photos/seed/p1/200", "News Network", "News", 150),
        Podcast("p2", "Tech Talk", "Latest technology trends", "https://picsum.photos/seed/p2/200", "Tech Hub", "Technology", 89),
        Podcast("p3", "Music Stories", "Behind the music", "https://picsum.photos/seed/p3/200", "Music Lab", "Music", 200),
        Podcast("p4", "True Crime Files", "Unsolved mysteries", "https://picsum.photos/seed/p4/200", "Mystery Media", "Comedy", 64),
        Podcast("p5", "Sports Center Daily", "Scores and highlights", "https://picsum.photos/seed/p5/200", "Sports Net", "Sports", 320)
    )

    private fun episodesFor(podcastId: String): List<PodcastEpisode> = listOf(
        PodcastEpisode(
            id = "${podcastId}_e1", podcastId = podcastId,
            title = "Episode 1: Introduction", description = "First episode description",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            durationMs = 1800000, publishedAt = System.currentTimeMillis() - 86400000
        ),
        PodcastEpisode(
            id = "${podcastId}_e2", podcastId = podcastId,
            title = "Episode 2: Deep Dive", description = "Second episode description",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
            durationMs = 2100000, publishedAt = System.currentTimeMillis() - 172800000
        ),
        PodcastEpisode(
            id = "${podcastId}_e3", podcastId = podcastId,
            title = "Episode 3: Listener Questions", description = "Answering your questions",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
            durationMs = 1500000, publishedAt = System.currentTimeMillis() - 259200000
        )
    )

    override fun getPodcasts(): Flow<List<Podcast>> = callbackFlow {
        trySend(podcasts)
        awaitClose {}
    }

    override fun getGenres(): Flow<List<PodcastGenre>> = callbackFlow {
        trySend(
            listOf(
                PodcastGenre("g1", "News", null, 45),
                PodcastGenre("g2", "Technology", null, 32),
                PodcastGenre("g3", "Music", null, 67),
                PodcastGenre("g4", "Comedy", null, 28),
                PodcastGenre("g5", "Sports", null, 41),
                PodcastGenre("g6", "True Crime", null, 19),
                PodcastGenre("g7", "Business", null, 36)
            )
        )
        awaitClose {}
    }

    override fun getCharts(): Flow<List<Podcast>> = callbackFlow {
        trySend(podcasts.sortedByDescending { it.totalEpisodes })
        awaitClose {}
    }

    override fun getEpisodes(podcastId: String): Flow<List<PodcastEpisode>> = callbackFlow {
        trySend(episodesFor(podcastId))
        awaitClose {}
    }

    override fun getContinueListening(): Flow<List<PodcastEpisode>> = callbackFlow {
        trySend(
            listOf(
                PodcastEpisode(
                    id = "p1_e3", podcastId = "p1",
                    title = "Episode 3: Analysis", description = "Continuing from where you left off",
                    audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
                    durationMs = 1500000, publishedAt = System.currentTimeMillis() - 43200000
                )
            )
        )
        awaitClose {}
    }

    override fun getMyShows(): Flow<List<Podcast>> = callbackFlow {
        trySend(podcasts.take(2))
        awaitClose {}
    }

    override fun getDownloads(): Flow<List<PodcastEpisode>> = callbackFlow {
        trySend(
            listOf(
                PodcastEpisode(
                    id = "p2_e1_dl", podcastId = "p2",
                    title = "Episode 1: Introduction", description = "Downloaded",
                    audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
                    durationMs = 1800000, publishedAt = System.currentTimeMillis() - 86400000,
                    isDownloaded = true
                )
            )
        )
        awaitClose {}
    }

    override fun toggleEpisodeDownload(episodeId: String): Flow<Boolean> = callbackFlow {
        trySend(true)
        awaitClose {}
    }
}
