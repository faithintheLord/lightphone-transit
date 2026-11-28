package com.lightphone.transit

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Guardrail: tool sources must not pull Static Maps / Places Photo / Street View URLs.
 */
class NoMapChromeScanTest {
    @Test
    fun mainSourcesAvoidMapChromeApis() {
        val root = File("src/main")
        assertTrue(root.exists(), "src/main missing")
        val banned = listOf(
            "maps.googleapis.com/maps/api/staticmap",
            "StreetView",
            "places/photo",
            "MapsCompose",
            "SupportMapFragment",
            "MapView",
        )
        val offenders = root.walkTopDown()
            .filter { it.isFile && (it.extension == "kt" || it.extension == "xml") }
            .flatMap { file ->
                val text = file.readText()
                banned.filter { needle -> text.contains(needle) }.map { "${file.path}: $it" }
            }
            .toList()
        assertTrue(offenders.isEmpty(), offenders.joinToString("\n"))
    }
}
