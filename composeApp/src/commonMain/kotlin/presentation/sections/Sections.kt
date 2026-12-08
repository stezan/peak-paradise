package presentation.sections

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import domain.Contact
import domain.Edition
import domain.Language
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource
import peakparadise.resources.Res
import peakparadise.resources.photo_balcony_door_view
import peakparadise.resources.photo_bathroom_1
import peakparadise.resources.photo_bedroom_double_1
import peakparadise.resources.photo_bedroom_single_2
import peakparadise.resources.photo_kitchen_table
import peakparadise.resources.photo_living_room_wide
import peakparadise.resources.photo_view_balcony_winter
import peakparadise.resources.photo_view_valley_summer
import peakparadise.resources.photo_view_window_valley
import platform.copyToClipboard
import platform.encodeUriComponent
import platform.openUrl
import presentation.Copy
import presentation.Quotes
import presentation.poster.BookingState
import presentation.poster.BookingStrip
import presentation.poster.ButtonKind
import presentation.poster.Legend
import presentation.poster.Pin
import presentation.poster.Plate
import presentation.poster.PosterButton
import presentation.poster.RidgeEdge
import presentation.poster.Rule
import presentation.poster.Section
import presentation.poster.TextLink
import presentation.poster.Txt
import presentation.poster.ValDiSole
import presentation.poster.spatter
import presentation.theme.LocalInks
import presentation.theme.LocalType
import presentation.theme.inksFor

@Composable
private fun Heading(text: String, color: Color, wide: Boolean, modifier: Modifier = Modifier) {
    Txt(text, LocalType.current.heading(if (wide) 72.sp else 48.sp), color, modifier)
}

private val RoomPhotos = listOf(
    Res.drawable.photo_living_room_wide,
    Res.drawable.photo_kitchen_table,
    Res.drawable.photo_bedroom_double_1,
    Res.drawable.photo_bedroom_single_2,
    Res.drawable.photo_bathroom_1,
    Res.drawable.photo_balcony_door_view,
)

/**
 * The rooms as one printed plate, not a gallery: the room names are pins along the sheet,
 * and choosing one prints that room into the plate.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun HouseSection(copy: Copy, wide: Boolean) {
    val inks = LocalInks.current
    val type = LocalType.current
    var room by remember { mutableStateOf(0) }

    val text = @Composable { m: Modifier ->
        Column(m) {
            Heading(copy.houseHeading, inks.paper, wide)
            Txt(copy.houseBody, type.body, inks.paper.copy(alpha = 0.92f), Modifier.padding(top = 18.dp).widthIn(max = 640.dp))
            Legend(copy.legend, inks.thirdOnInk, Modifier.padding(top = 28.dp))
            Txt(copy.houseIncluded, type.bodySmall, inks.paper.copy(alpha = 0.86f), Modifier.padding(top = 12.dp))
            androidx.compose.foundation.layout.FlowRow(
                Modifier.padding(top = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                copy.rooms.forEachIndexed { i, name -> RoomPin(name, i == room) { room = i } }
            }
        }
    }
    val plates = @Composable { m: Modifier ->
        Box(m) {
            Plate(
                RoomPhotos[room],
                copy.rooms[room].lowercase().replaceFirstChar { it.uppercase() },
                Modifier.fillMaxWidth().aspectRatio(4f / 3f),
                border = if (wide) 8.dp else 6.dp,
            )
            Pin(copy.rooms[room], Modifier.offset(x = 16.dp, y = 16.dp), background = inks.paper, color = inks.ink)
        }
    }

    Section(background = inks.ink, above = inks.paper, seed = 11, wide = wide) {
        if (wide) {
            Row(horizontalArrangement = Arrangement.spacedBy(56.dp)) {
                text(Modifier.weight(0.9f))
                plates(Modifier.weight(1.1f).padding(top = 12.dp))
            }
        } else {
            Column {
                text(Modifier.fillMaxWidth())
                plates(Modifier.padding(top = 24.dp).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun RoomPin(name: String, selected: Boolean, onClick: () -> Unit) {
    val inks = LocalInks.current
    val type = LocalType.current
    val source = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    Txt(
        name,
        type.label,
        if (selected) inks.ink else inks.paper,
        Modifier
            .background(if (selected) inks.paper else if (hovered || focused) inks.paper.copy(alpha = 0.16f) else Color.Transparent)
            .border(1.5.dp, if (selected) inks.paper else inks.paper.copy(alpha = 0.6f))
            .hoverable(source)
            .clickable(interactionSource = source, indication = null, role = androidx.compose.ui.semantics.Role.Tab, onClick = onClick)
            .pointerHoverIcon(androidx.compose.ui.input.pointer.PointerIcon.Hand)
            .then(if (focused) Modifier.border(3.dp, inks.thirdOnInk) else Modifier)
            .padding(horizontal = 10.dp, vertical = 7.dp),
    )
}

@Composable
fun SeasonsSection(copy: Copy, current: Edition, wide: Boolean, onPrint: (Edition) -> Unit) {
    val inks = LocalInks.current
    val type = LocalType.current
    Section(background = inks.paper, above = inks.ink, seed = 23, wide = wide) {
        Column {
            Heading(copy.seasonsHeading, inks.ink, wide)
            Txt(copy.seasonsBody, type.body, inks.inkSoft, Modifier.padding(top = 18.dp).widthIn(max = 640.dp))
            val cards = listOf(current, current.other)
            if (wide) {
                Row(Modifier.padding(top = 36.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    cards.forEach { e -> EditionCard(e, e == current, copy, wide, onPrint, Modifier.weight(1f)) }
                }
            } else {
                cards.forEach { e -> EditionCard(e, e == current, copy, wide, onPrint, Modifier.padding(top = 24.dp).fillMaxWidth()) }
            }
        }
    }
}

/** A small print of one edition, in that edition's own inks. */
@Composable
private fun EditionCard(edition: Edition, current: Boolean, copy: Copy, wide: Boolean, onPrint: (Edition) -> Unit, modifier: Modifier) {
    val own = inksFor(edition)
    val type = LocalType.current
    CompositionLocalProvider(LocalInks provides own) {
        Column(modifier.background(own.ink)) {
            Box(Modifier.fillMaxWidth().height(if (wide) 300.dp else 270.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    spatter(own.paper.copy(alpha = 0.10f), own.third.copy(alpha = 0.16f), 0f, size.height * 0.6f, seed = edition.ordinal + 3)
                    val top = size.height * 0.42f
                    val h = size.height - top
                    if (edition == Edition.WINTER) {
                        drawPath(ValDiSole.far.silhouette(0f, top, size.width, h, size.height), own.third)
                        drawPath(ValDiSole.far.crestBand(0f, top, size.width, h, 0.3f, 0.55f), own.paper)
                        drawPath(ValDiSole.shoulder.silhouette(0f, top, size.width, h, size.height), own.overprint)
                    } else {
                        drawPath(ValDiSole.far.silhouette(0f, top, size.width, h, size.height), own.overprint)
                        drawPath(ValDiSole.far.crestBand(0f, top, size.width, h, 0.2f, 0.5f), own.paper)
                        drawPath(ValDiSole.shoulder.silhouette(0f, top, size.width, h, size.height), own.third)
                    }
                }
                Txt(copy.seasonName(edition), type.display(if (wide) 88.sp else 64.sp), own.paper, Modifier.padding(20.dp))
                Column(Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 20.dp).fillMaxWidth(0.4f)) {
                    if (current) Pin(copy.printingNow, Modifier.align(Alignment.End).wrapContentWidth(Alignment.End, unbounded = true).padding(end = 10.dp))
                    Plate(
                        if (edition == Edition.WINTER) Res.drawable.photo_view_balcony_winter else Res.drawable.photo_view_valley_summer,
                        copy.heroPhotoDescription(edition),
                        Modifier.fillMaxWidth().aspectRatio(4f / 3f),
                        border = 5.dp,
                    )
                }
            }
            Column(Modifier.padding(horizontal = 20.dp).padding(top = 6.dp, bottom = 20.dp)) {
                Txt(copy.seasonMonths(edition), type.lettered(20.sp), own.thirdOnInk, Modifier.padding(top = 12.dp, bottom = 8.dp))
                Rule(own.paper.copy(alpha = 0.35f), thickness = 1.dp)
                copy.seasonFacts(edition).forEach { fact ->
                    Txt(fact, type.bodySmall, own.paper, Modifier.padding(vertical = 10.dp))
                    Rule(own.paper.copy(alpha = 0.35f), thickness = 1.dp)
                }
                if (!current) {
                    PosterButton(
                        copy.printOther(edition),
                        onClick = { onPrint(edition) },
                        kind = ButtonKind.Outline,
                        onColor = own.paper,
                        height = 50.dp,
                        modifier = Modifier.padding(top = 18.dp).fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun ReviewsSection(copy: Copy, wide: Boolean) {
    val inks = LocalInks.current
    val type = LocalType.current
    Section(background = inks.overprint, above = inks.paper, seed = 37, wide = wide) {
        Column {
            Heading(copy.reviewsHeading, inks.paper, wide)
            Txt(copy.reviewsIntro, type.body, inks.paper.copy(alpha = 0.92f), Modifier.padding(top = 18.dp))
            val rows = if (wide) Quotes.chunked(2) else Quotes.map { listOf(it) }
            rows.forEach { row ->
                Row(Modifier.padding(top = if (wide) 40.dp else 28.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(48.dp)) {
                    row.forEach { q ->
                        Column(Modifier.weight(1f)) {
                            Txt("“", type.display(64.sp), inks.thirdOnInk, Modifier.height(34.dp))
                            Txt(copy.quoteText(q), type.quote, inks.paper, Modifier.padding(top = 4.dp))
                            Txt(copy.quoteByline(q), type.label, inks.thirdOnInk, Modifier.padding(top = 12.dp))
                            if (copy.language == Language.ENGLISH) Txt(copy.translatedNote, type.bodySmall.copy(fontSize = 13.sp), inks.paper.copy(alpha = 0.72f), Modifier.padding(top = 2.dp))
                        }
                    }
                    if (row.size == 1 && wide) Box(Modifier.weight(1f))
                }
            }
            TextLink(copy.readAllReviews, inks.paper, { openUrl(Contact.AIRBNB_URL, newTab = true) }, Modifier.padding(top = 40.dp), style = type.body)
        }
    }
}

@Composable
fun WhereSection(copy: Copy, wide: Boolean) {
    val inks = LocalInks.current
    val type = LocalType.current
    Section(background = inks.paper, above = inks.overprint, seed = 41, wide = wide) {
        val details = @Composable { m: Modifier ->
            Column(m) {
                Heading(copy.whereHeading, inks.ink, wide)
                SelectionContainer {
                    Column(Modifier.padding(top = 22.dp)) {
                        copy.addressLines.forEach { line ->
                            Txt(line, type.display(if (wide) 56.sp else 40.sp).copy(lineHeight = if (wide) 64.sp else 46.sp, lineHeightStyle = null), inks.ink)
                        }
                    }
                }
                Column(Modifier.padding(top = 26.dp)) {
                    copy.whereFacts.forEach { (name, value) ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Txt(name, type.body, inks.ink, Modifier.weight(1f))
                            Txt(value.uppercase(), type.lettered(22.sp), inks.ink)
                        }
                        Rule(inks.ink)
                    }
                }
                PosterButton(copy.openMaps, { openUrl(Contact.MAPS_URL, newTab = true) }, kind = ButtonKind.Outline, height = 50.dp, modifier = Modifier.padding(top = 26.dp))
            }
        }
        if (wide) {
            Row(horizontalArrangement = Arrangement.spacedBy(56.dp)) {
                details(Modifier.weight(1f))
                Plate(Res.drawable.photo_view_window_valley, copy.windowPhoto, Modifier.weight(0.8f).aspectRatio(0.75f), borderColor = inks.ink)
            }
        } else {
            Column {
                details(Modifier.fillMaxWidth())
                Plate(Res.drawable.photo_view_window_valley, copy.windowPhoto, Modifier.padding(top = 32.dp).fillMaxWidth().aspectRatio(0.9f), borderColor = inks.ink)
            }
        }
    }
}

@Composable
fun CloseSection(copy: Copy, booking: BookingState, wide: Boolean) {
    val inks = LocalInks.current
    val type = LocalType.current
    Section(background = inks.ink, above = inks.paper, seed = 53, wide = wide) {
        Column {
            Heading(copy.closeHeading, inks.paper, wide)
            Box(Modifier.padding(top = 26.dp).fillMaxWidth().background(inks.paper).padding(if (wide) 28.dp else 18.dp)) {
                BookingStrip(booking, copy, wide, showLegend = true)
            }
            Row(Modifier.padding(top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Txt(copy.closeAlternatives.trim(), type.bodySmall, inks.paper.copy(alpha = 0.9f))
                    Row {
                        TextLink(Contact.PHONE_DISPLAY, inks.paper, { openUrl(Contact.PHONE_URI, newTab = false) })
                        Txt(copy.closeOrEmail, type.bodySmall, inks.paper.copy(alpha = 0.9f))
                        TextLink(Contact.EMAIL, inks.paper, {
                            openUrl("mailto:${Contact.EMAIL}?subject=${encodeUriComponent(copy.emailSubject)}", newTab = false)
                        })
                    }
                }
            }
        }
    }
}

@Composable
fun GuestsSection(copy: Copy, wide: Boolean) {
    val inks = LocalInks.current
    val type = LocalType.current
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) { if (copied) { delay(2000); copied = false } }

    Section(background = inks.paper, above = inks.ink, seed = 67, wide = wide) {
        Column {
            Txt(copy.guestsHeading, type.heading(if (wide) 44.sp else 36.sp), inks.ink)
            Rule(inks.ink, Modifier.padding(top = 18.dp))
            val blocks: List<@Composable (Modifier) -> Unit> = listOf(
                { m ->
                    Column(m) {
                        Txt(copy.guestsArriveTitle.uppercase(), type.label, inks.ink)
                        SelectionContainer { Txt(copy.guestsArriveBody, type.bodySmall, inks.ink, Modifier.padding(top = 8.dp)) }
                        TextLink(copy.openMaps, inks.ink, { openUrl(Contact.MAPS_URL, newTab = true) }, Modifier.padding(top = 8.dp))
                    }
                },
                { m ->
                    Column(m) {
                        Txt(copy.wifiTitle.uppercase(), type.label, inks.ink)
                        SelectionContainer {
                            Column {
                                Txt("${copy.wifiNetwork}: ${Contact.WIFI_NETWORK}", type.bodySmall, inks.ink, Modifier.padding(top = 8.dp))
                                Txt("${copy.wifiPassword}: ${Contact.WIFI_PASSWORD}", type.bodySmall, inks.ink, Modifier.padding(top = 2.dp))
                            }
                        }
                        PosterButton(
                            if (copied) copy.copied else copy.copyPassword,
                            onClick = { copyToClipboard(Contact.WIFI_PASSWORD); copied = true },
                            kind = ButtonKind.Outline,
                            height = 40.dp,
                            trailing = null,
                            fill = false,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                    }
                },
                { m ->
                    Column(m) {
                        Txt(copy.heatingTitle.uppercase(), type.label, inks.ink)
                        Txt(copy.heatingBody, type.bodySmall, inks.ink, Modifier.padding(top = 8.dp))
                    }
                },
                { m ->
                    Column(m) {
                        Txt(copy.helpTitle.uppercase(), type.label, inks.ink)
                        TextLink(Contact.PHONE_DISPLAY, inks.ink, { openUrl(Contact.PHONE_URI, newTab = false) }, Modifier.padding(top = 8.dp))
                    }
                },
            )
            if (wide) {
                Row(Modifier.padding(top = 22.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    blocks.forEach { it(Modifier.weight(1f)) }
                }
            } else {
                blocks.forEach { block ->
                    block(Modifier.padding(top = 20.dp).fillMaxWidth())
                }
            }
        }
    }
}

@Composable
fun Footer(copy: Copy, wide: Boolean) {
    val inks = LocalInks.current
    Column(Modifier.fillMaxWidth().background(inks.ink)) {
        RidgeEdge(above = inks.paper, below = inks.ink, seed = 79, height = if (wide) 72.dp else 48.dp)
        Txt(
            copy.footer,
            LocalType.current.label,
            inks.paper.copy(alpha = 0.8f),
            Modifier.padding(horizontal = if (wide) 48.dp else 20.dp).padding(top = 12.dp, bottom = 32.dp),
        )
    }
}
