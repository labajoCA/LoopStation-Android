package com.loopstation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.loopstation.features.auth.presenter.AuthPresenter
import com.loopstation.features.auth.view.AuthScreen
import com.loopstation.features.playlists.presenter.PlaylistPresenter
import com.loopstation.features.playlists.view.PlaylistDetailScreen
import com.loopstation.features.profile.presenter.UserPresenter
import com.loopstation.features.songs.presenter.SongPresenter
import com.loopstation.shared.audio.AudioPlayerService
import com.loopstation.shared.ui.MainAppWithBottomNav

@Composable
fun LoopStationNavigation(
    navController: NavHostController,
    isLoggedIn: Boolean,
    authPresenter: AuthPresenter,
    playlistPresenter: PlaylistPresenter,
    songPresenter: SongPresenter,
    userPresenter: UserPresenter,
    audioPlayerService: AudioPlayerService,
    context: android.content.Context
) {
    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) "main" else "auth"
    ) {
        // Auth route
        composable("auth") {
            AuthScreen(
                presenter = authPresenter,
                onLoginSuccess = {
                    navController.navigate("main") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }

        // Main app with bottom navigation
        composable("main") {
            MainAppWithBottomNav(
                navController = navController,
                authPresenter = authPresenter,
                playlistPresenter = playlistPresenter,
                songPresenter = songPresenter,
                userPresenter = userPresenter,
                audioPlayerService = audioPlayerService,
                context = context
            )
        }

        // Playlist detail route
        composable("playlist/{playlistId}") { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getString("playlistId")?.toLongOrNull() ?: return@composable
            PlaylistDetailScreen(
                playlistId = playlistId,
                presenter = playlistPresenter,
                audioPlayerService = audioPlayerService,
                onBack = {
                    navController.navigateUp()
                }
            )
        }
    }
}
