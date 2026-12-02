package com.ressoclone.app.data.repository

import com.ressoclone.app.data.model.Lyrics
import com.ressoclone.app.data.remote.LyricsService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlinx.coroutines.flow.awaitClose

class LyricsRepositoryImpl @Inject constructor(
    private val lyricsService: LyricsService
) : LyricsRepository {

    override fun searchLyrics(artist: String, title: String): Flow<Lyrics?> = callbackFlow {
        try {
            val lyrics = withContext(Dispatchers.IO) {
                lyricsService.searchLyrics(artist, title)
            }
            trySend(lyrics)
        } catch (e: Exception) {
            trySend(null)
        }
        awaitClose {}
    }
}
