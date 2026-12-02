package com.ressoclone.app.data.repository

import com.ressoclone.app.data.model.Lyrics
import kotlinx.coroutines.flow.Flow

interface LyricsRepository {
    fun searchLyrics(artist: String, title: String): Flow<Lyrics?>
}
