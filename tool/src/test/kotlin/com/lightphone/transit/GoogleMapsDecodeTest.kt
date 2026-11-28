package com.lightphone.transit

import com.lightphone.transit.data.DirectionsResponse
import com.lightphone.transit.data.PlacesAutocompleteResponse
import com.lightphone.transit.data.toRoute
import com.lightphone.transit.data.toSuggestion
import com.lightphone.transit.data.transitJson
import com.lightphone.transit.model.TransitStep
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GoogleMapsDecodeTest {
    @Test
    fun decodesPlacesAutocomplete() {
        val json = """
            {
              "status": "OK",
              "predictions": [
                {
                  "place_id": "ChIJabc",
                  "structured_formatting": {
                    "main_text": "Grand Central",
                    "secondary_text": "New York, NY"
                  }
                }
              ]
            }
        """.trimIndent()
        val dto = transitJson.decodeFromString<PlacesAutocompleteResponse>(json)
        val suggestion = dto.predictions.first().toSuggestion()
        assertEquals("ChIJabc", suggestion.placeId.value)
        assertEquals("Grand Central", suggestion.primaryText)
        assertEquals("New York, NY", suggestion.secondaryText)
    }

    @Test
    fun decodesDirectionsTransit() {
        val json = """
            {
              "status": "OK",
              "routes": [
                {
                  "summary": "4",
                  "legs": [
                    {
                      "duration": { "text": "42 mins", "value": 2520 },
                      "departure_time": { "text": "8:12am" },
                      "arrival_time": { "text": "8:54am" },
                      "steps": [
                        {
                          "travel_mode": "WALKING",
                          "html_instructions": "Walk to <b>Grand Central</b>",
                          "duration": { "text": "4 mins" },
                          "distance": { "text": "0.2 mi" }
                        },
                        {
                          "travel_mode": "TRANSIT",
                          "html_instructions": "Subway towards Crown Hts",
                          "duration": { "text": "32 mins" },
                          "transit_details": {
                            "departure_stop": { "name": "Grand Central–42 St" },
                            "arrival_stop": { "name": "Brooklyn Bridge–City Hall" },
                            "departure_time": { "text": "8:16am" },
                            "arrival_time": { "text": "8:48am" },
                            "headsign": "Crown Hts–Utica Av",
                            "num_stops": 6,
                            "line": {
                              "short_name": "4",
                              "vehicle": { "type": "SUBWAY" }
                            }
                          }
                        }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()
        val dto = transitJson.decodeFromString<DirectionsResponse>(json)
        val route = dto.routes.first().toRoute(0)
        assertEquals("42 mins", route.durationText)
        assertEquals("8:12am", route.departureText)
        assertEquals(2, route.steps.size)
        assertTrue(route.steps[0] is TransitStep.Walk)
        val transit = route.steps[1] as TransitStep.Transit
        assertEquals("4", transit.lineName)
        assertEquals(6, transit.numStops)
        assertEquals("Grand Central–42 St", transit.fromStop)
    }
}
