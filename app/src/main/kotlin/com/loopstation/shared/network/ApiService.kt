package com.loopstation.shared.network

import com.loopstation.shared.data.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface ApiService {
    // Authentication endpoints
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<AuthResponse>

    @POST("auth/logout")
    suspend fun logout(): ApiResponse<Void>

    @POST("auth/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): ApiResponse<Void>

    // User profile endpoints
    @GET("users/me")
    suspend fun getCurrentUser(): ApiResponse<UserResponse>

    @PUT("users/me")
    suspend fun updateProfile(@Body user: UserResponse): ApiResponse<UserResponse>

    @Multipart
    @POST("users/me/avatar")
    suspend fun uploadAvatar(@Part avatar: MultipartBody.Part): ApiResponse<UserResponse>

    // Playlist endpoints
    @POST("playlists")
    suspend fun createPlaylist(@Body request: PlaylistRequest): ApiResponse<PlaylistResponse>

    @GET("playlists")
    suspend fun getPlaylists(): ApiResponse<List<PlaylistResponse>>

    @GET("playlists/{id}")
    suspend fun getPlaylist(@Path("id") id: Long): ApiResponse<PlaylistResponse>

    @PUT("playlists/{id}")
    suspend fun updatePlaylist(
        @Path("id") id: Long,
        @Body request: PlaylistRequest
    ): ApiResponse<PlaylistResponse>

    @DELETE("playlists/{id}")
    suspend fun deletePlaylist(@Path("id") id: Long): ApiResponse<Void>

    // Playlist song management
    @POST("playlists/{id}/songs")
    suspend fun addSongToPlaylist(
        @Path("id") playlistId: Long,
        @Body request: AddSongToPlaylistRequest
    ): ApiResponse<PlaylistSongResponse>

    @DELETE("playlists/{id}/songs/{songId}")
    suspend fun removeSongFromPlaylist(
        @Path("id") playlistId: Long,
        @Path("songId") songId: Long
    ): ApiResponse<Void>

    // Loop state management
    @PUT("playlists/{id}/loop")
    suspend fun saveLoopState(
        @Path("id") playlistId: Long,
        @Body request: LoopStateRequest
    ): ApiResponse<Void>

    // Song library
    @GET("songs")
    suspend fun getSongs(): ApiResponse<List<SongResponse>>

    @GET("songs/{id}")
    suspend fun getSong(@Path("id") id: Long): ApiResponse<SongResponse>
}
