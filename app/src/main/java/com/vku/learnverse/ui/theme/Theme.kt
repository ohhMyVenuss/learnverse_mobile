package com.vku.learnverse.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LearnVerseColorScheme = lightColorScheme(
    primary = LearnVersePink,
    onPrimary = SurfaceWhite,
    primaryContainer = PinkMist,
    onPrimaryContainer = Ink,
    secondary = LearnVersePurple,
    onSecondary = SurfaceWhite,
    secondaryContainer = PurpleMist,
    onSecondaryContainer = Ink,
    tertiary = LearnVerseBlue,
    background = AppBackground,
    onBackground = Ink,
    surface = SurfaceWhite,
    onSurface = Ink,
    outline = OutlineSoft
)

@Composable
fun LearnverseTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LearnVerseColorScheme,
        typography = Typography,
        content = content
    )
}
