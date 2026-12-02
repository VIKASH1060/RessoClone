package com.ressoclone.app.data.model


data class Podcast(
    val id: String,
    val title: String,
    val description: String? = null,
    val coverUrl: String? = null,
    val publisher: String? = null,
    val genre: String? = null,
    val totalEpisodes: Int = 0
)

data class PodcastEpisode(
    val id: String,
    val podcastId: String,
    val title: String,
    val description: String? = null,
    val audioUrl: String? = null,
    val durationMs: Long = 0,
    val coverUrl: String? = null,
    val publishedAt: Long = 0,
    val isDownloaded: Boolean = false
)
