package com.lightphone.transit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.lightphone.transit.model.PlaceSuggestion
import com.lightphone.transit.ui.account.AccountScreen
import com.lightphone.transit.ui.home.HomeContent
import com.lightphone.transit.ui.home.HomeViewModel
import com.lightphone.transit.ui.pair.PairQrScreen
import com.lightphone.transit.ui.routes.RoutesScreen
import com.lightphone.transit.ui.suggest.SuggestScreen
import com.thelightphone.sdk.InitialScreen
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController

@InitialScreen
class HomeScreen(sealedActivity: SealedLightActivity) : LightScreen<Unit, HomeViewModel>(sealedActivity) {
    override val viewModelClass: Class<HomeViewModel> = HomeViewModel::class.java
    override fun createViewModel(): HomeViewModel = HomeViewModel(lightContext)

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val state by viewModel.state.collectAsState()

        LightTheme(colors = themeColors) {
            HomeContent(
                state = state,
                onScan = { navigateTo(screenFactory = { PairQrScreen(it) }) },
                onDemo = viewModel::enterDemo,
                onEditFrom = {
                    navigateTo(
                        screenFactory = { SuggestScreen(it, SuggestScreen.Field.FROM) },
                        resultCallback = { suggestion: PlaceSuggestion ->
                            viewModel.setFrom(suggestion)
                        },
                    )
                },
                onEditTo = {
                    navigateTo(
                        screenFactory = { SuggestScreen(it, SuggestScreen.Field.TO) },
                        resultCallback = { suggestion: PlaceSuggestion ->
                            viewModel.setTo(suggestion)
                        },
                    )
                },
                onRoutes = {
                    val trip = viewModel.requireTrip() ?: return@HomeContent
                    navigateTo(
                        screenFactory = {
                            RoutesScreen(it, trip.first.placeId, trip.second.placeId, trip.first.label, trip.second.label)
                        },
                    )
                },
                onAccount = { navigateTo(screenFactory = { AccountScreen(it) }) },
            )
        }
    }
}
