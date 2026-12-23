package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ScopeBenchDarkColorScheme = darkColorScheme(
    primary = PrecisionAmber,
    onPrimary = OnAmber,
    primaryContainer = AmberContainer,
    onPrimaryContainer = PrecisionAmber,
    secondary = DiagnosticCyan,
    onSecondary = OnCyan,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = DiagnosticCyan,
    tertiary = OptimalEmerald,
    onTertiary = BenchObsidian,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OptimalEmerald,
    background = BenchObsidian,
    onBackground = TextPrimary,
    surface = CarbonSlate,
    onSurface = TextPrimary,
    surfaceVariant = SteelDeck,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = BenchObsidian,
    surfaceContainerLow = CarbonSlate,
    surfaceContainer = SteelDeck,
    surfaceContainerHigh = GraphiteLift,
    surfaceContainerHighest = HairlineBorder,
    outline = HairlineBorder,
    outlineVariant = HairlineSubtle,
    error = RestrictedCoral,
    onError = BenchObsidian,
    errorContainer = CoralContainer,
    onErrorContainer = RestrictedCoral
)

val ScopeBenchShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ScopeBenchTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ScopeBenchDarkColorScheme,
        typography = ScopeBenchTypography,
        shapes = ScopeBenchShapes,
        content = content
    )
}
