package com.lightphone.transit

import com.lightphone.transit.data.PairingLimits
import com.lightphone.transit.data.maskApiKey
import com.lightphone.transit.data.parsePairingPayload
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PairingPayloadTest {
    @Test
    fun acceptsV1Payload() {
        val key = "AIza" + "a".repeat(35)
        val json = """{"v":1,"api_key":"$key"}"""
        val pairing = parsePairingPayload(json).getOrThrow()
        assertEquals(key, pairing.apiKey.value)
    }

    @Test
    fun rejectsWrongVersion() {
        val json = """{"v":2,"api_key":"${"x".repeat(20)}"}"""
        assertTrue(parsePairingPayload(json).isFailure)
    }

    @Test
    fun rejectsShortKey() {
        val json = """{"v":1,"api_key":"short"}"""
        assertTrue(parsePairingPayload(json).isFailure)
    }

    @Test
    fun rejectsOversizedKey() {
        val key = "x".repeat(PairingLimits.MAX_KEY_LENGTH + 1)
        val json = """{"v":1,"api_key":"$key"}"""
        assertTrue(parsePairingPayload(json).isFailure)
    }

    @Test
    fun rejectsHugePayload() {
        val json = """{"v":1,"api_key":"${"x".repeat(9_000)}"}"""
        assertTrue(parsePairingPayload(json).isFailure)
    }

    @Test
    fun masksApiKey() {
        val key = "AIza" + "a".repeat(35)
        val masked = maskApiKey(key)
        assertTrue(masked.startsWith("AIzaaaaa"))
        assertTrue(masked.endsWith(key.takeLast(4)))
        assertTrue(!masked.contains(key.substring(10, 30)))
    }
}
