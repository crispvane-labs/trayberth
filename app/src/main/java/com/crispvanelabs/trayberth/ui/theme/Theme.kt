package com.crispvanelabs.trayberth.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalTrayberthDarkTheme = staticCompositionLocalOf { false }

object TrayberthColors {
    // High-contrast WCAG 2.2 SC 1.4.11 compliant gel palette:
    // White outer rim (>= 4.12:1 against greens, >= 5.62:1 against reds) + opaque stripes (>= 3.99:1)
    val GelGreenFill = Color(0xFF2E7D32)
    val GelGreenDarkFill = Color(0xFF388E3C)
    val GelGreenGloss = Color(0x55A5D6A7)
    val GelGreenRim = Color(0xFFFFFFFF)

    val GelRedFill = Color(0xFFC62828)
    val GelRedDarkFill = Color(0xFFB71C1C)
    val GelRedStripe = Color(0xFFFFCDD2)
    val GelRedDarkStripe = Color(0xFFFFCDD2)
    val SquareBorder = Color(0xFF263238)
    val SquareDarkBorder = Color(0xFFCFD8DC)
}

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1B5E20),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0A2E0E),
    secondary = Color(0xFF37474F),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F9F8),
    onBackground = Color(0xFF121A17),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF121A17),
    surfaceVariant = Color(0xFFE8EEEC),
    onSurfaceVariant = Color(0xFF3C4B46),
    error = Color(0xFFB71C1C),
    onError = Color(0xFFFFFFFF)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF062B0A),
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFFB0BEC5),
    onSecondary = Color(0xFF1B262C),
    background = Color(0xFF0F1513),
    onBackground = Color(0xFFE6EFEA),
    surface = Color(0xFF161E1B),
    onSurface = Color(0xFFE6EFEA),
    surfaceVariant = Color(0xFF232E2A),
    onSurfaceVariant = Color(0xFFC2D1CB),
    error = Color(0xFFEF9A9A),
    onError = Color(0xFF4A0707)
)

@Composable
fun trayberthButtonColors(): ButtonColors {
    val isDark = LocalTrayberthDarkTheme.current
    return if (isDark) {
        ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Color.Black,
            disabledContainerColor = Color(0xFF9E9E9E),
            disabledContentColor = Color.Black
        )
    } else {
        ButtonDefaults.buttonColors(
            containerColor = Color.Black,
            contentColor = Color.White,
            disabledContainerColor = Color(0xFF616161),
            disabledContentColor = Color.White
        )
    }
}

@Composable
fun TrayberthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalTrayberthDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            content = content
        )
    }
}
