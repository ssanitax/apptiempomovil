package com.example.cielo.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

/**
 * Escucha el acelerómetro solo mientras la pantalla está visible (ON_RESUME)
 * y lo suelta al salir (ON_PAUSE): un sensor registrado gasta batería aunque
 * la app esté en segundo plano.
 *
 * @return true si el móvil tiene acelerómetro.
 */
@Composable
fun rememberShakeDetection(onShake: () -> Unit): Boolean {
    val sensorManager = rememberSensorManager()
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    // Siempre llama a la última lambda aunque la pantalla se recomponga.
    val currentOnShake by rememberUpdatedState(onShake)

    LifecycleResumeEffect(accelerometer) {
        val detector = ShakeDetector(onShake = { currentOnShake() })
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                // event.timestamp va en nanosegundos.
                detector.onAcceleration(event.values[0], event.values[1], event.values[2], event.timestamp / 1_000_000)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        accelerometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        onPauseOrDispose { sensorManager.unregisterListener(listener) }
    }
    return accelerometer != null
}

/**
 * Presión atmosférica en hPa si el móvil tiene barómetro; null si no tiene
 * o todavía no ha llegado ninguna lectura.
 */
@Composable
fun rememberPressureHpa(): Float? {
    val sensorManager = rememberSensorManager()
    val barometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE) }
    var pressure by remember { mutableStateOf<Float?>(null) }

    LifecycleResumeEffect(barometer) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                pressure = event.values[0]
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        // SENSOR_DELAY_NORMAL: la presión cambia despacio, no hace falta más.
        barometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
        onPauseOrDispose { sensorManager.unregisterListener(listener) }
    }
    return pressure
}

@Composable
private fun rememberSensorManager(): SensorManager {
    val context = LocalContext.current
    return remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
}
