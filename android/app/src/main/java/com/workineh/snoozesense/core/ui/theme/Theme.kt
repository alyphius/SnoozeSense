package com.workineh.snoozesense.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.workineh.snoozesense.domain.model.AppThemeMode

private val DarkScheme = darkColorScheme(
    primary = Purple, onPrimary = NavyDeep,
    secondary = Blue, onSecondary = NavyDeep,
    background = NavyDeep, onBackground = TextOnDark,
    surface = NavySurface, onSurface = TextOnDark,
    surfaceVariant = NavySurfaceHigh, onSurfaceVariant = TextMutedDark,
    outlineVariant = OutlineDark
)

private val LightScheme = lightColorScheme(
    primary = LightPrimary, onPrimary = LightSurface,
    secondary = LightSecondary, onSecondary = LightSurface,
    background = LightBackground, onBackground = TextOnLight,
    surface = LightSurface, onSurface = TextOnLight,
    outlineVariant = OutlineLight
)

@Composable
fun SnoozeSenseTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (dark) DarkScheme else LightScheme,
        typography = SnoozeTypography,
        content = content
    )
}
