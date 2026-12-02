package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.ressoclone.app.data.repository.MusicRepository
import kotlinx.coroutines.flow.Flow

class FollowUser @Inject constructor(private val repository: MusicRepository) {
    fun invoke(userId: String): Flow<Unit> = repository.followUser(userId)
}
