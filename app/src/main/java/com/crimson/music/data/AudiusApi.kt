package com.crimson.music.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface AudiusApi {

    @GET
    suspend fun getDiscoveryNodes(@Url url: String = "https://api.audius.co"): DiscoveryResponse

    // --- Tracks ---
    @GET("v1/tracks/trending")
    suspend fun trendingTracks(
        @Query("app_name") appName: String,
        @Query("genre") genre: String? = null,
        @Query("time") time: String = "week"
    ): TrackResponse

    @GET("v1/tracks/trending/underground")
    suspend fun undergroundTrending(
        @Query("app_name") appName: String
    ): TrackResponse

    @GET("v1/tracks/search")
    suspend fun searchTracks(
        @Query("query") query: String,
        @Query("app_name") appName: String
    ): TrackResponse

    @GET("v1/tracks/{id}/comments")
    suspend fun trackComments(
        @Path("id") id: String,
        @Query("app_name") appName: String,
        @Query("limit") limit: Int = 30
    ): CommentResponse

    // --- Playlists ---
    @GET("v1/playlists/trending")
    suspend fun trendingPlaylists(
        @Query("app_name") appName: String
    ): PlaylistResponse

    @GET("v1/playlists/{id}/tracks")
    suspend fun playlistTracks(
        @Path("id") id: String,
        @Query("app_name") appName: String
    ): TrackResponse

    // --- Playlists search ---
    @GET("v1/playlists/search")
    suspend fun searchPlaylists(
        @Query("query") query: String,
        @Query("app_name") appName: String
    ): PlaylistSearchResponse

    // --- Users ---
    @GET("v1/users/search")
    suspend fun searchUsers(
        @Query("query") query: String,
        @Query("app_name") appName: String
    ): UserSearchResponse

    @GET("v1/users/{id}")
    suspend fun getUser(
        @Path("id") id: String,
        @Query("app_name") appName: String
    ): UserDetailResponse

    @GET("v1/users/{id}/tracks")
    suspend fun artistTracks(
        @Path("id") id: String,
        @Query("app_name") appName: String
    ): TrackResponse
}
