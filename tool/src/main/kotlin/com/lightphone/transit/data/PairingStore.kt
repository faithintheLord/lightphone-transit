package com.lightphone.transit.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.lightphone.transit.model.ApiKey
import com.lightphone.transit.model.Pairing
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString

class PairingStore(
    private val dataStore: DataStore<Preferences>,
) {
    private val cipher = PairingCipher()
    val pairing: Flow<Pairing?> = dataStore.data.map { prefs ->
        val blob = prefs[ENCRYPTED_PAIRING] ?: return@map null
        runCatching {
            val json = cipher.decrypt(blob.decodeHex())
            val dto = transitJson.decodeFromString<StoredPairingDto>(json)
            Pairing(ApiKey(dto.apiKey))
        }.getOrNull()
    }

    suspend fun save(pairing: Pairing) {
        val json = transitJson.encodeToString(StoredPairingDto(pairing.apiKey.value))
        val blob = cipher.encrypt(json).encodeHex()
        dataStore.edit { it[ENCRYPTED_PAIRING] = blob }
    }

    suspend fun clear() {
        dataStore.edit { it.remove(ENCRYPTED_PAIRING) }
    }

    companion object {
        private val ENCRYPTED_PAIRING = stringPreferencesKey("encrypted_pairing")

        private fun ByteArray.encodeHex(): String = joinToString("") { "%02x".format(it) }
        private fun String.decodeHex(): ByteArray {
            check(length % 2 == 0)
            return chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        }
    }
}

@Serializable
private data class StoredPairingDto(val apiKey: String)
