package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.model.AnimalTheme

val LocalCritterPalette = staticCompositionLocalOf { SafariPalette }

val CritterShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

object CritterTheme {
    val palette: CritterPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalCritterPalette.current
}

@Composable
fun CritterGridTheme(
    animalTheme: AnimalTheme = AnimalTheme.SAFARI,
    content: @Composable () -> Unit
) {
    val palette = paletteForTheme(animalTheme)
    val colorScheme = lightColorScheme(
        primary = palette.primary,
        onPrimary = palette.onPrimary,
        primaryContainer = palette.p1Soft,
        onPrimaryContainer = palette.textPrimary,
        secondary = palette.secondary,
        onSecondary = palette.onSecondary,
        secondaryContainer = palette.p2Soft,
        onSecondaryContainer = palette.textPrimary,
        tertiary = palette.accent,
        tertiaryContainer = palette.accentContainer,
        onTertiaryContainer = palette.onAccentContainer,
        background = palette.bgTop,
        onBackground = palette.textPrimary,
        surface = palette.surfaceCard,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.bgBottom,
        onSurfaceVariant = palette.textSecondary,
        outline = palette.cellLip,
        outlineVariant = palette.surfaceCardLip
    )

    CompositionLocalProvider(LocalCritterPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = CritterShapes,
            content = content
        )
    }
}
