import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.BottomAppBar
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.setSingletonImageLoaderFactory
import kotlinx.browser.window
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.kodein.di.bindSingleton
import org.kodein.di.compose.rememberInstance
import org.kodein.di.compose.subDI
import org.kodein.di.instance
import presentation.accordion.AccordionLazyColumn
import presentation.AppViewModel
import presentation.ImageCarousel
import presentation.languageselector.LanguageSelector
import presentation.airbnbinfo.AirbnbInfoWidget
import presentation.getAsyncImageLoader

@OptIn(ExperimentalCoilApi::class)
@Composable
@Preview
fun App() {
    subDI(
        parentDI = appModule,
        diBuilder = {
            bindSingleton { AppViewModel(instance()) }
        }
    ) {
        val viewModel by rememberInstance<AppViewModel>()

        val uiState by viewModel.uiState
        val scrollState = rememberScrollState()

        PeakTheme {
            setSingletonImageLoaderFactory { context ->
                getAsyncImageLoader(context)
            }
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text("Peak paradise")
                        },
                        actions = {
                            LanguageSelector(
                                modifier = Modifier.padding(end = 16.dp)
                            )
                        }
                    )
                },
                bottomBar = {
                    BottomAppBar {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            text = "Via Molini 21, 38027 Malè (TN)",
                        )
                    }
                },
                floatingActionButton = {
                    FloatingActionButton(onClick = {
                        window.open("tel:+393922308111", "_self")
                    }) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Reserve Apartment"
                        )
                    }
                },
            ) { _ ->
                Column(
                    modifier = Modifier.verticalScroll(scrollState)
                        .padding(bottom = 56.dp),
                ) {
                    ImageCarousel(items = uiState.carouselItems, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.padding(8.dp))
                    Text(
                        uiState.welcomeMessage,
                        style = MaterialTheme.typography.h1,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.padding(4.dp))
                    HouseInfoScreen(modifier = Modifier.padding(horizontal = 16.dp))
                    Spacer(modifier = Modifier.padding(12.dp))
                    AirbnbInfoWidget(modifier = Modifier.padding(horizontal = 16.dp))
                    Spacer(modifier = Modifier.padding(12.dp))
                    Text(uiState.description, modifier = Modifier.padding(horizontal = 16.dp))
                    Spacer(modifier = Modifier.padding(8.dp))
                    AccordionLazyColumn(
                        items = uiState.accordionItems,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

            }
        }
    }

}