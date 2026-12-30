package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val AutoStyleDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = TextPrimary,
    primaryContainer = CrimsonGlowDark,
    onPrimaryContainer = CrimsonContainerText,
    secondary = EmeraldAction,
    onSecondary = TextPrimary,
    secondaryContainer = EmeraldSoft,
    onSecondaryContainer = EmeraldContainerText,
    tertiary = SapphireAction,
    onTertiary = TextPrimary,
    tertiaryContainer = SapphireSoft,
    onTertiaryContainer = SapphireContainerText,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceInset,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SurfaceCard,
    surfaceContainer = SurfaceInset,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = BorderHairline,
    outline = BorderHairline,
    outlineVariant = BorderStrong,
    error = CrimsonText,
    onError = ObsidianBg,
    errorContainer = CrimsonSoft,
    onErrorContainer = CrimsonContainerText
)

private val AutoStyleShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun AutoStyleTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = AutoStyleDarkColorScheme,
            typography = AutoStyleTypography,
            shapes = AutoStyleShapes,
            content = content
        )
    }
}
