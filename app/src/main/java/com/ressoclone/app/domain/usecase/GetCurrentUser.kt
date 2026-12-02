package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.ressoclone.app.data.model.User
import com.ressoclone.app.data.repository.MusicRepository
import kotlinx.coroutines.flow.Flow

class GetCurrentUser @Inject constructor(private val repository: MusicRepository) {
    fun invoke(): Flow<User?> = repository.getCurrentUser()
}
