package com.muliamaulana.weatherapp.presentation.navigation

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.muliamaulana.weatherapp.presentation.WeatherViewModel
import com.muliamaulana.weatherapp.presentation.forecast.ForecastDetailScreen
import com.muliamaulana.weatherapp.presentation.search.SearchLocationScreen
import com.muliamaulana.weatherapp.presentation.weather.CurrentWeatherScreen

@Composable
fun WeatherNavHost(
    viewModel: WeatherViewModel,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val locationMessage by viewModel.locationMessage
        .collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.useCurrentLocation()
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }

    LaunchedEffect(locationMessage) {
        locationMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            viewModel.onLocationMessageShown()
        }
    }

    NavHost(
        navController = navController,
        startDestination = HomeRoute
    ) {
        composable<HomeRoute> {
            val state by viewModel.uiState
                .collectAsStateWithLifecycle()

            CurrentWeatherScreen(
                state = state,
                onSearchClick = {
                    viewModel.clearSearch()
                    navController.navigate(SearchRoute)
                },
                onMyLocationClick = {
                    permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                },
                onForecastClick = {
                    navController.navigate(ForecastRoute)
                },
                onRetry = viewModel::retry
            )
        }

        composable<ForecastRoute> {
            val state by viewModel.uiState
                .collectAsStateWithLifecycle()

            ForecastDetailScreen(
                state = state,
                onBack = {
                    navController.navigateUp()
                },
                onRetry = viewModel::retry
            )
        }

        composable<SearchRoute> {
            val searchState by viewModel.searchState
                .collectAsStateWithLifecycle()

            SearchLocationScreen(
                state = searchState,
                onQueryChange = viewModel::onQueryChange,
                onLocationSelected = { location ->
                    viewModel.selectLocation(location)
                    navController.navigateUp()
                },
                onBack = {
                    navController.navigateUp()
                }
            )
        }
    }
}
