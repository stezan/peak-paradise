package presentation.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import domain.Edition

/**
 * Each edition of the poster is printed in exactly four inks. Every other tone on the page
 * is an overprint of two of them, never a new colour.
 */
@Immutable
data class Inks(
    /** Sky and set type. */
    val ink: Color,
    /** The unprinted sheet. */
    val paper: Color,
    /** Glacier in winter, meadow in summer: shapes only, plus labels where it holds contrast. */
    val third: Color,
    /** Reserved for the booking action. Nowhere else. */
    val red: Color,
    /** The third ink when it can carry type on [ink]; paper when it can't. */
    val thirdOnInk: Color,
) {
    /** Ink printed over the third ink. */
    val overprint: Color get() = multiply(ink, third)

    /** Paper with a thin wash of ink, for quiet text on paper. */
    val inkSoft: Color get() = ink.copy(alpha = 0.78f)
}

private fun multiply(a: Color, b: Color) = Color(a.red * b.red, a.green * b.green, a.blue * b.blue, 1f)

val PosterRed = Color(0xFFC3322B)

val WinterInks = Inks(
    ink = Color(0xFF1E3A5C),
    paper = Color(0xFFEAF0F2),
    third = Color(0xFF7FB7CC),
    red = PosterRed,
    thirdOnInk = Color(0xFF7FB7CC),
)

val SummerInks = Inks(
    ink = Color(0xFF2B4F8F),
    paper = Color(0xFFEFF2E9),
    third = Color(0xFF6E9E3F),
    red = PosterRed,
    thirdOnInk = Color(0xFFEFF2E9),
)

fun inksFor(edition: Edition): Inks = if (edition == Edition.WINTER) WinterInks else SummerInks

val LocalInks = staticCompositionLocalOf { WinterInks }

val ExpoOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

/** Reprinting the page crossfades every ink at once. */
@Composable
fun animatedInks(edition: Edition, reducedMotion: Boolean): Inks {
    val target = inksFor(edition)
    val spec = tween<Color>(durationMillis = if (reducedMotion) 0 else 700, easing = ExpoOut)
    return Inks(
        ink = animateColorAsState(target.ink, spec, label = "ink").value,
        paper = animateColorAsState(target.paper, spec, label = "paper").value,
        third = animateColorAsState(target.third, spec, label = "third").value,
        red = target.red,
        thirdOnInk = animateColorAsState(target.thirdOnInk, spec, label = "thirdOnInk").value,
    )
}
