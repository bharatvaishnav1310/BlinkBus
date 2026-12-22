package com.blinkbus.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = Color.White,
    secondary = SignalEmerald,
    onSecondary = Color.White,
    tertiary = AmberCaution,
    onTertiary = Color.White,
    error = AlertCrimson,
    onError = Color.White,
    background = SurfaceDaylight,
    onBackground = TextDaylightPrimary,
    surface = SurfaceCardLight,
    onSurface = TextDaylightPrimary,
    surfaceVariant = SurfaceDaylight,
    onSurfaceVariant = TextDaylightMuted,
    outline = BorderLight
)

private val DarkColors = darkColorScheme(
    primary = BrandPrimary,
    onPrimary = TextCabPrimary,
    secondary = SignalEmerald,
    onSecondary = Color.White,
    tertiary = AmberCaution,
    onTertiary = Color.White,
    error = AlertCrimson,
    onError = Color.White,
    background = SurfaceCabDark,
    onBackground = TextCabPrimary,
    surface = SurfaceCabCard,
    onSurface = TextCabPrimary,
    surfaceVariant = SurfaceCabCard,
    onSurfaceVariant = TextCabMuted,
    outline = BorderDark
)

@Composable
fun BlinkBusLightTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = BlinkBusTypography,
        content = content
    )
}

@Composable
fun BlinkBusDarkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = BlinkBusTypography,
        content = content
    )
}
