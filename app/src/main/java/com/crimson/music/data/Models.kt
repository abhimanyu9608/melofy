package com.crimson.music.data

import com.google.gson.annotations.SerializedName

// ---- Track ----
data class TrackResponse(val data: List<Track>?)
data class TrackDetailResponse(val data: Track?)

data class Track(
    val id: String,
    val title: String?,
    val duration: Int?,
    @SerializedName("play_count") val playCount: Int?,
    val artwork: Artwork?,
    val user: Artist?,
    val genre: String?,
    @SerializedName("release_date") val releaseDate: String?,
    val mood: String?,
    val description: String?
) {
    val artworkUrl: String? get() = artwork?.best
    val artistName: String get() = user?.name ?: "Unknown artist"
    val durationText: String
        get() {
            val d = duration ?: 0
            return "%d:%02d".format(d / 60, d % 60)
        }
}

data class Artwork(
    @SerializedName("150x150") val small: String?,
    @SerializedName("480x480") val medium: String?,
    @SerializedName("1000x1000") val large: String?
) {
    val best: String? get() = large ?: medium ?: small
}

// ---- Artist / User ----
data class UserDetailResponse(val data: Artist?)
data class UserSearchResponse(val data: List<Artist>?)

data class Artist(
    val id: String,
    val name: String?,
    val handle: String?,
    @SerializedName("follower_count") val followerCount: Int?,
    @SerializedName("track_count") val trackCount: Int?,
    @SerializedName("is_verified") val isVerified: Boolean?,
    @SerializedName("profile_picture") val profilePicture: Artwork?,
    @SerializedName("cover_photo") val coverPhoto: CoverPhoto?,
    val bio: String?
) {
    val avatarUrl: String? get() = profilePicture?.best
    val coverUrl: String? get() = coverPhoto?.best
}

data class CoverPhoto(
    @SerializedName("640x") val medium: String?,
    @SerializedName("2000x") val large: String?
) {
    val best: String? get() = large ?: medium
}

// ---- Playlist ----
data class PlaylistResponse(val data: List<Playlist>?)

data class Playlist(
    val id: String,
    @SerializedName("playlist_name") val name: String?,
    val description: String?,
    val artwork: Artwork?,
    @SerializedName("total_play_count") val totalPlayCount: Int?,
    @SerializedName("track_count") val trackCount: Int?,
    val user: Artist?,
    @SerializedName("is_album") val isAlbum: Boolean? = false
) {
    val artworkUrl: String? get() = artwork?.best
}

data class PlaylistSearchResponse(val data: List<Playlist>?)

// ---- Comments ----
data class CommentResponse(val data: List<Comment>?)

data class Comment(
    val id: String,
    val message: String?,
    val user: Artist?
)

// ---- Discovery node selection ----
data class DiscoveryResponse(val data: List<String>?)
