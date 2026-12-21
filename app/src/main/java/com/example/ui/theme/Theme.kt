package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GoldenHourDarkScheme = darkColorScheme(
    primary = SunsetGold,
    onPrimary = ObsidianEspresso,
    primaryContainer = SunsetGoldSoft,
    onPrimaryContainer = SunsetGoldBright,
    secondary = TwilightMaroon,
    onSecondary = WarmCreamText,
    secondaryContainer = TwilightMaroonContainer,
    onSecondaryContainer = WarmCreamText,
    tertiary = DuskSkyBlue,
    onTertiary = ObsidianEspresso,
    tertiaryContainer = DuskSkyContainer,
    onTertiaryContainer = WarmCreamText,
    background = ObsidianEspresso,
    onBackground = WarmCreamText,
    surface = DeepMahoganySurface,
    onSurface = WarmCreamText,
    surfaceVariant = WarmWalnutCard,
    onSurfaceVariant = SoftSandText,
    surfaceContainerLowest = ObsidianEspresso,
    surfaceContainerLow = DeepMahoganySurface,
    surfaceContainer = WarmWalnutCard,
    surfaceContainerHigh = WarmBronzeCardHigh,
    surfaceContainerHighest = WarmBronzeCardHigh,
    outline = WarmAmberOutline,
    outlineVariant = WarmBronzeCardHigh,
)

private val CinemaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Always preserve the golden-hour cinema aesthetic tailored to the sunset portrait & song
    MaterialTheme(
        colorScheme = GoldenHourDarkScheme,
        typography = Typography,
        shapes = CinemaShapes,
        content = content,
    )
}
