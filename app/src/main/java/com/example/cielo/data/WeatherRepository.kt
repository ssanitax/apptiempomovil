package com.example.cielo.data

import com.example.cielo.domain.Forecast
import com.example.cielo.domain.Place

/**
 * Única puerta de entrada a los datos del tiempo. El ViewModel solo conoce
 * esta interfaz: no sabe si los datos vienen de la red o de una caché.
 */
interface WeatherRepository {
    /** La última previsión guardada en el móvil, para enseñarla sin esperar a la red. */
    suspend fun getCachedForecast(): Forecast?

    /**
     * Descarga la previsión del sitio y, si llega bien, la guarda como última.
     * Si falla, devuelve el motivo.
     */
    suspend fun getForecast(place: Place): DataResult<Forecast>

    /** Busca una ciudad por nombre. Success(null) = no existe ninguna con ese nombre. */
    suspend fun findPlace(query: String): DataResult<Place?>
}
