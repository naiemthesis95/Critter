package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.model.AnimalTheme

@Immutable
data class CritterPalette(
    val bgTop: Color,
    val bgBottom: Color,
    val surfaceCard: Color,
    val surfaceCardLip: Color,
    val boardFrame: Color,
    val boardFrameLip: Color,
    val cellFill: Color,
    val cellLip: Color,
    val cellHintFill: Color,
    val cellHintBorder: Color,
    val primary: Color,
    val primaryLip: Color,
    val onPrimary: Color,
    val secondary: Color,
    val secondaryLip: Color,
    val onSecondary: Color,
    val accent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val p1Color: Color,
    val p1Soft: Color,
    val p2Color: Color,
    val p2Soft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val winLineColors: List<Color>,
    val confettiColors: List<Color>
)

val SafariPalette = CritterPalette(
    bgTop = Color(0xFFFFF4D6),
    bgBottom = Color(0xFFFFE4A8),
    surfaceCard = Color(0xFFFFFDF6),
    surfaceCardLip = Color(0xFFE7CE9B),
    boardFrame = Color(0xFFE8A44C),
    boardFrameLip = Color(0xFFB57223),
    cellFill = Color(0xFFFFFDF7),
    cellLip = Color(0xFFE4CCA0),
    cellHintFill = Color(0xFFFFF7CC),
    cellHintBorder = Color(0xFFF59E0B),
    primary = Color(0xFFEA8C16),
    primaryLip = Color(0xFFB86307),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF0EA5E9),
    secondaryLip = Color(0xFF0369A1),
    onSecondary = Color(0xFFFFFFFF),
    accent = Color(0xFF16A34A),
    accentContainer = Color(0xFFDCFCE7),
    onAccentContainer = Color(0xFF14532D),
    p1Color = Color(0xFFEA8C16),
    p1Soft = Color(0xFFFEF3C7),
    p2Color = Color(0xFF0284C7),
    p2Soft = Color(0xFFE0F2FE),
    textPrimary = Color(0xFF3E2723),
    textSecondary = Color(0xFF795548),
    winLineColors = listOf(Color(0xFFFFB703), Color(0xFFFB8500), Color(0xFF0EA5E9)),
    confettiColors = listOf(
        Color(0xFFFFB703), Color(0xFFFB8500), Color(0xFF0EA5E9),
        Color(0xFF10B981), Color(0xFFEC4899), Color(0xFFFFFFFF)
    )
)

val OceanPalette = CritterPalette(
    bgTop = Color(0xFFDDF9F7),
    bgBottom = Color(0xFFB8ECF2),
    surfaceCard = Color(0xFFF9FFFF),
    surfaceCardLip = Color(0xFF9DD7DD),
    boardFrame = Color(0xFF1FB6AA),
    boardFrameLip = Color(0xFF117E75),
    cellFill = Color(0xFFF6FFFF),
    cellLip = Color(0xFF9FDAD6),
    cellHintFill = Color(0xFFFFF1F2),
    cellHintBorder = Color(0xFFF43F5E),
    primary = Color(0xFFF43F5E),
    primaryLip = Color(0xFFBE123C),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF0D9488),
    secondaryLip = Color(0xFF115E59),
    onSecondary = Color(0xFFFFFFFF),
    accent = Color(0xFFFFB703),
    accentContainer = Color(0xFFFEF3C7),
    onAccentContainer = Color(0xFF78350F),
    p1Color = Color(0xFFE11D48),
    p1Soft = Color(0xFFFFE4E6),
    p2Color = Color(0xFF0D9488),
    p2Soft = Color(0xFFCCFBF1),
    textPrimary = Color(0xFF0F3D46),
    textSecondary = Color(0xFF336A73),
    winLineColors = listOf(Color(0xFFF43F5E), Color(0xFFFFB703), Color(0xFF06B6D4)),
    confettiColors = listOf(
        Color(0xFFF43F5E), Color(0xFF2DD4BF), Color(0xFFFFB703),
        Color(0xFF38BDF8), Color(0xFFA78BFA), Color(0xFFFFFFFF)
    )
)

val FarmPalette = CritterPalette(
    bgTop = Color(0xFFEEFBE0),
    bgBottom = Color(0xFFD6F1BE),
    surfaceCard = Color(0xFFFFFEF8),
    surfaceCardLip = Color(0xFFBBD79C),
    boardFrame = Color(0xFFE05A47),
    boardFrameLip = Color(0xFFAB3A2A),
    cellFill = Color(0xFFFFFEF8),
    cellLip = Color(0xFFD1DDBB),
    cellHintFill = Color(0xFFFEF9C3),
    cellHintBorder = Color(0xFFEAB308),
    primary = Color(0xFFE05A47),
    primaryLip = Color(0xFFAB3A2A),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFEC4899),
    secondaryLip = Color(0xFFBE185D),
    onSecondary = Color(0xFFFFFFFF),
    accent = Color(0xFFEAB308),
    accentContainer = Color(0xFFFEF9C3),
    onAccentContainer = Color(0xFF713F12),
    p1Color = Color(0xFFDB2777),
    p1Soft = Color(0xFFFCE7F3),
    p2Color = Color(0xFFD97706),
    p2Soft = Color(0xFFFEF3C7),
    textPrimary = Color(0xFF2E3B1F),
    textSecondary = Color(0xFF566B3A),
    winLineColors = listOf(Color(0xFFEC4899), Color(0xFFFACC15), Color(0xFFEF4444)),
    confettiColors = listOf(
        Color(0xFFEC4899), Color(0xFFFACC15), Color(0xFFEF4444),
        Color(0xFF22C55E), Color(0xFF38BDF8), Color(0xFFFFFFFF)
    )
)

val ForestPalette = CritterPalette(
    bgTop = Color(0xFFE6F9EA),
    bgBottom = Color(0xFFC8EED0),
    surfaceCard = Color(0xFFFCFFF9),
    surfaceCardLip = Color(0xFFA7D4AE),
    boardFrame = Color(0xFF65A30D),
    boardFrameLip = Color(0xFF3F6A05),
    cellFill = Color(0xFFFCFFF8),
    cellLip = Color(0xFFBDD8A7),
    cellHintFill = Color(0xFFFFEDD5),
    cellHintBorder = Color(0xFFF97316),
    primary = Color(0xFFF97316),
    primaryLip = Color(0xFFC2410C),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF16A34A),
    secondaryLip = Color(0xFF166534),
    onSecondary = Color(0xFFFFFFFF),
    accent = Color(0xFFEAB308),
    accentContainer = Color(0xFFFEF9C3),
    onAccentContainer = Color(0xFF713F12),
    p1Color = Color(0xFFEA580C),
    p1Soft = Color(0xFFFFEDD5),
    p2Color = Color(0xFF15803D),
    p2Soft = Color(0xFFDCFCE7),
    textPrimary = Color(0xFF1E3A23),
    textSecondary = Color(0xFF426A48),
    winLineColors = listOf(Color(0xFFF97316), Color(0xFFFACC15), Color(0xFF22C55E)),
    confettiColors = listOf(
        Color(0xFFF97316), Color(0xFF22C55E), Color(0xFFFACC15),
        Color(0xFFEF4444), Color(0xFFA855F7), Color(0xFFFFFFFF)
    )
)

fun paletteForTheme(theme: AnimalTheme): CritterPalette = when (theme) {
    AnimalTheme.SAFARI -> SafariPalette
    AnimalTheme.OCEAN -> OceanPalette
    AnimalTheme.FARM -> FarmPalette
    AnimalTheme.FOREST -> ForestPalette
}
