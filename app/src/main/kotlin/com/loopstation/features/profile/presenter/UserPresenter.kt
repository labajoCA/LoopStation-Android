package com.loopstation.features.profile.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.loopstation.shared.data.*
import com.loopstation.shared.network.ApiService
import com.loopstation.shared.network.RetrofitClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

sealed class UserUIState {
    data object Idle : UserUIState()
    data object Loading : UserUIState()
    data class Success(val message: String) : UserUIState()
    data class Error(val message: String) : UserUIState()
}

class UserPresenter(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _uiState = MutableStateFlow<UserUIState>(UserUIState.Idle)
    val uiState: StateFlow<UserUIState> = _uiState

    // Observe user data from TokenManager in real-time
    val currentUser: StateFlow<User?> = tokenManager.userData
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun refreshUserProfile() {
        viewModelScope.launch {
            _uiState.value = UserUIState.Loading
            try {
                val response = apiService.getCurrentUser()
                if (response.success && response.data != null) {
                    val user = User(
                        id = response.data.id,
                        email = response.data.email,
                        username = response.data.username,
                        isAdmin = response.data.isAdmin,
                        avatarUrl = RetrofitClient.normalizeUrl(response.data.avatarUrl),
                        createdAt = response.data.createdAt
                    )
                    tokenManager.saveUser(user)
                    _uiState.value = UserUIState.Idle
                } else {
                    _uiState.value = UserUIState.Error(response.error?.message ?: "Failed to sync profile")
                }
            } catch (e: Exception) {
                _uiState.value = UserUIState.Error("Server unavailable. Please check your connection.")
            }
        }
    }

    fun updateProfile(username: String) {
        if (username.isBlank()) {
            _uiState.value = UserUIState.Error("Username cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = UserUIState.Loading
            try {
                val current = currentUser.value ?: return@launch run {
                    _uiState.value = UserUIState.Error("Session expired. Please login again.")
                }

                val response = apiService.updateProfile(
                    UserResponse(
                        id = current.id,
                        email = current.email,
                        username = username,
                        isAdmin = current.isAdmin,
                        avatarUrl = current.avatarUrl // Preserve normalized URL or handle on backend
                    )
                )

                if (response.success && response.data != null) {
                    val user = User(
                        id = response.data.id,
                        email = response.data.email,
                        username = response.data.username,
                        isAdmin = response.data.isAdmin,
                        avatarUrl = RetrofitClient.normalizeUrl(response.data.avatarUrl),
                        createdAt = response.data.createdAt
                    )
                    tokenManager.saveUser(user)
                    _uiState.value = UserUIState.Success("Username updated successfully!")
                } else {
                    _uiState.value = UserUIState.Error(response.error?.message ?: "Update failed")
                }
            } catch (e: Exception) {
                _uiState.value = UserUIState.Error("Failed to connect to update service")
            }
        }
    }

    fun uploadAvatar(imageFile: File) {
        viewModelScope.launch {
            _uiState.value = UserUIState.Loading
            try {
                val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("avatar", imageFile.name, requestFile)
                
                val response = apiService.uploadAvatar(body)
                if (response.success && response.data != null) {
                    val user = User(
                        id = response.data.id,
                        email = response.data.email,
                        username = response.data.username,
                        isAdmin = response.data.isAdmin,
                        avatarUrl = RetrofitClient.normalizeUrl(response.data.avatarUrl),
                        createdAt = response.data.createdAt
                    )
                    tokenManager.saveUser(user)
                    _uiState.value = UserUIState.Success("Profile photo updated!")
                } else {
                    _uiState.value = UserUIState.Error(response.error?.message ?: "Upload failed")
                }
            } catch (e: Exception) {
                _uiState.value = UserUIState.Error("Failed to upload image")
            }
        }
    }

    fun changePassword(oldPass: String, newPass: String) {
        viewModelScope.launch {
            _uiState.value = UserUIState.Loading
            try {
                val response = apiService.changePassword(ChangePasswordRequest(oldPass, newPass))
                if (response.success) {
                    _uiState.value = UserUIState.Success("Password updated successfully!")
                } else {
                    _uiState.value = UserUIState.Error(response.error?.message ?: "Incorrect current password")
                }
            } catch (e: Exception) {
                _uiState.value = UserUIState.Error("Security service unreachable")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.logout()
            _uiState.value = UserUIState.Idle
        }
    }

    fun clearUIState() {
        _uiState.value = UserUIState.Idle
    }
}
