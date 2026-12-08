package data

import domain.Language
import domain.LanguageManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import platform.browserLanguageTag

class LanguageManagerImpl : LanguageManager {
    // Italian browsers get Italian; everyone else gets English.
    private val _selectedLanguage = MutableStateFlow(
        if (browserLanguageTag().lowercase().startsWith("it")) Language.ITALIANO else Language.ENGLISH
    )
    override val selectedLanguage: StateFlow<Language> get() = _selectedLanguage

    override fun setLanguage(language: Language) {
        _selectedLanguage.value = language
    }
}
