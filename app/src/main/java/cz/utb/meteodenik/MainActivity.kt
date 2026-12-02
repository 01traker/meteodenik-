
package cz.utb.meteodenik

import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import cz.utb.meteodenik.navigace.MeteoDenikNavHost
import cz.utb.meteodenik.ui.VizitkaKarta
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

import dagger.hilt.android.AndroidEntryPoint
private const val TAG = "Cyklus"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val receiver = ZaznamUlozenReceiver { mesto ->
        Log.d(TAG, "MainActivity přijala záznam pro město=$mesto")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(TAG, "MainActivity onCreate")
        enableEdgeToEdge()

        setContent {
            MeteoDenikTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp)
                    ) {
                        VizitkaKarta(
                            jmeno = "Tomáš Dvořák",
                            obor = "Softwarové inženýrství",
                            email = "t_dvorak@utb.cz"
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        MeteoDenikNavHost(
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()

        Log.d(TAG, "MainActivity onStart")

        ContextCompat.registerReceiver(
            this,
            receiver,
            IntentFilter(ZaznamUlozenReceiver.ACTION_ZAZNAM_ULOZEN),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        super.onStop()

        Log.d(TAG, "MainActivity onStop")

        unregisterReceiver(receiver)
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "MainActivity onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "MainActivity onPause")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "MainActivity onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "MainActivity onDestroy (isFinishing = $isFinishing)")
    }
}
