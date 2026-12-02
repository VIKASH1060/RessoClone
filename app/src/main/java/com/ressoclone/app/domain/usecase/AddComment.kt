package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.ressoclone.app.data.model.Comment
import com.ressoclone.app.data.repository.MusicRepository
import kotlinx.coroutines.flow.Flow

class AddComment @Inject constructor(private val repository: MusicRepository) {
    fun invoke(comment: Comment): Flow<Comment> = repository.addComment(comment)
}
