package com.ressoclone.app.data.model


data class Playlist(
    val id: String,
    val name: String,
    val coverUrl: String? = null,
    val trackIds: List<String> = emptyList(),
    val isCollaborative: Boolean = false,
    val isPrivate: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
