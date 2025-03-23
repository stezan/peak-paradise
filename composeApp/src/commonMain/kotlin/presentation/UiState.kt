package presentation

import domain.Language
import presentation.accordion.AccordionItemUiModel

data class UiState(
    val welcomeMessage: String = "",
    val description: String = "",
    val carouselItems: List<CarouselItemUiModel> = listOf(
        CarouselItemUiModel(
            imageUrl = "https://a0.muscache.com/im/pictures/hosting/Hosting-775043111424009624/original/bef7316f-955c-488a-9964-0e83d6c2a1d9.jpeg",
            description = "Peak Paradise in winter"
        ),
    ),
    val accordionItems: List<AccordionItemUiModel> = emptyList(),
)