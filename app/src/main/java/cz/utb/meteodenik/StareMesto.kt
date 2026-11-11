
package cz.utb.meteodenik

data class StareMesto(
    val id: Int,
    val nazev: String,
    val teplota: Double? = null
) {
    fun popis(): String {
        return if (teplota != null) {
            "$nazev: $teplota"
        } else {
            "$nazev: neznámá teplota"
        }
    }
}
