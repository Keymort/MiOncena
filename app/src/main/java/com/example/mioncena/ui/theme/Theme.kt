package com.example.mioncena.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Cesped,
    onPrimary = Cal,
    primaryContainer = CespedClaro,
    onPrimaryContainer = CespedOscuro,
    secondary = Dorado,
    onSecondary = Carbon,
    secondaryContainer = DoradoClaro,
    onSecondaryContainer = Carbon,
    tertiary = CespedOscuro,
    onTertiary = Cal,
    background = FondoClaro,
    onBackground = Carbon,
    surface = Cal,
    onSurface = Carbon,
    surfaceVariant = Color(0xFFE3EBDF),
    onSurfaceVariant = Color(0xFF42513F),
    error = Derrota
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF66BB6A),
    onPrimary = CespedOscuro,
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = CespedClaro,
    secondary = Dorado,
    onSecondary = Carbon,
    secondaryContainer = Color(0xFF5D4600),
    onSecondaryContainer = DoradoClaro,
    tertiary = Color(0xFF81C784),
    onTertiary = CespedOscuro,
    background = Color(0xFF0E1A11),
    onBackground = Color(0xFFE3EBDF),
    surface = Color(0xFF16261A),
    onSurface = Color(0xFFE3EBDF),
    surfaceVariant = Color(0xFF243A29),
    onSurfaceVariant = Color(0xFFBFCBBB),
    error = Color(0xFFEF5350)
)

@Composable
fun MiOncenaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
