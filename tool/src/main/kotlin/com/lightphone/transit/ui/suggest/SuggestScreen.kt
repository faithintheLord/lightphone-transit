package com.lightphone.transit.ui.suggest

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
import com.lightphone.transit.model.PlaceSuggestion
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.textentry.LightTextEditResult
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightLazyScrollView
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextField
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.gridUnitsAsDp
import com.thelightphone.sdk.ui.lightClickable

class SuggestScreen(
    sealedActivity: SealedLightActivity,
    private val field: Field,
) : LightScreen<PlaceSuggestion, SuggestViewModel>(sealedActivity) {
    override val viewModelClass = SuggestViewModel::class.java
    override fun createViewModel() = SuggestViewModel(lightContext)

    enum class Field { FROM, TO }

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val state by viewModel.state.collectAsState()
        val title = if (field == Field.FROM) "From" else "To"

        LightTheme(colors = themeColors) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background),
            ) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack() }),
                    center = LightTopBarCenter.Text(title),
                )
                LightTextField(
                    label = "Search",
                    value = state.query.ifBlank { "Tap to type a place" },
                    placeholder = "City, station, address…",
                    onClick = {
                        editText(title = title, text = state.query, singleLine = true) { result ->
                            if (result is LightTextEditResult.Submitted) {
                                viewModel.search(result.text)
                            }
                        }
                    },
                    modifier = Modifier.padding(horizontal = 1f.gridUnitsAsDp(), vertical = 0.5f.gridUnitsAsDp()),
                )
                LightLazyScrollView(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 1f.gridUnitsAsDp()),
                    uniformItemHeightGridUnits = 3f,
                ) {
                    if (state.loading) {
                        item { LightText("Searching…", LightTextVariant.Copy) }
                    }
                    state.errorMessage?.let { message ->
                        item { LightText(message, LightTextVariant.Copy) }
                    }
                    items(state.suggestions, key = { it.placeId.value }) { suggestion ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .lightClickable {
                                    goBack(suggestion)
                                }
                                .padding(vertical = 0.5f.gridUnitsAsDp()),
                        ) {
                            LightText(suggestion.primaryText, LightTextVariant.Heading)
                            suggestion.secondaryText?.let {
                                LightText(it, LightTextVariant.Detail, lighten = true)
                            }
                        }
                    }
                }
                LightBottomBar(
                    listOf(
                        LightBarButton.Text("SEARCH") {
                            editText(title = title, text = state.query, singleLine = true) { result ->
                                if (result is LightTextEditResult.Submitted) {
                                    viewModel.search(result.text)
                                }
                            }
                        },
                    ),
                )
            }
        }
    }
}
