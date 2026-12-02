package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.ressoclone.app.data.model.Track
import com.ressoclone.app.data.repository.MusicRepository
import kotlinx.coroutines.flow.Flow

class GetFeaturedTracks @Inject constructor(private val repository: MusicRepository) {
    fun invoke(): Flow<List<Track>> = repository.getFeaturedTracks()
}
