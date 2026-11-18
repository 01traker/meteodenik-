
package cz.utb.meteodenik

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

//private const val TAG = "MestaViewModel"

class MestaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MestaUiState())

    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    private var dalsiId = 4

    fun pridatMesto(nazev: String): Boolean {
        val novyNazev = nazev.trim()

        if (novyNazev.isBlank()) {
            _uiState.update {
                it.copy(chyba = "Zadej název města.")
            }
            return false
        }

        val aktualniMesta = _uiState.value.mesta

        if (aktualniMesta.any {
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
    /*
    override fun onCleared() {
        super.onCleared()
        Log.d(TAG, "MestaViewModel onCleared")
    }
    */
}
