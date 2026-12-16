package com.example.cielo.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TemperatureUnitTest {
    @Test fun `celsius se redondea`() = assertEquals(18, TemperatureUnit.CELSIUS.fromCelsius(17.6))

    @Test fun `fahrenheit puntos conocidos`() {
        assertEquals(32, TemperatureUnit.FAHRENHEIT.fromCelsius(0.0))
        assertEquals(212, TemperatureUnit.FAHRENHEIT.fromCelsius(100.0))
        assertEquals(-40, TemperatureUnit.FAHRENHEIT.fromCelsius(-40.0))
        assertEquals(64, TemperatureUnit.FAHRENHEIT.fromCelsius(18.0))
    }
}
