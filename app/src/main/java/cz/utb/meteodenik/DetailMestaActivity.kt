
package cz.utb.meteodenik
/*
import cz.utb.meteodenik.ui.detail.DetailObrazovka
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

private const val TAG = "Cyklus"

class DetailMestaActivity : ComponentActivity() {

    companion object {
        const val EXTRA_MESTO = "cz.utb.meteodenik.MESTO"
        const val EXTRA_TEPLOTA = "cz.utb.meteodenik.TEPLOTA"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "DetailMestaActivity onCreate (savedInstanceState = $savedInstanceState)")

        val mesto = intent.getStringExtra(EXTRA_MESTO)
            ?: getString(R.string.mesto_nezname)

        val teplota = if (intent.hasExtra(EXTRA_TEPLOTA)) {
            intent.getDoubleExtra(EXTRA_TEPLOTA, Double.NaN)
        } else {
            Double.NaN
        }

        setContent {
            MeteoDenikTheme {
                DetailObrazovka(
                    mesto = mesto,
                    teplota = teplota
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "DetailMestaActivity onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "DetailMestaActivity onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "DetailMestaActivity onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "DetailMestaActivity onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "DetailMestaActivity onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "DetailMestaActivity onDestroy (isFinishing = $isFinishing)")
    }
}
*/