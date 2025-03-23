// Define a custom color palette
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import presentation.theme.PeakShapes
import presentation.theme.PeakTypography

@Composable
fun PeakTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) {
        PeakDarkColorPalette
    } else {
        PeakColorPalette
    }

    MaterialTheme(
        colors = colors,
        typography = PeakTypography,
        shapes = PeakShapes,
        content = content
    )
}