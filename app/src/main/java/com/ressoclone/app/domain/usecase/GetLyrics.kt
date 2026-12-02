package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.ressoclone.app.data.model.Lyrics
import com.ressoclone.app.data.repository.LyricsRepository
import kotlinx.coroutines.flow.Flow

class GetLyrics @Inject constructor(private val repository: LyricsRepository) {
    fun invoke(artist: String, title: String): Flow<Lyrics?> = repository.searchLyrics(artist, title)
}
