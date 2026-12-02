package com.ressoclone.app.data.model


data class Comment(
    val id: String,
    val trackId: String,
    val userId: String,
    val userName: String,
    val userAvatar: String?,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val isLiked: Boolean = false
)
