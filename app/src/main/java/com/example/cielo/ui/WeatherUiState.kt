package com.example.cielo.ui

import androidx.annotation.StringRes
import com.example.cielo.domain.Forecast

/** Los cuatro estados posibles de la pantalla. Solo uno a la vez. */
sealed interface WeatherUiState {
    data object Loading : WeatherUiState

    data class Success(val forecast: Forecast) : WeatherUiState

    /** Guarda el id del mensaje, no el texto: así se traduce al cambiar de idioma. */
    data class Error(@StringRes val messageRes: Int) : WeatherUiState

    data object Empty : WeatherUiState
}
