package com.ressoclone.app.data.lyrics

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface LyricsApiService {

    // Genius API search endpoint
    @GET("search")
    suspend fun searchSong(
        @Query("q") query: String
    ): GeniusSearchResponse

    // Genius API song details
    @GET("songs/{id}")
    suspend fun getSong(@Path("id") songId: Int): GeniusSongResponse
}

data class GeniusSearchResponse(
    val response: GeniusSearchResponseData
)

data class GeniusSearchResponseData(
    val hits: List<GeniusHit>
)

data class GeniusHit(
    val result: GeniusSong
)

data class GeniusSong(
    val id: Int,
    val title: String,
    val fullTitle: String?,
    val url: String?,
    val primaryArtist: GeniusArtist?,
    val songArtImageUrl: String?,
    val lyrics: String? // Available via the song details endpoint or web scraping
)

data class GeniusArtist(
    val id: Int,
    val name: String
)

data class GeniusSongResponse(
    val response: GeniusSongResponseData
)

data class GeniusSongResponseData(
    val song: GeniusSongDetails
)

data class GeniusSongDetails(
    val id: Int,
    val title: String,
    val url: String?,
    val lyrics: String? // Genius doesn't provide lyrics via API directly; this is a placeholder
)
