package com.loopstation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.loopstation.features.auth.presenter.AuthPresenter
import com.loopstation.features.playlists.presenter.PlaylistPresenter
import com.loopstation.features.profile.presenter.UserPresenter
import com.loopstation.features.songs.presenter.SongPresenter
import com.loopstation.navigation.LoopStationNavigation
import com.loopstation.shared.audio.AudioPlayerService
import com.loopstation.shared.data.TokenManager
import com.loopstation.shared.network.RetrofitClient
import com.loopstation.ui.theme.LoopStationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge for a modern, immersive black theme
        enableEdgeToEdge()
        
        setContent {
            LoopStationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LoopStationApp(context = this@MainActivity)
                }
            }
        }
    }
}

@Composable
fun LoopStationApp(context: android.content.Context) {
    // Initialize services
    val apiService = remember { RetrofitClient.createApiService(context) }
    val tokenManager = remember { TokenManager(context) }
    val audioPlayerService = remember { AudioPlayerService(context) }

    // Initialize presenters
    val authPresenter = remember { AuthPresenter(apiService, tokenManager) }
    val playlistPresenter = remember { PlaylistPresenter(apiService, tokenManager) }
    val songPresenter = remember { SongPresenter(apiService) }
    val userPresenter = remember { UserPresenter(apiService, tokenManager) }

    // Check login status
    val isInitiallyLoggedIn by authPresenter.isLoggedIn.collectAsState()

    val navController = rememberNavController()

    // Clean up player on dispose
    DisposableEffect(Unit) {
        onDispose {
            audioPlayerService.release()
        }
    }

    LoopStationNavigation(
        navController = navController,
        isLoggedIn = isInitiallyLoggedIn,
        authPresenter = authPresenter,
        playlistPresenter = playlistPresenter,
        songPresenter = songPresenter,
        userPresenter = userPresenter,
        audioPlayerService = audioPlayerService,
        context = context
    )
}
