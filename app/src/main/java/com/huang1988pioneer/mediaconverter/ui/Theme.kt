package com.huang1988pioneer.mediaconverter.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.huang1988pioneer.mediaconverter.Session

val BgApp
    @Composable get() = MaterialTheme.colorScheme.background
val CardWhite
    @Composable get() = MaterialTheme.colorScheme.surface
val Teal
    @Composable get() = MaterialTheme.colorScheme.primary
val TextPrimary
    @Composable get() = MaterialTheme.colorScheme.onSurface
val TextSecondary
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
val TextMuted
    @Composable get() = MaterialTheme.colorScheme.outline
val Pink
    @Composable get() = MaterialTheme.colorScheme.tertiary
val Danger
    @Composable get() = MaterialTheme.colorScheme.error

private val light =
    lightColorScheme(
        primary = Color(0xFF006C60),
        secondary = Color(0xFF006C60),
        tertiary = Color(0xFFB44458),
        secondaryContainer = Color(0xFFD4F4E9),
        onSecondaryContainer = Color(0xFF102F30),
        primaryContainer = Color(0xFFD4F4E9),
        outline = Color(0xFF59706E),
        surfaceVariant = Color(0xFFF3F6F5),
        onSurfaceVariant = Color(0xFF435D5B),
        background = Color(0xFFF3F6F5),
        surface = Color.White,
        onBackground = Color(0xFF102F30),
        onSurface = Color(0xFF102F30),
    )
private val dark =
    darkColorScheme(
        primary = Color(0xFF78E0C4),
        onPrimary = Color(0xFF00382F),
        secondary = Color(0xFF78E0C4),
        tertiary = Color(0xFFFFAABC),
        secondaryContainer = Color(0xFF165548),
        onSecondaryContainer = Color(0xFFB5F8E5),
        outline = Color(0xFFA0B8B3),
        surfaceVariant = Color(0xFF304642),
        onSurfaceVariant = Color(0xFFBBD2CD),
        background = Color(0xFF0D1919),
        surface = Color(0xFF192928),
        onBackground = Color(0xFFE1F2ED),
        onSurface = Color(0xFFE1F2ED),
    )

@Composable
fun ConverterTheme(content: @Composable () -> Unit) {
    val state by Session.state.collectAsState()
    val night =
        when (state.theme) {
            "dark" -> true
            "light" -> false
            else -> isSystemInDarkTheme()
        }
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !night
        controller.isAppearanceLightNavigationBars = !night
    }
    MaterialTheme(colorScheme = if (night) dark else light, content = content)
}
