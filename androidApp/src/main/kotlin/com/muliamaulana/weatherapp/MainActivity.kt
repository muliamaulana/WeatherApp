package com.muliamaulana.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.muliamaulana.weatherapp.presentation.WeatherViewModel
import com.muliamaulana.weatherapp.presentation.navigation.WeatherNavHost
import com.muliamaulana.weatherapp.presentation.theme.WeatherAppTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val weatherViewModel: WeatherViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            WeatherAppTheme {
                WeatherNavHost(
                    viewModel = weatherViewModel
                )
            }
        }
    }
}
