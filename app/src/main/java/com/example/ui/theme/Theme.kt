package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SupportExtendedColors(
    val primaryTint: Color,
    val onPrimaryTint: Color,
    val resolved: Color,
    val onResolved: Color,
    val resolvedContainer: Color,
    val onResolvedContainer: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val outlineVariant: Color,
)

private val LightExtendedColors = SupportExtendedColors(
    primaryTint = PrimaryTint,
    onPrimaryTint = OnPrimaryTint,
    resolved = ResolvedEmerald,
    onResolved = OnResolvedDark,
    resolvedContainer = ResolvedContainerLight,
    onResolvedContainer = OnResolvedContainerDark,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outlineVariant = OutlineVariantSlate,
)

private val DarkExtendedColors = SupportExtendedColors(
    primaryTint = PrimaryTintDark,
    onPrimaryTint = OnPrimaryTintDark,
    resolved = ResolvedEmeraldDark,
    onResolved = OnResolvedDark,
    resolvedContainer = ResolvedContainerDark,
    onResolvedContainer = OnResolvedContainerLight,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outlineVariant = OutlineVariantDark,
)

val LocalSupportColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = PrimaryIndigo,
    onPrimary = OnPrimaryWhite,
    primaryContainer = PrimaryTint,
    onPrimaryContainer = OnPrimaryTint,
    background = SurfaceWhite,
    onBackground = OnSurfaceSlate,
    surface = SurfaceWhite,
    onSurface = OnSurfaceSlate,
    surfaceVariant = SurfaceContainerLight,
    onSurfaceVariant = OnSurfaceVariantSlate,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = SurfaceContainerLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = OutlineSlate,
    outlineVariant = OutlineVariantSlate,
    error = ErrorCrimson,
    onError = OnErrorWhite,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerDark,
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryIndigoDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryTintDark,
    onPrimaryContainer = OnPrimaryTintDark,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceContainerDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = SurfaceDark,
    surfaceContainerLow = SurfaceContainerDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorDark,
    onError = OnPrimaryDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerLight,
)

val SupportShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun InstantSupportTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalSupportColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = SupportShapes,
            content = content,
        )
    }
}

object SupportTheme {
    val colors: SupportExtendedColors
        @Composable get() = LocalSupportColors.current
}
