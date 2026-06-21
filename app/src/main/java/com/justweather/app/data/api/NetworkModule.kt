package com.justweather.app.data.api

import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType
import java.util.concurrent.TimeUnit

object NetworkModule {
    fun remoteDataSource(json: Json): WeatherRemoteDataSource {
        val client = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .build()
        val converter = json.asConverterFactory("application/json".toMediaType())
        val geocodingApi = Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .client(client)
            .addConverterFactory(converter)
            .build()
            .create(GeocodingApi::class.java)
        val forecastApi = Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(client)
            .addConverterFactory(converter)
            .build()
            .create(ForecastApi::class.java)
        val postalCodeApi = Retrofit.Builder()
            .baseUrl("https://api.zippopotam.us/")
            .client(client)
            .addConverterFactory(converter)
            .build()
            .create(PostalCodeApi::class.java)
        return OpenMeteoRemoteDataSource(geocodingApi, postalCodeApi, forecastApi)
    }
}
