package com.blinkbus.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object BlinkSpacing {
    val Xs = 8.dp
    val Sm = 12.dp
    val Md = 16.dp
    val Lg = 24.dp
    val Xl = 32.dp
}

object BlinkRadii {
    val Button = 14.dp
    val Card = 18.dp
    val CardLg = 20.dp
    val SheetTop = 24.dp
    val Input = 14.dp
    val Pill = 999.dp
}

val BlinkShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private val LightColors = lightColorScheme(
    primary = MidnightNavy,
    onPrimary = PureWhite,
    primaryContainer = LightBlueGrey,
    onPrimaryContainer = MidnightNavy,
    secondary = VibrantTeal,
    onSecondary = PureWhite,
    secondaryContainer = VibrantTealSoft,
    onSecondaryContainer = MidnightNavy,
    tertiary = WarmAmber,
    onTertiary = MidnightNavy,
    error = StatusRed,
    onError = PureWhite,
    errorContainer = StatusRedSoft,
    onErrorContainer = StatusRed,
    background = CloudGrey,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = LightBlueGrey,
    onSurfaceVariant = TextSecondary,
    outline = DividerSubtle,
    outlineVariant = LightBlueGrey
)

private val DarkColors = darkColorScheme(
    primary = VibrantTeal,
    onPrimary = PureWhite,
    secondary = StatusGreen,
    onSecondary = PureWhite,
    tertiary = WarmAmber,
    onTertiary = SurfaceCabDark,
    error = StatusRed,
    onError = PureWhite,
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
        shapes = BlinkShapes,
        content = content
    )
}

@Composable
fun BlinkBusDarkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = BlinkBusTypography,
        shapes = BlinkShapes,
        content = content
    )
}
