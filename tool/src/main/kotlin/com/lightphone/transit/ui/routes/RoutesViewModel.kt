package com.lightphone.transit.ui.routes

import androidx.lifecycle.viewModelScope
import com.lightphone.transit.TransitApp
import com.lightphone.transit.model.PlaceId
import com.lightphone.transit.model.TransitError
import com.lightphone.transit.model.TransitRoute
import com.lightphone.transit.ui.TransitMessages
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightContext
import com.thelightphone.sdk.SimpleLightScreen
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RoutesUiState(
    val loading: Boolean = false,
    val routes: List<TransitRoute> = emptyList(),
    val errorMessage: String? = null,
)

class RoutesViewModel(
    lightContext: SealedLightContext,
    private val origin: PlaceId,
    private val destination: PlaceId,
) : LightViewModel<Unit>() {
    private val app = TransitApp.ensureInitialized(lightContext)
    private val _state = MutableStateFlow(RoutesUiState())
    val state: StateFlow<RoutesUiState> = _state.asStateFlow()
    private var job: Job? = null

    override fun onScreenShow(screen: SimpleLightScreen<Unit>) {
        refresh()
    }

    fun refresh() {
        job?.cancel()
        job = viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, errorMessage = null)
            try {
                val routes = app.gateway.directions(origin, destination)
                _state.value = RoutesUiState(loading = false, routes = routes)
            } catch (e: CancellationException) {
                throw e
            } catch (e: TransitError) {
                _state.value = RoutesUiState(
                    loading = false,
                    errorMessage = TransitMessages.error(e),
                )
            }
        }
    }
}
