package com.lightphone.transit.ui.pair

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.lightphone.transit.TransitApp
import com.lightphone.transit.data.maskApiKey
import com.lightphone.transit.data.parsePairingPayload
import com.lightphone.transit.model.Pairing
import com.lightphone.transit.model.TransitError
import com.lightphone.transit.ui.TransitMessages
import com.thelightphone.sdk.LightQrCodeScanner
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar
import com.thelightphone.sdk.ui.LightFullscreenModal
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.gridUnitsAsDp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PairQrScreen(sealedActivity: SealedLightActivity) : SimpleLightScreen<Unit>(sealedActivity) {
    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        var pending by remember { mutableStateOf<String?>(null) }
        var confirm by remember { mutableStateOf<Pairing?>(null) }
        var saving by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        val app = remember { TransitApp.ensureInitialized(lightContext) }
        val scope = rememberCoroutineScope()

        LightTheme(colors = themeColors) {
            val awaiting = confirm
            if (awaiting != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(LightThemeTokens.colors.background),
                ) {
                    LightTopBar(
                        leftButton = LightBarButton.LightIcon(
                            icon = LightIcons.BACK,
                            onClick = {
                                if (!saving) {
                                    confirm = null
                                    pending = null
                                }
                            },
                        ),
                        center = LightTopBarCenter.Text("Confirm"),
                    )
                    LightText(
                        "Save this Google Maps API key on the phone?",
                        LightTextVariant.Heading,
                        modifier = Modifier.padding(horizontal = 1f.gridUnitsAsDp(), vertical = 1f.gridUnitsAsDp()),
                    )
                    LightText(
                        maskApiKey(awaiting.apiKey.value),
                        LightTextVariant.Copy,
                        modifier = Modifier.padding(horizontal = 1f.gridUnitsAsDp()),
                    )
                    LightText(
                        "Only save a key from YOUR pairing page. A stranger’s QR can log your place searches under their Google Cloud project.",
                        LightTextVariant.Detail,
                        lighten = true,
                        modifier = Modifier.padding(horizontal = 1f.gridUnitsAsDp(), vertical = 0.5f.gridUnitsAsDp()),
                    )
                    LightText(
                        "Enable Directions API and Places API. Restrict the key in Google Cloud (APIs + Android app).",
                        LightTextVariant.Detail,
                        lighten = true,
                        modifier = Modifier.padding(horizontal = 1f.gridUnitsAsDp(), vertical = 0.5f.gridUnitsAsDp()),
                    )
                    LightBottomBar(
                        listOf(
                            LightBarButton.Text("CANCEL") {
                                if (!saving) {
                                    confirm = null
                                    pending = null
                                }
                            },
                            LightBarButton.Text(if (saving) "…" else "SAVE") {
                                if (saving) return@Text
                                saving = true
                                scope.launch {
                                    try {
                                        withContext(Dispatchers.IO) {
                                            app.pairingStore.save(awaiting)
                                            app.onPaired()
                                            try {
                                                app.gateway.probe()
                                            } catch (e: TransitError) {
                                                if (e is TransitError.Unauthorized) {
                                                    app.pairingStore.clear()
                                                    app.onDisconnected()
                                                }
                                                throw e
                                            }
                                        }
                                        goBack()
                                    } catch (e: kotlin.coroutines.cancellation.CancellationException) {
                                        throw e
                                    } catch (e: TransitError) {
                                        error = TransitMessages.error(e)
                                        if (e is TransitError.Unauthorized) {
                                            confirm = null
                                            pending = null
                                        }
                                        saving = false
                                    } catch (e: Exception) {
                                        error = e.message ?: "Could not save pairing"
                                        saving = false
                                    }
                                }
                            },
                        ),
                    )
                }
            } else {
                LightQrCodeScanner(
                    title = "Scan QR",
                    onScanned = { if (confirm == null && !saving) pending = it },
                    onBack = { goBack() },
                    modifier = Modifier.background(LightThemeTokens.colors.background),
                )
            }
        }
        error?.let { message ->
            LightFullscreenModal(message = message, onClose = { error = null })
        }

        LaunchedEffect(pending) {
            val raw = pending ?: return@LaunchedEffect
            if (confirm != null || saving) return@LaunchedEffect
            val parsed = parsePairingPayload(raw)
            parsed.fold(
                onSuccess = { pairing ->
                    confirm = pairing
                },
                onFailure = {
                    error = it.message ?: "Invalid QR code"
                    pending = null
                },
            )
        }
    }
}
