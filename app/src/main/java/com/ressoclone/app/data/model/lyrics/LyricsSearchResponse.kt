package com.ressoclone.app.data.model.lyrics

data class LyricsSearchResponse(
    val response: LyricsSearchResponseData
)

data class LyricsSearchResponseData(
    val hits: List<LyricsHit>
)

data class LyricsHit(
    val result: LyricsSearchResult
)

data class LyricsSearchResult(
    val id: Int,
    val title: String,
    val url: String?,
    val primaryArtist: LyricsArtist,
    val songArtImageUrl: String?,
    val lyrics: String?
)

data class LyricsArtist(
    val id: Int,
    val name: String
)
