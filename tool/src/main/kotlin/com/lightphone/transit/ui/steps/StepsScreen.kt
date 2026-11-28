package com.lightphone.transit.ui.steps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.lightphone.transit.model.TransitRoute
import com.lightphone.transit.ui.TransitMessages
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.ui.LightBarButton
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

class StepsScreen(
    sealedActivity: SealedLightActivity,
    private val route: TransitRoute,
) : SimpleLightScreen<Unit>(sealedActivity) {
    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()

        LightTheme(colors = themeColors) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background),
            ) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack() }),
                    center = LightTopBarCenter.Text("Steps"),
                )
                LightText(
                    TransitMessages.routeSummaryLine(route),
                    LightTextVariant.Heading,
                    modifier = Modifier.padding(horizontal = 1f.gridUnitsAsDp(), vertical = 0.5f.gridUnitsAsDp()),
                )
                LightText(
                    TransitMessages.routeDetailLine(route),
                    LightTextVariant.Detail,
                    lighten = true,
                    modifier = Modifier.padding(horizontal = 1f.gridUnitsAsDp()),
                )
                LightLazyScrollView(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 1f.gridUnitsAsDp(), top = 1f.gridUnitsAsDp()),
                    uniformItemHeightGridUnits = 3.5f,
                ) {
                    itemsIndexed(route.steps) { index, step ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 0.5f.gridUnitsAsDp()),
                        ) {
                            LightText(
                                "${index + 1}. ${TransitMessages.stepTitle(step)}",
                                LightTextVariant.Heading,
                            )
                            val detail = TransitMessages.stepDetail(step)
                            if (detail.isNotBlank()) {
                                LightText(detail, LightTextVariant.Detail, lighten = true)
                            }
                        }
                    }
                }
            }
        }
    }
}
