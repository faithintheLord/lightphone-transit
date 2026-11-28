package com.lightphone.transit.model

sealed class TransitError : Exception() {
    data object NotPaired : TransitError()
    data object Unauthorized : TransitError()
    data object Denied : TransitError()
    data object NoResults : TransitError()
    data class RateLimited(val retryAfterSeconds: Int?) : TransitError()
    data object Network : TransitError()
    data class Unexpected(val status: Int, val detail: String?) : TransitError()

    override val message: String
        get() = when (this) {
            NotPaired -> "Not paired"
            Unauthorized -> "API key rejected"
            Denied -> "Directions or Places API denied"
            NoResults -> "No transit routes found"
            is RateLimited -> "Rate limited" + (retryAfterSeconds?.let { "; retry in ${it}s" } ?: "")
            Network -> "Network error"
            is Unexpected -> "Unexpected error ($status${detail?.let { ", $it" } ?: ""})"
        }
}
