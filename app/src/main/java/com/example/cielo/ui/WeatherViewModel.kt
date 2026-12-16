package com.example.cielo.ui

import android.annotation.SuppressLint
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
import com.example.cielo.data.location.LocationRepository
import com.example.cielo.domain.CityQuery
import com.example.cielo.domain.Place
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Guarda el estado de la pantalla. Sobrevive a los cambios de configuración
 * (girar, cambiar el idioma), así que no se vuelve a pedir nada al girar.
 */
class WeatherViewModel(
    private val repository: WeatherRepository,
    private val locationRepository: LocationRepository,
) : ViewModel() {

    // Mutable solo aquí dentro; hacia fuera, solo lectura.
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _placeState = MutableStateFlow(PlaceUiState())
    val placeState: StateFlow<PlaceUiState> = _placeState.asStateFlow()

    private var place: Place = Place.DEFAULT
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            // Primero lo guardado en Room: se ve al momento, sin esperar a la red.
            repository.getCachedForecast()?.let { cached ->
                place = cached.place
                _uiState.value = WeatherUiState.Success(cached)
            }
            refresh()
        }
    }

    /** Carga (o recarga) la previsión del sitio actual. Reintentar también pasa por aquí. */
    fun refresh() {
        // Si había una carga en marcha (p. ej. de otra ciudad), se cancela.
        loadJob?.cancel()
        // Si ya se ve la previsión de este sitio, se mantiene mientras se actualiza.
        // Si no (primera vez, otra ciudad, o venimos de un error), «cargando».
        val shown = (_uiState.value as? WeatherUiState.Success)?.takeIf { it.forecast.place == place }
        _uiState.value = shown?.copy(isRefreshing = true, refreshError = null) ?: WeatherUiState.Loading

        loadJob = viewModelScope.launch {
            _uiState.value = when (val result = repository.getForecast(place)) {
                is DataResult.Success ->
                    if (result.data.days.isEmpty()) WeatherUiState.Empty
                    else WeatherUiState.Success(result.data)
                is DataResult.Failure ->
                    // Sin red pero con previsión guardada: se sigue viendo, con un aviso.
                    shown?.copy(isRefreshing = false, refreshError = result.error.messageRes())
                        ?: WeatherUiState.Error(result.error.messageRes())
            }
        }
    }

    /** Agitar el móvil: recarga, salvo que ya esté cargando. */
    fun onShake() {
        val state = _uiState.value
        val busy = state == WeatherUiState.Loading || (state as? WeatherUiState.Success)?.isRefreshing == true
        if (!busy) refresh()
    }

    /** Busca una ciudad. El texto se valida antes de llamar a la API. */
    fun searchCity(rawQuery: String) {
        val invalid = CityQuery.validate(rawQuery)
        if (invalid != null) {
            _placeState.update { it.copy(message = invalid) }
            return
        }
        _placeState.update { it.copy(isBusy = true, message = null) }
        viewModelScope.launch {
            when (val result = repository.findPlace(rawQuery.trim())) {
                is DataResult.Success -> {
                    val found = result.data
                    if (found == null) {
                        _placeState.update { it.copy(isBusy = false, message = R.string.search_not_found) }
                    } else {
                        _placeState.update { it.copy(isBusy = false) }
                        changePlace(found)
                    }
                }
                is DataResult.Failure ->
                    _placeState.update { it.copy(isBusy = false, message = result.error.messageRes()) }
            }
        }
    }

    /** La UI solo lo llama después de comprobar que el permiso está concedido. */
    @SuppressLint("MissingPermission")
    fun onLocationPermissionGranted() {
        _placeState.update { it.copy(isBusy = true, message = null, permissionPermanentlyDenied = false) }
        viewModelScope.launch {
            val current = locationRepository.currentPlace()
            if (current == null) {
                _placeState.update { it.copy(isBusy = false, message = R.string.location_unavailable) }
            } else {
                _placeState.update { it.copy(isBusy = false) }
                changePlace(current)
            }
        }
    }

    /** Sin permiso la app sigue funcionando: se puede buscar una ciudad a mano. */
    fun onLocationPermissionDenied(permanently: Boolean) {
        _placeState.update {
            it.copy(
                message = if (permanently) R.string.location_denied_permanently else R.string.location_denied,
                permissionPermanentlyDenied = permanently,
            )
        }
    }

    private fun changePlace(newPlace: Place) {
        place = newPlace
        refresh()
    }

    companion object {
        /** Le pasa al ViewModel los repositorios del contenedor de la app. */
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CieloApplication
                WeatherViewModel(app.container.weatherRepository, app.container.locationRepository)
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
