package com.muliamaulana.weatherapp.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.muliamaulana.weatherapp.R
import com.muliamaulana.weatherapp.domain.model.Location
import com.muliamaulana.weatherapp.presentation.theme.WeatherAppTheme
import com.muliamaulana.weatherapp.presentation.weather.weatherBackgroundGradient

@Composable
fun SearchLocationScreen(
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onLocationSelected: (Location) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(weatherBackgroundGradient())
            .statusBarsPadding()
            .padding(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = "Kembali",
                    tint = Color.White
                )
            }
            LocationSearchField(
                state = state,
                onQueryChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
            )
        }
        Spacer(
            modifier = Modifier.height(8.dp)
        )
        LocationSearchResults(
            state = state,
            onLocationSelected = { location ->
                focusManager.clearFocus()
                onLocationSelected(location)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchLocationScreenPreview() {
    WeatherAppTheme {
        SearchLocationScreen(
            state = SearchUiState(
                query = "Medan",
                results = listOf(
                    Location(
                        id = 1214520,
                        name = "Kota Medan",
                        country = "Indonesia",
                        adminArea = "Sumatera Utara",
                        latitude = 3.58333,
                        longitude = 98.66667
                    )
                )
            ),
            onQueryChange = {},
            onLocationSelected = {},
            onBack = {}
        )
    }
}
