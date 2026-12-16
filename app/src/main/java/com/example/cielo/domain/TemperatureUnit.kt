package com.example.cielo.domain

import kotlin.math.roundToInt

/** Unidad en la que el usuario quiere ver las temperaturas. Internamente todo va en °C. */
enum class TemperatureUnit {
    CELSIUS,
    FAHRENHEIT;

    /** Convierte desde °C y redondea para enseñar. */
    fun fromCelsius(celsius: Double): Int = when (this) {
        CELSIUS -> celsius.roundToInt()
        FAHRENHEIT -> (celsius * 9 / 5 + 32).roundToInt()
    }
}
