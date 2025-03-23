package presentation.accordion

import androidx.compose.runtime.Composable

data class AccordionItemUiModel (
    val title: String,
    val content: @Composable () -> Unit
)