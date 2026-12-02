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

private val BaghLightColorScheme = lightColorScheme(
    primary = SoftMint,
    onPrimary = Color.White,
    primaryContainer = SoftMintContainer,
    onPrimaryContainer = DeepInk,
    secondary = SunnyMarigold,
    onSecondary = DeepInk,
    secondaryContainer = SunnyContainer,
    onSecondaryContainer = DeepInk,
    tertiary = CoralPeach,
    onTertiary = Color.White,
    tertiaryContainer = CoralContainer,
    onTertiaryContainer = DeepInk,
    background = CreamSky,
    onBackground = DeepInk,
    surface = Color.White,
    onSurface = DeepInk,
    surfaceVariant = WarmPaper,
    onSurfaceVariant = MutedInk,
    outline = SoftBorder
)

val BaghShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun BaghAlefbaTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = BaghLightColorScheme,
            typography = AlefbaTypography,
            shapes = BaghShapes,
            content = content
        )
    }
}
