package com.lightphone.transit.ui.home

import androidx.lifecycle.viewModelScope
import com.lightphone.transit.TransitApp
import com.lightphone.transit.model.PlaceId
import com.lightphone.transit.model.PlaceSuggestion
import com.lightphone.transit.model.SessionMode
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightContext
import com.thelightphone.sdk.SimpleLightScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class SelectedPlace(
    val placeId: PlaceId,
    val label: String,
)

data class HomeUiState(
    val mode: SessionMode = SessionMode.UNPAIRED,
    val from: SelectedPlace? = null,
    val to: SelectedPlace? = null,
    val errorMessage: String? = null,
)

class HomeViewModel(
    lightContext: SealedLightContext,
) : LightViewModel<Unit>() {
    private val app = TransitApp.ensureInitialized(lightContext)
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            app.auth.pairing.collectLatest {
                app.syncModeFromPairing()
                applyMode(app.mode.value)
            }
        }
        viewModelScope.launch {
            app.mode.collectLatest { mode -> applyMode(mode) }
        }
    }

    private fun applyMode(mode: SessionMode) {
        val current = _state.value
        val demoTrip = isDemoPlace(current.from) || isDemoPlace(current.to)
        val clearTrip = mode != SessionMode.DEMO && demoTrip
        _state.value = current.copy(
            mode = mode,
            from = if (clearTrip) null else current.from,
            to = if (clearTrip) null else current.to,
        )
    }

    private fun isDemoPlace(place: SelectedPlace?): Boolean =
        place?.placeId?.value?.startsWith("demo_") == true

    override fun onScreenShow(screen: SimpleLightScreen<Unit>) {
        viewModelScope.launch {
            app.syncModeFromPairing()
            _state.value = _state.value.copy(mode = app.mode.value)
        }
    }

    fun enterDemo() {
        app.enterDemo()
        _state.value = _state.value.copy(
            mode = SessionMode.DEMO,
            from = SelectedPlace(
                DemoDefaults.FROM.placeId,
                DemoDefaults.FROM.primaryText,
            ),
            to = SelectedPlace(
                DemoDefaults.TO.placeId,
                DemoDefaults.TO.primaryText,
            ),
            errorMessage = null,
        )
    }

    fun setFrom(suggestion: PlaceSuggestion) {
        _state.value = _state.value.copy(
            from = SelectedPlace(suggestion.placeId, suggestion.primaryText),
            errorMessage = null,
        )
    }

    fun setTo(suggestion: PlaceSuggestion) {
        _state.value = _state.value.copy(
            to = SelectedPlace(suggestion.placeId, suggestion.primaryText),
            errorMessage = null,
        )
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun requireTrip(): Pair<SelectedPlace, SelectedPlace>? {
        val from = _state.value.from
        val to = _state.value.to
        if (from == null || to == null) {
            _state.value = _state.value.copy(errorMessage = "Set origin and destination.")
            return null
        }
        return from to to
    }
}

object DemoDefaults {
    val FROM = com.lightphone.transit.data.DemoTransitGateway.PLACES[0]
    val TO = com.lightphone.transit.data.DemoTransitGateway.PLACES[1]
}
