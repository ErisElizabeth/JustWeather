package com.justweather.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ResolvedLocation(
    val displayName: String,
    val latitude: Double,
    val longitude: Double,
)

@Serializable
data class CurrentWeather(
    val localTime: String,
    val temperatureFahrenheit: Double,
    val weatherCode: Int,
)

@Serializable
data class HourlyForecast(
    val localTime: String,
    val temperatureFahrenheit: Double,
    val weatherCode: Int,
)

@Serializable
data class DailyForecast(
    val localDate: String,
    val highFahrenheit: Double,
    val lowFahrenheit: Double,
    val weatherCode: Int,
)

@Serializable
data class WeatherSnapshot(
    val searchQuery: String,
    val location: ResolvedLocation,
    val timezone: String,
    val fetchedAtEpochMillis: Long,
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
)
