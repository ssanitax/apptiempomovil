package com.example.cielo.data

import com.example.cielo.domain.Forecast
import com.example.cielo.domain.Place

/**
 * Única puerta de entrada a los datos del tiempo. El ViewModel solo conoce
 * esta interfaz: no sabe si los datos vienen de la red o de una caché.
 */
interface WeatherRepository {
    /** Devuelve la previsión del sitio o el motivo por el que no se pudo obtener. */
    suspend fun getForecast(place: Place): DataResult<Forecast>

    /** Busca una ciudad por nombre. Success(null) = no existe ninguna con ese nombre. */
    suspend fun findPlace(query: String): DataResult<Place?>
}
