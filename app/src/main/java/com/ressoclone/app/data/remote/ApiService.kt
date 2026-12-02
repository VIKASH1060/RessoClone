package com.ressoclone.app.data.remote

import com.ressoclone.app.data.model.Track
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import kotlinx.coroutines.flow.Flow

interface ApiService {

    @GET("tracks/featured")
    suspend fun getFeaturedTracks(): List<Track>

    @GET("tracks/charts")
    suspend fun getCharts(): List<Track>

    @GET("tracks/new-releases")
    suspend fun getNewReleases(): List<Track>

    @GET("tracks/search")
    suspend fun searchTracks(@Query("q") query: String): List<Track>

    @GET("tracks/{id}")
    suspend fun getTrack(@Path("id") id: String): Track?

    @GET("playlists")
    suspend fun getUserPlaylists(): List<com.ressoclone.app.data.model.Playlist>

    @POST("playlists")
    suspend fun createPlaylist(@Body playlist: com.ressoclone.app.data.model.Playlist): com.ressoclone.app.data.model.Playlist

    @GET("podcasts")
    suspend fun getPodcasts(): List<com.ressoclone.app.data.model.Podcast>

    @GET("podcasts/{id}/episodes")
    suspend fun getPodcastEpisodes(@Path("id") id: String): List<com.ressoclone.app.data.model.PodcastEpisode>
}
