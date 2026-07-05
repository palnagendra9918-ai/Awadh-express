package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val HighDensityLightColorScheme = lightColorScheme(
    primary = Color(0xFF4F46E5),        // Indigo 600
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF2FF), // Indigo 50
    onPrimaryContainer = Color(0xFF3730A3),
    secondary = Color(0xFF6366F1),      // Indigo 500
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF), // Indigo 100
    onSecondaryContainer = Color(0xFF312E81),
    tertiary = Color(0xFFEC4899),       // Pink
    onTertiary = Color.White,
    background = Color(0xFFF3F4F9),     // Light grey-blue bg from High Density HTML
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFFFFFF),        // Clean white cards
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFF8F9FF), // Lightest indigo bg
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFE5E7EB),        // Thin grey borders
    outlineVariant = Color(0xFFEEF2FF)
)

private val HighDensityDarkColorScheme = darkColorScheme(
    primary = Color(0xFF818CF8),        // Indigo 400
    onPrimary = Color(0xFF12141C),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFFA5B4FC),
    onSecondary = Color(0xFF12141C),
    background = Color(0xFF0F172A),     // Slate 900
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF1E293B),        // Slate 800
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFFCBD5E1)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep dynamic color capability as option but default to our pristine Indigo theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> HighDensityDarkColorScheme
        else -> HighDensityLightColorScheme
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
