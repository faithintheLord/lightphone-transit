package com.lightphone.transit.data

import com.lightphone.transit.model.PlaceId
import com.lightphone.transit.model.PlaceSuggestion
import com.lightphone.transit.model.RouteId
import com.lightphone.transit.model.TransitRoute
import com.lightphone.transit.model.TransitStep
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PlacesAutocompleteResponse(
    val status: String,
    @SerialName("error_message") val errorMessage: String? = null,
    val predictions: List<PlacePredictionDto> = emptyList(),
)

@Serializable
internal data class PlacePredictionDto(
    @SerialName("place_id") val placeId: String,
    @SerialName("structured_formatting") val structured: StructuredFormattingDto? = null,
    val description: String? = null,
)

@Serializable
internal data class StructuredFormattingDto(
    @SerialName("main_text") val mainText: String,
    @SerialName("secondary_text") val secondaryText: String? = null,
)

@Serializable
internal data class DirectionsResponse(
    val status: String,
    @SerialName("error_message") val errorMessage: String? = null,
    val routes: List<DirectionsRouteDto> = emptyList(),
)

@Serializable
internal data class DirectionsRouteDto(
    val summary: String? = null,
    val legs: List<DirectionsLegDto> = emptyList(),
)

@Serializable
internal data class DirectionsLegDto(
    val duration: TextValueDto? = null,
    @SerialName("departure_time") val departureTime: TimeDto? = null,
    @SerialName("arrival_time") val arrivalTime: TimeDto? = null,
    val steps: List<DirectionsStepDto> = emptyList(),
)

@Serializable
internal data class DirectionsStepDto(
    @SerialName("travel_mode") val travelMode: String,
    @SerialName("html_instructions") val htmlInstructions: String? = null,
    val duration: TextValueDto? = null,
    val distance: TextValueDto? = null,
    @SerialName("transit_details") val transitDetails: TransitDetailsDto? = null,
)

@Serializable
internal data class TransitDetailsDto(
    @SerialName("departure_stop") val departureStop: StopDto? = null,
    @SerialName("arrival_stop") val arrivalStop: StopDto? = null,
    @SerialName("departure_time") val departureTime: TimeDto? = null,
    @SerialName("arrival_time") val arrivalTime: TimeDto? = null,
    val headsign: String? = null,
    @SerialName("num_stops") val numStops: Int? = null,
    val line: TransitLineDto? = null,
)

@Serializable
internal data class TransitLineDto(
    @SerialName("short_name") val shortName: String? = null,
    val name: String? = null,
    val vehicle: VehicleDto? = null,
)

@Serializable
internal data class VehicleDto(
    val type: String? = null,
    val name: String? = null,
)

@Serializable
internal data class StopDto(
    val name: String? = null,
)

@Serializable
internal data class TimeDto(
    val text: String? = null,
    val value: Long? = null,
)

@Serializable
internal data class TextValueDto(
    val text: String? = null,
    val value: Long? = null,
)

internal fun PlacePredictionDto.toSuggestion(): PlaceSuggestion {
    val primary = structured?.mainText ?: description ?: placeId
    return PlaceSuggestion(
        placeId = PlaceId(placeId),
        primaryText = primary,
        secondaryText = structured?.secondaryText,
    )
}

internal fun DirectionsRouteDto.toRoute(index: Int): TransitRoute {
    val leg = legs.firstOrNull()
    val steps = leg?.steps?.map { it.toStep() }.orEmpty()
    val transfers = steps.count { it is TransitStep.Transit }.let { transitLegs ->
        (transitLegs - 1).coerceAtLeast(0)
    }
    val summary = summary?.takeIf { it.isNotBlank() }
        ?: steps.filterIsInstance<TransitStep.Transit>().joinToString(" · ") { it.lineName }
            .ifBlank { "Transit" }
    return TransitRoute(
        id = RouteId("gmaps_$index"),
        summary = summary,
        durationText = leg?.duration?.text ?: "—",
        departureText = leg?.departureTime?.text,
        arrivalText = leg?.arrivalTime?.text,
        transfers = transfers,
        steps = steps,
    )
}

internal fun DirectionsStepDto.toStep(): TransitStep {
    val instruction = htmlInstructions?.stripHtml().orEmpty().ifBlank { travelMode }
    return if (travelMode.equals("TRANSIT", ignoreCase = true) && transitDetails != null) {
        val td = transitDetails
        val line = td.line?.shortName?.takeIf { it.isNotBlank() }
            ?: td.line?.name
            ?: "Transit"
        TransitStep.Transit(
            instruction = instruction.ifBlank { "Take $line" },
            lineName = line,
            vehicleType = td.line?.vehicle?.type ?: td.line?.vehicle?.name,
            headsign = td.headsign,
            fromStop = td.departureStop?.name,
            toStop = td.arrivalStop?.name,
            departureText = td.departureTime?.text,
            arrivalText = td.arrivalTime?.text,
            numStops = td.numStops,
            durationText = duration?.text,
        )
    } else {
        TransitStep.Walk(
            instruction = instruction.ifBlank { "Walk" },
            durationText = duration?.text,
            distanceText = distance?.text,
        )
    }
}

internal fun String.stripHtml(): String =
    replace(Regex("<[^>]+>"), " ")
        .replace("&nbsp;", " ")
        .replace(Regex("\\s+"), " ")
        .trim()
