package com.justweather.app.data.api

import retrofit2.http.GET
import retrofit2.Response
import retrofit2.http.Path
import retrofit2.http.Query

interface GeocodingApi {
    @GET("v1/search")
    suspend fun search(
        @Query("name") query: String,
        @Query("count") count: Int = 20,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json",
    ): GeocodingResponse
}

interface PostalCodeApi {
    @GET("{countryCode}/{postalCode}")
    suspend fun lookup(
        @Path("countryCode") countryCode: String,
        @Path("postalCode") postalCode: String,
    ): Response<PostalCodeResponse>
}

interface ForecastApi {
    @GET("v1/forecast")
    suspend fun forecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,weather_code",
        @Query("hourly") hourly: String = "temperature_2m,weather_code",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min",
        @Query("temperature_unit") temperatureUnit: String = "fahrenheit",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 14,
    ): ForecastResponse
}
