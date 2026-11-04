
package cz.utb.meteodenik.ui

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.DetailMestaActivity
import cz.utb.meteodenik.R
import cz.utb.meteodenik.StareMesto
import cz.utb.meteodenik.ZaznamUlozenReceiver
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

@Composable
fun SeznamMestObrazovka(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val zobrazeniPolohy = remember { mutableStateOf(false) }

    val mesta = listOf(
        StareMesto("Zlín", 21.4),
        StareMesto("Brno", 23.1),
        StareMesto("Ostrava", 19.8)
    )

    Column(modifier = modifier.padding(16.dp)) {
        Button(onClick = {
            zobrazeniPolohy.value = !zobrazeniPolohy.value
        }) {
            Text(
                if (zobrazeniPolohy.value) {
                    stringResource(R.string.zpet_na_mesta)
                } else {
                    stringResource(R.string.moje_poloha)
                }
            )
        }

        if (zobrazeniPolohy.value) {
            PolohaObrazovka()
            return@Column
        }

        Text(
            text = pluralStringResource(
                R.plurals.pocet_zaznamu,
                mesta.size,
                mesta.size
            )
        )

        mesta.forEach { mesto ->
            Text(
                text = stringResource(
                    R.string.detail_souhrn,
                    mesto.nazev ?: "",
                    mesto.teplota ?: 0.0
                ),
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Button(onClick = {
                val intent = Intent(
                    context,
                    DetailMestaActivity::class.java
                ).apply {
                    putExtra(
                        DetailMestaActivity.EXTRA_MESTO,
                        mesto.nazev
                    )
                    putExtra(
                        DetailMestaActivity.EXTRA_TEPLOTA,
                        mesto.teplota ?: Double.NaN
                    )
                }
                context.startActivity(intent)
            }) {
                Text(stringResource(R.string.otevri_detail))
            }
        }

        Button(onClick = {
            context.sendBroadcast(
                Intent(ZaznamUlozenReceiver.ACTION_ZAZNAM_ULOZEN).apply {
                    setPackage(context.packageName)
                    putExtra(
                        ZaznamUlozenReceiver.EXTRA_MESTO,
                        "Zlín"
                    )
                }
            )
        }) {
            Text(stringResource(R.string.poslat_zpravu))
        }
    }
}
