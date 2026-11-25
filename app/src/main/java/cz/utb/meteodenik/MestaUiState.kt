package cz.utb.meteodenik

enum class TypChybyPocasi {
    SIT,
    HTTP,
    DATA,
    OSTATNI
}

data class MestaUiState(
    val mesta: List<StareMesto> = listOf(
        StareMesto(
            id = 1,
            nazev = "Zlín",
            zemepisnaSirka = 49.2196,
            zemepisnaDelka = 17.6733
        ),
        StareMesto(
            id = 2,
            nazev = "Brno",
            zemepisnaSirka = 49.1951,
            zemepisnaDelka = 16.6068
        ),
        StareMesto(
            id = 3,
            nazev = "Ostrava",
            zemepisnaSirka = 49.8209,
            zemepisnaDelka = 18.2625
        )
    ),
    val chyba: String? = null,
    val chybaPocasi: TypChybyPocasi? = null,
    val nacitani: Boolean = false
)
