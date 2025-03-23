// Update the Composable
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import org.kodein.di.bindSingleton
import org.kodein.di.compose.rememberInstance
import org.kodein.di.compose.subDI
import org.kodein.di.instance
import presentation.theme.PeakTypography

@Composable
internal fun HouseInfoScreen(
    modifier: Modifier = Modifier,
) {
    subDI(
        parentDI = appModule,
        diBuilder = {
            bindSingleton { HouseInfoViewModel(instance()) }
        }
    ) {
        val viewModel by rememberInstance<HouseInfoViewModel>()
        val uiState by viewModel.uiState

        Text(
            text = uiState.value,
            modifier = modifier,
            style = PeakTypography.h5,
        )
    }
}