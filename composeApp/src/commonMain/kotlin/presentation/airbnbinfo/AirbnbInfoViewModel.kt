package presentation.airbnbinfo

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import domain.LanguageManager
import kotlinx.coroutines.launch
import domain.Language

class AirbnbInfoViewModel(
    private val languageManager: LanguageManager
) : ViewModel() {
    val uiState = mutableStateOf(AirbnbInfoUiState())

    init {
        viewModelScope.launch {
            languageManager.selectedLanguage.collect { language ->
                updateUiState(language)
            }
        }
    }

    private fun updateUiState(language: Language) {
        val buttonText = when (language) {
            Language.ENGLISH -> "Check on Airbnb"
            Language.ITALIANO -> "Vai su Airbnb"
        }
        val starsLabel = when (language) {
            Language.ENGLISH -> "stars on Airbnb"
            Language.ITALIANO -> "stelle su Airbnb"
        }
        uiState.value = uiState.value.copy(
            rating = 4.9,
            starsLabel = starsLabel,
            airbnbButtonText = buttonText,
            airbnbUrl = "https://airbnb.it/h/trentino"
        )
    }
}