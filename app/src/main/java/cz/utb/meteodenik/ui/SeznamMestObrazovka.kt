package cz.utb.meteodenik.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.MestaViewModel
import cz.utb.meteodenik.TypChybyPocasi
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ZaznamUlozenReceiver
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.prace.Planovac

@Composable
fun SeznamMestObrazovka(
    modifier: Modifier = Modifier,
    onOtevritDetail: (Int) -> Unit
) {
    var zobrazeniPolohy by rememberSaveable { mutableStateOf(false) }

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
            PolohaObrazovka(modifier = Modifier.weight(1f))
        } else {
            MestaObrazovka(
                modifier = Modifier.weight(1f),
                onOtevritDetail = onOtevritDetail
            )
        }
    }
}

@Composable
fun MestaObrazovka(
    modifier: Modifier = Modifier,
    onOtevritDetail: (Int) -> Unit,
) {
    val context = LocalContext.current
    val viewModel: MestaViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var novyNazev by rememberSaveable { mutableStateOf("") }

    val mestoProHistorii = uiState.mesta.firstOrNull()?.mesto?.nazev ?: "Zlín"

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { Planovac.naplanujDenniAktualizaci(context) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Naplánovat aktualizaci")
            }
            Button(
                onClick = { Planovac.aktualizujHned(context) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Aktualizovat hned")
            }
        }

        HistorieSekce(
            mesto = mestoProHistorii,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        StavUlohySekce(
            mesto = mestoProHistorii,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        MestaObsah(
            chybaPocasi = uiState.chybaPocasi,
            nacitani = uiState.nacitani,
            onObnovitPocasi = viewModel::obnovitPocasi,
            mesta = uiState.mesta,
            novyNazev = novyNazev,
            chyba = uiState.chyba,
            modifier = Modifier.weight(1f),
            onNazevZmenen = { novyNazev = it },
            onPridatMesto = {
                viewModel.pridatMesto(novyNazev)
                novyNazev = ""
            },
            onSmazatMesto = viewModel::smazatMesto,
            onOtevritDetail = { mesto -> onOtevritDetail(mesto.mesto.id) },
            onPoslatZpravu = {
                context.sendBroadcast(
                    Intent(ZaznamUlozenReceiver.ACTION_ZAZNAM_ULOZEN).apply {
                        setPackage(context.packageName)
                        putExtra(ZaznamUlozenReceiver.EXTRA_MESTO, "Zlín")
                    }
                )
            }
        )
    }
}

@Composable
fun MestaObsah(
    mesta: List<MestoSPocasim>,
    novyNazev: String,
    chyba: String?,
    modifier: Modifier = Modifier,
    onNazevZmenen: (String) -> Unit,
    onPridatMesto: () -> Unit,
    onSmazatMesto: (Int) -> Unit,
    onOtevritDetail: (MestoSPocasim) -> Unit,
    onPoslatZpravu: () -> Unit,
    nacitani: Boolean,
    onObnovitPocasi: () -> Unit,
    chybaPocasi: TypChybyPocasi? = null,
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

        if (chybaPocasi != null) {
            val textChyby = when (chybaPocasi) {
                TypChybyPocasi.SIT -> R.string.chyba_pocasi_sit
                TypChybyPocasi.HTTP -> R.string.chyba_pocasi_http
                TypChybyPocasi.DATA -> R.string.chyba_pocasi_data
                TypChybyPocasi.OSTATNI -> R.string.chyba_pocasi_ostatni
            }

            Text(
                text = stringResource(textChyby),
                color = androidx.compose.material3.MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (nacitani) {
            androidx.compose.material3.CircularProgressIndicator()
        }

        Button(
            onClick = onObnovitPocasi,
            enabled = !nacitani
        ) {
            Text(
                if (chybaPocasi != null) {
                    stringResource(R.string.zkusit_znovu)
                } else {
                    stringResource(R.string.obnovit_pocasi)
                }
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = mesta,
                key = { mesto -> mesto.mesto.id }
            ) { mesto ->
                MestoKarta(
                    mesto = mesto,
                    onOtevritDetail = { onOtevritDetail(mesto) },
                    onSmazat = { onSmazatMesto(mesto.mesto.id) }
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
    mesto: MestoSPocasim,
    onOtevritDetail: () -> Unit,
    onSmazat: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = mesto.mesto.nazev)

            if (mesto.pocasi != null) {
                Text(text = "Teplota: ${mesto.pocasi.teplotaC} °C")
                Text(text = "Vlhkost: ${mesto.pocasi.vlhkostProcent} %")
            } else {
                Text("Počasí není dostupné.")
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

@Preview(showBackground = true)
@Composable
fun MestaObsahPreview() {
    MestaObsah(
        mesta = listOf(
            MestoSPocasim(Mesto(1, "Zlín", 49.2196, 17.6733)),
            MestoSPocasim(Mesto(2, "Brno", 49.1951, 16.6068)),
            MestoSPocasim(Mesto(3, "Ostrava", 49.8209, 18.2625))
        ),
        novyNazev = "",
        chyba = null,
        nacitani = false,
        onObnovitPocasi = {},
        onNazevZmenen = {},
        onPridatMesto = {},
        onSmazatMesto = {},
        onOtevritDetail = {},
        onPoslatZpravu = {}
    )
}
