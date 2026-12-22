package com.flamencocompas.studio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class FlamencoPalette(
    val bgPage: Color,
    val bgSurface: Color,
    val bgSubtle: Color,
    val border: Color,
    val borderSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val terracotta: Color,
    val terracottaFg: Color,
    val amber: Color,
    val amberFg: Color,
    val crimson: Color,
    val isDark: Boolean
)

val LightFlamencoPalette = FlamencoPalette(
    bgPage = Color(0xFFF8F4F0),
    bgSurface = Color(0xFFFFFDFA),
    bgSubtle = Color(0xFFEEE7E0),
    border = Color(0xFFDAD0C7),
    borderSubtle = Color(0xFFE7DFD8),
    textPrimary = Color(0xFF2D1F1A),
    textSecondary = Color(0xFF6E5C54),
    textMuted = Color(0xFF91817A),
    terracotta = Color(0xFFC94127),
    terracottaFg = Color(0xFFFFFBF8),
    amber = Color(0xFFE39212),
    amberFg = Color(0xFF241709),
    crimson = Color(0xFFC6202B),
    isDark = false
)

val DarkFlamencoPalette = FlamencoPalette(
    bgPage = Color(0xFF1B1513),
    bgSurface = Color(0xFF261E1B),
    bgSubtle = Color(0xFF342A26),
    border = Color(0xFF463934),
    borderSubtle = Color(0xFF382D29),
    textPrimary = Color(0xFFF3ECE4),
    textSecondary = Color(0xFFBFB0A6),
    textMuted = Color(0xFF96857B),
    terracotta = Color(0xFFE2593E),
    terracottaFg = Color(0xFFFFFBF8),
    amber = Color(0xFFF3A724),
    amberFg = Color(0xFF241709),
    crimson = Color(0xFFE63946),
    isDark = true
)

val LocalFlamencoPalette = staticCompositionLocalOf { DarkFlamencoPalette }

private val LightM3Scheme = lightColorScheme(
    primary = LightFlamencoPalette.terracotta,
    onPrimary = LightFlamencoPalette.terracottaFg,
    secondary = LightFlamencoPalette.amber,
    onSecondary = LightFlamencoPalette.amberFg,
    background = LightFlamencoPalette.bgPage,
    onBackground = LightFlamencoPalette.textPrimary,
    surface = LightFlamencoPalette.bgSurface,
    onSurface = LightFlamencoPalette.textPrimary,
    surfaceVariant = LightFlamencoPalette.bgSubtle,
    onSurfaceVariant = LightFlamencoPalette.textSecondary,
    outline = LightFlamencoPalette.border,
    error = LightFlamencoPalette.crimson
)

private val DarkM3Scheme = darkColorScheme(
    primary = DarkFlamencoPalette.terracotta,
    onPrimary = DarkFlamencoPalette.terracottaFg,
    secondary = DarkFlamencoPalette.amber,
    onSecondary = DarkFlamencoPalette.amberFg,
    background = DarkFlamencoPalette.bgPage,
    onBackground = DarkFlamencoPalette.textPrimary,
    surface = DarkFlamencoPalette.bgSurface,
    onSurface = DarkFlamencoPalette.textPrimary,
    surfaceVariant = DarkFlamencoPalette.bgSubtle,
    onSurfaceVariant = DarkFlamencoPalette.textSecondary,
    outline = DarkFlamencoPalette.border,
    error = DarkFlamencoPalette.crimson
)

@Composable
fun FlamencoCompasTheme(
    darkThemeOverride: Boolean? = null,
    content: @Composable () -> Unit
) {
    val useDark = darkThemeOverride ?: isSystemInDarkTheme()
    val palette = if (useDark) DarkFlamencoPalette else LightFlamencoPalette
    val colorScheme = if (useDark) DarkM3Scheme else LightM3Scheme

    CompositionLocalProvider(LocalFlamencoPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
