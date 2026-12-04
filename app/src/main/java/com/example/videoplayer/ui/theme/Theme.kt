package com.example.videoplayer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = BluePrimary,
    background = BlackBackground,
    surface = SurfaceDark,
    onPrimary = WhiteText,
    onBackground = WhiteText,
    onSurface = WhiteText
)

private val LightColors = lightColorScheme(
    primary = BluePrimary,
    background = BlackBackground,
    surface = SurfaceDark,
    onPrimary = WhiteText,
    onBackground = WhiteText,
    onSurface = WhiteText
)

/** 应用主题：视频场景默认深色基调。 */
@Composable
fun VideoPlayerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
