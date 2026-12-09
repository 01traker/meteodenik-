package cz.utb.meteodenik.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj
) : ViewModel() {

    private val _stav = MutableStateFlow(HistorieUiState())
    val stav: StateFlow<HistorieUiState> = _stav.asStateFlow()

    fun nactiHistorii(nazevMesta: String = "Zlín") {
        viewModelScope.launch {
            Log.d(TAG, "před voláním -> ${Thread.currentThread().name}")
            _stav.update { it.copy(nacitaSe = true, chyba = null, hodnoty = emptyList()) }

            try {
                // HistorieZdroj je main-safe; přepíná si dispatcher sám.
                val hodnoty = zdroj.tydenniHistorie(nazevMesta)
                _stav.update {
                    it.copy(nacitaSe = false, hodnoty = hodnoty, chyba = null)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _stav.update {
                    it.copy(nacitaSe = false, chyba = e.message ?: "Neznámá chyba")
                }
            }

            Log.d(TAG, "po volání -> ${Thread.currentThread().name}")
        }
    }

    companion object {
        private const val TAG = "HistorieViewModel"
    }
}
