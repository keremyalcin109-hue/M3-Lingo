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

private val ExpressiveLightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = OnEmeraldPrimaryLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = CobaltSecondaryLight,
    onSecondary = OnCobaltSecondaryLight,
    secondaryContainer = CobaltContainerLight,
    onSecondaryContainer = OnCobaltContainerLight,
    tertiary = TangerineTertiaryLight,
    onTertiary = OnTangerineTertiaryLight,
    tertiaryContainer = TangerineContainerLight,
    onTertiaryContainer = OnTangerineContainerLight,
    error = HeartCrimson,
    onError = OnEmeraldPrimaryLight,
    errorContainer = TangerineContainerLight,
    onErrorContainer = OnTangerineContainerLight,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceContainerLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceBright = SurfaceContainerLowestLight,
    surfaceDim = SurfaceContainerHighestLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight,
    inverseSurface = OnSurfaceLight,
    inverseOnSurface = SurfaceLight,
    inversePrimary = EmeraldPrimaryDark,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

private val ExpressiveDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = CobaltSecondaryDark,
    onSecondary = OnCobaltSecondaryDark,
    secondaryContainer = CobaltContainerDark,
    onSecondaryContainer = OnCobaltContainerDark,
    tertiary = TangerineTertiaryDark,
    onTertiary = OnTangerineTertiaryDark,
    tertiaryContainer = TangerineContainerDark,
    onTertiaryContainer = OnTangerineContainerDark,
    error = HeartCrimson,
    onError = OnEmeraldPrimaryLight,
    errorContainer = TangerineContainerDark,
    onErrorContainer = OnTangerineContainerDark,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceContainerDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceBright = SurfaceContainerHighDark,
    surfaceDim = SurfaceContainerLowestDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
    inverseSurface = OnSurfaceDark,
    inverseOnSurface = SurfaceDark,
    inversePrimary = EmeraldPrimaryLight,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

@Composable
fun M3LingoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ExpressiveDarkColorScheme
        else -> ExpressiveLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = M3LingoTypography,
        shapes = M3LingoShapes,
        content = content
    )
}
