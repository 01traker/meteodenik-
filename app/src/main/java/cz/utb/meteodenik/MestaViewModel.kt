package cz.utb.meteodenik

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.Mesto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository
) : ViewModel() {

    private data class StavAkce(
        val nacitani: Boolean = false,
        val chyba: TypChybyPocasi? = null,
        val zprava: String? = null
    )

    private val stavAkce = MutableStateFlow(StavAkce())

    val uiState: StateFlow<MestaUiState> =
        combine(
            repository.sledujMesta(),
            stavAkce
        ) { mesta, akce ->
            MestaUiState(
                mesta = mesta,
                chyba = akce.zprava,
                chybaPocasi = akce.chyba,
                nacitani = akce.nacitani
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MestaUiState(nacitani = true)
        )

    init {
        obnovitPocasi()
    }

    fun obnovitPocasi() {
        viewModelScope.launch {

            stavAkce.update {
                it.copy(
                    nacitani = true,
                    chyba = null,
                    zprava = null
                )
            }

            try {
                Log.d("Vlakna", "obnov() před: ${Thread.currentThread().name}")
                val chyba = repository.obnovPocasi()
                Log.d("Vlakna", "obnov() po: ${Thread.currentThread().name}")

                stavAkce.update {
                    it.copy(chyba = chyba?.naTypChyby())
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                stavAkce.update {
                    it.copy(chyba = TypChybyPocasi.OSTATNI)
                }
            } finally {
                stavAkce.update {
                    it.copy(nacitani = false)
                }
            }
        }
    }

    fun pridatMesto(nazev: String) {
        val dotaz = nazev.trim()

        if (dotaz.isBlank()) {
            stavAkce.update {
                it.copy(zprava = "Zadej název města.")
            }
            return
        }

        if (uiState.value.mesta.any {
                it.mesto.nazev.equals(dotaz, ignoreCase = true)
            }
        ) {
            stavAkce.update {
                it.copy(zprava = "Toto město už v seznamu existuje.")
            }
            return
        }

        viewModelScope.launch {
            stavAkce.update {
                it.copy(
                    nacitani = true,
                    chyba = null,
                    zprava = null
                )
            }

            try {
                when (val vysledek = repository.najdiMesta(dotaz)) {

                    is VysledekSite.Uspech -> {
                        val nalezene = vysledek.data.firstOrNull()

                        if (nalezene == null) {
                            stavAkce.update {
                                it.copy(zprava = "Město nebylo nalezeno.")
                            }
                        } else {
                            repository.pridejMesto(nalezene)

                            val chyba = repository.obnovPocasi()

                            stavAkce.update {
                                it.copy(chyba = chyba?.naTypChyby())
                            }
                        }
                    }

                    is VysledekSite.Selhani -> {
                        stavAkce.update {
                            it.copy(
                                chyba = vysledek.duvod.naTypChyby()
                            )
                        }
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                stavAkce.update {
                    it.copy(chyba = TypChybyPocasi.OSTATNI)
                }
            } finally {
                stavAkce.update {
                    it.copy(nacitani = false)
                }
            }
        }
    }

    fun smazatMesto(id: Int) {
        val mesto = uiState.value.mesta
            .firstOrNull { it.mesto.id == id }
            ?.mesto ?: return

        viewModelScope.launch {
            repository.smazMesto(mesto)
        }
    }

    private fun DuvodSelhani.naTypChyby(): TypChybyPocasi =
        when (this) {
            DuvodSelhani.BEZ_PRIPOJENI,
            DuvodSelhani.SERVER_NEODPOVIDA ->
                TypChybyPocasi.SIT

            DuvodSelhani.PRILIS_MNOHO_DOTAZU,
            DuvodSelhani.CHYBA_POZADAVKU,
            DuvodSelhani.CHYBA_SERVERU ->
                TypChybyPocasi.HTTP

            DuvodSelhani.NEPLATNA_ODPOVED ->
                TypChybyPocasi.DATA

            DuvodSelhani.JINA_CHYBA_SITE ->
                TypChybyPocasi.OSTATNI
        }
}