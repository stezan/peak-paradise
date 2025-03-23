package data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import domain.LanguageManager
import domain.Language

class LanguageManagerImpl : LanguageManager {
    private val _selectedLanguage = MutableStateFlow(Language.ITALIANO)
    override val selectedLanguage: StateFlow<Language> get() = _selectedLanguage

    override fun setLanguage(language: Language) {
        _selectedLanguage.value = language
    }
}