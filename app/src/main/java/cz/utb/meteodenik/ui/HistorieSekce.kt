package cz.utb.meteodenik.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale

@Composable
fun HistorieSekce(
    mesto: String = "Zlín",
    modifier: Modifier = Modifier,
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()

    Column(modifier = modifier) {
        Button(
            onClick = { viewModel.nactiHistorii(mesto) },
            enabled = !stav.nacitaSe
        ) {
            Text(if (stav.nacitaSe) "Načítám historii…" else "Načti historii")
        }

        Spacer(Modifier.height(4.dp))

        when {
            stav.nacitaSe -> CircularProgressIndicator()
            stav.chyba != null -> Text(
                text = "Chyba: ${stav.chyba}",
                color = MaterialTheme.colorScheme.error
            )
            stav.hodnoty.isNotEmpty() -> {
                val textHodnot = stav.hodnoty.mapIndexed { index, teplota ->
                    String.format(Locale.getDefault(), "Den %d: %.1f °C", index + 1, teplota)
                }.joinToString("  •  ")
                Text(textHodnot)
            }
        }
    }
}
