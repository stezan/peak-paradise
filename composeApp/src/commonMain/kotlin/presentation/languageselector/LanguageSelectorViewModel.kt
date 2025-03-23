package presentation.languageselector

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import domain.Language
import domain.LanguageManager
import kotlinx.coroutines.launch

class LanguageSelectorViewModel(
    private val languageManager: LanguageManager,
) : ViewModel() {
    val uiState = mutableStateOf(LanguageSelectorUiState())

    init {
        viewModelScope.launch {
            languageManager.selectedLanguage.collect { language ->
                uiState.value = uiState.value.copy(selectedLanguage = language)
            }
        }
    }

    fun setLanguage(language: Language) {
        languageManager.setLanguage(language)
    }
}