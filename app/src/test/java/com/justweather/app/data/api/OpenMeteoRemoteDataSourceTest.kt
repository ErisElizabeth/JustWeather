package com.justweather.app.data.api

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import kotlinx.coroutines.test.runTest

class OpenMeteoRemoteDataSourceTest {
    @Test
    fun `Springfield state code selects the correct duplicate city`() = runTest {
        val geocoding = FakeGeocodingApi(
            mapOf(
                "Springfield" to listOf(
                    place("Springfield", "Missouri", "US", 37.21, -93.29),
                    place("Springfield", "Illinois", "US", 39.80, -89.64),
                    place("Springfield", "Massachusetts", "US", 42.10, -72.58),
                ),
            ),
        )
        val resolver = resolver(geocoding = geocoding)

        val illinois = resolver.resolveLocation("Springfield, IL")

        assertEquals("Springfield, Illinois", illinois?.displayName)
        assertEquals(39.80, illinois?.latitude ?: 0.0, 0.001)
        listOf(
            "Springfield, MA",
            "Springfield MA",
            "Springfield ma",
            "Springfield Mass.",
            "Springfield mass",
        ).forEach { input ->
            val massachusetts = resolver.resolveLocation(input)
            assertEquals(input, "Springfield, Massachusetts", massachusetts?.displayName)
            assertEquals(input, 42.10, massachusetts?.latitude ?: 0.0, 0.001)
        }
    }

    @Test
    fun `Hawaii city is matched as a US state`() = runTest {
        val geocoding = FakeGeocodingApi(
            mapOf("Honolulu" to listOf(place("Honolulu", "Hawaii", "US", 21.30694, -157.85834))),
        )

        val result = resolver(geocoding = geocoding).resolveLocation("Honolulu, HI")

        assertEquals("Honolulu, Hawaii", result?.displayName)
    }

    @Test
    fun `Puerto Rico city is matched by territory country code`() = runTest {
        val geocoding = FakeGeocodingApi(
            mapOf("San Juan" to listOf(place("San Juan", "San Juan", "PR", 18.46633, -66.10572))),
        )

        val result = resolver(geocoding = geocoding).resolveLocation("San Juan, PR")

        assertEquals("San Juan, Puerto Rico", result?.displayName)
    }

    @Test
    fun `Puerto Rico ZIP is sent unchanged to PR postal lookup`() = runTest {
        val postal = FakePostalCodeApi(
            mapOf(
                Pair("pr", "00601") to postalResponse(
                    zip = "00601",
                    placeName = "Adjuntas",
                    state = "Pr",
                    country = "Puerto Rico",
                    countryCode = "PR",
                    latitude = "18.1653",
                    longitude = "-66.7226",
                ),
            ),
        )

        val result = resolver(postal = postal).resolveLocation("00601")

        assertEquals(listOf(Pair("pr", "00601")), postal.requests)
        assertEquals("Adjuntas, Puerto Rico", result?.displayName)
    }

    @Test
    fun `Alaska and Hawaii ZIP codes use US postal lookup`() = runTest {
        val postal = FakePostalCodeApi(
            mapOf(
                Pair("us", "99501") to postalResponse("99501", "Anchorage", "Alaska", "United States", "US", "61.2116", "-149.8761"),
                Pair("us", "96813") to postalResponse("96813", "Honolulu", "Hawaii", "United States", "US", "21.3179", "-157.8521"),
            ),
        )
        val resolver = resolver(postal = postal)

        assertEquals("Anchorage, Alaska", resolver.resolveLocation("99501")?.displayName)
        assertEquals("Honolulu, Hawaii", resolver.resolveLocation("96813")?.displayName)
    }

    @Test
    fun `unknown ZIP returns no location`() = runTest {
        val result = resolver().resolveLocation("00000")

        assertNull(result)
    }

    @Test
    fun `US Virgin Islands ZIP block bypasses postal lookup`() = runTest {
        val postal = FakePostalCodeApi(emptyMap())
        val resolver = resolver(postal = postal)

        listOf("00801", "00899").forEach { zipCode ->
            val result = resolver.resolveLocation(zipCode)
            assertEquals("US Virgin Islands", result?.displayName)
            assertEquals(18.3400, result?.latitude ?: 0.0, 0.0001)
            assertEquals(-64.9000, result?.longitude ?: 0.0, 0.0001)
        }
        assertTrue(postal.requests.isEmpty())
    }

    @Test
    fun `96939 resolves to Ngerulmud Palau without postal lookup`() = runTest {
        val postal = FakePostalCodeApi(emptyMap())

        val result = resolver(postal = postal).resolveLocation("96939")

        assertEquals("Ngerulmud, Palau", result?.displayName)
        assertEquals(7.1296, result?.latitude ?: 0.0, 0.0001)
        assertEquals(134.8142, result?.longitude ?: 0.0, 0.0001)
        assertTrue(postal.requests.isEmpty())
    }

    @Test
    fun `normal ZIP still uses existing postal lookup`() = runTest {
        val postal = FakePostalCodeApi(
            mapOf(
                Pair("us", "12345") to postalResponse(
                    "12345",
                    "Schenectady",
                    "New York",
                    "United States",
                    "US",
                    "42.8142",
                    "-73.9396",
                ),
            ),
        )

        val result = resolver(postal = postal).resolveLocation("12345")

        assertEquals("Schenectady, New York", result?.displayName)
        assertEquals(listOf(Pair("us", "12345")), postal.requests)
    }

    private fun resolver(
        geocoding: GeocodingApi = FakeGeocodingApi(emptyMap()),
        postal: FakePostalCodeApi = FakePostalCodeApi(emptyMap()),
    ) = OpenMeteoRemoteDataSource(geocoding, postal, UnusedForecastApi)

    private class FakeGeocodingApi(
        private val results: Map<String, List<GeocodingResult>>,
    ) : GeocodingApi {
        override suspend fun search(
            query: String,
            count: Int,
            language: String,
            format: String,
        ) = GeocodingResponse(results[query].orEmpty())
    }

    private class FakePostalCodeApi(
        private val responses: Map<Pair<String, String>, PostalCodeResponse>,
    ) : PostalCodeApi {
        val requests = mutableListOf<Pair<String, String>>()

        override suspend fun lookup(countryCode: String, postalCode: String): Response<PostalCodeResponse> {
            val request = Pair(countryCode, postalCode)
            requests += request
            val response = responses[request]
            return if (response != null) {
                Response.success(response)
            } else {
                Response.error(404, "{}".toResponseBody("application/json".toMediaType()))
            }
        }
    }

    private object UnusedForecastApi : ForecastApi {
        override suspend fun forecast(
            latitude: Double,
            longitude: Double,
            current: String,
            hourly: String,
            daily: String,
            temperatureUnit: String,
            timezone: String,
            forecastDays: Int,
        ): ForecastResponse = error("Forecast should not be called by resolver tests")
    }

    companion object {
        private fun place(
            name: String,
            state: String,
            countryCode: String,
            latitude: Double,
            longitude: Double,
        ) = GeocodingResult(name, latitude, longitude, countryCode, state)

        private fun postalResponse(
            zip: String,
            placeName: String,
            state: String,
            country: String,
            countryCode: String,
            latitude: String,
            longitude: String,
        ) = PostalCodeResponse(
            postalCode = zip,
            country = country,
            countryCode = countryCode,
            places = listOf(PostalPlace(placeName, longitude, state, countryCode, latitude)),
        )
    }
}
