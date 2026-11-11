
package cz.utb.meteodenik.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.DetailMestaActivity
import cz.utb.meteodenik.R
import cz.utb.meteodenik.StareMesto
import cz.utb.meteodenik.ZaznamUlozenReceiver

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.MestaViewModel

@Composable
fun SeznamMestObrazovka(modifier: Modifier = Modifier) {
    var zobrazeniPolohy by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        Button(
            onClick = { zobrazeniPolohy = !zobrazeniPolohy },
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                if (zobrazeniPolohy) {
                    stringResource(R.string.zpet_na_mesta)
                } else {
                    stringResource(R.string.moje_poloha)
                }
            )
        }

        if (zobrazeniPolohy) {
            PolohaObrazovka(
                modifier = Modifier.weight(1f)
            )
        } else {
            MestaObrazovka(
                modifier = Modifier.weight(1f)
            )
        }
    }
}


@Composable
fun MestaObrazovka(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val viewModel: MestaViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var novyNazev by remember { mutableStateOf("") }

    MestaObsah(
        mesta = uiState.mesta,
        novyNazev = novyNazev,
        chyba = uiState.chyba,
        modifier = modifier,
        onNazevZmenen = {
            novyNazev = it
        },
        onPridatMesto = {
            if (viewModel.pridatMesto(novyNazev)) {
                novyNazev = ""
            }
        },
        onSmazatMesto = { id ->
            viewModel.smazatMesto(id)
        },
        onOtevritDetail = { mesto ->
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
        },
        onPoslatZpravu = {
            context.sendBroadcast(
                Intent(
                    ZaznamUlozenReceiver.ACTION_ZAZNAM_ULOZEN
                ).apply {
                    setPackage(context.packageName)
                    putExtra(
                        ZaznamUlozenReceiver.EXTRA_MESTO,
                        "Zlín"
                    )
                }
            )
        }
    )
}


@Composable
fun MestaObsah(
    mesta: List<StareMesto>,
    novyNazev: String,
    chyba: String?,
    modifier: Modifier = Modifier,
    onNazevZmenen: (String) -> Unit,
    onPridatMesto: () -> Unit,
    onSmazatMesto: (Int) -> Unit,
    onOtevritDetail: (StareMesto) -> Unit,
    onPoslatZpravu: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = pluralStringResource(
                R.plurals.pocet_zaznamu,
                mesta.size,
                mesta.size
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Vstupní pole pro nové město.
        OutlinedTextField(
            value = novyNazev,
            onValueChange = onNazevZmenen,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Název města") },
            singleLine = true
        )

        Button(
            onClick = onPridatMesto,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Přidat město")
        }

        if (chyba != null) {
            Text(
                text = chyba,
                color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Seznam měst.
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = mesta,
                key = { mesto -> mesto.id }
            ) { mesto ->
                MestoKarta(
                    mesto = mesto,
                    onOtevritDetail = {
                        onOtevritDetail(mesto)
                    },
                    onSmazat = {
                        onSmazatMesto(mesto.id)
                    }
                )
            }
        }

        Button(
            onClick = onPoslatZpravu,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(stringResource(R.string.poslat_zpravu))
        }
    }
}

@Composable
fun MestoKarta(
    mesto: StareMesto,
    onOtevritDetail: () -> Unit,
    onSmazat: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = mesto.popis()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = onOtevritDetail) {
                    Text(stringResource(R.string.otevri_detail))
                }

                Button(onClick = onSmazat) {
                    Text("Smazat")
                }
            }
        }
    }
}
