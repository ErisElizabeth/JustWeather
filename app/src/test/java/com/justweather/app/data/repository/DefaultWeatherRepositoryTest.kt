package com.justweather.app.data.repository

import com.justweather.app.data.api.ForecastResponse
import com.justweather.app.data.api.WeatherRemoteDataSource
import com.justweather.app.data.model.ResolvedLocation
import com.justweather.app.data.model.WeatherSnapshot
import com.justweather.app.domain.ForecastMapper
import com.justweather.app.domain.ForecastMapperTest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class DefaultWeatherRepositoryTest {
    private val location = ResolvedLocation("New York, New York", 40.71, -74.01)
    private val response = Json { ignoreUnknownKeys = true }
        .decodeFromString<ForecastResponse>(ForecastMapperTest.SAMPLE_FORECAST_JSON)

    @Test
    fun `successful request saves location and forecast`() = runTest {
        val store = FakeStore()
        val repository = DefaultWeatherRepository(
            remoteDataSource = FakeRemote(location, response),
            preferencesStore = store,
            mapper = ForecastMapper(clock = { 99L }),
        )

        val result = repository.getWeather("10001") as WeatherResult.Success

        assertFalse(result.isFromCache)
        assertEquals("10001", store.savedLocation.value)
        assertSame(result.forecast, store.cache)
        assertEquals(99L, result.forecast.fetchedAtEpochMillis)
    }

    @Test
    fun `network failure returns most recent cached forecast`() = runTest {
        val cached = ForecastMapper(clock = { 50L }).map("10001", location, response)
        val store = FakeStore(initialCache = cached)
        val repository = DefaultWeatherRepository(
            remoteDataSource = FakeRemote(failure = IOException("offline")),
            preferencesStore = store,
        )

        val result = repository.getWeather("Boston, MA") as WeatherResult.Success

        assertTrue(result.isFromCache)
        assertSame(cached, result.forecast)
    }

    @Test
    fun `unknown location gives a plain language error`() = runTest {
        val repository = DefaultWeatherRepository(
            remoteDataSource = FakeRemote(location = null),
            preferencesStore = FakeStore(),
        )

        val result = repository.getWeather("not a place") as WeatherResult.Error

        assertEquals(LOCATION_NOT_FOUND_MESSAGE, result.message)
    }

    @Test
    fun `blank location gives the same friendly guidance`() = runTest {
        val repository = DefaultWeatherRepository(
            remoteDataSource = FakeRemote(location = null),
            preferencesStore = FakeStore(),
        )

        val result = repository.getWeather("   ") as WeatherResult.Error

        assertEquals(LOCATION_NOT_FOUND_MESSAGE, result.message)
    }

    private class FakeStore(initialCache: WeatherSnapshot? = null) : WeatherPreferencesStore {
        override val savedLocation = MutableStateFlow<String?>(null)
        var cache: WeatherSnapshot? = initialCache

        override suspend fun cachedForecast(): WeatherSnapshot? = cache

        override suspend fun saveSuccessfulForecast(query: String, forecast: WeatherSnapshot) {
            savedLocation.value = query
            cache = forecast
        }
    }

    private class FakeRemote(
        private val location: ResolvedLocation? = null,
        private val response: ForecastResponse? = null,
        private val failure: Exception? = null,
    ) : WeatherRemoteDataSource {
        override suspend fun resolveLocation(query: String): ResolvedLocation? {
            failure?.let { throw it }
            return location
        }

        override suspend fun getForecast(location: ResolvedLocation): ForecastResponse {
            failure?.let { throw it }
            return requireNotNull(response)
        }
    }
}
