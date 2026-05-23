package com.loopstation.shared.data

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.loopstation.shared.audio.LoopMode
import kotlinx.coroutines.flow.first

private val Context.preferencesDataStore by preferencesDataStore("playback_prefs")

object PreferencesManager {
    private const val TAG = "PreferencesManager"
    
    // Current playback state
    private val CURRENT_PLAYLIST_ID = longPreferencesKey("current_playlist_id")
    private val CURRENT_SONG_ID = longPreferencesKey("current_song_id")
    private val CURRENT_SONG_INDEX = intPreferencesKey("current_song_index")
    private val CURRENT_POSITION = intPreferencesKey("current_position")
    private val CURRENT_LOOP_MODE = intPreferencesKey("current_loop_mode")
    private val IS_PLAYING = stringPreferencesKey("is_playing")
    
    // Loop preferences per playlist (stored as JSON map)
    private val LOOP_PREFERENCES = stringPreferencesKey("loop_preferences")
    
    // Resume playback flag
    private val SHOULD_RESUME = stringPreferencesKey("should_resume")
    
    // Volume and shuffle preferences
    private val VOLUME = intPreferencesKey("volume")
    private val IS_SHUFFLE = stringPreferencesKey("is_shuffle")
    
    /**
     * Save complete playback state for resume
     */
    suspend fun savePlaybackState(
        context: Context,
        playlistId: Long,
        songId: Long,
        songIndex: Int,
        position: Int,
        loopMode: LoopMode,
        isPlaying: Boolean
    ) {
        try {
            context.preferencesDataStore.edit { prefs ->
                prefs[CURRENT_PLAYLIST_ID] = playlistId
                prefs[CURRENT_SONG_ID] = songId
                prefs[CURRENT_SONG_INDEX] = songIndex
                prefs[CURRENT_POSITION] = position
                prefs[CURRENT_LOOP_MODE] = loopMode.ordinal
                prefs[IS_PLAYING] = isPlaying.toString()
                prefs[SHOULD_RESUME] = "true"
            }
            Log.d(TAG, "Saved playback state: playlist=$playlistId, song=$songId, pos=$position, loop=$loopMode")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving playback state", e)
        }
    }
    
    /**
     * Get saved playback state for resuming
     */
    suspend fun getPlaybackState(context: Context): PlaybackState? {
        return try {
            val prefs = context.preferencesDataStore.data.first()
            val playlistId = prefs[CURRENT_PLAYLIST_ID] ?: return null
            val shouldResume = prefs[SHOULD_RESUME]?.toBoolean() ?: false
            
            if (!shouldResume) return null
            
            PlaybackState(
                playlistId = playlistId,
                songId = prefs[CURRENT_SONG_ID] ?: 0L,
                songIndex = prefs[CURRENT_SONG_INDEX] ?: 0,
                position = prefs[CURRENT_POSITION] ?: 0,
                loopMode = LoopMode.values().getOrNull(prefs[CURRENT_LOOP_MODE] ?: 0) ?: LoopMode.NONE,
                wasPlaying = prefs[IS_PLAYING]?.toBoolean() ?: false
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error retrieving playback state", e)
            null
        }
    }
    
    /**
     * Clear saved playback state
     */
    suspend fun clearPlaybackState(context: Context) {
        try {
            context.preferencesDataStore.edit { prefs ->
                prefs.remove(CURRENT_PLAYLIST_ID)
                prefs.remove(CURRENT_SONG_ID)
                prefs.remove(CURRENT_SONG_INDEX)
                prefs.remove(CURRENT_POSITION)
                prefs.remove(CURRENT_LOOP_MODE)
                prefs.remove(IS_PLAYING)
                prefs.remove(SHOULD_RESUME)
            }
            Log.d(TAG, "Cleared playback state")
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing playback state", e)
        }
    }
    
    /**
     * Save loop mode preference per playlist
     */
    suspend fun saveLoopModeForPlaylist(
        context: Context,
        playlistId: Long,
        loopMode: LoopMode
    ) {
        try {
            context.preferencesDataStore.edit { prefs ->
                val key = stringPreferencesKey("loop_mode_$playlistId")
                prefs[key] = loopMode.name
            }
            Log.d(TAG, "Saved loop mode for playlist $playlistId: $loopMode")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving loop mode preference", e)
        }
    }
    
    /**
     * Get saved loop mode preference for a playlist
     */
    suspend fun getLoopModeForPlaylist(
        context: Context,
        playlistId: Long
    ): LoopMode {
        return try {
            val prefs = context.preferencesDataStore.data.first()
            val key = stringPreferencesKey("loop_mode_$playlistId")
            val modeString = prefs[key] ?: LoopMode.NONE.name
            LoopMode.valueOf(modeString)
        } catch (e: Exception) {
            Log.e(TAG, "Error retrieving loop mode preference", e)
            LoopMode.NONE
        }
    }
    
    /**
     * Save whether playback should auto-resume
     */
    suspend fun setShouldResumePlayback(
        context: Context,
        shouldResume: Boolean
    ) {
        try {
            context.preferencesDataStore.edit { prefs ->
                prefs[SHOULD_RESUME] = shouldResume.toString()
            }
            Log.d(TAG, "Set should-resume: $shouldResume")
        } catch (e: Exception) {
            Log.e(TAG, "Error setting resume flag", e)
        }
    }
    
    /**
     * Check if playback should resume
     */
    suspend fun shouldResumePlayback(context: Context): Boolean {
        return try {
            val prefs = context.preferencesDataStore.data.first()
            prefs[SHOULD_RESUME]?.toBoolean() ?: false
        } catch (e: Exception) {
            Log.e(TAG, "Error checking resume flag", e)
            false
        }
    }
    
    /**
     * Get all saved preferences for debugging
     */
    suspend fun debugGetAllPreferences(context: Context) {
        try {
            val prefs = context.preferencesDataStore.data.first()
            Log.d(TAG, "All preferences: $prefs")
        } catch (e: Exception) {
            Log.e(TAG, "Error getting all preferences", e)
        }
    }
    
    // ==================== VOLUME PERSISTENCE ====================
    
    /**
     * Save volume level (0-100)
     */
    suspend fun saveVolume(context: Context, volume: Int) {
        try {
            context.preferencesDataStore.edit { prefs ->
                prefs[VOLUME] = volume.coerceIn(0, 100)
            }
            Log.d(TAG, "Saved volume: $volume")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving volume", e)
        }
    }
    
    /**
     * Get saved volume level
     */
    suspend fun getVolume(context: Context): Int {
        return try {
            val prefs = context.preferencesDataStore.data.first()
            prefs[VOLUME] ?: 100
        } catch (e: Exception) {
            Log.e(TAG, "Error retrieving volume", e)
            100
        }
    }
    
    // ==================== SHUFFLE MODE PERSISTENCE ====================
    
    /**
     * Save shuffle mode preference
     */
    suspend fun setShuffleMode(context: Context, isShuffled: Boolean) {
        try {
            context.preferencesDataStore.edit { prefs ->
                prefs[IS_SHUFFLE] = isShuffled.toString()
            }
            Log.d(TAG, "Saved shuffle mode: $isShuffled")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving shuffle mode", e)
        }
    }
    
    /**
     * Get saved shuffle mode preference
     */
    suspend fun isShuffleEnabled(context: Context): Boolean {
        return try {
            val prefs = context.preferencesDataStore.data.first()
            prefs[IS_SHUFFLE]?.toBoolean() ?: false
        } catch (e: Exception) {
            Log.e(TAG, "Error retrieving shuffle mode", e)
            false
        }
    }
}

/**
 * Complete playback state to resume playback
 */
data class PlaybackState(
    val playlistId: Long,
    val songId: Long = 0L,
    val songIndex: Int = 0,
    val position: Int = 0,
    val loopMode: LoopMode = LoopMode.NONE,
    val wasPlaying: Boolean = false
)




