package cz.utb.meteodenik

import cz.utb.meteodenik.model.MestoSPocasim

enum class TypChybyPocasi {
    SIT,
    HTTP,
    DATA,
    OSTATNI
}

data class MestaUiState(
    val mesta: List<MestoSPocasim> = emptyList(),
    val chyba: String? = null,
    val chybaPocasi: TypChybyPocasi? = null,
    val nacitani: Boolean = false
)