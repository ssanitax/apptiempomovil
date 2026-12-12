package com.example.cielo.data

import com.example.cielo.domain.Forecast
import com.example.cielo.domain.Place

/**
 * Única puerta de entrada a los datos del tiempo. El ViewModel solo conoce
 * esta interfaz: no sabe si los datos son falsos, de la red o de una caché.
 */
interface WeatherRepository {
    /** Devuelve la previsión del sitio, o null si no hay datos. */
    suspend fun getForecast(place: Place): Forecast?
}
