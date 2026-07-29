package com.utbm.devlinkmobile.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Teal600,
    onPrimary = Mist50,
    secondary = Coral500,
    onSecondary = Mist50,
    tertiary = Amber400,
    background = Mist50,
    onBackground = Slate950,
    surface = Mist50,
    onSurface = Slate950,
    surfaceVariant = Mist100,
    outline = Slate500,
    error = Rose600,
)

private val DarkColors = darkColorScheme(
    primary = Teal500,
    secondary = Coral500,
    tertiary = Amber400,
    background = Slate950,
    onBackground = Mist50,
    surface = Slate900,
    onSurface = Mist50,
    surfaceVariant = Slate900,
    outline = Slate500,
    error = Rose600,
)

@Composable
fun DevLinkTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
