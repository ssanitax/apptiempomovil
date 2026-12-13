package com.example.cielo.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API de previsión de Open-Meteo (gratuita y sin clave).
 * Documentación: https://open-meteo.com/en/docs
 */
interface OpenMeteoApi {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,weather_code",
        @Query("daily") daily: String =
            "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max",
        // «auto»: los días se cortan a medianoche de la zona horaria del sitio.
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 4,
    ): ForecastResponse

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"
    }
}
