package presentation.airbnbinfo

data class AirbnbInfoUiState(
    val rating: Double = 0.0,
    val starsLabel: String = "",
    val airbnbUrl: String = "",
    val airbnbButtonText: String = "",
)