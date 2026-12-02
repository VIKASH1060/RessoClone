package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.ressoclone.app.data.model.SocialUser
import com.ressoclone.app.data.repository.MusicRepository
import kotlinx.coroutines.flow.Flow

class GetSocialUsers @Inject constructor(private val repository: MusicRepository) {
    fun invoke(): Flow<List<SocialUser>> = repository.getSocialUsers()
}
