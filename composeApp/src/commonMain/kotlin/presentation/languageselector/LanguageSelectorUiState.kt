package presentation.languageselector

import domain.Language

data class LanguageSelectorUiState(
    val selectedLanguage: Language = Language.ITALIANO,
)