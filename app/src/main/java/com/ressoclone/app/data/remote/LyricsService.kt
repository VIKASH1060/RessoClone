package com.ressoclone.app.data.remote

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.ressoclone.app.data.model.Lyrics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LyricsService @Inject constructor(
    private val client: OkHttpClient
) {

    private val gson = Gson()

    suspend fun searchLyrics(artist: String, title: String): Lyrics? {
        return withContext(Dispatchers.IO) {
            try {
                val query = "$artist $title".replace(" ", "%20")
                val url = "$GENIUS_BASE_URL/search?q=$query"
                val request = Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer $GENIUS_ACCESS_TOKEN")
                    .addHeader("User-Agent", "RessoClone/1.0")
                    .build()

                client.newCall(request).execute().use { response ->
                    val body = response.body?.string() ?: return@withContext null
                    val json = gson.fromJson(body, JsonObject::class.java)
                    val hits = json.getAsJsonObject("response")?.getAsJsonArray("hits")
                        ?: return@withContext null
                    if (hits.size() == 0) return@withContext null

                    val firstHit = hits.get(0).asJsonObject
                    val result = firstHit.getAsJsonObject("result")
                    val songTitle = result.get("title")?.asString ?: title
                    val songArtist = result.getAsJsonObject("primary_artist")
                        ?.get("name")?.asString ?: artist
                    val songId = result.get("id")?.asInt?.toString() ?: ""

                    Lyrics(
                        trackId = songId,
                        title = songTitle,
                        artist = songArtist,
                        lyricsText = null, // Genius REST API does not return full lyrics
                        source = "Genius",
                        isAvailable = true
                    )
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    companion object {
        private const val GENIUS_BASE_URL = "https://api.genius.com/"
        // TODO: Replace with your actual Genius API access token
        private const val GENIUS_ACCESS_TOKEN = "YOUR_GENIUS_API_ACCESS_TOKEN"

        fun createClient(): OkHttpClient {
            val logging = HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)
            return OkHttpClient.Builder()
                .addInterceptor(logging)
                .build()
        }
    }
}
