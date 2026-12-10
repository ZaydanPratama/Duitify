
package com.example.duitify.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.duitify.data.preferences.AppThemeMode

private val DuitifyLightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = SurfaceWhite,
    secondary = PrimaryDarkGreen,
    onSecondary = SurfaceWhite,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    error = ExpenseRed,
    onError = SurfaceWhite
)

private val DuitifyDarkColorScheme = darkColorScheme(
    primary = Color(0xFF69D9A5),
    onPrimary = Color(0xFF003824),
    secondary = Color(0xFF8BDDB5),
    onSecondary = Color(0xFF003824),
    background = Color(0xFF101714),
    onBackground = Color(0xFFE2EDE6),
    surface = Color(0xFF1A2420),
    onSurface = Color(0xFFE2EDE6),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF690005),
    surfaceVariant = Color(0xFF293630),
    onSurfaceVariant = Color(0xFFBECBC2),
    outline = Color(0xFF53645A),
    outlineVariant = Color(0xFF394940)
)

@Composable
fun DuitifyTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDarkTheme = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (isDarkTheme) {
            DuitifyDarkColorScheme
        } else {
            DuitifyLightColorScheme
        },
        typography = AppTypography,
        content = content
    )
}
