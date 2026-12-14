package com.muliamaulana.weatherapp.presentation.search

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.muliamaulana.weatherapp.domain.model.Location
import com.muliamaulana.weatherapp.presentation.theme.WeatherAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SearchLocationScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val medan = Location(
        id = 1214520,
        name = "Kota Medan",
        country = "Indonesia",
        adminArea = "Sumatera Utara",
        latitude = 3.58333,
        longitude = 98.66667
    )

    private fun show(
        state: SearchUiState,
        onQueryChange: (String) -> Unit = {},
        onLocationSelected: (Location) -> Unit = {},
        onBack: () -> Unit = {}
    ) {
        composeRule.setContent {
            WeatherAppTheme {
                SearchLocationScreen(
                    state = state,
                    onQueryChange = onQueryChange,
                    onLocationSelected = onLocationSelected,
                    onBack = onBack
                )
            }
        }
    }

    @Test
    fun typingReportsTheQuery() {
        var query = ""
        show(
            state = SearchUiState(),
            onQueryChange = { query = it }
        )

        composeRule.onNodeWithText("Cari kota...").performTextInput("Medan")

        assertEquals("Medan", query)
    }

    @Test
    fun resultsShowTheNameAndRegion() {
        show(SearchUiState(query = "Medan", results = listOf(medan)))

        composeRule.onNodeWithText("Kota Medan").assertIsDisplayed()
        composeRule.onNodeWithText("Sumatera Utara, Indonesia").assertIsDisplayed()
    }

    @Test
    fun tappingAResultSelectsIt() {
        var selected: Location? = null
        show(
            state = SearchUiState(query = "Medan", results = listOf(medan)),
            onLocationSelected = { selected = it }
        )

        composeRule.onNodeWithText("Kota Medan").performClick()

        assertEquals(medan, selected)
    }

    @Test
    fun emptyResultShowsANotFoundMessage() {
        show(SearchUiState(query = "zzzz", isEmptyResult = true))

        composeRule.onNodeWithText("Kota tidak ditemukan").assertIsDisplayed()
    }

    @Test
    fun errorShowsItsMessage() {
        show(SearchUiState(query = "Medan", errorMessage = "Pencarian lokasi gagal"))

        composeRule.onNodeWithText("Pencarian lokasi gagal").assertIsDisplayed()
    }

    @Test
    fun backButtonGoesBack() {
        var backs = 0
        show(
            state = SearchUiState(),
            onBack = { backs++ }
        )

        composeRule.onNodeWithContentDescription("Kembali").performClick()

        assertEquals(1, backs)
    }
}
