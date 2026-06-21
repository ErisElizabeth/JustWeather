package com.justweather.app.data.repository

import com.justweather.app.data.api.WeatherRemoteDataSource
import com.justweather.app.data.model.WeatherSnapshot
import com.justweather.app.domain.ForecastMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

class DefaultWeatherRepository(
    private val remoteDataSource: WeatherRemoteDataSource,
    private val preferencesStore: WeatherPreferencesStore,
    private val mapper: ForecastMapper = ForecastMapper(),
) : WeatherRepository {
    override val savedLocation: Flow<String?> = preferencesStore.savedLocation

    override suspend fun cachedForecast(): WeatherSnapshot? = preferencesStore.cachedForecast()

    override suspend fun getWeather(query: String): WeatherResult {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) {
            return WeatherResult.Error(LOCATION_NOT_FOUND_MESSAGE)
        }

        return try {
            val location = remoteDataSource.resolveLocation(cleanQuery)
                ?: return WeatherResult.Error(LOCATION_NOT_FOUND_MESSAGE)
            val response = remoteDataSource.getForecast(location)
            val forecast = mapper.map(cleanQuery, location, response)
            preferencesStore.saveSuccessfulForecast(cleanQuery, forecast)
            WeatherResult.Success(forecast)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            val cached = preferencesStore.cachedForecast()
            if (cached != null) {
                WeatherResult.Success(cached, isFromCache = true)
            } else {
                WeatherResult.Error(error.toPlainLanguageMessage())
            }
        }
    }
}

const val LOCATION_NOT_FOUND_MESSAGE = "Location not found. Try a 5-digit ZIP code or City, State."

private fun Exception.toPlainLanguageMessage(): String = when (this) {
    is IOException -> "The weather service could not be reached. Check your internet connection and try again."
    is HttpException -> "The weather service is temporarily unavailable. Please try again soon."
    is IllegalArgumentException -> message ?: "The weather service returned incomplete information."
    else -> "Weather could not be updated right now. Please try again."
}
