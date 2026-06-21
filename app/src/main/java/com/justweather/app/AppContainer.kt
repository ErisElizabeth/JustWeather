package com.justweather.app

import android.content.Context
import com.justweather.app.data.api.NetworkModule
import com.justweather.app.data.repository.DataStoreWeatherPreferencesStore
import com.justweather.app.data.repository.DefaultWeatherRepository
import com.justweather.app.data.repository.WeatherRepository
import kotlinx.serialization.json.Json

class AppContainer(context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }
    private val store = DataStoreWeatherPreferencesStore(context, json)
    val weatherRepository: WeatherRepository = DefaultWeatherRepository(
        remoteDataSource = NetworkModule.remoteDataSource(json),
        preferencesStore = store,
    )
}
