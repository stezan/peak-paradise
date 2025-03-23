package domain

import kotlinx.coroutines.flow.StateFlow

interface LanguageManager {
    val selectedLanguage: StateFlow<Language>
    fun setLanguage(language: Language)
}