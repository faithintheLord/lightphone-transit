package com.lightphone.transit.model

@JvmInline
value class ApiKey(val value: String)

@JvmInline
value class PlaceId(val value: String)

@JvmInline
value class RouteId(val value: String)

data class Pairing(val apiKey: ApiKey)

data class PlaceSuggestion(
    val placeId: PlaceId,
    val primaryText: String,
    val secondaryText: String?,
)

data class TransitRoute(
    val id: RouteId,
    val summary: String,
    val durationText: String,
    val departureText: String?,
    val arrivalText: String?,
    val transfers: Int,
    val steps: List<TransitStep>,
)

sealed class TransitStep {
    abstract val durationText: String?

    data class Walk(
        val instruction: String,
        override val durationText: String?,
        val distanceText: String?,
    ) : TransitStep()

    data class Transit(
        val instruction: String,
        val lineName: String,
        val vehicleType: String?,
        val headsign: String?,
        val fromStop: String?,
        val toStop: String?,
        val departureText: String?,
        val arrivalText: String?,
        val numStops: Int?,
        override val durationText: String?,
    ) : TransitStep()
}

enum class SessionMode {
    UNPAIRED,
    DEMO,
    LIVE,
}
