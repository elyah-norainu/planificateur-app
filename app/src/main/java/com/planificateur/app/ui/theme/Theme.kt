package com.planificateur.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/*
 * Règle 60 / 30 / 10
 *  - 60 % : fond dégradé neutre (clair ou nuit) et cartes en verre
 *  - 30 % : indigo et violet (logo, carte de progression, texte, bordures)
 *  - 10 % : orange dégradé lumineux, uniquement pour les actions et les états actifs
 */
val AccentStart = Color(0xFFFFB454)
val AccentEnd = Color(0xFFFF7A59)
val Ink = Color(0xFF1B2250)
val Indigo = Color(0xFF1F2A5C)
val Violet = Color(0xFF4B3BA6)

val accentBrush: Brush = Brush.horizontalGradient(listOf(AccentStart, AccentEnd))
val heroBrush: Brush = Brush.linearGradient(listOf(Indigo, Violet))

/** Mode sombre choisi dans l'application et action pour le basculer. */
val LocalDarkTheme = staticCompositionLocalOf { false }

class ThemeController(val dark: Boolean, val toggle: () -> Unit)

val LocalThemeController = staticCompositionLocalOf { ThemeController(false) {} }

/** Style « verre » : remplissage translucide et bordure lumineuse. */
object Glass {
    val fill: Color
        @Composable get() = if (LocalDarkTheme.current) Color.White.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.66f)

    val border: Brush
        @Composable get() = if (LocalDarkTheme.current) {
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.04f)))
        } else {
            Brush.linearGradient(listOf(Color.White, Color(0x331F2A5C)))
        }

    val glow: Color get() = AccentEnd.copy(alpha = 0.9f)
}

private val LightColors = lightColorScheme(
    primary = Color(0xFFFF8F4F), onPrimary = Ink,
    primaryContainer = Color(0xFFFFE3D0), onPrimaryContainer = Ink,
    secondary = Indigo, onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDE2F7), onSecondaryContainer = Indigo,
    background = Color(0xFFF8F9FF), onBackground = Ink,
    surface = Color.White, onSurface = Ink,
    surfaceVariant = Color(0xFFE8EBF4), onSurfaceVariant = Color(0xFF4A5170),
    outline = Color(0xFF9AA1BD), outlineVariant = Color(0xFFD5D9E8),
    error = Color(0xFFD13438), onError = Color.White,
    errorContainer = Color(0xFFFDE7E7), onErrorContainer = Color(0xFF7A1517),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White,
    surfaceContainer = Color.White, surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFE8EBF4)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF8F4F), onPrimary = Ink,
    primaryContainer = Color(0xFF5A3418), onPrimaryContainer = Color(0xFFFFE3D0),
    secondary = Color(0xFF8E83E6), onSecondary = Color(0xFF14183A),
    secondaryContainer = Color(0xFF2E3A7A), onSecondaryContainer = Color(0xFFE4E8FF),
    background = Color(0xFF0A0E22), onBackground = Color(0xFFE9ECFA),
    surface = Color(0xFF181E3B), onSurface = Color(0xFFE9ECFA),
    surfaceVariant = Color(0xFF232A4D), onSurfaceVariant = Color(0xFFB6BCD8),
    outline = Color(0xFF6F7799), outlineVariant = Color(0xFF39426B),
    error = Color(0xFFFF6B6B), onError = Color(0xFF3B0A0A),
    errorContainer = Color(0xFF4A1F24), onErrorContainer = Color(0xFFFFD9D9),
    surfaceContainerLowest = Color(0xFF0A0E22), surfaceContainerLow = Color(0xFF141A35),
    surfaceContainer = Color(0xFF181E3B), surfaceContainerHigh = Color(0xFF1E2547),
    surfaceContainerHighest = Color(0xFF232A4D)
)

@Composable
fun PlanificateurTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    onToggleTheme: () -> Unit = {},
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalThemeController provides ThemeController(darkTheme, onToggleTheme)
    ) {
        MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
    }
}
