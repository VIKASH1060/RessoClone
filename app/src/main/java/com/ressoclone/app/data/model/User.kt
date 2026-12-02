package com.ressoclone.app.data.model


data class User(
    val id: String,
    val displayName: String,
    val email: String? = null,
    val avatarUrl: String? = null,
    val bio: String? = null,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val isPremium: Boolean = false,
    val isFollowing: Boolean = false,
    val blocked: Boolean = false
)
