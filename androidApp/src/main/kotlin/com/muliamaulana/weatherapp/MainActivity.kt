package com.muliamaulana.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.muliamaulana.weatherapp.presentation.WeatherViewModel
import com.muliamaulana.weatherapp.presentation.WeatherViewModelFactory
import com.muliamaulana.weatherapp.presentation.weather.WeatherRoute

class MainActivity : ComponentActivity() {

    private val weatherViewModel: WeatherViewModel by viewModels {
        WeatherViewModelFactory.create(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            WeatherRoute(
                viewModel = weatherViewModel
            )
        }
    }
}