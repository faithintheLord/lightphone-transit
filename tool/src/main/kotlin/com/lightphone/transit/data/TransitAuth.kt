package com.lightphone.transit.data

import com.lightphone.transit.model.ApiKey
import com.lightphone.transit.model.Pairing
import com.lightphone.transit.model.TransitError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

fun interface CredentialClear {
    suspend fun clear()
}

class TransitAuth(
    val pairing: Flow<Pairing?>,
    private val clearAction: CredentialClear,
) {
    constructor(pairingStore: PairingStore) : this(
        pairing = pairingStore.pairing,
        clearAction = CredentialClear { pairingStore.clear() },
    )

    suspend fun requireApiKey(): ApiKey {
        return pairing.first()?.apiKey ?: throw TransitError.NotPaired
    }

    suspend fun clear() {
        clearAction.clear()
    }
}
