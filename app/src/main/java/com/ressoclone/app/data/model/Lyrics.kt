package com.ressoclone.app.data.model


data class Lyrics(
    val trackId: String,
    val title: String,
    val artist: String,
    val lyricsText: String? = null,
    val syncedLyrics: List<SyncedLine>? = null,
    val source: String? = null,
    val isAvailable: Boolean = false
)

data class SyncedLine(
    val timeMs: Long,
    val text: String
)
