package com.example.cielo.domain

import java.time.Instant
import java.time.LocalDate

/**
 * Un sitio del que pedimos el tiempo: nombre visible y coordenadas.
 * [name] es null cuando es la ubicación del usuario y no sabemos el nombre.
 */
data class Place(
    val name: String?,
    val latitude: Double,
    val longitude: Double,
) {
    companion object {
        /** Sitio por defecto mientras el usuario no elige otro. */
        val DEFAULT = Place(name = "Madrid", latitude = 40.4168, longitude = -3.7038)
    }
}

/** Previsión completa de un sitio: lo que pinta la pantalla. */
data class Forecast(
    val place: Place,
    val current: CurrentWeather,
    val days: List<DailyForecast>,
    /** Cuándo se descargó: para avisar si lo que se ve es una previsión antigua. */
    val fetchedAt: Instant = Instant.now(),
) {
    /** Previsión de mañana (el día 0 es hoy), si la hay. */
    val tomorrow: DailyForecast? get() = days.getOrNull(1)
}

/** Tiempo de ahora mismo. */
data class CurrentWeather(
    val temperatureC: Double,
    val condition: WeatherCondition,
)

/** Previsión de un día. */
data class DailyForecast(
    val date: LocalDate,
    val maxTempC: Double,
    val minTempC: Double,
    /** Probabilidad máxima de precipitación del día, de 0 a 100. */
    val rainProbability: Int,
    val condition: WeatherCondition,
)
