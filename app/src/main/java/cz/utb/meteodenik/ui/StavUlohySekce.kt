package cz.utb.meteodenik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkInfo
import androidx.work.WorkManager
import cz.utb.meteodenik.prace.Planovac
import androidx.compose.ui.unit.dp

@Composable
fun StavUlohySekce(
    mesto: String = "Zlín",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val workManager = remember(context) { WorkManager.getInstance(context) }

    val infa: List<WorkInfo> = workManager
        .getWorkInfosForUniqueWorkFlow(Planovac.JMENO_HISTORIE)
        .collectAsStateWithLifecycle(initialValue = emptyList<WorkInfo>())
        .value

    val stavText = infa.firstOrNull()?.state?.name ?: "NENAPLÁNOVÁNO"

    Column(modifier = modifier) {
        Text("Stav úlohy historie: $stavText")
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { Planovac.naplanujHistorii(context, mesto) }) {
                Text("Naplánovat")
            }
            Button(onClick = { Planovac.historieHned(context, mesto) }) {
                Text("Hned")
            }
            TextButton(onClick = { Planovac.zrusHistorii(context) }) {
                Text("Zrušit")
            }
        }
    }
}
