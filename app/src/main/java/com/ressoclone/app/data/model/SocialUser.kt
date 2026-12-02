package com.ressoclone.app.data.model


data class SocialUser(
    val id: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val bio: String? = null,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val isFollowed: Boolean = false
)
