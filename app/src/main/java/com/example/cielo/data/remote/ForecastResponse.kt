package com.example.cielo.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * Copia exacta del JSON de Open-Meteo (solo los campos que pedimos).
 * Son DTOs de la capa de datos: la UI nunca los ve, ve los modelos de domain.
 *
 * Ejemplo de respuesta:
 * {
 *   "current": { "time": "2026-12-13T12:00", "temperature_2m": 14.2, "weather_code": 2 },
 *   "daily": { "time": ["2026-12-13", ...], "weather_code": [2, ...],
 *              "temperature_2m_max": [15.1, ...], "temperature_2m_min": [6.3, ...],
 *              "precipitation_probability_max": [10, ...] }
 * }
 */

@Serializable
data class ForecastResponse(
    val current: CurrentDto,
    val daily: DailyDto,
)

@Serializable
data class CurrentDto(
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("weather_code") val weatherCode: Int,
)

/** Open-Meteo devuelve los días «en columnas»: una lista por cada variable. */
@Serializable
data class DailyDto(
    val time: List<String>,
    @SerialName("weather_code") val weatherCode: List<Int?>,
    @SerialName("temperature_2m_max") val maxTemp: List<Double?>,
    @SerialName("temperature_2m_min") val minTemp: List<Double?>,
    @SerialName("precipitation_probability_max") val rainProbability: List<Int?>,
)
