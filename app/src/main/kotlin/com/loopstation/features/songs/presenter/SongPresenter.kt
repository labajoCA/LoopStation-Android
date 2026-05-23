package com.loopstation.features.songs.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.loopstation.shared.data.*
import com.loopstation.shared.network.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class SongUIState {
    object Idle : SongUIState()
    object Loading : SongUIState()
    data class SongsLoaded(val songs: List<Song>) : SongUIState()
    data class Success(val message: String) : SongUIState()
    data class Error(val message: String) : SongUIState()
}

class SongPresenter(
    private val apiService: ApiService
) : ViewModel() {
    private val _uiState = MutableStateFlow<SongUIState>(SongUIState.Idle)
    val uiState: StateFlow<SongUIState> = _uiState

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _filteredSongs = MutableStateFlow<List<Song>>(emptyList())
    val filteredSongs: StateFlow<List<Song>> = _filteredSongs

    private val BASE_URL = "https://loopstation-backend.onrender.com"

    fun loadSongs() {
        viewModelScope.launch {
            _uiState.value = SongUIState.Loading
            try {
                val response = apiService.getSongs()
                if (response.success && response.data != null) {
                    val songs = response.data.map { apiSong ->
                        Song(
                            id = apiSong.id,
                            title = apiSong.title,
                            artist = apiSong.artist,
                            duration = apiSong.duration,
                            audioUrl = normalizeUrl(apiSong.audioUrl),
                            coverImageUrl = normalizeUrl(apiSong.coverImageUrl)
                        )
                    }
                    _songs.value = songs
                    _filteredSongs.value = songs
                    _uiState.value = SongUIState.SongsLoaded(songs)
                } else {
                    _uiState.value = SongUIState.Error(response.error?.message ?: "No songs found in database")
                }
            } catch (e: Exception) {
                val errorMsg = if (e.message?.contains("timeout", true) == true) {
                    "Server is taking too long to respond. It might be waking up."
                } else {
                    e.message ?: "Connection error"
                }
                _uiState.value = SongUIState.Error(errorMsg)
            }
        }
    }

    private fun normalizeUrl(url: String?): String? {
        if (url == null) return null
        return if (url.startsWith("http")) {
            url
        } else {
            // Handle relative paths from backend
            val cleanPath = if (url.startsWith("/")) url else "/$url"
            "$BASE_URL$cleanPath"
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _filteredSongs.value = _songs.value
        } else {
            val lowerQuery = query.lowercase()
            _filteredSongs.value = _songs.value.filter { 
                it.title.lowercase().contains(lowerQuery) || 
                it.artist.lowercase().contains(lowerQuery) 
            }
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _filteredSongs.value = _songs.value
    }

    fun clearUIState() {
        _uiState.value = SongUIState.Idle
    }
}
