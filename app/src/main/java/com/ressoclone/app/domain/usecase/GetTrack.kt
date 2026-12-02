package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.ressoclone.app.data.model.Track
import com.ressoclone.app.data.repository.MusicRepository
import kotlinx.coroutines.flow.Flow

class GetTrack @Inject constructor(private val repository: MusicRepository) {
    fun invoke(trackId: String): Flow<Track?> = repository.getTrack(trackId)
}
