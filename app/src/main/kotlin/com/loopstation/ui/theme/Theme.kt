package com.loopstation.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Core branding colors
val ColorRed = Color(0xFFDC2626)
val BrightRed = Color(0xFFEF4444)
val DeepBlack = Color(0xFF000000)
val DarkGray = Color(0xFF121212)
val SurfaceGray = Color(0xFF1E1E1E)

private val DarkColorScheme = darkColorScheme(
    primary = ColorRed,
    onPrimary = Color.White,
    secondary = Color.White,
    onSecondary = DeepBlack,
    tertiary = BrightRed,
    background = DeepBlack,
    surface = DarkGray,
    onBackground = Color.White,
    onSurface = Color.White,
    surfaceVariant = SurfaceGray,
    onSurfaceVariant = Color.LightGray
)

// For a "Mostly Black and Red" theme, even the "Light" scheme 
// should be dark or significantly themed with red/black.
// Here we'll make LightColorScheme a slightly softer dark theme.
private val LightColorScheme = lightColorScheme(
    primary = ColorRed,
    onPrimary = Color.White,
    secondary = DeepBlack,
    onSecondary = Color.White,
    tertiary = BrightRed,
    background = Color.White,
    surface = Color.White,
    onBackground = DeepBlack,
    onSurface = DeepBlack,
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color.DarkGray
)

@Composable
fun LoopStationTheme(
    darkTheme: Boolean = true, // Default to true for the black/red look
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
