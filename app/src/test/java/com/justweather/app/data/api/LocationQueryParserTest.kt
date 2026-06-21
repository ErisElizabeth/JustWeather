package com.justweather.app.data.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationQueryParserTest {
    @Test
    fun `five digit ZIP codes preserve leading zeros`() {
        listOf("01040", "02108", "00601", "00901").forEach { zipCode ->
            val parsed = parseLocationQuery(zipCode)

            assertTrue(parsed is LocationQuery.ZipCode)
            assertEquals(zipCode, (parsed as LocationQuery.ZipCode).value)
        }
    }

    @Test
    fun `Massachusetts forms normalize to USPS code`() {
        listOf(
            "Springfield, MA",
            "Springfield MA",
            "Springfield ma",
            "Springfield Ma",
            "Springfield mass",
            "Springfield Mass",
            "Springfield mass.",
            "Springfield Mass.",
            "Springfield Massachusetts",
        ).forEach { input ->
            val parsed = parseLocationQuery(input) as LocationQuery.CityState

            assertEquals(input, "Springfield", parsed.city)
            assertEquals(input, "MA", parsed.region.code)
            assertEquals(input, "Massachusetts", parsed.region.displayName)
        }
    }

    @Test
    fun `traditional aliases work across US states`() {
        mapOf(
            "Sacramento Calif." to "CA",
            "Hartford Conn" to "CT",
            "Philadelphia Penna." to "PA",
            "Miami Fla." to "FL",
            "Albany N.Y." to "NY",
            "Providence R.I." to "RI",
            "Seattle Wash." to "WA",
            "Charleston W.Va." to "WV",
        ).forEach { (input, expectedCode) ->
            val parsed = parseLocationQuery(input) as LocationQuery.CityState

            assertEquals(input, expectedCode, parsed.region.code)
        }
    }

    @Test
    fun `invalid input shapes are rejected`() {
        listOf("", "1234", "123456", "ABCDE", "Springfield", "Springfield, ZZ")
            .forEach { input -> assertNull(input, parseLocationQuery(input)) }
    }
}
