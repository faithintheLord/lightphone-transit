package com.lightphone.transit.ui.account

import androidx.lifecycle.viewModelScope
import com.lightphone.transit.TransitApp
import com.lightphone.transit.data.maskApiKey
import com.lightphone.transit.model.SessionMode
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class AccountUiState(
    val mode: SessionMode = SessionMode.UNPAIRED,
    val maskedKey: String? = null,
)

class AccountViewModel(
    lightContext: SealedLightContext,
) : LightViewModel<Unit>() {
    private val app = TransitApp.ensureInitialized(lightContext)
    private val _state = MutableStateFlow(AccountUiState())
    val state: StateFlow<AccountUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            app.mode.collectLatest { mode ->
                val key = app.auth.pairing.first()?.apiKey?.value
                _state.value = AccountUiState(
                    mode = mode,
                    maskedKey = key?.let { maskApiKey(it) },
                )
            }
        }
    }

    fun disconnect(onDone: () -> Unit) {
        viewModelScope.launch {
            when (app.mode.value) {
                SessionMode.DEMO -> app.exitDemo()
                SessionMode.LIVE, SessionMode.UNPAIRED -> {
                    app.pairingStore.clear()
                    app.onDisconnected()
                }
            }
            onDone()
        }
    }
}
