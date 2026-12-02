package com.ressoclone.app.data.repository

import com.ressoclone.app.data.local.AppDatabase
import com.ressoclone.app.data.local.TrackDao
import com.ressoclone.app.data.local.TrackEntity
import com.ressoclone.app.data.model.Comment
import com.ressoclone.app.data.model.Podcast
import com.ressoclone.app.data.model.PodcastEpisode
import com.ressoclone.app.data.model.Playlist
import com.ressoclone.app.data.model.SocialUser
import com.ressoclone.app.data.model.Track
import com.ressoclone.app.data.model.User
import com.ressoclone.app.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val trackDao: TrackDao,
    private val appDatabase: AppDatabase
) : MusicRepository {

    private val sampleTracks = listOf(
        Track("1", "Blinding Lights", "The Weeknd", "After Hours", coverUrl = null,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            durationMs = 200000, genre = "Pop"),
        Track("2", "Levitating", "Dua Lipa", "Future Nostalgia", coverUrl = null,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            durationMs = 203000, genre = "Pop"),
        Track("3", "Stay", "The Kid LAROI, Justin Bieber", "F*ck Love 3: Over You",
            coverUrl = null, audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            durationMs = 141000, genre = "Pop"),
        Track("4", "Peaches", "Justin Bieber", "Justice", coverUrl = null,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            durationMs = 198000, genre = "R&B"),
        Track("5", "Good 4 U", "Olivia Rodrigo", "SOUR", coverUrl = null,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
            durationMs = 178000, genre = "Pop"),
        Track("6", "Save Your Tears", "The Weeknd", "After Hours", coverUrl = null,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
            durationMs = 215000, genre = "Pop"),
        Track("7", "Montero (Call Me By Your Name)", "Lil Nas X", "Montero", coverUrl = null,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
            durationMs = 137000, genre = "Pop"),
        Track("8", "Kiss Me More", "Doja Cat feat. SZA", "Planet Her", coverUrl = null,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
            durationMs = 207000, genre = "Pop")
    )

    override fun getFeaturedTracks(): Flow<List<Track>> = flow {
        emit(sampleTracks)
    }

    override fun getCharts(): Flow<List<Track>> = flow {
        emit(sampleTracks.take(3))
    }

    override fun getNewReleases(): Flow<List<Track>> = flow {
        emit(sampleTracks.take(3))
    }

    override fun searchTracks(query: String): Flow<List<Track>> = flow {
        val lower = query.lowercase()
        emit(sampleTracks.filter { it.title.lowercase().contains(lower) || it.artist.lowercase().contains(lower) })
    }

    override fun getTrack(trackId: String): Flow<Track?> = flow {
        emit(sampleTracks.find { it.id == trackId })
    }

    override fun getUserPlaylists(): Flow<List<Playlist>> = flow {
        emit(emptyList())
    }

    override fun createPlaylist(name: String): Flow<Playlist> = flow {
        emit(Playlist(id = java.util.UUID.randomUUID().toString(), name = name))
    }

    override fun addTrackToPlaylist(playlistId: String, trackId: String): Flow<Unit> = flow {
        emit(Unit)
    }

    override fun getCurrentUser(): Flow<User?> = flow {
        emit(User(id = "user_1", displayName = "You", isPremium = false))
    }

    override fun followUser(userId: String): Flow<Unit> = flow { emit(Unit) }
    override fun unfollowUser(userId: String): Flow<Unit> = flow { emit(Unit) }

    override fun getPodcasts(): Flow<List<Podcast>> = flow { emit(emptyList()) }
    override fun getPodcastEpisodes(podcastId: String): Flow<List<PodcastEpisode>> = flow { emit(emptyList()) }

    override fun toggleDownload(trackId: String): Flow<Boolean> = flow {
        val existing = withContext(Dispatchers.IO) { trackDao.getTrackById(trackId) }
        val newState = existing == null || !existing.isDownloaded
        if (newState) {
            val entity = TrackEntity(
                id = trackId,
                title = sampleTracks.find { it.id == trackId }?.title ?: "Unknown",
                artist = sampleTracks.find { it.id == trackId }?.artist ?: "Unknown",
                album = null,
                coverUrl = null,
                audioUrl = sampleTracks.find { it.id == trackId }?.audioUrl,
                durationMs = sampleTracks.find { it.id == trackId }?.durationMs ?: 0,
                isDownloaded = true,
                downloadedAt = System.currentTimeMillis()
            )
            withContext(Dispatchers.IO) { trackDao.insert(entity) }
        } else {
            withContext(Dispatchers.IO) { trackDao.markNotDownloaded(trackId) }
        }
        emit(newState)
    }

    override fun isDownloaded(trackId: String): Flow<Boolean> = flow {
        val entity = withContext(Dispatchers.IO) { trackDao.getTrackById(trackId) }
        emit(entity != null && entity.isDownloaded)
    }

    fun getDownloadedTracksFlow(): Flow<List<TrackEntity>> = trackDao.getDownloadedTracks()

    // Social / Comments
    override fun getComments(trackId: String): Flow<List<Comment>> = flow {
        emit(listOf(
            Comment("1", trackId, "user_1", "You", null, "Great track!", System.currentTimeMillis() - 3600000),
            Comment("2", trackId, "user_2", "MusicLover", null, "Love this song!", System.currentTimeMillis() - 7200000)
        ))
    }

    override fun addComment(comment: Comment): Flow<Comment> = flow {
        emit(comment)
    }

    override fun getSocialUsers(): Flow<List<SocialUser>> = flow {
        emit(listOf(
            SocialUser("user_2", "MusicLover", null, "Music enthusiast", 150, 80, false),
            SocialUser("user_3", "BeatMaster", null, "DJ & Producer", 320, 45, false),
            SocialUser("user_4", "SongBird", null, "Singer-songwriter", 500, 120, false)
        ))
    }
}
