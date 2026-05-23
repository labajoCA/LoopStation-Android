package com.loopstation.shared.data

import com.google.gson.annotations.SerializedName

// Response wrapper
data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val error: ErrorResponse?,
    val timestamp: String
)

data class ErrorResponse(
    val code: String,
    val message: String
)

// Auth models
data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val username: String,
    val password: String
)

data class ChangePasswordRequest(
    @SerializedName("oldPassword")
    val oldPassword: String,
    @SerializedName("newPassword")
    val newPassword: String
)

data class AuthResponse(
    val user: UserResponse,
    val token: String
)

data class UserResponse(
    val id: Long,
    val email: String,
    @SerializedName("username")
    val username: String? = null,
    @SerializedName("is_admin", alternate = ["isAdmin"])
    val isAdmin: Boolean = false,
    @SerializedName("avatar_url", alternate = ["avatarUrl"])
    val avatarUrl: String? = null,
    @SerializedName("created_at", alternate = ["createdAt"])
    val createdAt: String? = null
)

// Playlist models
data class PlaylistRequest(
    val name: String
)

data class PlaylistResponse(
    val id: Long,
    val userId: Long,
    val name: String,
    val createdAt: String,
    val songs: List<PlaylistSongResponse>? = null,
    @SerializedName("loop_enabled", alternate = ["loopEnabled"])
    val loopEnabled: Boolean = false
)

data class PlaylistSongResponse(
    @SerializedName("song_id", alternate = ["songId"])
    val songId: Long,
    val id: Long? = null,
    val title: String,
    val artist: String,
    val duration: Int,
    @SerializedName("audio_url", alternate = ["audioUrl"])
    val audioUrl: String? = null,
    @SerializedName("cover_image_url", alternate = ["coverImageUrl"])
    val coverImageUrl: String? = null
)

data class AddSongToPlaylistRequest(
    @SerializedName("songId")
    val songId: Long
)

data class LoopStateRequest(
    @SerializedName("loopEnabled")
    val loopEnabled: Boolean
)

// Song models
data class SongResponse(
    val id: Long,
    val title: String,
    val artist: String,
    val duration: Int,
    @SerializedName("audio_url", alternate = ["audioUrl"])
    val audioUrl: String? = null,
    @SerializedName("cover_image_url", alternate = ["coverImageUrl"])
    val coverImageUrl: String? = null
)

// UI Models
data class User(
    val id: Long,
    val email: String,
    val username: String? = null,
    val isAdmin: Boolean = false,
    val avatarUrl: String? = null,
    val createdAt: String? = null
)

data class Playlist(
    val id: Long,
    val name: String,
    val songs: List<Song> = emptyList(),
    val loopEnabled: Boolean = false,
    val isPlaying: Boolean = false
)

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val duration: Int,
    val audioUrl: String? = null,
    val coverImageUrl: String? = null
)
