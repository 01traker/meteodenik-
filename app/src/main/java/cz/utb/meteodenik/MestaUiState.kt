package cz.utb.meteodenik

data class MestaUiState(
    val mesta: List<StareMesto> = listOf(
        StareMesto(1, "Zlín", 21.4),
        StareMesto(2, "Brno", 23.1),
        StareMesto(3, "Ostrava", 19.8)
    ),
    val chyba: String? = null
)
