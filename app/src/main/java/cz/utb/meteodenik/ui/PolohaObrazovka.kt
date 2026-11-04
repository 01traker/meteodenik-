package cz.utb.meteodenik.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import cz.utb.meteodenik.R
import android.location.Location
import android.location.LocationManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

private enum class StavPolohy {
    NEVYZADANO,
    POVOLENO,
    ZAMITNUTO,
    ZAMITNUTO_NATRVALO
}

@Composable
fun PolohaObrazovka(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences("poloha", 0)
    }

    val pocetZamitnuti = remember {
        mutableStateOf(preferences.getInt("pocet_zamitnuti", 0))
    }

    val stav = remember {
        mutableStateOf(
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                StavPolohy.POVOLENO
            } else if (pocetZamitnuti.value >= 2) {
                StavPolohy.ZAMITNUTO_NATRVALO
            } else {
                StavPolohy.NEVYZADANO
            }
        )
    }

    var souradnice by remember {
        mutableStateOf<Location?>(null)
    }

    LaunchedEffect(stav.value) {
        if (stav.value == StavPolohy.POVOLENO) {
            try {
                val manager = context.getSystemService(
                    android.content.Context.LOCATION_SERVICE
                ) as LocationManager

                souradnice =
                    manager.getLastKnownLocation(
                        LocationManager.NETWORK_PROVIDER
                    ) ?: manager.getLastKnownLocation(
                        LocationManager.GPS_PROVIDER
                    )
            } catch (e: SecurityException) {
                souradnice = null
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { povoleno ->

        if (povoleno) {
            stav.value = StavPolohy.POVOLENO
            pocetZamitnuti.value = 0
            preferences.edit().putInt("pocet_zamitnuti", 0).apply()
        } else {
            val novyPocet = pocetZamitnuti.value + 1
            pocetZamitnuti.value = novyPocet
            preferences.edit().putInt("pocet_zamitnuti", novyPocet).apply()

            val aktivita = context as? Activity
            val lzeZnovuPozadat = aktivita?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(
                    it,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            } ?: false

            stav.value = if (novyPocet >= 2 && !lzeZnovuPozadat) {
                StavPolohy.ZAMITNUTO_NATRVALO
            } else {
                StavPolohy.ZAMITNUTO
            }
        }
    }

    Column(modifier = modifier.padding(16.dp)) {

        Text(stringResource(R.string.poloha_titulek))

        when (stav.value) {

            StavPolohy.NEVYZADANO -> {
                Text(stringResource(R.string.poloha_vysvetleni))

                Button(onClick = {
                    launcher.launch(
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                }) {
                    Text(stringResource(R.string.poloha_zjistit))
                }
            }

            StavPolohy.POVOLENO -> {
                Text(stringResource(R.string.poloha_povolena))

                if (souradnice != null) {
                    Text(
                        stringResource(
                            R.string.poloha_souradnice,
                            souradnice!!.latitude,
                            souradnice!!.longitude
                        )
                    )
                } else {
                    Text(stringResource(R.string.poloha_nedostupna))
                }
                Button(onClick = {
                    try {
                        val manager = context.getSystemService(
                            android.content.Context.LOCATION_SERVICE
                        ) as LocationManager

                        souradnice =
                            manager.getLastKnownLocation(
                                LocationManager.NETWORK_PROVIDER
                            ) ?: manager.getLastKnownLocation(
                                LocationManager.GPS_PROVIDER
                            )
                    } catch (e: SecurityException) {
                        souradnice = null
                    }
                }) {
                    Text(stringResource(R.string.poloha_obnovit))
                }
            }

            StavPolohy.ZAMITNUTO -> {
                Text(stringResource(R.string.poloha_odmitnuto))

                Text(
                    stringResource(R.string.poloha_vysvetleni)
                )

                Button(onClick = {
                    launcher.launch(
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                }) {
                    Text(stringResource(R.string.poloha_pokracovat))
                }
            }

            StavPolohy.ZAMITNUTO_NATRVALO -> {
                Text(stringResource(R.string.poloha_odmitnuto_natrvalo))

                Button(onClick = {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    )
                    context.startActivity(intent)
                }) {
                    Text(stringResource(R.string.poloha_nastaveni))
                }
            }
        }
    }
}
