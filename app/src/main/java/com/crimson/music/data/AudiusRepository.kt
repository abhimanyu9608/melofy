package com.crimson.music.data

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object AudiusRepository {

    const val APP_NAME = "Melofy"

    private val fallbackHosts = listOf(
        "https://discoveryprovider.audius.co/",
        "https://audius-discovery-1.cultur3stake.com/",
        "https://discovery-au-02.audius.openplayer.org/"
    )

    @Volatile private var host: String? = null

    private val client: OkHttpClient by lazy {
        val log = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        OkHttpClient.Builder()
            .addInterceptor(log)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private fun retrofit(baseUrl: String): AudiusApi =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AudiusApi::class.java)

    private suspend fun ensureHost(): String {
        host?.let { return it }
        val resolved = try {
            retrofit("https://api.audius.co/").getDiscoveryNodes().data?.firstOrNull()
        } catch (e: Exception) { null }
        val chosen = (resolved ?: fallbackHosts.first()).let {
            if (it.endsWith("/")) it else "$it/"
        }
        host = chosen
        return chosen
    }

    private suspend fun api(): AudiusApi = retrofit(ensureHost())

    // Tracks
    suspend fun trending(genre: String? = null, time: String = "week"): List<Track> =
        api().trendingTracks(APP_NAME, genre, time).data.orEmpty()

    suspend fun underground(): List<Track> =
        api().undergroundTrending(APP_NAME).data.orEmpty()

    suspend fun search(query: String): List<Track> =
        api().searchTracks(query, APP_NAME).data.orEmpty()

    suspend fun trackComments(trackId: String): List<Comment> =
        api().trackComments(trackId, APP_NAME).data.orEmpty()

    // Playlists
    suspend fun trendingPlaylists(): List<Playlist> =
        api().trendingPlaylists(APP_NAME).data.orEmpty()

    suspend fun playlistTracks(id: String): List<Track> =
        api().playlistTracks(id, APP_NAME).data.orEmpty()

    // Playlists search / albums
    suspend fun searchPlaylists(query: String): List<Playlist> =
        api().searchPlaylists(query, APP_NAME).data.orEmpty()

    // Users
    suspend fun searchUsers(query: String): List<Artist> =
        api().searchUsers(query, APP_NAME).data.orEmpty()

    suspend fun getUser(id: String): Artist? =
        api().getUser(id, APP_NAME).data

    suspend fun artistTracks(id: String): List<Track> =
        api().artistTracks(id, APP_NAME).data.orEmpty()

    // Stream URL
    suspend fun streamUrl(trackId: String): String =
        "${ensureHost()}v1/tracks/$trackId/stream?app_name=$APP_NAME"
}
