
package cz.utb.meteodenik.ui

import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R

private const val TAG = "Cyklus"

@Composable
fun DetailObrazovka(
    mesto: String,
    teplota: Double
) {
    val context = LocalContext.current

    val sdilenyText = stringResource(
        R.string.sdileny_text,
        mesto,
        teplota
    )
    val titulekSdileni = stringResource(R.string.sdilet_zaznam)

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = mesto)

        Text(
            text = if (teplota.isNaN()) {
                stringResource(R.string.teplota_chybi)
            } else {
                stringResource(R.string.teplota_format, teplota)
            }
        )

        Button(onClick = {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, sdilenyText)
            }

            try {
                context.startActivity(
                    Intent.createChooser(
                        sendIntent,
                        titulekSdileni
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
        }) {
            Text(stringResource(R.string.sdilet_zaznam))
        }
    }
}
