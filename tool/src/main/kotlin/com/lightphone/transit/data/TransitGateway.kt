package com.lightphone.transit.data

import com.lightphone.transit.model.PlaceId
import com.lightphone.transit.model.PlaceSuggestion
import com.lightphone.transit.model.TransitRoute

interface TransitGateway {
    suspend fun probe()
    suspend fun autocomplete(query: String): List<PlaceSuggestion>
    suspend fun directions(origin: PlaceId, destination: PlaceId): List<TransitRoute>
}
