package com.loopstation.features.auth.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.loopstation.shared.data.*
import com.loopstation.shared.network.ApiService
import com.loopstation.shared.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthUIState {
    data object Idle : AuthUIState()
    data object Loading : AuthUIState()
    data class Success(val message: String) : AuthUIState()
    data class Error(val message: String) : AuthUIState()
}

class AuthPresenter(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _uiState = MutableStateFlow<AuthUIState>(AuthUIState.Idle)
    val uiState: StateFlow<AuthUIState> = _uiState

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    init {
        viewModelScope.launch {
            tokenManager.authToken.collect { token ->
                _isLoggedIn.value = !token.isNullOrEmpty()
            }
        }
    }

    fun register(email: String, username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUIState.Loading
            try {
                val request = RegisterRequest(email, username, password)
                val response = apiService.register(request)
                if (response.success && response.data != null) {
                    tokenManager.saveToken(response.data.token)
                    val user = User(
                        id = response.data.user.id,
                        email = response.data.user.email,
                        username = response.data.user.username,
                        isAdmin = response.data.user.isAdmin,
                        avatarUrl = RetrofitClient.normalizeUrl(response.data.user.avatarUrl),
                        createdAt = response.data.user.createdAt
                    )
                    tokenManager.saveUser(user)
                    _uiState.value = AuthUIState.Success("Welcome to LoopStation!")
                } else {
                    _uiState.value = AuthUIState.Error(response.error?.message ?: "Registration failed")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUIState.Error("Connection failed")
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUIState.Loading
            try {
                val request = LoginRequest(email, password)
                val response = apiService.login(request)
                if (response.success && response.data != null) {
                    tokenManager.saveToken(response.data.token)
                    val user = User(
                        id = response.data.user.id,
                        email = response.data.user.email,
                        username = response.data.user.username,
                        isAdmin = response.data.user.isAdmin,
                        avatarUrl = RetrofitClient.normalizeUrl(response.data.user.avatarUrl),
                        createdAt = response.data.user.createdAt
                    )
                    tokenManager.saveUser(user)
                    _uiState.value = AuthUIState.Success("Login successful!")
                } else {
                    _uiState.value = AuthUIState.Error(response.error?.message ?: "Invalid credentials")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUIState.Error("Cannot connect to server")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.logout()
            _uiState.value = AuthUIState.Idle
        }
    }

    fun clearUIState() {
        _uiState.value = AuthUIState.Idle
    }
}
