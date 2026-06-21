package com.justweather.app.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeocodingResponse(
    val results: List<GeocodingResult> = emptyList(),
)

@Serializable
data class GeocodingResult(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("country_code") val countryCode: String = "",
    val admin1: String? = null,
    val postcodes: List<String> = emptyList(),
)

@Serializable
data class PostalCodeResponse(
    @SerialName("post code") val postalCode: String,
    val country: String,
    @SerialName("country abbreviation") val countryCode: String,
    val places: List<PostalPlace> = emptyList(),
)

@Serializable
data class PostalPlace(
    @SerialName("place name") val name: String,
    val longitude: String,
    val state: String,
    @SerialName("state abbreviation") val stateCode: String,
    val latitude: String,
)

@Serializable
data class ForecastResponse(
    val timezone: String,
    val current: CurrentWeatherResponse,
    val hourly: HourlyWeatherResponse,
    val daily: DailyWeatherResponse,
)

@Serializable
data class CurrentWeatherResponse(
    val time: String,
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("weather_code") val weatherCode: Int,
)

@Serializable
data class HourlyWeatherResponse(
    val time: List<String>,
    @SerialName("temperature_2m") val temperatures: List<Double>,
    @SerialName("weather_code") val weatherCodes: List<Int>,
)

@Serializable
data class DailyWeatherResponse(
    val time: List<String>,
    @SerialName("temperature_2m_max") val highTemperatures: List<Double>,
    @SerialName("temperature_2m_min") val lowTemperatures: List<Double>,
    @SerialName("weather_code") val weatherCodes: List<Int>,
)
