package com.lightphone.transit.data

import kotlinx.serialization.json.Json

internal val transitJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = false
}
