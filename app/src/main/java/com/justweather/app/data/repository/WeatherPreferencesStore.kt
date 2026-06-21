package com.justweather.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.justweather.app.data.model.WeatherSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.io.IOException

private val Context.weatherDataStore by preferencesDataStore(name = "weather_preferences")

interface WeatherPreferencesStore {
    val savedLocation: Flow<String?>
    suspend fun cachedForecast(): WeatherSnapshot?
    suspend fun saveSuccessfulForecast(query: String, forecast: WeatherSnapshot)
}

class DataStoreWeatherPreferencesStore(
    private val context: Context,
    private val json: Json,
) : WeatherPreferencesStore {
    private object Keys {
        val location = stringPreferencesKey("last_location")
        val forecast = stringPreferencesKey("cached_forecast")
    }

    override val savedLocation: Flow<String?> = context.weatherDataStore.data
        .catch { error ->
            if (error is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw error
        }
        .map { preferences -> preferences[Keys.location] }

    override suspend fun cachedForecast(): WeatherSnapshot? {
        val encoded = runCatching {
            context.weatherDataStore.data.first()[Keys.forecast]
        }.getOrNull() ?: return null
        return runCatching {
            json.decodeFromString<WeatherSnapshot>(encoded)
        }.getOrNull()
    }

    override suspend fun saveSuccessfulForecast(query: String, forecast: WeatherSnapshot) {
        val encoded = json.encodeToString(WeatherSnapshot.serializer(), forecast)
        context.weatherDataStore.edit { preferences ->
            preferences[Keys.location] = query.trim()
            preferences[Keys.forecast] = encoded
        }
    }
}
