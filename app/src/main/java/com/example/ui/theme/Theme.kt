package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val MahabbatLightColorScheme = lightColorScheme(
    primary = RosePrimary,
    onPrimary = Color.White,
    primaryContainer = RoseSoftContainer,
    onPrimaryContainer = OnRoseContainer,
    secondary = ChampagneGold,
    onSecondary = Color.White,
    secondaryContainer = GoldSoftContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = SagePresent,
    onTertiary = Color.White,
    tertiaryContainer = SagePresentBg,
    onTertiaryContainer = SagePresent,
    background = BlushIvory,
    onBackground = WarmPlumInk,
    surface = SoftPearl,
    onSurface = WarmPlumInk,
    surfaceVariant = SoftRoseTint,
    onSurfaceVariant = MauveMutedInk,
    outline = RoseBorder,
    outlineVariant = HairlineDivider,
    error = CrimsonAbsent,
    onError = Color.White,
    errorContainer = CrimsonAbsentBg,
    onErrorContainer = CrimsonAbsent
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MahabbatAlQuranTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = MahabbatLightColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
