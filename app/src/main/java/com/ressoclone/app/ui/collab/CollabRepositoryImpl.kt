package com.ressoclone.app.ui.collab

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.awaitClose

class CollabRepositoryImpl : CollabRepository {

    override fun getCollaborativePlaylists(): Flow<List<CollaborativePlaylist>> = callbackFlow {
        trySend(listOf(
            CollaborativePlaylist(
                id = "pl_1",
                name = "Summer Vibes",
                ownerId = "user_1",
                ownerName = "You",
                isPrivate = false,
                shareLink = "https://ressoclone.app/collab/summer_vibes",
                linkExpiresAt = System.currentTimeMillis() + 604800000,
                collaboratorIds = listOf("user_1", "user_2", "user_3"),
                trackIds = listOf("1", "2", "3")
            ),
            CollaborativePlaylist(
                id = "pl_2",
                name = "Workout Mix",
                ownerId = "user_2",
                ownerName = "MusicLover",
                isPrivate = true,
                collaboratorIds = listOf("user_1", "user_2"),
                trackIds = listOf("4", "5")
            )
        ))
        awaitClose {}
    }

    override fun createCollaborativePlaylist(name: String, isPrivate: Boolean): Flow<CollaborativePlaylist> = callbackFlow {
        trySend(CollaborativePlaylist(
            id = "pl_" + System.currentTimeMillis(),
            name = name,
            ownerId = "user_1",
            ownerName = "You",
            isPrivate = isPrivate,
            collaboratorIds = listOf("user_1")
        ))
        awaitClose {}
    }

    override fun generateShareLink(playlistId: String): Flow<ShareLink> = callbackFlow {
        trySend(ShareLink(
            playlistId = playlistId,
            url = "https://ressoclone.app/collab/$playlistId",
            expiresAt = System.currentTimeMillis() + 604800000,
            qrCodeData = "ressoclone://collab/$playlistId"
        ))
        awaitClose {}
    }

    override fun joinPlaylist(shareLink: String): Flow<CollaborativePlaylist> = callbackFlow {
        trySend(CollaborativePlaylist(
            id = "pl_joined",
            name = "Shared Playlist",
            ownerId = "other_user",
            ownerName = "Friend",
            isPrivate = false,
            collaboratorIds = listOf("user_1", "other_user"),
            trackIds = emptyList()
        ))
        awaitClose {}
    }

    override fun togglePrivacy(playlistId: String, isPrivate: Boolean): Flow<Unit> = callbackFlow {
        trySend(Unit)
        awaitClose {}
    }
}
