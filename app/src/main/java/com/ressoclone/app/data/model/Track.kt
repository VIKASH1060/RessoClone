package com.ressoclone.app.data.model


data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String? = null,
    val coverUrl: String? = null,
    val audioUrl: String? = null,
    val durationMs: Long = 0,
    val isDownloaded: Boolean = false,
    val isExplicit: Boolean = false,
    val genre: String? = null
)
