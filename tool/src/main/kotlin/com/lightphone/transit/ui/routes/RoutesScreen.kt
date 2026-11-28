package com.lightphone.transit.ui.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.lightphone.transit.model.PlaceId
import com.lightphone.transit.model.TransitRoute
import com.lightphone.transit.ui.TransitMessages
import com.lightphone.transit.ui.steps.StepsScreen
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightLazyScrollView
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.gridUnitsAsDp
import com.thelightphone.sdk.ui.lightClickable

class RoutesScreen(
    sealedActivity: SealedLightActivity,
    private val origin: PlaceId,
    private val destination: PlaceId,
    private val originLabel: String,
    private val destinationLabel: String,
) : LightScreen<Unit, RoutesViewModel>(sealedActivity) {
    override val viewModelClass = RoutesViewModel::class.java
    override fun createViewModel() = RoutesViewModel(lightContext, origin, destination)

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
                    center = LightTopBarCenter.Text("Routes"),
                )
                LightText(
                    "$originLabel → $destinationLabel",
                    LightTextVariant.Detail,
                    lighten = true,
                    modifier = Modifier.padding(horizontal = 1f.gridUnitsAsDp(), vertical = 0.5f.gridUnitsAsDp()),
                )
                LightLazyScrollView(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 1f.gridUnitsAsDp()),
                    uniformItemHeightGridUnits = 3f,
                ) {
                    if (state.loading && state.routes.isEmpty()) {
                        item { LightText("Loading…", LightTextVariant.Copy) }
                    }
                    state.errorMessage?.let { message ->
                        item { LightText(message, LightTextVariant.Copy) }
                    }
                    items(state.routes, key = { it.id.value }) { route ->
                        RouteRow(route) {
                            navigateTo(screenFactory = { StepsScreen(it, route) })
                        }
                    }
                }
                LightBottomBar(
                    listOf(LightBarButton.Text("REFRESH", onClick = viewModel::refresh)),
                )
            }
        }
    }
}

@Composable
private fun RouteRow(route: TransitRoute, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .lightClickable(onClick = onClick)
            .padding(vertical = 0.5f.gridUnitsAsDp()),
    ) {
        LightText(TransitMessages.routeSummaryLine(route), LightTextVariant.Heading)
        LightText(TransitMessages.routeDetailLine(route), LightTextVariant.Detail, lighten = true)
        route.arrivalText?.let {
            LightText("arrive $it", LightTextVariant.Detail, lighten = true)
        }
    }
}
