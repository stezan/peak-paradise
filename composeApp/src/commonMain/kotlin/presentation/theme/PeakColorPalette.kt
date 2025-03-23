import androidx.compose.material.darkColors
import androidx.compose.ui.graphics.Color
import androidx.compose.material.lightColors

val MountainBlue = Color(0xFF5A7D9A)
val ForestGreen = Color(0xFF2E4B2E)
val StoneGray = Color(0xFFB0B3B8)
val SunriseOrange = Color(0xFFFFA500)
val SnowWhite = Color(0xFFF9F9F9)
val EarthBrown = Color(0xFF8B5A2B)
val Goldenrod = Color(0xFFDAA520)

val PeakColorPalette = lightColors(
    primary = MountainBlue,
    primaryVariant = ForestGreen,
    secondary = SunriseOrange,
    background = StoneGray,
    surface = SnowWhite,
    error = EarthBrown,
    onPrimary = SnowWhite,
    onSecondary = SnowWhite,
    onBackground = ForestGreen,
    onSurface = ForestGreen,
    onError = SnowWhite,
    secondaryVariant = Goldenrod,
)

val DarkMountainBlue = Color(0xFF2E3D4A)
val DarkForestGreen = Color(0xFF2A3B2A)
val DarkStoneGray = Color(0xFF323437)
val DarkSunriseOrange = Color(0xFFCC8400)
val DarkSnowWhite = Color(0xFFDCDCDC)
val DarkEarthBrown = Color(0xFF5C3A1E)
val DarkGoldenrod = Color(0xFFB8860B)

val PeakDarkColorPalette = darkColors(
    primary = DarkMountainBlue,
    primaryVariant = DarkForestGreen,
    secondary = DarkSunriseOrange,
    background = DarkStoneGray,
    surface = DarkStoneGray,
    error = DarkEarthBrown,
    onPrimary = DarkSnowWhite,
    onSecondary = DarkSnowWhite,
    onBackground = DarkSnowWhite,
    onSurface = DarkSnowWhite,
    onError = DarkSnowWhite,
    secondaryVariant = DarkGoldenrod,
)