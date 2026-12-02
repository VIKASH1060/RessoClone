package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.ressoclone.app.data.model.Podcast
import com.ressoclone.app.data.repository.MusicRepository
import kotlinx.coroutines.flow.Flow

class GetPodcasts @Inject constructor(private val repository: MusicRepository) {
    fun invoke(): Flow<List<Podcast>> = repository.getPodcasts()
}
