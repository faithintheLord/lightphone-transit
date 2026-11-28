package com.lightphone.transit.ui.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.lightphone.transit.model.SessionMode
import com.lightphone.transit.ui.TransitMessages
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightScrollView
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.gridUnitsAsDp

class AccountScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, AccountViewModel>(sealedActivity) {
    override val viewModelClass = AccountViewModel::class.java
    override fun createViewModel() = AccountViewModel(lightContext)

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val state by viewModel.state.collectAsState()

        LightTheme(colors = themeColors) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background),
            ) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack() }),
                    center = LightTopBarCenter.Text("Account"),
                )
                LightScrollView(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 1f.gridUnitsAsDp()),
                ) {
                    when (state.mode) {
                        SessionMode.DEMO -> {
                            LightText("Demo mode", LightTextVariant.Heading)
                            LightText(
                                "Sample NYC and London trips. Pair a Google Maps key for live transit anywhere.",
                                LightTextVariant.Copy,
                                modifier = Modifier.padding(top = 0.5f.gridUnitsAsDp()),
                            )
                        }
                        SessionMode.LIVE -> {
                            LightText("Google Maps key", LightTextVariant.Heading)
                            LightText(
                                state.maskedKey ?: "••••",
                                LightTextVariant.Copy,
                                modifier = Modifier.padding(top = 0.5f.gridUnitsAsDp()),
                            )
                            LightText(
                                "Revoke or rotate this key in Google Cloud Console. Enable Directions API and Places API.",
                                LightTextVariant.Detail,
                                lighten = true,
                                modifier = Modifier.padding(top = 1f.gridUnitsAsDp()),
                            )
                            LightText(
                                "Pair page: ${TransitMessages.PAIR_PAGE_URL}",
                                LightTextVariant.Detail,
                                lighten = true,
                                modifier = Modifier.padding(top = 0.5f.gridUnitsAsDp()),
                            )
                        }
                        SessionMode.UNPAIRED -> {
                            LightText("Not paired", LightTextVariant.Heading)
                        }
                    }
                }
                LightBottomBar(
                    listOf(
                        LightBarButton.Text(
                            if (state.mode == SessionMode.DEMO) "EXIT DEMO" else "DISCONNECT",
                        ) {
                            viewModel.disconnect { goBack() }
                        },
                    ),
                )
            }
        }
    }
}
