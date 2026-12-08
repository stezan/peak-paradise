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
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import domain.Day
import presentation.Copy
import presentation.theme.LocalInks
import presentation.theme.LocalType

/**
 * The date sheet: a paper slip laid over the poster, one month at a time.
 * Choosing an arrival moves straight on to the departure.
 */
@Composable
fun BoxScope.CalendarSheet(state: BookingState, copy: Copy, wide: Boolean) {
    val inks = LocalInks.current
    val type = LocalType.current
    val start = state.arrival ?: state.today
    var shownYear by remember { mutableStateOf(start.year) }
    var shownMonth by remember { mutableStateOf(start.month) }
    val canGoBack = shownYear > state.today.year || (shownYear == state.today.year && shownMonth > state.today.month)

    fun step(delta: Int) {
        val index = shownYear * 12 + (shownMonth - 1) + delta
        shownYear = index / 12
        shownMonth = index % 12 + 1
    }

    // Scrim: the poster dimmed under a wash of its own ink.
    Box(
        Modifier
            .fillMaxSize()
            .background(inks.ink.copy(alpha = 0.72f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { state.picking = null }
    )

    Column(
        Modifier
            .align(if (wide) Alignment.Center else Alignment.BottomCenter)
            .widthIn(max = 440.dp)
            .fillMaxWidth()
            .background(inks.paper)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        // The step is shown by lighting the cell being chosen, like the strip it came from.
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).border(2.dp, inks.ink)) {
                StepCell(copy.arrival, state.arrival?.let(copy::shortDate) ?: copy.pick, state.picking != DateField.Departure, Modifier.weight(1f)) {
                    state.picking = DateField.Arrival
                }
                StepCell(copy.departure, state.departure?.let(copy::shortDate) ?: copy.pick, state.picking == DateField.Departure, Modifier.weight(1f)) {
                    if (state.arrival != null) state.picking = DateField.Departure
                }
            }
            SquareButton(Mark.Close, copy.close, enabled = true) { state.picking = null }
        }
        Row(Modifier.padding(top = 14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Txt(copy.monthTitle(shownYear, shownMonth), type.heading(34.sp), inks.ink, Modifier.weight(1f))
            SquareButton(Mark.ChevronLeft, copy.previousMonth, enabled = canGoBack) { step(-1) }
            SquareButton(Mark.ChevronRight, copy.nextMonth, enabled = true) { step(1) }
        }
        Rule(inks.ink, Modifier.padding(top = 12.dp, bottom = 8.dp))

        Row(Modifier.fillMaxWidth()) {
            copy.weekdays.forEach { d ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Txt(d, type.label, inks.inkSoft)
                }
            }
        }

        val first = Day(shownYear, shownMonth, 1)
        val lead = first.dayOfWeek
        val days = Day.daysInMonth(shownYear, shownMonth)
        val cells = lead + days
        val rows = (cells + 6) / 7
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth().padding(top = 2.dp)) {
                for (c in 0 until 7) {
                    val n = r * 7 + c - lead + 1
                    Box(Modifier.weight(1f).aspectRatio(1.1f), contentAlignment = Alignment.Center) {
                        if (n in 1..days) DayCell(Day(shownYear, shownMonth, n), state)
                    }
                }
            }
        }

        Rule(inks.ink, Modifier.padding(top = 10.dp))
        val a = state.arrival
        val d = state.departure
        val summary = when {
            a == null -> ""
            d == null -> "${copy.shortDate(a)} – …"
            else -> "${copy.shortDate(a)} – ${copy.shortDate(d)} · ${copy.nights(a.nightsUntil(d))}"
        }
        Row(Modifier.padding(top = 12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Txt(summary.uppercase(), type.lettered(22.sp), inks.ink, Modifier.weight(1f))
            PosterButton(
                copy.done,
                onClick = { state.picking = null },
                kind = ButtonKind.Solid,
                enabled = d != null,
                height = 46.dp,
                trailing = null,
                fill = false,
            )
        }
    }
}

@Composable
private fun DayCell(day: Day, state: BookingState) {
    val inks = LocalInks.current
    val type = LocalType.current
    val past = day < state.today
    val a = state.arrival
    val d = state.departure
    val isEnd = day == a || day == d
    val inRange = a != null && d != null && day > a && day < d
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()

    val bg = when {
        isEnd -> inks.ink
        inRange -> inks.third.copy(alpha = 0.45f)
        hovered && !past -> inks.ink.copy(alpha = 0.1f)
        else -> Color.Transparent
    }
    val fg = when {
        isEnd -> inks.paper
        past -> inks.ink.copy(alpha = 0.28f)
        else -> inks.ink
    }
    Box(
        Modifier
            .fillMaxSize()
            .padding(1.dp)
            .background(bg)
            .then(if (focused) Modifier.border(2.dp, inks.ink) else Modifier)
            .hoverable(source, !past)
            .clickable(interactionSource = source, indication = null, enabled = !past, role = Role.Button) { state.choose(day) }
            .then(if (!past) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
            .semantics { contentDescription = "${day.day}/${day.month}/${day.year}" },
        contentAlignment = Alignment.Center,
    ) {
        Txt(day.day.toString(), type.lettered(20.sp), fg)
    }
}

@Composable
private fun SquareButton(mark: Mark, description: String, enabled: Boolean, onClick: () -> Unit) {
    val inks = LocalInks.current
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    Box(
        Modifier
            .padding(start = 6.dp)
            .size(40.dp)
            .border(2.dp, if (enabled) inks.ink else inks.ink.copy(alpha = 0.25f))
            .background(if (enabled && (hovered || focused)) inks.ink.copy(alpha = 0.1f) else Color.Transparent)
            .hoverable(source, enabled)
            .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .then(if (enabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        MarkIcon(mark, if (enabled) inks.ink else inks.ink.copy(alpha = 0.25f), 18.dp)
    }
}

@Composable
private fun StepCell(label: String, value: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val inks = LocalInks.current
    val type = LocalType.current
    Column(
        modifier
            .background(if (active) inks.ink else Color.Transparent)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Tab, onClick = onClick)
            .pointerHoverIcon(PointerIcon.Hand)
            .semantics { contentDescription = "$label: $value" }
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Txt(label, type.label.copy(fontSize = 11.sp), if (active) inks.paper else inks.ink)
        Txt(value.uppercase(), type.lettered(22.sp), if (active) inks.paper else inks.inkSoft, Modifier.padding(top = 2.dp))
    }
}
