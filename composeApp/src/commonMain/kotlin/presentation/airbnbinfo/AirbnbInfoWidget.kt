package presentation.airbnbinfo

import PeakColorPalette
import StarRating
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import appModule
import org.kodein.di.bindSingleton
import org.kodein.di.compose.rememberInstance
import org.kodein.di.compose.subDI
import org.kodein.di.instance
import presentation.AppViewModel
import presentation.theme.PeakShapes

@Composable
fun AirbnbInfoWidget(
    modifier: Modifier = Modifier,
) {
    subDI(
        parentDI = appModule,
        diBuilder = {
            bindSingleton { AirbnbInfoViewModel(instance()) }
        }
    ) {
        val viewModel by rememberInstance<AirbnbInfoViewModel>()

        val uiState by viewModel.uiState
        val uriHandler = LocalUriHandler.current

        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Card(
                elevation = 0.dp,
                shape = PeakShapes.medium,
                backgroundColor = MaterialTheme.colors.primaryVariant,
                modifier = Modifier.weight(1f)
            ) {
                StarRating(
                    rating = uiState.rating,
                    starsLabel = uiState.starsLabel,
                    modifier = modifier.fillMaxSize()
                )
            }
            Button(
                onClick = { uriHandler.openUri(uiState.airbnbUrl) },
                modifier = modifier.padding(start = 8.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = PeakColorPalette.primary)
            ) {
                Text(
                    text = uiState.airbnbButtonText,
                    color = Color.White
                )
            }
        }
    }
}