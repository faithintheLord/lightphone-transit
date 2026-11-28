package com.lightphone.transit

import com.lightphone.transit.data.DemoTransitGateway
import com.lightphone.transit.model.TransitError
import com.lightphone.transit.model.TransitStep
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class DemoTransitGatewayTest {
    private val gateway = DemoTransitGateway()

    @Test
    fun autocompleteFindsGrandCentral() = runTest {
        val hits = gateway.autocomplete("grand")
        assertTrue(hits.any { it.placeId == DemoTransitGateway.GRAND_CENTRAL })
    }

    @Test
    fun directionsNycHasWalkAndTransit() = runTest {
        val routes = gateway.directions(
            DemoTransitGateway.GRAND_CENTRAL,
            DemoTransitGateway.BROOKLYN_BRIDGE,
        )
        assertTrue(routes.size >= 2)
        val first = routes.first()
        assertEquals("42 min", first.durationText)
        assertTrue(first.steps.any { it is TransitStep.Walk })
        assertTrue(first.steps.any { it is TransitStep.Transit })
        val subway = first.steps.filterIsInstance<TransitStep.Transit>().first()
        assertEquals("4", subway.lineName)
        assertEquals("8:16 AM", subway.departureText)
    }

    @Test
    fun londonRouteHasTransfer() = runTest {
        val routes = gateway.directions(
            DemoTransitGateway.KINGS_CROSS,
            DemoTransitGateway.WESTMINSTER,
        )
        assertEquals(1, routes.size)
        assertEquals(1, routes.first().transfers)
    }

    @Test
    fun unknownDemoPairThrowsNoResults() = runTest {
        assertFailsWith<TransitError.NoResults> {
            gateway.directions(
                DemoTransitGateway.KINGS_CROSS,
                DemoTransitGateway.BROOKLYN_BRIDGE,
            )
        }
    }
}
