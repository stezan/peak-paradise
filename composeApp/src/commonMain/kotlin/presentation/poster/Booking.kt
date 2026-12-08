package presentation.poster

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import domain.Contact
import domain.Day
import platform.encodeUriComponent
import platform.openUrl
import presentation.Copy
import presentation.theme.LocalInks
import presentation.theme.LocalType

enum class DateField { Arrival, Departure }

/** One booking enquiry, shared by the strip at the top and the strip at the close. */
@Stable
class BookingState(val today: Day) {
    var arrival by mutableStateOf<Day?>(null)
        private set
    var departure by mutableStateOf<Day?>(null)
        private set
    var guests by mutableIntStateOf(2)
        private set

    /** Which date the calendar sheet is choosing, or null when it is closed. */
    var picking by mutableStateOf<DateField?>(null)

    val valid: Boolean
        get() {
            val a = arrival ?: return false
            val d = departure ?: return false
            return a >= today && d > a && guests in 1..Contact.CAPACITY
        }

    fun choose(day: Day) {
        if (day < today) return
        val a = arrival
        when {
            picking == DateField.Arrival || a == null -> {
                arrival = day
                if (departure?.let { it <= day } == true) departure = null
                picking = DateField.Departure
            }
            day <= a -> {
                arrival = day
                departure = null
                picking = DateField.Departure
            }
            else -> departure = day
        }
    }

    fun changeGuests(delta: Int) {
        guests = (guests + delta).coerceIn(1, Contact.CAPACITY)
    }

    fun whatsAppUrl(copy: Copy): String? {
        if (!valid) return null
        val text = copy.whatsAppMessage(arrival!!, departure!!, guests)
        return "https://wa.me/${Contact.WHATSAPP_NUMBER}?text=${encodeUriComponent(text)}"
    }
}

/**
 * The booking strip printed at the foot of the poster: dates and guests in ruled cells,
 * and the WhatsApp action, unlit until the enquiry is complete.
 */
@Composable
fun BookingStrip(
    state: BookingState,
    copy: Copy,
    wide: Boolean,
    modifier: Modifier = Modifier,
    showLegend: Boolean = true,
) {
    val inks = LocalInks.current
    val type = LocalType.current
    val helper = when {
        state.arrival == null -> copy.needDates
        state.departure == null -> copy.needDeparture
        else -> copy.ready
    }

    androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
    val narrow = maxWidth < 340.dp
    Column {
        if (showLegend) Legend(copy.legend, inks.ink)

        val cells = @Composable { cellModifier: Modifier ->
            Row(cellModifier.height(IntrinsicSize.Min).border(2.dp, inks.ink)) {
                DateCell(copy.arrival, state.arrival?.let(copy::shortDate) ?: copy.pick, state.arrival != null, Modifier.weight(1f)) {
                    state.picking = DateField.Arrival
                }
                VRule()
                DateCell(copy.departure, state.departure?.let(copy::shortDate) ?: copy.pick, state.departure != null, Modifier.weight(1f)) {
                    state.picking = if (state.arrival == null) DateField.Arrival else DateField.Departure
                }
                VRule()
                GuestsCell(state, copy, Modifier.width(if (wide) 168.dp else 118.dp))
            }
        }
        val action = @Composable { actionModifier: Modifier ->
            PosterButton(
                text = copy.sendWhatsApp,
                onClick = { state.whatsAppUrl(copy)?.let { openUrl(it, newTab = true) } },
                kind = ButtonKind.Action,
                enabled = state.valid,
                modifier = actionModifier,
                height = if (wide) 64.dp else 54.dp,
                textSize = if (narrow) 22.sp else androidx.compose.ui.unit.TextUnit.Unspecified,
            )
        }

        if (wide) {
            Row(Modifier.padding(top = 14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                cells(Modifier.weight(1.25f))
                action(Modifier.padding(start = 14.dp).weight(1f).height(68.dp))
            }
        } else {
            cells(Modifier.padding(top = 12.dp).fillMaxWidth())
            action(Modifier.padding(top = 10.dp).fillMaxWidth())
        }

        Row(
            Modifier.padding(top = 9.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Txt(helper, type.bodySmall.copy(fontSize = 14.sp, lineHeight = 18.sp), inks.inkSoft, Modifier.weight(1f))
        }
        Row(
            Modifier.padding(top = 6.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MarkIcon(Mark.Star, inks.ink, 14.dp)
                Txt(copy.rating, type.label, inks.ink, Modifier.padding(start = 6.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                TextLink(copy.call, inks.ink, { openUrl(Contact.PHONE_URI, newTab = false) }, style = type.label)
                TextLink(copy.email, inks.ink, {
                    openUrl("mailto:${Contact.EMAIL}?subject=${encodeUriComponent(copy.emailSubject)}", newTab = false)
                }, style = type.label)
            }
        }
    }
    }
}

@Composable
private fun VRule() {
    Box(Modifier.width(2.dp).fillMaxHeight().background(LocalInks.current.ink))
}

@Composable
private fun DateCell(label: String, value: String, filled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val inks = LocalInks.current
    val type = LocalType.current
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    Column(
        modifier
            .fillMaxHeight()
            .background(if (hovered || focused) inks.ink.copy(alpha = 0.08f) else Color.Transparent)
            .then(if (focused) Modifier.border(2.dp, inks.ink) else Modifier)
            .hoverable(source)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
            .pointerHoverIcon(PointerIcon.Hand)
            .semantics { contentDescription = "$label: $value" }
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Txt(label, type.label.copy(fontSize = 11.sp), inks.ink)
        Txt(value.uppercase(), type.lettered(26.sp), if (filled) inks.ink else inks.inkSoft, Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun GuestsCell(state: BookingState, copy: Copy, modifier: Modifier) {
    val inks = LocalInks.current
    val type = LocalType.current
    Column(modifier.fillMaxHeight().padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 6.dp)) {
        Txt(copy.guests, type.label.copy(fontSize = 11.sp), inks.ink)
        Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Stepper(Mark.Minus, copy.fewerGuests, enabled = state.guests > 1) { state.changeGuests(-1) }
            Txt(state.guests.toString(), type.lettered(26.sp), inks.ink, Modifier.padding(horizontal = 4.dp))
            Stepper(Mark.Plus, copy.moreGuests, enabled = state.guests < Contact.CAPACITY) { state.changeGuests(1) }
        }
    }
}

@Composable
private fun Stepper(mark: Mark, description: String, enabled: Boolean, onClick: () -> Unit) {
    val inks = LocalInks.current
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    Box(
        Modifier
            .size(32.dp)
            .background(if (enabled && (hovered || focused)) inks.ink.copy(alpha = 0.12f) else Color.Transparent)
            .then(if (focused) Modifier.border(2.dp, inks.ink) else Modifier)
            .hoverable(source, enabled)
            .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .then(if (enabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        MarkIcon(mark, if (enabled) inks.ink else inks.ink.copy(alpha = 0.3f), 18.dp)
    }
}
