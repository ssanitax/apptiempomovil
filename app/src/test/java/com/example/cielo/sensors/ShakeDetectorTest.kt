package com.example.cielo.sensors

import org.junit.Assert.assertEquals
import org.junit.Test

class ShakeDetectorTest {

    private var shakes = 0
    private val detector = ShakeDetector(thresholdG = 2.5f, minIntervalMs = 1_500) { shakes++ }

    @Test fun `en reposo no hay sacudida`() {
        repeat(50) { detector.onAcceleration(0f, 0f, 9.81f, it * 60L) }
        assertEquals(0, shakes)
    }

    @Test fun `una sacudida con muchas lecturas fuertes recarga una sola vez`() {
        // ~1 s de sacudida a 60 ms por lectura (SENSOR_DELAY_UI): 16 lecturas por encima del umbral.
        repeat(16) { detector.onAcceleration(30f, 5f, 9.81f, 1_000L + it * 60L) }
        assertEquals(1, shakes)
    }

    @Test fun `dos sacudidas separadas cuentan dos`() {
        detector.onAcceleration(30f, 0f, 0f, 1_000)
        detector.onAcceleration(30f, 0f, 0f, 3_000)
        assertEquals(2, shakes)
    }

    @Test fun `sin tiempo minimo cada lectura fuerte seria una recarga`() {
        var count = 0
        val noInterval = ShakeDetector(minIntervalMs = 0) { count++ }
        repeat(16) { noInterval.onAcceleration(30f, 5f, 9.81f, 1_000L + it * 60L) }
        assertEquals(16, count)
    }
}
