package com.lightphone.transit.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lightphone.transit.model.SessionMode
import com.lightphone.transit.ui.TransitMessages
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextField
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.gridUnitsAsDp

@Composable
fun HomeContent(
    state: HomeUiState,
    onScan: () -> Unit,
    onDemo: () -> Unit,
    onEditFrom: () -> Unit,
    onEditTo: () -> Unit,
    onRoutes: () -> Unit,
    onAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightThemeTokens.colors.background),
    ) {
        LightTopBar(center = LightTopBarCenter.Text("Transit"))
        when (state.mode) {
            SessionMode.UNPAIRED -> {
                LightText(
                    text = "Public transit anywhere Google Maps covers — text only, no maps or photos.\n\n" +
                        "On a computer, open\n${TransitMessages.PAIR_PAGE_URL}\n" +
                        "Paste a Google Maps API key, then scan the QR.\n\n" +
                        "Or try demo routes without a key.",
                    variant = LightTextVariant.Copy,
                    modifier = Modifier.padding(horizontal = 1f.gridUnitsAsDp(), vertical = 1f.gridUnitsAsDp()),
                )
                LightBottomBar(
                    listOf(
                        LightBarButton.Text("SCAN", onClick = onScan),
                        LightBarButton.Text("TRY DEMO", onClick = onDemo),
                    ),
                )
            }
            SessionMode.DEMO, SessionMode.LIVE -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 1f.gridUnitsAsDp()),
                ) {
                    if (state.mode == SessionMode.DEMO) {
                        LightText(
                            "Demo · NYC sample",
                            LightTextVariant.Detail,
                            lighten = true,
                            modifier = Modifier.padding(vertical = 0.5f.gridUnitsAsDp()),
                        )
                    }
                    LightTextField(
                        label = "From",
                        value = state.from?.label ?: "Tap to enter",
                        placeholder = "Origin",
                        onClick = onEditFrom,
                        modifier = Modifier.padding(top = 0.5f.gridUnitsAsDp()),
                    )
                    LightTextField(
                        label = "To",
                        value = state.to?.label ?: "Tap to enter",
                        placeholder = "Destination",
                        onClick = onEditTo,
                        modifier = Modifier.padding(top = 1f.gridUnitsAsDp()),
                    )
                    state.errorMessage?.let {
                        LightText(
                            it,
                            LightTextVariant.Copy,
                            modifier = Modifier.padding(top = 1f.gridUnitsAsDp()),
                        )
                    }
                }
                LightBottomBar(
                    listOf(
                        LightBarButton.Text("ROUTES", onClick = onRoutes),
                        LightBarButton.Text("ACCOUNT", onClick = onAccount),
                    ),
                )
            }
        }
    }
}
