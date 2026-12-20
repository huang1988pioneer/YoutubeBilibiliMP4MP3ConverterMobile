package com.huang1988pioneer.mediaconverter.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgApp = Color(0xFFF3F6F5)
val CardWhite = Color(0xFFFFFFFF)
val Teal = Color(0xFF006C60)
val Mint = Color(0xFFD4F4E9)
val TextPrimary = Color(0xFF102F30)
val TextSecondary = Color(0xFF435D5B)
val TextMuted = Color(0xFF59706E)
val Green = Color(0xFF22C55E)
val GreenSoft = Color(0xFFE8F9EE)
val Pink = Color(0xFFB44458)
val PinkSoft = Color(0xFFFFE8F0)
val Danger = Color(0xFFB3261E)
val BorderSoft = Color(0xFFD5E2DF)

private val scheme =
    lightColorScheme(
        primary = Teal,
        onPrimary = Color.White,
        secondary = Teal,
        secondaryContainer = Mint,
        onSecondaryContainer = TextPrimary,
        primaryContainer = Mint,
        outline = TextMuted,
        surfaceVariant = BgApp,
        onSurfaceVariant = TextSecondary,
        onSecondary = Color.White,
        background = BgApp,
        surface = CardWhite,
        onBackground = TextPrimary,
        onSurface = TextPrimary,
        error = Danger,
    )

@Composable
fun ConverterTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
