package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.ressoclone.app.data.model.Track
import com.ressoclone.app.data.repository.MusicRepository
import kotlinx.coroutines.flow.Flow

class SearchTracks @Inject constructor(private val repository: MusicRepository) {
    fun invoke(query: String): Flow<List<Track>> = repository.searchTracks(query)
}
