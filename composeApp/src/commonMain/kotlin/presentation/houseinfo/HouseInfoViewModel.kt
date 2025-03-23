// Define the ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import domain.Language
import domain.LanguageManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

internal class HouseInfoViewModel(
    val languageManager: LanguageManager,
) : ViewModel() {
    val uiState = mutableStateOf(HouseInfoUiState())

    init {
        viewModelScope.launch {
            languageManager.selectedLanguage.collect { language ->
                updateUiState(language)
            }
        }
    }

    private fun updateUiState(language: Language) {
        val label = when (language) {
            Language.ENGLISH -> "3 guests • 2 bedrooms • 2 beds • 1 bath"
            Language.ITALIANO -> "3 ospiti • 2 camere da letto • 2 letti • 1 bagno"
        }
        uiState.value = uiState.value.copy(value = label)
    }
}