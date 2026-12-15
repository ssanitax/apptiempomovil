package com.example.cielo.sensors

import kotlin.math.sqrt

/**
 * Lógica pura de «sacudida», sin Android: así se puede probar con tests.
 *
 * Una sacudida es cuando la aceleración total supera [thresholdG] veces la
 * gravedad. Como una sola sacudida produce muchas lecturas por encima del
 * umbral, después de avisar se ignoran las siguientes durante [minIntervalMs].
 */
class ShakeDetector(
    private val thresholdG: Float = 2.5f,
    private val minIntervalMs: Long = 1_500,
    private val onShake: () -> Unit,
) {
    private var lastShakeMs = Long.MIN_VALUE / 2

    /** [x], [y], [z] en m/s²; [timeMs] creciente (el reloj del sensor). */
    fun onAcceleration(x: Float, y: Float, z: Float, timeMs: Long) {
        // En reposo la aceleración total es ~9,8 m/s² (la gravedad) → gForce ≈ 1.
        val gForce = sqrt(x * x + y * y + z * z) / GRAVITY
        if (gForce < thresholdG) return
        if (timeMs - lastShakeMs < minIntervalMs) return
        lastShakeMs = timeMs
        onShake()
    }

    private companion object {
        const val GRAVITY = 9.80665f // SensorManager.GRAVITY_EARTH
    }
}
