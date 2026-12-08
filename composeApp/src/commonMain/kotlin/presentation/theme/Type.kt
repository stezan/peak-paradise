package presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import peakparadise.resources.Res
import peakparadise.resources.barlow_semi_condensed_bold
import peakparadise.resources.barlow_semi_condensed_medium
import peakparadise.resources.barlow_semi_condensed_semibold
import peakparadise.resources.big_shoulders_display_black
import peakparadise.resources.big_shoulders_display_bold

private val Tight = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both)

/** Poster lettering and the set text beneath it. */
@Immutable
class PosterType(val lettering: FontFamily, val text: FontFamily) {

    /** The big lettered words across the sky. */
    fun display(size: TextUnit) = TextStyle(
        fontFamily = lettering,
        fontWeight = FontWeight.Black,
        fontSize = size,
        lineHeight = size * 0.86f,
        letterSpacing = (-0.005).em,
        lineHeightStyle = Tight,
    )

    /** Section headings, lettered like the poster. */
    fun heading(size: TextUnit = 48.sp) = TextStyle(
        fontFamily = lettering,
        fontWeight = FontWeight.Black,
        fontSize = size,
        lineHeight = size * 0.92f,
        letterSpacing = 0.01.em,
        lineHeightStyle = Tight,
    )

    /** Lettered values: dates, numbers in cells, the action bar. */
    fun lettered(size: TextUnit) = TextStyle(
        fontFamily = lettering,
        fontWeight = FontWeight.Bold,
        fontSize = size,
        lineHeight = size * 1.05f,
        letterSpacing = 0.03.em,
        fontFeatureSettings = "tnum",
        lineHeightStyle = Tight,
    )

    /** Tracked caps for edition marks, pins and the legend. */
    val label = TextStyle(
        fontFamily = text,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.14.em,
        fontFeatureSettings = "tnum",
    )

    val body = TextStyle(
        fontFamily = text,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.005.em,
        fontFeatureSettings = "tnum",
    )

    val bodySmall = body.copy(fontSize = 15.sp, lineHeight = 21.sp)

    val quote = TextStyle(
        fontFamily = text,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 29.sp,
        letterSpacing = 0.em,
    )
}

@Composable
fun rememberPosterType(): PosterType {
    val lettering = FontFamily(
        Font(Res.font.big_shoulders_display_black, FontWeight.Black),
        Font(Res.font.big_shoulders_display_bold, FontWeight.Bold),
    )
    val text = FontFamily(
        Font(Res.font.barlow_semi_condensed_medium, FontWeight.Medium),
        Font(Res.font.barlow_semi_condensed_semibold, FontWeight.SemiBold),
        Font(Res.font.barlow_semi_condensed_bold, FontWeight.Bold),
    )
    return PosterType(lettering, text)
}

val LocalType = staticCompositionLocalOf<PosterType> { error("PosterType not provided") }

/** True on wide (desktop) sheets, where the poster lays out in two columns. */
val LocalWide = staticCompositionLocalOf { false }
