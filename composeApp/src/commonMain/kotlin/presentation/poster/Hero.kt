package presentation.poster

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import domain.Day
import domain.Edition
import domain.Language
import domain.yearLabel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import peakparadise.resources.Res
import peakparadise.resources.photo_view_balcony_spring
import peakparadise.resources.photo_view_balcony_winter
import presentation.Copy
import presentation.theme.ExpoOut
import presentation.theme.Inks
import presentation.theme.LocalInks
import presentation.theme.LocalType

fun heroPhoto(edition: Edition): DrawableResource =
    if (edition == Edition.WINTER) Res.drawable.photo_view_balcony_winter else Res.drawable.photo_view_balcony_spring

/** How each edition lays its inks onto the three ranges. */
private class RangeInks(val far: Color, val farBand: Color, val shoulder: Color, val shoulderBand: Color, val slope: Color, val firs: Color)

private fun rangeInks(edition: Edition, inks: Inks) = when (edition) {
    Edition.WINTER -> RangeInks(
        far = inks.third, farBand = inks.paper,
        shoulder = inks.overprint, shoulderBand = inks.third,
        slope = inks.paper, firs = inks.overprint,
    )
    Edition.SUMMER -> RangeInks(
        far = inks.overprint, farBand = inks.paper,
        shoulder = inks.third, shoulderBand = inks.overprint,
        slope = inks.paper, firs = inks.third,
    )
}

/**
 * The poster itself: sky, lettering and the valley, printed in the current edition's inks.
 * The booking strip continues the bottom slope as the same paper.
 */
@Composable
fun PosterHero(
    edition: Edition,
    today: Day,
    copy: Copy,
    onEdition: (Edition) -> Unit,
    language: Language,
    onLanguage: (Language) -> Unit,
    height: Dp,
    wide: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val inks = LocalInks.current
    val type = LocalType.current
    val colors = rangeInks(edition, inks)

    // One load moment: the three ranges slide up into register, far to near.
    val layers = remember { List(3) { Animatable(if (reducedMotion) 1f else 0f) } }
    LaunchedEffect(Unit) {
        if (!reducedMotion) layers.forEachIndexed { i, a ->
            launch { kotlinx.coroutines.delay(120L * i); a.animateTo(1f, tween(1100, easing = ExpoOut)) }
        }
    }
    val lift = with(LocalDensity.current) { 44.dp.toPx() }

    BoxWithConstraints(modifier.fillMaxWidth().heightIn(min = height).background(inks.ink)) {
        val w = min(maxWidth, SheetMax)
        val titleSize = if (wide) min(w * 0.1f, 156.dp) else min(w * 0.235f, 96.dp)
        val gutter = if (wide) 48.dp else 20.dp

        // Spatter grain across the sky.
        Canvas(Modifier.matchParentSize()) {
            spatter(inks.paper.copy(alpha = 0.10f), inks.third.copy(alpha = 0.16f), 0f, size.height * 0.75f)
        }

        val minBand = if (wide) 300.dp else 230.dp
        androidx.compose.ui.layout.Layout(
            modifier = Modifier.fillMaxWidth(),
            content = {
          Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
          Column(Modifier.widthInMax(SheetMax)) {
            val editionMark = copy.edition(edition, edition.yearLabel(today))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = gutter).padding(top = if (wide) 26.dp else 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (wide) {
                    Txt(editionMark, type.label, inks.thirdOnInk, Modifier.weight(1f))
                    SeasonSwitch(edition, copy, reducedMotion, wide, onEdition)
                    Spacer(Modifier.width(12.dp))
                } else {
                    SeasonSwitch(edition, copy, reducedMotion, wide, onEdition)
                    Spacer(Modifier.weight(1f))
                }
                LanguageSwitch(language, copy, onLanguage)
            }
            // On a phone the header row only has room for the two switches; the edition mark drops below.
            if (!wide) Txt(editionMark, type.label, inks.thirdOnInk, Modifier.padding(horizontal = gutter).padding(top = 16.dp))

            val titleStyle = type.display(with(LocalDensity.current) { titleSize.toSp() })
            if (wide) {
                Txt("PEAK PARADISE", titleStyle, inks.paper, Modifier.padding(horizontal = gutter - 4.dp).padding(top = 22.dp))
            } else {
                Txt("PEAK\nPARADISE", titleStyle, inks.paper, Modifier.padding(horizontal = gutter - 3.dp).padding(top = 20.dp))
            }
            Txt(
                copy.place,
                type.lettered(if (wide) 34.sp else 26.sp).copy(letterSpacing = androidx.compose.ui.unit.TextUnit(0.22f, androidx.compose.ui.unit.TextUnitType.Em)),
                inks.thirdOnInk,
                Modifier.padding(horizontal = gutter).padding(top = if (wide) 18.dp else 14.dp),
            )
            Txt(
                copy.hook,
                if (wide) type.body else type.bodySmall,
                inks.paper.copy(alpha = 0.92f),
                Modifier.padding(horizontal = gutter).padding(top = 10.dp).widthIn(max = if (wide) 500.dp else 360.dp),
            )

          }
          }

            // The valley, printed edge to edge.
            // Open sky above the summits, so pin labels can hang there and point down at a peak.
            val skyAbove = if (wide) 14.dp else 44.dp
            BoxWithConstraints(Modifier.fillMaxWidth().padding(top = skyAbove)) {
                val bandH = maxHeight
                val fullW = maxWidth
                Canvas(Modifier.fillMaxSize()) {
                    val W = size.width
                    val H = size.height
                    fun dy(i: Int) = (1f - layers[i].value) * lift
                    translate(top = dy(0)) {
                        drawPath(ValDiSole.far.silhouette(0f, 0f, W, H, H + lift), colors.far)
                        drawPath(ValDiSole.far.crestBand(0f, 0f, W, H, snowLine = 0.30f, depth = 0.55f), colors.farBand)
                    }
                    translate(top = dy(1)) {
                        drawPath(ValDiSole.shoulder.silhouette(0f, 0f, W, H, H + lift), colors.shoulder)
                        drawPath(ValDiSole.shoulder.crestBand(0f, 0f, W, H, snowLine = 0.64f, depth = 0.35f), colors.shoulderBand)
                    }
                    translate(top = dy(2)) {
                        drawPath(ValDiSole.slope.silhouette(0f, 0f, W, H, H + lift), colors.slope)
                        firs(
                            colors.firs,
                            baseY = { x -> ValDiSole.slope.yAt(x) * H },
                            xs = listOf(0.05f, 0.09f, 0.13f, 0.86f, 0.9f, 0.95f),
                            height = (H * 0.16f).coerceAtMost(56f * density),
                        )
                    }
                }

              BoxWithConstraints(Modifier.align(Alignment.TopCenter).widthInMax(SheetMax).fillMaxHeight()) {
                val bandW = maxWidth
                // The photo, printed as a plate on the shoulder of the valley.
                // On short screens the plate shrinks with the valley instead of being squashed by it.
                val plateW = if (wide) min(min(bandW * 0.40f, 600.dp), bandH / 0.7f / 0.72f) else min(bandW * 0.48f, bandH * 0.8f / 0.7f)
                val plateH = plateW * 0.70f
                Plate(
                    heroPhoto(edition),
                    copy.heroPhotoDescription(edition),
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = -gutter, y = if (wide) -(plateH * 0.30f) else bandH * 0.16f)
                        .requiredSize(plateW, plateH),
                )

                // Each pin's stem ends on the point of the ridge it names. The ranges are drawn
                // across the full width while pins sit in the capped column, so convert between them.
                val columnLeft = (fullW - bandW) / 2
                fun pinAt(range: Range, x: Float) = Modifier.offset(
                    x = fullW * x - columnLeft - PinStemX,
                    y = (bandH * range.yAt(x) - PinHeight + 8.dp).coerceAtLeast(4.dp - skyAbove),
                )
                val pins = copy.heroPins(edition)
                Pin(pins[0], pinAt(ValDiSole.far, 0.19f))
                Pin(pins[1], pinAt(ValDiSole.shoulder, if (wide) 0.34f else 0.1f))
              }
            }
            },
        ) { measurables, constraints ->
            // The text sets its own height; the valley takes the rest of the poster, never less than its minimum.
            val loose = constraints.copy(minHeight = 0, maxHeight = androidx.compose.ui.unit.Constraints.Infinity)
            val text = measurables[0].measure(loose)
            val bandPx = maxOf(minBand.roundToPx(), height.roundToPx() - text.height)
            val band = measurables[1].measure(androidx.compose.ui.unit.Constraints.fixed(constraints.maxWidth, bandPx))
            layout(constraints.maxWidth, text.height + bandPx) {
                text.place(0, 0)
                band.place(0, text.height)
            }
        }
    }
}

/**
 * Winter | Summer, defaulting to the season the calendar is in. A block of the third ink slides
 * under the chosen season while the whole page reprints in its inks.
 */
@Composable
private fun SeasonSwitch(edition: Edition, copy: Copy, reducedMotion: Boolean, wide: Boolean, onEdition: (Edition) -> Unit) {
    val inks = LocalInks.current
    val duration = if (reducedMotion) 0 else 700
    val position by animateFloatAsState(
        if (edition == Edition.WINTER) 0f else 1f,
        tween(duration, easing = ExpoOut),
        label = "seasonThumb",
    )
    Row(
        Modifier
            .width(IntrinsicSize.Max)
            .border(1.5.dp, inks.thirdOnInk)
            .drawBehind {
                val half = size.width / 2
                drawRect(inks.thirdOnInk, topLeft = Offset(half * position, 0f), size = Size(half, size.height))
            }
            .selectableGroup(),
    ) {
        listOf(Edition.WINTER, Edition.SUMMER).forEach { e ->
            SeasonOption(e, copy, e == edition, duration, wide, Modifier.weight(1f)) { onEdition(e) }
        }
    }
}

@Composable
private fun SeasonOption(edition: Edition, copy: Copy, selected: Boolean, duration: Int, wide: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val inks = LocalInks.current
    val type = LocalType.current
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val color by animateColorAsState(if (selected) inks.ink else inks.thirdOnInk, tween(duration, easing = ExpoOut), label = "seasonLabel")
    Row(
        modifier
            .background(if (!selected && (hovered || focused)) inks.thirdOnInk.copy(alpha = 0.18f) else Color.Transparent)
            .then(if (focused) Modifier.border(2.dp, inks.paper) else Modifier)
            .hoverable(source)
            .selectable(selected, interactionSource = source, indication = null, role = Role.Tab, onClick = onClick)
            .pointerHoverIcon(PointerIcon.Hand)
            .padding(horizontal = if (wide) 14.dp else 10.dp, vertical = if (wide) 9.dp else 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        MarkIcon(if (edition == Edition.WINTER) Mark.Snowflake else Mark.Sun, color, size = if (wide) 16.dp else 14.dp)
        Txt(copy.seasonName(edition), type.label, color, Modifier.padding(start = if (wide) 8.dp else 6.dp))
    }
}

@Composable
private fun LanguageSwitch(language: Language, copy: Copy, onLanguage: (Language) -> Unit) {
    val inks = LocalInks.current
    Row(Modifier.border(1.5.dp, inks.thirdOnInk)) {
        LanguageOption("IT", copy.switchToItalian, language == Language.ITALIANO) { onLanguage(Language.ITALIANO) }
        LanguageOption("EN", copy.switchToEnglish, language == Language.ENGLISH) { onLanguage(Language.ENGLISH) }
    }
}

@Composable
private fun LanguageOption(code: String, name: String, selected: Boolean, onClick: () -> Unit) {
    val inks = LocalInks.current
    val type = LocalType.current
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    Box(
        Modifier
            .background(
                when {
                    selected -> inks.thirdOnInk
                    hovered || focused -> inks.thirdOnInk.copy(alpha = 0.18f)
                    else -> Color.Transparent
                }
            )
            .then(if (focused) Modifier.border(2.dp, inks.paper) else Modifier)
            .hoverable(source)
            .clickable(interactionSource = source, indication = null, role = Role.Tab, onClick = onClick)
            .pointerHoverIcon(PointerIcon.Hand)
            .semantics { contentDescription = name; this.selected = selected }
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Txt(code, type.label, if (selected) inks.ink else inks.thirdOnInk)
    }
}
