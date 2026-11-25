package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.remote.Sit
import cz.utb.meteodenik.data.remote.toDomain
import cz.utb.meteodenik.model.MeteoZaznam
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MeteoRepository {

    private val cache = mutableMapOf<
            Pair<Double, Double>,
            MeteoZaznam
            >()

    suspend fun nactiPocasi(
        sirka: Double,
        delka: Double
    ): MeteoZaznam = withContext(Dispatchers.IO) {

        val klic = sirka to delka

        val zaznam = Sit.api.aktualniPocasi(
            sirka = sirka,
            delka = delka
        ).toDomain()

        synchronized(cache) {
            cache[klic] = zaznam
        }

        zaznam
    }

    fun ziskejZCache(
        sirka: Double,
        delka: Double
    ): MeteoZaznam? = synchronized(cache) {
        cache[sirka to delka]
    }
}
