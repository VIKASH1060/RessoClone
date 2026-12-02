package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.ressoclone.app.data.model.Playlist
import com.ressoclone.app.data.repository.MusicRepository
import kotlinx.coroutines.flow.Flow

class GetUserPlaylists @Inject constructor(private val repository: MusicRepository) {
    fun invoke(): Flow<List<Playlist>> = repository.getUserPlaylists()
}
