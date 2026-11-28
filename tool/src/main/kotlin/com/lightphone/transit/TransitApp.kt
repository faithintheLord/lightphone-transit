package com.lightphone.transit

import com.lightphone.transit.data.DemoTransitGateway
import com.lightphone.transit.data.GoogleMapsTransitGateway
import com.lightphone.transit.data.PairingStore
import com.lightphone.transit.data.TransitAuth
import com.lightphone.transit.data.TransitGateway
import com.lightphone.transit.model.SessionMode
import com.thelightphone.sdk.SealedLightContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

class TransitApp private constructor(
    val pairingStore: PairingStore,
    val auth: TransitAuth,
    private val liveGateway: GoogleMapsTransitGateway,
    private val demoGateway: DemoTransitGateway,
) {
    private val _mode = MutableStateFlow(SessionMode.UNPAIRED)
    val mode: StateFlow<SessionMode> = _mode.asStateFlow()

    val gateway: TransitGateway
        get() = when (_mode.value) {
            SessionMode.LIVE -> liveGateway
            SessionMode.DEMO -> demoGateway
            SessionMode.UNPAIRED -> demoGateway
        }

    fun enterDemo() {
        _mode.value = SessionMode.DEMO
    }

    fun exitDemo() {
        if (_mode.value == SessionMode.DEMO) {
            _mode.value = SessionMode.UNPAIRED
        }
    }

    suspend fun syncModeFromPairing() {
        val paired = auth.pairing.first() != null
        _mode.value = if (paired) SessionMode.LIVE else {
            if (_mode.value == SessionMode.DEMO) SessionMode.DEMO else SessionMode.UNPAIRED
        }
    }

    suspend fun onPaired() {
        _mode.value = SessionMode.LIVE
    }

    suspend fun onDisconnected() {
        _mode.value = SessionMode.UNPAIRED
    }

    companion object {
        @Volatile
        private var instance: TransitApp? = null

        fun get(): TransitApp = instance ?: error("TransitApp not initialized")

        fun ensureInitialized(lightContext: SealedLightContext): TransitApp {
            return instance ?: synchronized(this) {
                instance ?: create(lightContext).also { instance = it }
            }
        }

        private fun create(lightContext: SealedLightContext): TransitApp {
            val pairingStore = PairingStore(lightContext.dataStore)
            val auth = TransitAuth(pairingStore)
            return TransitApp(
                pairingStore = pairingStore,
                auth = auth,
                liveGateway = GoogleMapsTransitGateway(auth),
                demoGateway = DemoTransitGateway(),
            )
        }
    }
}
