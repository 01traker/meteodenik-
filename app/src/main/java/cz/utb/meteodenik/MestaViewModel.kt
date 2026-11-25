package cz.utb.meteodenik

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MeteoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class MestaViewModel : ViewModel() {

    private val repository = MeteoRepository()

    private val _uiState = MutableStateFlow(MestaUiState())
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    private var dalsiId = 4

    init {
        obnovitPocasi()
    }

    fun obnovitPocasi() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    nacitani = true,
                    chybaPocasi = null
                )
            }

            try {
                val mesta = _uiState.value.mesta

                for (mesto in mesta) {
                    val sirka = mesto.zemepisnaSirka ?: continue
                    val delka = mesto.zemepisnaDelka ?: continue

                    try {
                        val pocasi = repository.nactiPocasi(
                            sirka,
                            delka
                        )

                        _uiState.update { stav ->
                            stav.copy(
                                mesta = stav.mesta.map {
                                    if (it.id == mesto.id) {
                                        it.copy(
                                            teplota = pocasi.teplotaC,
                                            pocasi = pocasi
                                        )
                                    } else {
                                        it
                                    }
                                }
                            )
                        }

                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: IOException) {
                        zaznamenatChybu(TypChybyPocasi.SIT)
                    } catch (e: HttpException) {
                        zaznamenatChybu(TypChybyPocasi.HTTP)
                    } catch (e: SerializationException) {
                        zaznamenatChybu(TypChybyPocasi.DATA)
                    } catch (e: Exception) {
                        zaznamenatChybu(TypChybyPocasi.OSTATNI)
                    }
                }
            } finally {
                _uiState.update {
                    it.copy(nacitani = false)
                }
            }
        }
    }

    private fun zaznamenatChybu(chyba: TypChybyPocasi) {
        _uiState.update {
            it.copy(
                chybaPocasi = it.chybaPocasi ?: chyba
            )
        }
    }

    fun pridatMesto(nazev: String): Boolean {
        val novyNazev = nazev.trim()

        if (novyNazev.isBlank()) {
            _uiState.update {
                it.copy(chyba = "Zadej název města.")
            }
            return false
        }

        if (_uiState.value.mesta.any {
                it.nazev.equals(novyNazev, ignoreCase = true)
            }
        ) {
            _uiState.update {
                it.copy(chyba = "Toto město už v seznamu existuje.")
            }
            return false
        }

        val noveMesto = StareMesto(
            id = dalsiId++,
            nazev = novyNazev
        )

        _uiState.update {
            it.copy(
                mesta = it.mesta + noveMesto,
                chyba = null
            )
        }

        return true
    }

    fun smazatMesto(id: Int) {
        _uiState.update {
            it.copy(
                mesta = it.mesta.filterNot { mesto ->
                    mesto.id == id
                },
                chyba = null
            )
        }
    }
}
