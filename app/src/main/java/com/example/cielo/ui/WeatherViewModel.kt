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
import com.example.cielo.data.prefs.UserPreferencesRepository
import com.example.cielo.domain.Place
import com.example.cielo.domain.TemperatureUnit
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Guarda el estado de la pantalla. Sobrevive a los cambios de configuración
 * (girar, cambiar el idioma), así que no se vuelve a pedir nada al girar.
 */
class WeatherViewModel(
    private val repository: WeatherRepository,
    private val locationRepository: LocationRepository,
    private val preferences: UserPreferencesRepository,
) : ViewModel() {

    // Mutable solo aquí dentro; hacia fuera, solo lectura.
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _placeState = MutableStateFlow(PlaceUiState())
    val placeState: StateFlow<PlaceUiState> = _placeState.asStateFlow()

    /** °C o °F, leído de DataStore. Cambia en cuanto el usuario lo cambia. */
    val temperatureUnit: StateFlow<TemperatureUnit> = preferences.preferences
        .map { it.unit }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TemperatureUnit.CELSIUS)

    private var place: Place = Place.DEFAULT
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            val cached = repository.getCachedForecast()
            // La última ciudad elegida (DataStore); si no hay, la de la caché; si no, Madrid.
            place = preferences.preferences.first().lastPlace ?: cached?.place ?: Place.DEFAULT
            // Lo guardado en Room se ve al momento, sin esperar a la red.
            if (cached != null && cached.place == place) {
                _uiState.value = WeatherUiState.Success(cached)
            }
            refresh()
        }
    }

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch { preferences.setUnit(unit) }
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
            _placeState.update { it.copy(message = invalid, isSearchError = true) }
            return
        }
        _placeState.update { it.copy(isBusy = true, message = null, isSearchError = false) }
        viewModelScope.launch {
            when (val result = repository.findPlace(rawQuery.trim())) {
                is DataResult.Success -> {
                    val found = result.data
                    if (found == null) {
                        _placeState.update {
                            it.copy(isBusy = false, message = R.string.search_not_found, isSearchError = true)
                        }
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
        _placeState.update {
            it.copy(isBusy = true, message = null, isSearchError = false, permissionPermanentlyDenied = false)
        }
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
                isSearchError = false,
                permissionPermanentlyDenied = permanently,
            )
        }
    }

    private fun changePlace(newPlace: Place) {
        place = newPlace
        viewModelScope.launch { preferences.setLastPlace(newPlace) }
        refresh()
    }

    companion object {
        /** Le pasa al ViewModel los repositorios del contenedor de la app. */
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CieloApplication
                WeatherViewModel(
                    repository = app.container.weatherRepository,
                    locationRepository = app.container.locationRepository,
                    preferences = app.container.preferencesRepository,
                )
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
