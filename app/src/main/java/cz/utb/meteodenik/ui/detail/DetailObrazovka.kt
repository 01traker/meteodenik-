package cz.utb.meteodenik.ui.detail

import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.StareMesto
import cz.utb.meteodenik.model.StavPocasi
import java.time.format.DateTimeFormatter
import cz.utb.meteodenik.model.textResource

private const val TAG = "DetailObrazovka"

@Composable
fun DetailObrazovka(
    mesto: StareMesto?,
    onZpet: () -> Unit
) {
    val context = LocalContext.current

    val nazevMesta = mesto?.nazev
        ?: stringResource(R.string.mesto_nezname)

    val pocasi = mesto?.pocasi

    val teplota = pocasi?.teplotaC
    val sdilenyText = if (pocasi != null) {
        """
        Počasí – $nazevMesta
        
        Teplota: ${pocasi.teplotaC} °C
        Stav: ${popisPocasi(pocasi.stav)}
        Vlhkost: ${pocasi.vlhkostProcent} %
        Vítr: ${pocasi.rychlostVetruKmH} km/h
        Čas měření: ${pocasi.cas}
        """.trimIndent()
    } else {
        "$nazevMesta: počasí není dostupné."
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = nazevMesta)

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Aktuální počasí")

                Text(
                    text = if (teplota != null) {
                        "Teplota: $teplota °C"
                    } else {
                        "Teplota není dostupná"
                    }
                )

                Text(
                    text = "Stav: ${
                        pocasi?.let { stringResource(it.stav.textResource()) }
                            ?: "Neznámý"
                    }"
                )

                Text(
                    text = "Vlhkost: ${
                        pocasi?.vlhkostProcent?.let { "$it %" }
                            ?: "Nedostupná"
                    }"
                )

                Text(
                    text = "Vítr: ${
                        pocasi?.rychlostVetruKmH?.let { "$it km/h" }
                            ?: "Nedostupný"
                    }"
                )

                Text(
                    text = "Čas měření: ${
                        pocasi?.cas?.format(
                            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                        ) ?: "Nedostupný"
                    }"
                )

                if (pocasi?.jePodNulou == true) {
                    Text("Pozor, teplota je pod nulou!")
                }

                if (pocasi?.jeVetrno == true) {
                    Text("Pozor, venku je větrno!")
                }
            }
        }

        Button(onClick = onZpet) {
            Text("Zpět")
        }

        Button(
            onClick = {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, sdilenyText)
                }

                try {
                    context.startActivity(
                        Intent.createChooser(
                            sendIntent,
                            "Sdílet počasí"
                        )
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Sdílení se nepodařilo", e)

                    Toast.makeText(
                        context,
                        "Sdílení se nepodařilo",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        ) {
            Text(stringResource(R.string.sdilet_zaznam))
        }
    }
}

private fun popisPocasi(stav: StavPocasi): String {
    return when (stav) {
        StavPocasi.JASNO -> "Jasno ☀️"
        StavPocasi.POLOJASNO -> "Polojasno 🌤️"
        StavPocasi.ZATAZENO -> "Zataženo ☁️"
        StavPocasi.MLHA -> "Mlha 🌫️"
        StavPocasi.MRHOLENI -> "Mrholení 🌦️"
        StavPocasi.DEST -> "Déšť 🌧️"
        StavPocasi.SNEZENI -> "Sněžení ❄️"
        StavPocasi.PREHANKY -> "Přeháňky 🌦️"
        StavPocasi.BOURKA -> "Bouřka ⛈️"
        StavPocasi.NEZNAMY -> "Neznámé počasí"
    }
}
