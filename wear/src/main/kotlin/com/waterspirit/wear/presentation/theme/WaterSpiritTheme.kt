package com.waterspirit.wear.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

val SpiritWaterBlue = Color(0xFF38BDF8)
val SpiritDeepBlue = Color(0xFF0284C7)
val SpiritLeafGreen = Color(0xFF10B981)
val SpiritBloomPink = Color(0xFFF43F5E)
val SpiritCoffeeAmber = Color(0xFFD97706)
val SpiritDarkBackground = Color(0xFF090D16)
val SpiritCardSurface = Color(0xFF162032)

private val WearColorPalette = Colors(
    primary = SpiritWaterBlue,
    primaryVariant = SpiritDeepBlue,
    secondary = SpiritLeafGreen,
    secondaryVariant = SpiritBloomPink,
    background = SpiritDarkBackground,
    surface = SpiritCardSurface,
    error = Color(0xFFEF4444),
    onPrimary = Color(0xFF082F49),
    onSecondary = Color(0xFF052E16),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF94A3B8)
)

@Composable
fun WaterSpiritTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colors = WearColorPalette,
        content = content
    )
}

