package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PixelEggDarkColorScheme = darkColorScheme(
    primary = YolkYellowDark,
    onPrimary = OnYolkDark,
    primaryContainer = YolkContainerDark,
    onPrimaryContainer = OnYolkContainerDark,
    secondary = CreamSecondaryDark,
    onSecondary = OnCreamSecondaryDark,
    secondaryContainer = ToastContainerDark,
    onSecondaryContainer = OnToastContainerDark,
    tertiary = GoldenTertiaryDark,
    onTertiary = OnGoldenTertiaryDark,
    tertiaryContainer = GoldenContainerDark,
    onTertiaryContainer = OnGoldenContainerDark,
    background = SkilletBackground,
    onBackground = EggWhiteOnDark,
    surface = SkilletSurface,
    onSurface = EggWhiteOnDark,
    surfaceVariant = SkilletSurfaceVariant,
    onSurfaceVariant = WarmCreamOnSurfaceVariant,
    outline = SkilletOutline,
    error = DarkBurntError,
    onError = OnDarkBurntError,
    errorContainer = DarkBurntContainer,
    onErrorContainer = OnDarkBurntContainer,
)

private val PixelEggLightColorScheme = lightColorScheme(
    primary = YolkYellowLight,
    onPrimary = OnYolkLight,
    primaryContainer = YolkContainerLight,
    onPrimaryContainer = OnYolkContainerLight,
    secondary = CrispyBrownLight,
    onSecondary = OnCrispyBrownLight,
    secondaryContainer = ToastContainerLight,
    onSecondaryContainer = OnToastContainerLight,
    tertiary = HoneyAmberLight,
    onTertiary = OnHoneyAmberLight,
    tertiaryContainer = HoneyContainerLight,
    onTertiaryContainer = OnHoneyContainerLight,
    background = EggCreamBackground,
    onBackground = EspressoOnSurface,
    surface = EggWhiteSurface,
    onSurface = EspressoOnSurface,
    surfaceVariant = EggButterSurfaceVariant,
    onSurfaceVariant = CaramelOnSurfaceVariant,
    outline = RoastedBrownOutline,
    error = BurntBrownError,
    onError = OnBurntBrownError,
    errorContainer = BurntContainerError,
    onErrorContainer = OnBurntContainerError,
)

// Crisp 0dp pixel-art corners throughout the app
private val PixelEggShapes = Shapes(
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp),
)

@Composable
fun Flip180Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PixelEggDarkColorScheme else PixelEggLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Flip180Typography,
        shapes = PixelEggShapes,
        content = content,
    )
}
