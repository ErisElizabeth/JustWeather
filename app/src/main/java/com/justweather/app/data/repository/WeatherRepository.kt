package com.justweather.app.data.repository

import com.justweather.app.data.model.WeatherSnapshot
import kotlinx.coroutines.flow.Flow

sealed interface WeatherResult {
    data class Success(
        val forecast: WeatherSnapshot,
        val isFromCache: Boolean = false,
    ) : WeatherResult

    data class Error(val message: String) : WeatherResult
}

interface WeatherRepository {
    val savedLocation: Flow<String?>
    suspend fun cachedForecast(): WeatherSnapshot?
    suspend fun getWeather(query: String): WeatherResult
}
