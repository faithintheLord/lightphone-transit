package com.lightphone.transit.ui.suggest

import androidx.lifecycle.viewModelScope
import com.lightphone.transit.TransitApp
import com.lightphone.transit.model.PlaceSuggestion
import com.lightphone.transit.model.TransitError
import com.lightphone.transit.ui.TransitMessages
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightContext
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SuggestUiState(
    val query: String = "",
    val loading: Boolean = false,
    val suggestions: List<PlaceSuggestion> = emptyList(),
    val errorMessage: String? = null,
)

class SuggestViewModel(
    lightContext: SealedLightContext,
) : LightViewModel<PlaceSuggestion>() {
    private val app = TransitApp.ensureInitialized(lightContext)
    private val _state = MutableStateFlow(SuggestUiState())
    val state: StateFlow<SuggestUiState> = _state.asStateFlow()
    private var job: Job? = null

    fun search(query: String) {
        job?.cancel()
        _state.value = _state.value.copy(query = query, loading = true, errorMessage = null)
        job = viewModelScope.launch {
            try {
                val results = app.gateway.autocomplete(query)
                _state.value = _state.value.copy(
                    loading = false,
                    suggestions = results,
                    errorMessage = if (results.isEmpty()) "No places found." else null,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: TransitError) {
                _state.value = _state.value.copy(
                    loading = false,
                    suggestions = emptyList(),
                    errorMessage = TransitMessages.error(e),
                )
            }
        }
    }
}
