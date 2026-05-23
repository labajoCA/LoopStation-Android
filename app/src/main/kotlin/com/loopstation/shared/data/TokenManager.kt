package com.loopstation.shared.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Single declaration for the whole app
val Context.dataStore: DataStore<Preferences> by preferencesDataStore("loopstation")

object PreferencesKeys {
    val AUTH_TOKEN = stringPreferencesKey("auth_token")
    val USER_JSON = stringPreferencesKey("user_json")
}

class TokenManager(private val context: Context) {
    private val gson = Gson()

    /**
     * Real-time stream of the current user data.
     */
    val userData: Flow<User?> = context.dataStore.data.map { prefs ->
        val userJson = prefs[PreferencesKeys.USER_JSON]
        if (!userJson.isNullOrEmpty()) {
            try {
                gson.fromJson(userJson, User::class.java)
            } catch (e: Exception) {
                null
            }
        } else null
    }

    /**
     * Real-time stream of the auth token.
     */
    val authToken: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.AUTH_TOKEN]
    }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.AUTH_TOKEN] = token
        }
    }

    suspend fun saveUser(user: User) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.USER_JSON] = gson.toJson(user)
        }
    }

    /**
     * Helper for one-off retrieval of user data.
     */
    suspend fun getUser(): User? {
        return try {
            val prefs = context.dataStore.data.first()
            val userJson = prefs[PreferencesKeys.USER_JSON]
            if (!userJson.isNullOrEmpty()) {
                gson.fromJson(userJson, User::class.java)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Helper for one-off retrieval of the token.
     */
    suspend fun getToken(): String? {
        return try {
            val prefs = context.dataStore.data.first()
            prefs[PreferencesKeys.AUTH_TOKEN]
        } catch (e: Exception) {
            null
        }
    }

    suspend fun isLoggedIn(): Boolean {
        val token = getToken()
        return !token.isNullOrEmpty()
    }

    suspend fun logout() {
        context.dataStore.edit { it.clear() }
    }
}
