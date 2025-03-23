package presentation.accordion

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun AccordionLazyColumn(
    items: List<AccordionItemUiModel>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
    ) {
        items.forEach {
            var isExpanded by remember { mutableStateOf(false) }
            AccordionItemView(
                item = it,
                isExpanded = isExpanded,
                onClick = { isExpanded = !isExpanded },
            )
        }
    }
}