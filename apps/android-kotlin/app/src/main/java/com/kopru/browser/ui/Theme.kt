package com.kopru.browser.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// shared/theme/tokens.json ile birebir ayni palet
object KopruColors {
    val BgVoid = Color(0xFF05070A)
    val BgElevated = Color(0xFF080B10)
    val Surface = Color(0xFF0B1220)
    val SurfaceHover = Color(0xFF0F1A2E)
    val Navy = Color(0xFF1E3A8A)
    val NavyBright = Color(0xFF254EDB)
    val NavyDeep = Color(0xFF172554)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSoft = Color(0xFFCBD5E1)
    val TextMuted = Color(0xFF94A3B8)
}

private val KopruDarkScheme = darkColorScheme(
    primary = KopruColors.NavyBright,
    secondary = KopruColors.Navy,
    background = KopruColors.BgVoid,
    surface = KopruColors.Surface,
    onPrimary = KopruColors.TextPrimary,
    onBackground = KopruColors.TextPrimary,
    onSurface = KopruColors.TextSoft
)

@Composable
fun KopruTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = KopruDarkScheme, content = content)
}
