package presentation

import domain.Language.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import domain.Language
import domain.LanguageManager
import kotlinx.coroutines.launch
import presentation.accordion.AccordionItemUiModel

class AppViewModel(
    private val languageManager: LanguageManager,
) : ViewModel() {
    val uiState = mutableStateOf(UiState())

    init {
        viewModelScope.launch {
            languageManager.selectedLanguage.collect { language ->
                updateUiState(language)
            }
        }
    }

    private fun updateUiState(language: Language) {
        val items = when (language) {
            ITALIANO -> listOf(
                AccordionItemUiModel(
                    title = "Dove siamo",
                    content = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val uriHandler = LocalUriHandler.current
                            Text(
                                "Via Molini 21, 38027, Malè, Trentino, Italia",
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                uriHandler.openUri("https://maps.app.goo.gl/vAqAgEMFPgMB916SA")
                            }) {
                                Text("Apri in Google Maps")
                            }
                        }
                    }
                ),
                AccordionItemUiModel(
                    title = "Accedere al Wifi",
                    content = {
                        Column {
                            Text("Wifi: EOLO - FRITZ!Box 7430 CC")
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val clipboardManager = LocalClipboardManager.current
                                Text(
                                    "Password: 94820880561513530660",
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = {
                                    clipboardManager.setText(AnnotatedString("94820880561513530660"))
                                }) {
                                    Text("Copia password")
                                }
                            }
                        }
                    }
                ),
            )

            ENGLISH -> listOf(
                AccordionItemUiModel(
                    title = "Directions",
                    content = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val uriHandler = LocalUriHandler.current
                            Text("Via Molini 21, 38027, Malè, Trentino, Italy")
                            TextButton(onClick = {
                                uriHandler.openUri("https://maps.app.goo.gl/vAqAgEMFPgMB916SA")
                            }) {
                                Text("Open in Google Maps")
                            }
                        }
                    }
                ),
                AccordionItemUiModel(
                    title = "Wifi access",
                    content = {
                        Column {
                            Text("Name: Wifi: EOLO - FRITZ!Box 7430 CC")
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                val clipboardManager = LocalClipboardManager.current
                                Text("Password: 94820880561513530660")
                                TextButton(onClick = {
                                    clipboardManager.setText(AnnotatedString("94820880561513530660"))
                                }) {
                                    Text("Copy password")
                                }
                            }
                        }
                    }
                ),
            )
        }

        val welcomeMessage = when (language) {
            ITALIANO -> "Benvenuti a Peak paradise"
            ENGLISH -> "Welcome to Peak paradise"
        }

        val description = when (language) {
            ITALIANO -> "Ricevi maggiori informazioni sull'annuncio Airbnb, poi chiamaci per prenotare il tuo appartamento e avere il miglior prezzo garantito!"
            ENGLISH -> "Check additional information on Airbnb, then call us to book your apartment and get the best price guaranteed!"
        }

        uiState.value = uiState.value.copy(
            welcomeMessage = welcomeMessage,
            accordionItems = items,
            description = description,
        )
    }
}