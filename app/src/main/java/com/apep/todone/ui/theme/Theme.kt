package com.apep.todone.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Blue,
    onPrimary = White,
    primaryContainer = BlueContainer,
    onPrimaryContainer = BlueOnContainer,
    secondary = GreySilver,
    onSecondary = Black,
    background = Black,
    onBackground = White,
    surface = Black,
    onSurface = White,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = GreySilver,
    outline = GreyLight,
    outlineVariant = GreyDivider,
    error = ErrorRed,
    onError = White,
)

private val LightColorScheme = lightColorScheme(
    primary = Blue,
    onPrimary = White,
    primaryContainer = Color(0xFFDCE6FD),
    onPrimaryContainer = Color(0xFF0B2A6B),
    secondary = Color(0xFF4B4B4B),
    onSecondary = White,
    background = White,
    onBackground = Black,
    surface = White,
    onSurface = Black,
    surfaceVariant = Color(0xFFF2F2F2),
    onSurfaceVariant = Color(0xFF4B4B4B),
    outline = Color(0xFF8A8A8A),
    outlineVariant = Color(0xFFDDDDDD),
    error = ErrorRed,
    onError = White,
)

private val LocalToDoneColors = staticCompositionLocalOf { DarkToDoneColors }

/** Accessor for the extra design colours: `MaterialTheme.todoneColors.clockDigits`. */
val MaterialTheme.todoneColors: ToDoneColors
    @Composable
    @ReadOnlyComposable
    get() = LocalToDoneColors.current

/**
 * App theme. The design is dark-first, so the dark scheme is the reference; a light scheme is
 * provided for devices set to light mode.
 */
@Composable
fun ToDoneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extras = if (darkTheme) DarkToDoneColors else LightToDoneColors
    CompositionLocalProvider(LocalToDoneColors provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content,
        )
    }
}
