package com.ressoclone.app.data.repository

import com.ressoclone.app.data.model.Comment
import com.ressoclone.app.data.model.Podcast
import com.ressoclone.app.data.model.PodcastEpisode
import com.ressoclone.app.data.model.Playlist
import com.ressoclone.app.data.model.SocialUser
import com.ressoclone.app.data.model.Track
import com.ressoclone.app.data.model.User
import kotlinx.coroutines.flow.Flow

interface MusicRepository {
    // Tracks
    fun getFeaturedTracks(): Flow<List<Track>>
    fun getCharts(): Flow<List<Track>>
    fun getNewReleases(): Flow<List<Track>>
    fun searchTracks(query: String): Flow<List<Track>>
    fun getTrack(trackId: String): Flow<Track?>

    // Playlists
    fun getUserPlaylists(): Flow<List<Playlist>>
    fun createPlaylist(name: String): Flow<Playlist>
    fun addTrackToPlaylist(playlistId: String, trackId: String): Flow<Unit>

    // Users / Social
    fun getCurrentUser(): Flow<User?>
    fun followUser(userId: String): Flow<Unit>
    fun unfollowUser(userId: String): Flow<Unit>

    // Social / Comments
    fun getComments(trackId: String): Flow<List<Comment>>
    fun addComment(comment: Comment): Flow<Comment>
    fun getSocialUsers(): Flow<List<SocialUser>>

    // Podcasts
    fun getPodcasts(): Flow<List<Podcast>>
    fun getPodcastEpisodes(podcastId: String): Flow<List<PodcastEpisode>>

    // Downloads
    fun toggleDownload(trackId: String): Flow<Boolean>
    fun isDownloaded(trackId: String): Flow<Boolean>
    fun getDownloadedTracksFlow(): Flow<List<com.ressoclone.app.data.local.TrackEntity>>
}
