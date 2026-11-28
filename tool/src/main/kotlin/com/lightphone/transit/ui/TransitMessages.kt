package com.lightphone.transit.ui

import com.lightphone.transit.model.TransitError
import com.lightphone.transit.model.TransitRoute
import com.lightphone.transit.model.TransitStep

object TransitMessages {
    const val PAIR_PAGE_URL = "faithinthelord.github.io/lightphone-transit/pair"

    fun error(error: TransitError): String = when (error) {
        TransitError.NotPaired -> "Pair a Google Maps API key, or try demo."
        TransitError.Unauthorized -> "API key rejected. Pair again."
        TransitError.Denied -> "Enable Directions and Places APIs for this key."
        TransitError.NoResults -> "No transit routes found."
        is TransitError.RateLimited ->
            "Rate limited" + (error.retryAfterSeconds?.let { ". Retry in ${it}s." } ?: ".")
        TransitError.Network -> "Network error. Check connection."
        is TransitError.Unexpected -> error.message
    }

    fun routeSummaryLine(route: TransitRoute): String {
        val leave = route.departureText?.let { "leave $it" }
        return listOfNotNull(route.durationText, leave).joinToString(" · ")
    }

    fun routeDetailLine(route: TransitRoute): String {
        val transfer = when (route.transfers) {
            0 -> "direct"
            1 -> "1 transfer"
            else -> "${route.transfers} transfers"
        }
        return "${route.summary} · $transfer"
    }

    fun stepTitle(step: TransitStep): String = when (step) {
        is TransitStep.Walk -> step.instruction
        is TransitStep.Transit -> "${step.lineName}: ${step.instruction}"
    }

    fun stepDetail(step: TransitStep): String = when (step) {
        is TransitStep.Walk -> listOfNotNull(step.durationText, step.distanceText).joinToString(" · ")
        is TransitStep.Transit -> {
            val stops = step.numStops?.let { "$it stops" }
            val times = listOfNotNull(step.departureText, step.arrivalText).joinToString(" → ").ifBlank { null }
            listOfNotNull(
                step.fromStop?.let { "from $it" },
                step.toStop?.let { "to $it" },
                stops,
                times,
                step.durationText,
            ).joinToString(" · ")
        }
    }
}
