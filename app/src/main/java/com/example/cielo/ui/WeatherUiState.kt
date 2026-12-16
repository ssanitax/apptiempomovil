package com.example.cielo.ui

import androidx.annotation.StringRes
import com.example.cielo.domain.Forecast

/** Los cuatro estados posibles de la pantalla. Solo uno a la vez. */
sealed interface WeatherUiState {
    data object Loading : WeatherUiState

    /**
     * Hay previsión que enseñar.
     * @param isRefreshing se está descargando una más nueva (se ve la guardada mientras).
     * @param refreshError la descarga falló; se sigue viendo la última guardada.
     */
    data class Success(
        val forecast: Forecast,
        val isRefreshing: Boolean = false,
        @StringRes val refreshError: Int? = null,
    ) : WeatherUiState

    /** Guarda el id del mensaje, no el texto: así se traduce al cambiar de idioma. */
    data class Error(@StringRes val messageRes: Int) : WeatherUiState

    data object Empty : WeatherUiState
}
