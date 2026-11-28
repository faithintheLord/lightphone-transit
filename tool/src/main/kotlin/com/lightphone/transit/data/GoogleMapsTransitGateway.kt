package com.lightphone.transit.data

import com.lightphone.transit.model.PlaceId
import com.lightphone.transit.model.PlaceSuggestion
import com.lightphone.transit.model.TransitError
import com.lightphone.transit.model.TransitRoute
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerializationException

class GoogleMapsTransitGateway(
    private val auth: TransitAuth,
    private val client: HttpClient = defaultClient(),
    private val placesBase: String = PLACES,
    private val directionsBase: String = DIRECTIONS,
) : TransitGateway {
    override suspend fun probe() {
        val text = get(placesBase, "input" to "a")
        val dto = decode<PlacesAutocompleteResponse>(text)
        when (dto.status.uppercase()) {
            "OK", "ZERO_RESULTS" -> Unit
            "REQUEST_DENIED" -> {
                auth.clear()
                throw TransitError.Unauthorized
            }
            "OVER_QUERY_LIMIT", "OVER_DAILY_LIMIT" -> throw TransitError.RateLimited(null)
            else -> throw TransitError.Unexpected(0, dto.errorMessage ?: dto.status)
        }
    }

    override suspend fun autocomplete(query: String): List<PlaceSuggestion> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val text = get(
            placesBase,
            "input" to trimmed,
            "types" to "geocode|establishment",
        )
        val dto = decode<PlacesAutocompleteResponse>(text)
        mapStatus(dto.status, dto.errorMessage)
        if (dto.predictions.isEmpty()) throw TransitError.NoResults
        return dto.predictions.map { it.toSuggestion() }
    }

    override suspend fun directions(origin: PlaceId, destination: PlaceId): List<TransitRoute> {
        val text = get(
            directionsBase,
            "origin" to "place_id:${origin.value}",
            "destination" to "place_id:${destination.value}",
            "mode" to "transit",
            "alternatives" to "true",
        )
        val dto = decode<DirectionsResponse>(text)
        mapStatus(dto.status, dto.errorMessage)
        if (dto.routes.isEmpty()) throw TransitError.NoResults
        return dto.routes.mapIndexed { index, route -> route.toRoute(index) }
    }

    private suspend fun get(url: String, vararg params: Pair<String, String>): String {
        val key = auth.requireApiKey().value
        val response = try {
            client.get(url) {
                parameter("key", key)
                params.forEach { (name, value) -> parameter(name, value) }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: TransitError) {
            throw e
        } catch (_: IOException) {
            throw TransitError.Network
        } catch (_: Exception) {
            throw TransitError.Network
        }
        return readSuccess(response)
    }

    private suspend fun readSuccess(response: HttpResponse): String {
        val text = response.bodyAsText()
        if (response.status.value == 401 || response.status.value == 403) {
            auth.clear()
            throw TransitError.Unauthorized
        }
        if (!response.status.isSuccess()) {
            throw TransitError.Unexpected(response.status.value, text.take(120))
        }
        return text
    }

    private inline fun <reified T> decode(text: String): T = try {
        transitJson.decodeFromString(text)
    } catch (_: SerializationException) {
        throw TransitError.Unexpected(0, "Bad JSON")
    }

    private suspend fun mapStatus(status: String, errorMessage: String?) {
        when (status.uppercase()) {
            "OK", "ZERO_RESULTS" -> Unit
            "REQUEST_DENIED", "INVALID_REQUEST" -> {
                if (status.equals("REQUEST_DENIED", ignoreCase = true)) {
                    auth.clear()
                    throw TransitError.Unauthorized
                }
                throw TransitError.Denied
            }
            "OVER_QUERY_LIMIT", "OVER_DAILY_LIMIT" -> throw TransitError.RateLimited(null)
            "NOT_FOUND" -> throw TransitError.NoResults
            else -> throw TransitError.Unexpected(0, errorMessage ?: status)
        }
    }

    companion object {
        private const val PLACES = "https://maps.googleapis.com/maps/api/place/autocomplete/json"
        private const val DIRECTIONS = "https://maps.googleapis.com/maps/api/directions/json"

        fun defaultClient(): HttpClient = HttpClient(OkHttp) {
            expectSuccess = false
            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
                connectTimeoutMillis = 15_000
                socketTimeoutMillis = 30_000
            }
            install(ContentNegotiation) {
                json(transitJson)
            }
        }
    }
}
