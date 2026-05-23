package com.loopstation.features.playlists.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.loopstation.shared.data.*
import com.loopstation.shared.network.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class PlaylistUIState {
    data object Idle : PlaylistUIState()
    data object Loading : PlaylistUIState()
    data class PlaylistsLoaded(val playlists: List<Playlist>) : PlaylistUIState()
    data class PlaylistDetail(val playlist: Playlist) : PlaylistUIState()
    data class Success(val message: String) : PlaylistUIState()
    data class Error(val message: String) : PlaylistUIState()
}

class PlaylistPresenter(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _uiState = MutableStateFlow<PlaylistUIState>(PlaylistUIState.Idle)
    val uiState: StateFlow<PlaylistUIState> = _uiState

    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists: StateFlow<List<Playlist>> = _playlists

    private val _filteredPlaylists = MutableStateFlow<List<Playlist>>(emptyList())
    val filteredPlaylists: StateFlow<List<Playlist>> = _filteredPlaylists

    private val BASE_URL = "https://loopstation-backend.onrender.com"

    fun loadPlaylists() {
        viewModelScope.launch {
            _uiState.value = PlaylistUIState.Loading
            try {
                val response = apiService.getPlaylists()
                if (response.success && response.data != null) {
                    val playlists = response.data.map { apiPlaylist ->
                        Playlist(
                            id = apiPlaylist.id,
                            name = apiPlaylist.name,
                            songs = apiPlaylist.songs?.map { apiSong ->
                                Song(
                                    id = apiSong.songId,
                                    title = apiSong.title,
                                    artist = apiSong.artist,
                                    duration = apiSong.duration,
                                    audioUrl = normalizeUrl(apiSong.audioUrl),
                                    coverImageUrl = normalizeUrl(apiSong.coverImageUrl)
                                )
                            } ?: emptyList(),
                            loopEnabled = apiPlaylist.loopEnabled
                        )
                    }
                    _playlists.value = playlists
                    _filteredPlaylists.value = playlists
                    _uiState.value = PlaylistUIState.PlaylistsLoaded(playlists)
                } else {
                    _uiState.value = PlaylistUIState.Error(response.error?.message ?: "Failed to load playlists")
                }
            } catch (e: Exception) {
                _uiState.value = PlaylistUIState.Error(e.message ?: "Connection error")
            }
        }
    }

    fun getPlaylistDetail(id: Long) {
        viewModelScope.launch {
            _uiState.value = PlaylistUIState.Loading
            try {
                val response = apiService.getPlaylist(id)
                if (response.success && response.data != null) {
                    val playlist = Playlist(
                        id = response.data.id,
                        name = response.data.name,
                        songs = response.data.songs?.map { apiSong ->
                            Song(
                                id = apiSong.songId,
                                title = apiSong.title,
                                artist = apiSong.artist,
                                duration = apiSong.duration,
                                audioUrl = normalizeUrl(apiSong.audioUrl),
                                coverImageUrl = normalizeUrl(apiSong.coverImageUrl)
                            )
                        } ?: emptyList(),
                        loopEnabled = response.data.loopEnabled
                    )
                    _uiState.value = PlaylistUIState.PlaylistDetail(playlist)
                } else {
                    _uiState.value = PlaylistUIState.Error(response.error?.message ?: "Failed to load playlist")
                }
            } catch (e: Exception) {
                _uiState.value = PlaylistUIState.Error(e.message ?: "Connection error")
            }
        }
    }

    private fun normalizeUrl(url: String?): String? {
        if (url == null) return null
        return if (url.startsWith("http")) url else "$BASE_URL${if (url.startsWith("/")) "" else "/"}$url"
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            _uiState.value = PlaylistUIState.Loading
            try {
                val request = PlaylistRequest(name)
                val response = apiService.createPlaylist(request)
                if (response.success) {
                    loadPlaylists()
                    _uiState.value = PlaylistUIState.Success("Playlist created!")
                }
            } catch (e: Exception) {
                _uiState.value = PlaylistUIState.Error("Failed to create playlist")
            }
        }
    }

    fun deletePlaylist(id: Long) {
        viewModelScope.launch {
            try {
                apiService.deletePlaylist(id)
                loadPlaylists()
            } catch (e: Exception) {
                _uiState.value = PlaylistUIState.Error("Failed to delete playlist")
            }
        }
    }

    /**
     * Adds a song to a specific playlist.
     */
    fun addSongToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch {
            try {
                val request = AddSongToPlaylistRequest(songId)
                val response = apiService.addSongToPlaylist(playlistId, request)
                if (response.success) {
                    _uiState.value = PlaylistUIState.Success("Song added to playlist!")
                    loadPlaylists() // Refresh playlists to reflect changes
                } else {
                    _uiState.value = PlaylistUIState.Error(response.error?.message ?: "Failed to add song")
                }
            } catch (e: Exception) {
                _uiState.value = PlaylistUIState.Error("Failed to add song to playlist")
            }
        }
    }

    fun toggleLoopState(playlistId: Long, enabled: Boolean) {
        viewModelScope.launch {
            try {
                val request = LoopStateRequest(enabled)
                apiService.saveLoopState(playlistId, request)
                getPlaylistDetail(playlistId) // Refresh detail
            } catch (e: Exception) {
                _uiState.value = PlaylistUIState.Error("Failed to update loop state")
            }
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch {
            try {
                apiService.removeSongFromPlaylist(playlistId, songId)
                getPlaylistDetail(playlistId)
            } catch (e: Exception) {
                _uiState.value = PlaylistUIState.Error("Failed to remove song")
            }
        }
    }

    fun clearUIState() {
        _uiState.value = PlaylistUIState.Idle
    }
}
