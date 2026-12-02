package com.ressoclone.app.ui.collab


data class CollaborativePlaylist(
    val id: String,
    val name: String,
    val coverUrl: String? = null,
    val ownerId: String,
    val ownerName: String,
    val isPrivate: Boolean = false,
    val shareLink: String? = null,
    val linkExpiresAt: Long? = null,
    val collaboratorIds: List<String> = emptyList(),
    val trackIds: List<String> = emptyList()
)

data class ShareLink(
    val playlistId: String,
    val url: String,
    val expiresAt: Long,
    val qrCodeData: String
)
