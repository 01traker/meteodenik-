package cz.utb.meteodenik

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

private const val TAG = "Cyklus"

class ZaznamUlozenReceiver(
    private val onZaznamUlozen: (String) -> Unit
) : BroadcastReceiver() {

    companion object {
        const val ACTION_ZAZNAM_ULOZEN =
            "cz.utb.meteodenik.ZAZNAM_ULOZEN"

        const val EXTRA_MESTO =
            "cz.utb.meteodenik.extra.MESTO"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_ZAZNAM_ULOZEN) return

        val mesto = intent.getStringExtra(EXTRA_MESTO) ?: "neznámé"

        Log.d(TAG, "Receiver onReceive mesto=$mesto")

        onZaznamUlozen(mesto)
    }
}