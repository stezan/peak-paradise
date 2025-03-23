package presentation.languageselector

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import appModule
import domain.Language
import org.kodein.di.bindSingleton
import org.kodein.di.compose.rememberInstance
import org.kodein.di.compose.subDI
import org.kodein.di.instance

@Composable
fun LanguageSelector(
    modifier: Modifier = Modifier
) {
    subDI(
        parentDI = appModule,
        diBuilder = {
            bindSingleton { LanguageSelectorViewModel(instance()) }
        }
    ) {
        val viewModel by rememberInstance<LanguageSelectorViewModel>()
        val uiState by viewModel.uiState
        val expanded = remember { mutableStateOf(false) }

        Column(modifier = modifier) {
            Text(
                text = uiState.selectedLanguage.name,
                modifier = Modifier.clickable { expanded.value = true }
            )
            DropdownMenu(
                expanded = expanded.value,
                onDismissRequest = { expanded.value = false }
            ) {
                Language.entries.forEach { language ->
                    DropdownMenuItem(onClick = {
                        viewModel.setLanguage(language)
                        expanded.value = false
                    }) {
                        Text(text = language.name)
                    }
                }
            }
        }
    }
}