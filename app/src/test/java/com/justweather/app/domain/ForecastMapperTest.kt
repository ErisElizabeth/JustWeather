package com.justweather.app.domain

import com.justweather.app.data.api.ForecastResponse
import com.justweather.app.data.model.ResolvedLocation
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class ForecastMapperTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `Open-Meteo response parses and maps matching entries`() {
        val response = json.decodeFromString<ForecastResponse>(SAMPLE_FORECAST_JSON)
        val snapshot = ForecastMapper(clock = { 1234L }).map(
            query = "10001",
            location = ResolvedLocation("New York, New York", 40.71, -74.01),
            response = response,
        )

        assertEquals(72.4, snapshot.current.temperatureFahrenheit, 0.01)
        assertEquals(2, snapshot.hourly.size)
        assertEquals(2, snapshot.daily.size)
        assertEquals(80.0, snapshot.daily.first().highFahrenheit, 0.01)
        assertEquals(1234L, snapshot.fetchedAtEpochMillis)
    }

    @Test
    fun `mapper safely stops at shortest hourly list`() {
        val response = json.decodeFromString<ForecastResponse>(SAMPLE_FORECAST_JSON).copy(
            hourly = json.decodeFromString(
                """{"time":["2026-06-21T10:00","2026-06-21T11:00"],"temperature_2m":[70.0],"weather_code":[0,1]}""",
            ),
        )

        val snapshot = ForecastMapper().map(
            "Boston, MA",
            ResolvedLocation("Boston, Massachusetts", 42.36, -71.06),
            response,
        )

        assertEquals(1, snapshot.hourly.size)
    }

    companion object {
        const val SAMPLE_FORECAST_JSON = """
            {
              "latitude": 40.7,
              "longitude": -74.0,
              "timezone": "America/New_York",
              "current": {
                "time": "2026-06-21T10:15",
                "temperature_2m": 72.4,
                "weather_code": 1
              },
              "hourly": {
                "time": ["2026-06-21T10:00", "2026-06-21T11:00"],
                "temperature_2m": [72.0, 74.0],
                "weather_code": [1, 2]
              },
              "daily": {
                "time": ["2026-06-21", "2026-06-22"],
                "temperature_2m_max": [80.0, 82.0],
                "temperature_2m_min": [65.0, 66.0],
                "weather_code": [1, 3]
              }
            }
        """
    }
}
