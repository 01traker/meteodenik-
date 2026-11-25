package cz.utb.meteodenik

import cz.utb.meteodenik.model.MeteoZaznam

data class StareMesto(
    val id: Int,
    val nazev: String,
    val teplota: Double? = null,
    val zemepisnaSirka: Double? = null,
    val zemepisnaDelka: Double? = null,
    val pocasi: MeteoZaznam? = null
) {
    fun popis(): String {
        return if (teplota != null) {
            "$nazev: $teplota °C"
        } else {
            "$nazev: neznámá teplota"
        }
    }
}
