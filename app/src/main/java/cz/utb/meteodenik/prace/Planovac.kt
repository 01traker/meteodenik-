package cz.utb.meteodenik.prace

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object Planovac {

    const val JMENO_DENNI_AKTUALIZACE = "denni-aktualizace"
    const val JMENO_HISTORIE = "historie-aktualizace"
    const val ZNACKA = "meteo"

    private val podminky = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .setRequiresBatteryNotLow(true)
        .build()

    /** Periodická aktualizace reálného počasí. Pro výukové ověření 15 minut. */
    fun naplanujDenniAktualizaci(context: Context) {
        val pozadavek = PeriodicWorkRequestBuilder<AktualizaceWorker>(
            repeatInterval = 15,
            repeatIntervalTimeUnit = TimeUnit.MINUTES
        )
            .setConstraints(podminky)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag(ZNACKA)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            JMENO_DENNI_AKTUALIZACE,
            ExistingPeriodicWorkPolicy.UPDATE,
            pozadavek
        )
    }

    /** Jednorázová aktualizace reálného počasí na vyžádání. */
    fun aktualizujHned(context: Context) {
        val pozadavek = OneTimeWorkRequestBuilder<AktualizaceWorker>()
            .setInputData(workDataOf(AktualizaceWorker.KLIC_VYNUTIT to true))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .addTag(ZNACKA)
            .build()

        WorkManager.getInstance(context).enqueue(pozadavek)
    }

    /** Povinné cvičení 9.2: unikátní periodická historie s podmínkami. */
    fun naplanujHistorii(context: Context, mesto: String) {
        val pozadavek = PeriodicWorkRequestBuilder<HistorieWorker>(
            repeatInterval = 15,
            repeatIntervalTimeUnit = TimeUnit.MINUTES
        )
            .setConstraints(podminky)
            .setInputData(workDataOf(HistorieWorker.KLIC_MESTO to mesto))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag(ZNACKA)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            JMENO_HISTORIE,
            ExistingPeriodicWorkPolicy.UPDATE,
            pozadavek
        )
    }

    /** Jednorázové spuštění pro rychlé ověření v Logcatu a Inspectoru. */
    fun historieHned(context: Context, mesto: String) {
        val pozadavek = OneTimeWorkRequestBuilder<HistorieWorker>()
            .setConstraints(podminky)
            .setInputData(workDataOf(HistorieWorker.KLIC_MESTO to mesto))
            .addTag(ZNACKA)
            .build()

        WorkManager.getInstance(context).enqueue(pozadavek)
    }

    fun zrusHistorii(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(JMENO_HISTORIE)
    }
}
