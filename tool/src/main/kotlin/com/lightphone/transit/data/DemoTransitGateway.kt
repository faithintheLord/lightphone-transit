package com.lightphone.transit.data

import com.lightphone.transit.model.PlaceId
import com.lightphone.transit.model.PlaceSuggestion
import com.lightphone.transit.model.RouteId
import com.lightphone.transit.model.TransitError
import com.lightphone.transit.model.TransitRoute
import com.lightphone.transit.model.TransitStep

/**
 * Deterministic sample trips (NYC + London) so every screen works without a Google key.
 */
class DemoTransitGateway : TransitGateway {
    override suspend fun probe() = Unit

    override suspend fun autocomplete(query: String): List<PlaceSuggestion> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return PLACES
        return PLACES.filter {
            it.primaryText.lowercase().contains(q) ||
                (it.secondaryText?.lowercase()?.contains(q) == true)
        }.ifEmpty { throw TransitError.NoResults }
    }

    override suspend fun directions(origin: PlaceId, destination: PlaceId): List<TransitRoute> {
        val key = origin to destination
        return ROUTES[key] ?: ROUTES.values.first()
    }

    companion object {
        val GRAND_CENTRAL = PlaceId("demo_gct")
        val BROOKLYN_BRIDGE = PlaceId("demo_bb")
        val KINGS_CROSS = PlaceId("demo_kx")
        val WESTMINSTER = PlaceId("demo_wm")

        val PLACES = listOf(
            PlaceSuggestion(GRAND_CENTRAL, "Grand Central Terminal", "New York, NY, USA"),
            PlaceSuggestion(BROOKLYN_BRIDGE, "Brooklyn Bridge", "New York, NY, USA"),
            PlaceSuggestion(KINGS_CROSS, "London King's Cross", "London, UK"),
            PlaceSuggestion(WESTMINSTER, "Westminster", "London, UK"),
        )

        private val ROUTES: Map<Pair<PlaceId, PlaceId>, List<TransitRoute>> = mapOf(
            (GRAND_CENTRAL to BROOKLYN_BRIDGE) to listOf(
                TransitRoute(
                    id = RouteId("demo_nyc_1"),
                    summary = "4",
                    durationText = "42 min",
                    departureText = "8:12 AM",
                    arrivalText = "8:54 AM",
                    transfers = 1,
                    steps = listOf(
                        TransitStep.Walk(
                            instruction = "Walk to Grand Central–42 St",
                            durationText = "4 min",
                            distanceText = "0.2 mi",
                        ),
                        TransitStep.Transit(
                            instruction = "Take the 4 toward Crown Hts–Utica Av",
                            lineName = "4",
                            vehicleType = "SUBWAY",
                            headsign = "Crown Hts–Utica Av",
                            fromStop = "Grand Central–42 St",
                            toStop = "Brooklyn Bridge–City Hall",
                            departureText = "8:16 AM",
                            arrivalText = "8:48 AM",
                            numStops = 6,
                            durationText = "32 min",
                        ),
                        TransitStep.Walk(
                            instruction = "Walk to Brooklyn Bridge",
                            durationText = "6 min",
                            distanceText = "0.3 mi",
                        ),
                    ),
                ),
                TransitRoute(
                    id = RouteId("demo_nyc_2"),
                    summary = "6",
                    durationText = "51 min",
                    departureText = "8:18 AM",
                    arrivalText = "9:09 AM",
                    transfers = 0,
                    steps = listOf(
                        TransitStep.Walk(
                            instruction = "Walk to Grand Central–42 St",
                            durationText = "4 min",
                            distanceText = "0.2 mi",
                        ),
                        TransitStep.Transit(
                            instruction = "Take the 6 toward Brooklyn Bridge–City Hall",
                            lineName = "6",
                            vehicleType = "SUBWAY",
                            headsign = "Brooklyn Bridge–City Hall",
                            fromStop = "Grand Central–42 St",
                            toStop = "Brooklyn Bridge–City Hall",
                            departureText = "8:22 AM",
                            arrivalText = "9:02 AM",
                            numStops = 8,
                            durationText = "40 min",
                        ),
                        TransitStep.Walk(
                            instruction = "Walk to Brooklyn Bridge",
                            durationText = "7 min",
                            distanceText = "0.3 mi",
                        ),
                    ),
                ),
            ),
            (KINGS_CROSS to WESTMINSTER) to listOf(
                TransitRoute(
                    id = RouteId("demo_lon_1"),
                    summary = "Victoria / Circle",
                    durationText = "18 min",
                    departureText = "9:05 AM",
                    arrivalText = "9:23 AM",
                    transfers = 1,
                    steps = listOf(
                        TransitStep.Walk(
                            instruction = "Walk to King's Cross St. Pancras",
                            durationText = "3 min",
                            distanceText = "0.1 mi",
                        ),
                        TransitStep.Transit(
                            instruction = "Take the Victoria line toward Brixton",
                            lineName = "Victoria",
                            vehicleType = "SUBWAY",
                            headsign = "Brixton",
                            fromStop = "King's Cross St. Pancras",
                            toStop = "Victoria",
                            departureText = "9:08 AM",
                            arrivalText = "9:14 AM",
                            numStops = 3,
                            durationText = "6 min",
                        ),
                        TransitStep.Transit(
                            instruction = "Take the Circle line toward Edgware Road",
                            lineName = "Circle",
                            vehicleType = "SUBWAY",
                            headsign = "Edgware Road",
                            fromStop = "Victoria",
                            toStop = "Westminster",
                            departureText = "9:17 AM",
                            arrivalText = "9:20 AM",
                            numStops = 1,
                            durationText = "3 min",
                        ),
                        TransitStep.Walk(
                            instruction = "Walk to Westminster",
                            durationText = "3 min",
                            distanceText = "0.1 mi",
                        ),
                    ),
                ),
            ),
        )
    }
}
