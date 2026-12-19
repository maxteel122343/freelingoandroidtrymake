package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ChispaLightColorScheme = lightColorScheme(
    primary = ChispaOrange,
    onPrimary = SurfaceWhite,
    primaryContainer = ChispaOrangeSoft,
    onPrimaryContainer = ChispaOrangeDeep,
    secondary = ChispaAmber,
    onSecondary = InkPrimary,
    secondaryContainer = ChispaAmberSoft,
    onSecondaryContainer = ChallengeGold,
    tertiary = CorrectionSage,
    onTertiary = SurfaceWhite,
    tertiaryContainer = CorrectionSageSoft,
    onTertiaryContainer = CorrectionSage,
    background = PaperBackground,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceWarm,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = PaperBackground,
    surfaceContainer = SurfaceWarm,
    surfaceContainerHigh = SurfaceWarmHigh,
    outline = HairlineWarm,
    outlineVariant = HairlineWarm,
    error = RoastEmber,
    onError = SurfaceWhite,
    errorContainer = RoastEmberSoft,
    onErrorContainer = RoastEmber
)

val ChispaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun ChispaTheme(
    content: @Composable () -> Unit
) {
    // Chispa defaults intentionally to an ultra-minimal warm light theme.
    MaterialTheme(
        colorScheme = ChispaLightColorScheme,
        typography = ChispaTypography,
        shapes = ChispaShapes,
        content = content
    )
}
