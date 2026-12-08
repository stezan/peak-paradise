package presentation.poster

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import presentation.theme.LocalInks
import presentation.theme.LocalType

@Composable
fun Txt(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    BasicText(text = text, style = style.copy(color = color), modifier = modifier)
}

/** A photo printed as a plate: the sheet shows through as a border, the image is never recoloured. */
@Composable
fun Plate(
    photo: DrawableResource,
    description: String,
    modifier: Modifier = Modifier,
    border: Dp = 6.dp,
    borderColor: Color = LocalInks.current.paper,
) {
    Box(
        modifier
            .background(borderColor)
            .padding(border)
            .background(LocalInks.current.overprint)
    ) {
        Image(
            painter = painterResource(photo),
            contentDescription = description,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/** Where a pin's stem sits, measured from the pin's top-left corner: its centre line and its tip. */
val PinStemX = 10.dp
val PinHeight = 34.dp

/** A label pinned to the drawing, with a short stem down to the spot it names. */
@Composable
fun Pin(text: String, modifier: Modifier = Modifier, background: Color = LocalInks.current.paper, color: Color = LocalInks.current.ink) {
    Column(modifier) {
        Txt(
            text,
            LocalType.current.label,
            color,
            Modifier.background(background).padding(horizontal = 7.dp, vertical = 4.dp),
        )
        Box(Modifier.padding(start = 9.dp).width(2.dp).height(10.dp).background(background))
    }
}

/** The printer's legend: specs in one fixed format, ruled underneath. */
@Composable
fun Legend(items: List<String>, color: Color, modifier: Modifier = Modifier) {
    Column(modifier) {
        Txt(items.joinToString("  ·  ") { it.uppercase().replace(' ', '\u00A0') }, LocalType.current.label, color)
        Box(Modifier.padding(top = 9.dp).fillMaxWidth().height(2.dp).background(color))
    }
}

enum class ButtonKind { Action, Solid, Outline }

/**
 * Every button on the poster. [ButtonKind.Action] is the only thing printed in red.
 * Disabled actions stay unlit: an ink outline, no red.
 */
@Composable
fun PosterButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Solid,
    enabled: Boolean = true,
    onColor: Color = LocalInks.current.ink,
    height: Dp = 54.dp,
    textSize: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
    trailing: Mark? = Mark.ArrowRight,
    /** Spread label and mark across the button's width; off for buttons that size to their label. */
    fill: Boolean = true,
) {
    val inks = LocalInks.current
    val type = LocalType.current
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()

    val (bg, fg, outline) = when {
        !enabled -> Triple(Color.Transparent, onColor.copy(alpha = 0.5f), onColor.copy(alpha = 0.35f))
        kind == ButtonKind.Action -> Triple(if (hovered || pressed) multiplyRed(inks.red) else inks.red, Color.White, Color.Transparent)
        kind == ButtonKind.Solid -> Triple(onColor, if (onColor == inks.ink) inks.paper else inks.ink, Color.Transparent)
        else -> Triple(if (hovered || pressed) onColor.copy(alpha = 0.12f) else Color.Transparent, onColor, onColor)
    }
    val size = if (textSize == androidx.compose.ui.unit.TextUnit.Unspecified) (if (height >= 52.dp) 26 else 20).let { androidx.compose.ui.unit.TextUnit(it.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp) } else textSize

    Box(
        modifier
            .heightIn(min = height)
            .then(if (focused) Modifier.border(3.dp, if (kind == ButtonKind.Action) inks.ink else onColor).padding(3.dp) else Modifier)
            .background(bg)
            .then(if (outline != Color.Transparent) Modifier.border(2.dp, outline) else Modifier)
            .hoverable(source, enabled)
            .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .then(if (enabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
            .semantics { contentDescription = text }
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            if (fill) Modifier.fillMaxWidth() else Modifier,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Txt(text.uppercase(), type.lettered(size), fg, Modifier.weight(1f, fill = false))
            if (trailing != null) MarkIcon(trailing, fg, if (height >= 52.dp) 24.dp else 18.dp, Modifier.padding(start = 12.dp))
        }
    }
}

private fun multiplyRed(red: Color) = Color(red.red * 0.86f, red.green * 0.86f, red.blue * 0.86f, 1f)

/** An inline text link: underlined, hand cursor, thicker underline on hover. */
@Composable
fun TextLink(text: String, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier, style: TextStyle = LocalType.current.bodySmall) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    Txt(
        text,
        style.copy(textDecoration = TextDecoration.Underline),
        color,
        modifier
            .then(if (focused) Modifier.border(2.dp, color).padding(horizontal = 2.dp) else Modifier)
            .hoverable(source)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
            .pointerHoverIcon(PointerIcon.Hand)
            .then(if (hovered) Modifier.background(color.copy(alpha = 0.12f)) else Modifier),
    )
}

/**
 * The top edge of a section: the colour above is cut along a ridge line, so each section
 * reads as the next, lower layer of the valley.
 */
@Composable
fun RidgeEdge(above: Color, below: Color, seed: Int, modifier: Modifier = Modifier, height: Dp = 64.dp) {
    val range = remember(seed) { ValDiSole.edge(seed) }
    Canvas(modifier.fillMaxWidth().height(height)) {
        drawRect(below)
        drawPath(
            androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, 0f)
                lineTo(0f, range.yAt(0f) * size.height)
                for (i in 1..60) {
                    val x = i / 60f
                    lineTo(x * size.width, range.yAt(x) * size.height)
                }
                lineTo(size.width, 0f)
                close()
            },
            above,
        )
    }
}

/** Section frame: background, ridge edge on top, centred content column. */
@Composable
fun Section(
    background: Color,
    above: Color,
    seed: Int,
    wide: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier.fillMaxWidth().background(background)) {
        RidgeEdge(above = above, below = background, seed = seed, height = if (wide) 88.dp else 56.dp)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Box(
                Modifier
                    .widthInMax(SheetMax)
                    .padding(horizontal = if (wide) 48.dp else 20.dp)
                    .padding(top = if (wide) 40.dp else 28.dp, bottom = if (wide) 96.dp else 64.dp)
            ) { content() }
        }
    }
}

/** The widest the poster's content column grows; the inks still run full-bleed. */
val SheetMax = 1344.dp

fun Modifier.widthInMax(max: Dp) = this.widthIn(max = max).fillMaxWidth()

/** A full ruled line in the given colour. */
@Composable
fun Rule(color: Color, modifier: Modifier = Modifier, thickness: Dp = 2.dp) {
    Box(modifier.fillMaxWidth().height(thickness).drawBehind { drawRect(color) })
}
