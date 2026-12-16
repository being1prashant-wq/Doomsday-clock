package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DoomsdayDarkScheme = darkColorScheme(
    primary = IceCyan,
    onPrimary = Color(0xFF041E2B),
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = LuminousCyan,
    secondary = AmberGold,
    onSecondary = Color(0xFF2B1B00),
    tertiary = CrimsonAlert,
    onTertiary = Color(0xFF3F0010),
    tertiaryContainer = CrimsonContainer,
    onTertiaryContainer = Color(0xFFFFD9DF),
    background = ObsidianCanvas,
    onBackground = Color(0xFFF1F5F9),
    surface = SlateSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = SlateSurfaceElevated,
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerHigh = SlateSurfaceBright,
    outline = HairlineBorder,
    outlineVariant = Color(0xFF1E293B),
    error = CrimsonAlert,
    onError = Color(0xFF3F0010)
)

private val DoomsdayLightScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = BurntOrange,
    onSecondary = Color.White,
    tertiary = Color(0xFFE11D48),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE4E6),
    onTertiaryContainer = Color(0xFF881337),
    background = AlabasterCanvas,
    onBackground = InkPrimary,
    surface = AlabasterSurface,
    onSurface = InkPrimary,
    surfaceVariant = AlabasterElevated,
    onSurfaceVariant = InkSecondary,
    outline = AlabasterBorder,
    outlineVariant = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun DoomsdayTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme || isSystemInDarkTheme()) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }
        darkTheme -> DoomsdayDarkScheme
        else -> DoomsdayLightScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
