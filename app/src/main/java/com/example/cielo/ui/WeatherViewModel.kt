package com.example.cielo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cielo.CieloApplication
import com.example.cielo.R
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

    fun refresh() {
        _uiState.value = WeatherUiState.Loading
        viewModelScope.launch {
            try {
                val forecast = repository.getForecast(place)
                _uiState.value = if (forecast == null || forecast.days.isEmpty()) {
                    WeatherUiState.Empty
                } else {
                    WeatherUiState.Success(forecast)
                }
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(R.string.error_generic)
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
