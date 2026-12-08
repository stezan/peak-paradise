import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import domain.Day
import domain.Edition
import domain.LanguageManager
import org.kodein.di.compose.rememberInstance
import org.kodein.di.compose.withDI
import platform.prefersReducedMotion
import presentation.Copy
import presentation.poster.BookingState
import presentation.poster.BookingStrip
import presentation.poster.CalendarSheet
import presentation.poster.PosterHero
import presentation.poster.SheetMax
import platform.frameHeightOverride
import presentation.sections.CloseSection
import presentation.sections.Footer
import presentation.sections.GuestsSection
import presentation.sections.HouseSection
import presentation.sections.ReviewsSection
import presentation.sections.SeasonsSection
import presentation.sections.WhereSection
import presentation.theme.LocalInks
import presentation.theme.LocalType
import presentation.theme.LocalWide
import presentation.theme.animatedInks
import presentation.theme.rememberPosterType

@Composable
fun App() = withDI(appModule) {
    val languageManager by rememberInstance<LanguageManager>()
    val language by languageManager.selectedLanguage.collectAsState()
    val copy = remember(language) { Copy(language) }

    val today = remember { Day.today() }
    val reducedMotion = remember { prefersReducedMotion() }
    // The calendar picks the edition; "Ristampa" in Due stagioni can print the other one.
    var edition by remember { mutableStateOf(Edition.forDay(today)) }
    val booking = remember { BookingState(today) }

    val inks = animatedInks(edition, reducedMotion)
    val type = rememberPosterType()

    BoxWithConstraints(Modifier.fillMaxSize().background(inks.ink)) {
        val wide = maxWidth >= 900.dp
        // ?vh=844 pins the poster to a phone-height frame so a tall capture shows every section.
        val viewportHeight = frameHeightOverride()?.dp ?: maxHeight
        val stripHeight = if (wide) 196.dp else 252.dp

        CompositionLocalProvider(
            LocalInks provides inks,
            LocalType provides type,
            LocalWide provides wide,
            LocalTextSelectionColors provides TextSelectionColors(handleColor = inks.ink, backgroundColor = inks.third.copy(alpha = 0.5f)),
        ) {
            LazyColumn(Modifier.fillMaxSize()) {
                item(key = "poster") {
                    PosterHero(
                        edition = edition,
                        today = today,
                        copy = copy,
                        language = language,
                        onLanguage = languageManager::setLanguage,
                        height = (viewportHeight - stripHeight).coerceAtLeast(if (wide) 520.dp else 440.dp),
                        wide = wide,
                        reducedMotion = reducedMotion,
                    )
                }
                item(key = "strip") {
                    Box(Modifier.fillMaxWidth().background(inks.paper), contentAlignment = Alignment.TopCenter) {
                        BookingStrip(
                            booking,
                            copy,
                            wide,
                            Modifier
                                .widthIn(max = SheetMax)
                                .fillMaxWidth()
                                .padding(horizontal = if (wide) 48.dp else 20.dp)
                                .padding(top = 6.dp, bottom = if (wide) 24.dp else 18.dp),
                        )
                    }
                }
                item(key = "house") { HouseSection(copy, wide) }
                item(key = "seasons") { SeasonsSection(copy, edition, wide) { edition = it } }
                item(key = "reviews") { ReviewsSection(copy, wide) }
                item(key = "where") { WhereSection(copy, wide) }
                item(key = "close") { CloseSection(copy, booking, wide) }
                item(key = "guests") { GuestsSection(copy, wide) }
                item(key = "footer") { Footer(copy, wide) }
            }

            AnimatedVisibility(
                visible = booking.picking != null,
                enter = fadeIn(tween(if (reducedMotion) 0 else 180)),
                exit = fadeOut(tween(if (reducedMotion) 0 else 140)),
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(Modifier.fillMaxSize()) { CalendarSheet(booking, copy, wide) }
            }
        }
    }
}
