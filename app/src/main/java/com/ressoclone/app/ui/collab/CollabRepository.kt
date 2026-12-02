package com.ressoclone.app.ui.collab

import kotlinx.coroutines.flow.Flow

interface CollabRepository {
    fun getCollaborativePlaylists(): Flow<List<CollaborativePlaylist>>
    fun createCollaborativePlaylist(name: String, isPrivate: Boolean): Flow<CollaborativePlaylist>
    fun generateShareLink(playlistId: String): Flow<ShareLink>
    fun joinPlaylist(shareLink: String): Flow<CollaborativePlaylist>
    fun togglePrivacy(playlistId: String, isPrivate: Boolean): Flow<Unit>
}
