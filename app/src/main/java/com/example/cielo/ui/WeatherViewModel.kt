package com.example.cielo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cielo.CieloApplication
import com.example.cielo.R
import com.example.cielo.data.DataError
import com.example.cielo.data.DataResult
import com.example.cielo.data.WeatherRepository
import com.example.cielo.domain.Place
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Guarda el estado de la pantalla. Sobrevive a los cambios de configuración
 * (girar, cambiar el idioma), así que no se vuelve a pedir nada al girar.
 */
class WeatherViewModel(
    private val repository: WeatherRepository,
) : ViewModel() {

    // Mutable solo aquí dentro; hacia fuera, solo lectura.
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var place: Place = Place.DEFAULT

    init {
        refresh()
    }

    /** Carga (o recarga) la previsión. Reintentar también pasa por aquí. */
    fun refresh() {
        // Siempre se vuelve a «cargando», también al reintentar tras un error.
        _uiState.value = WeatherUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.getForecast(place)) {
                is DataResult.Success ->
                    if (result.data.days.isEmpty()) WeatherUiState.Empty
                    else WeatherUiState.Success(result.data)
                is DataResult.Failure -> WeatherUiState.Error(result.error.messageRes())
            }
        }
    }

    companion object {
        /** Le pasa al ViewModel el repositorio del contenedor de la app. */
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CieloApplication
                WeatherViewModel(app.container.weatherRepository)
            }
        }
    }
}

/** Un mensaje distinto, y útil, para cada tipo de fallo. */
private fun DataError.messageRes(): Int = when (this) {
    DataError.NO_CONNECTION -> R.string.error_no_connection
    DataError.TIMEOUT -> R.string.error_timeout
    DataError.SERVER -> R.string.error_server
    DataError.MALFORMED_RESPONSE -> R.string.error_malformed
    DataError.COMMUNICATION -> R.string.error_communication
}
