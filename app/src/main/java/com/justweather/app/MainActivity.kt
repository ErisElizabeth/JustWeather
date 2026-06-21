package com.justweather.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.justweather.app.ui.screens.WeatherScreen
import com.justweather.app.ui.screens.WeatherViewModel
import com.justweather.app.ui.theme.JustWeatherTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as JustWeatherApplication).container.weatherRepository
        setContent {
            JustWeatherTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val weatherViewModel: WeatherViewModel = viewModel(
                        factory = WeatherViewModel.factory(repository),
                    )
                    WeatherScreen(weatherViewModel)
                }
            }
        }
    }
}
