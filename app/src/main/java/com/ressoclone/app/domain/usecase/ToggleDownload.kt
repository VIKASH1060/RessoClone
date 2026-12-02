package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.ressoclone.app.data.repository.MusicRepository
import kotlinx.coroutines.flow.Flow

class ToggleDownload @Inject constructor(private val repository: MusicRepository) {
    fun invoke(trackId: String): Flow<Boolean> = repository.toggleDownload(trackId)
}
