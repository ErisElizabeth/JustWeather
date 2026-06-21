package com.justweather.app.domain

import com.justweather.app.data.repository.WeatherRepository
import com.justweather.app.data.repository.WeatherResult

class GetWeatherUseCase(
    private val repository: WeatherRepository,
) {
    suspend operator fun invoke(query: String): WeatherResult = repository.getWeather(query)
}
