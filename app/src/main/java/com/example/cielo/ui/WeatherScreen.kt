package com.example.cielo.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import com.example.cielo.domain.CityQuery
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.example.cielo.sensors.rememberShakeDetection
import com.example.cielo.sensors.rememberPressureHpa
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cielo.R
import com.example.cielo.domain.CurrentWeather
import com.example.cielo.domain.DailyForecast
import com.example.cielo.domain.Forecast
import com.example.cielo.domain.Place
import com.example.cielo.domain.TemperatureUnit
import com.example.cielo.domain.WeatherCondition
import com.example.cielo.ui.theme.CieloTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import kotlin.math.roundToInt

/** Punto de entrada de la pantalla: conecta el ViewModel con la UI. */
@Composable
fun WeatherScreen(viewModel: WeatherViewModel = viewModel(factory = WeatherViewModel.Factory)) {
    // Deja de recoger el flujo cuando la app pasa a segundo plano.
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val placeState by viewModel.placeState.collectAsStateWithLifecycle()
    val unit by viewModel.temperatureUnit.collectAsStateWithLifecycle()

    // El permiso se pide al pulsar el botón, no al abrir la app.
    val useMyLocation = rememberLocationPermissionAction(
        onGranted = viewModel::onLocationPermissionGranted,
        onDenied = viewModel::onLocationPermissionDenied,
    )

    // Al agitar: vibración corta inmediata (no necesita permiso VIBRATE) y recarga.
    val haptics = LocalHapticFeedback.current
    val hasAccelerometer = rememberShakeDetection {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        viewModel.onShake()
    }
    val pressureHpa = rememberPressureHpa()
    val rainAlerts = rememberRainAlertsPermission()

    val context = LocalContext.current
    WeatherContent(
        state = state,
        placeState = placeState,
        onRetry = viewModel::refresh,
        onSearch = viewModel::searchCity,
        onUseMyLocation = useMyLocation,
        onOpenSettings = context::openAppSettings,
        onShare = { forecast -> context.shareText(context.buildShareText(forecast, unit)) },
        onOpenMap = context::openInMaps,
        showShakeHint = hasAccelerometer,
        pressureHpa = pressureHpa,
        showRainAlertsOffer = rainAlerts.shouldOffer,
        onEnableRainAlerts = rainAlerts.request,
        unit = unit,
        onUnitChange = viewModel::setTemperatureUnit,
    )
}

/** UI sin estado: solo pinta lo que recibe. Así se puede previsualizar. */
@Composable
fun WeatherContent(
    state: WeatherUiState,
    placeState: PlaceUiState,
    onRetry: () -> Unit,
    onSearch: (String) -> Unit,
    onUseMyLocation: () -> Unit,
    onOpenSettings: () -> Unit,
    onShare: (Forecast) -> Unit,
    onOpenMap: (Place) -> Unit,
    showShakeHint: Boolean = false,
    pressureHpa: Float? = null,
    showRainAlertsOffer: Boolean = false,
    onEnableRainAlerts: () -> Unit = {},
    unit: TemperatureUnit = TemperatureUnit.CELSIUS,
    onUnitChange: (TemperatureUnit) -> Unit = {},
) {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(20.dp),
        ) {
            PlaceBar(placeState, onSearch, onUseMyLocation, onOpenSettings)
            Spacer(Modifier.height(16.dp))
            Box(Modifier.weight(1f)) {
                when (state) {
                    WeatherUiState.Loading -> LoadingState()
                    is WeatherUiState.Success -> ForecastState(
                        state = state,
                        onRetry = onRetry,
                        onShare = onShare,
                        onOpenMap = onOpenMap,
                        showShakeHint = showShakeHint,
                        pressureHpa = pressureHpa,
                        showRainAlertsOffer = showRainAlertsOffer,
                        onEnableRainAlerts = onEnableRainAlerts,
                        unit = unit,
                        onUnitChange = onUnitChange,
                    )
                    is WeatherUiState.Error -> ErrorState(state.messageRes, onRetry)
                    WeatherUiState.Empty -> EmptyState()
                }
            }
        }
    }
}

/** Buscador de ciudad + botón de ubicación + mensaje. */
@Composable
private fun PlaceBar(
    placeState: PlaceUiState,
    onSearch: (String) -> Unit,
    onUseMyLocation: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    // rememberSaveable: el texto escrito sobrevive al girar la pantalla.
    var query by rememberSaveable { mutableStateOf("") }
    val keyboard = LocalSoftwareKeyboardController.current
    val search = {
        keyboard?.hide()
        onSearch(query)
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                // Corta en el máximo permitido: no se puede escribir más.
                onValueChange = { query = it.take(CityQuery.MAX_LENGTH) },
                label = { Text(stringResource(R.string.search_hint)) },
                singleLine = true,
                isError = placeState.isSearchError,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { search() }),
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = search, enabled = !placeState.isBusy) {
                Text(stringResource(R.string.action_search))
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onUseMyLocation,
            enabled = !placeState.isBusy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.action_use_my_location))
        }
        // El GPS puede tardar unos segundos: que se vea que se está buscando.
        if (placeState.isBusy) {
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        placeState.message?.let {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(it),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        // Denegado «para siempre»: el sistema ya no pregunta, solo queda ir a Ajustes.
        if (placeState.permissionPermanentlyDenied) {
            TextButton(onClick = onOpenSettings) {
                Text(stringResource(R.string.action_open_settings))
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.state_loading))
    }
}

@Composable
private fun ErrorState(@StringRes messageRes: Int, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.error_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(stringResource(messageRes), textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.state_empty_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.state_empty_message), textAlign = TextAlign.Center)
    }
}

@Composable
private fun ForecastState(
    state: WeatherUiState.Success,
    onRetry: () -> Unit,
    onShare: (Forecast) -> Unit,
    onOpenMap: (Place) -> Unit,
    showShakeHint: Boolean,
    pressureHpa: Float?,
    showRainAlertsOffer: Boolean,
    onEnableRainAlerts: () -> Unit,
    unit: TemperatureUnit,
    onUnitChange: (TemperatureUnit) -> Unit,
) {
    val forecast = state.forecast
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // Actualizando por debajo: se sigue viendo la previsión guardada.
        if (state.isRefreshing) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
        }
        // La descarga falló: aviso + cuándo es la previsión que se ve.
        state.refreshError?.let { error ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(start = 12.dp, top = 12.dp, end = 12.dp)) {
                    Text(stringResource(error), style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = stringResource(R.string.showing_saved_forecast, forecast.fetchedAt.toLocalTimeText()),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = onRetry, modifier = Modifier.align(Alignment.End)) {
                        Text(stringResource(R.string.action_retry))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "◉ " + (forecast.place.name ?: stringResource(R.string.my_location)),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            UnitSelector(unit, onUnitChange)
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.temperature_value, unit.fromCelsius(forecast.current.temperatureC)),
                fontSize = 72.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            WeatherIcon(forecast.current.condition, Modifier.size(96.dp))
        }
        Text(
            text = stringResource(forecast.current.condition.labelRes),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // Opcional: solo si el móvil tiene barómetro.
        pressureHpa?.let {
            Text(
                text = stringResource(R.string.pressure_value, it.roundToInt()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(24.dp))
        forecast.days.forEachIndexed { index, day ->
            DayRow(day = day, isToday = index == 0, unit = unit)
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { onShare(forecast) }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.action_share))
            }
            OutlinedButton(onClick = { onOpenMap(forecast.place) }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.action_open_map))
            }
        }
        if (showRainAlertsOffer) {
            TextButton(onClick = onEnableRainAlerts, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.action_enable_rain_alerts))
            }
        }
        Spacer(Modifier.height(16.dp))
        if (showShakeHint) {
            Text(
                text = stringResource(R.string.shake_hint),
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = stringResource(R.string.data_source_updated, forecast.fetchedAt.toLocalTimeText()),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    }
}

/** Selector °C / °F. Se guarda en DataStore a través del ViewModel. */
@Composable
private fun UnitSelector(unit: TemperatureUnit, onUnitChange: (TemperatureUnit) -> Unit) {
    val options = listOf(
        TemperatureUnit.CELSIUS to R.string.unit_celsius,
        TemperatureUnit.FAHRENHEIT to R.string.unit_fahrenheit,
    )
    SingleChoiceSegmentedButtonRow {
        options.forEachIndexed { index, (option, label) ->
            SegmentedButton(
                selected = unit == option,
                onClick = { onUnitChange(option) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                icon = {},
            ) { Text(stringResource(label)) }
        }
    }
}

@Composable
private fun DayRow(day: DailyForecast, isToday: Boolean, unit: TemperatureUnit) {
    // El nombre del día sale del idioma del sistema (Vie / Fri).
    val locale = LocalConfiguration.current.locales[0]
    val dayName = if (isToday) {
        stringResource(R.string.day_today)
    } else {
        day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale).replaceFirstChar { it.titlecase(locale) }
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(dayName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            WeatherIcon(day.condition, Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.rain_probability, day.rainProbability),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.temperature_value, unit.fromCelsius(day.maxTempC)),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

// ---------- Previsualizaciones de los cuatro estados ----------

private val previewForecast = Forecast(
    place = Place.DEFAULT,
    current = CurrentWeather(18.0, WeatherCondition.PARTLY_CLOUDY),
    days = listOf(
        DailyForecast(LocalDate.of(2026, 12, 17), 21.0, 11.0, 10, WeatherCondition.PARTLY_CLOUDY),
        DailyForecast(LocalDate.of(2026, 12, 18), 17.0, 10.0, 80, WeatherCondition.RAIN),
    ),
)

@Preview(showBackground = true)
@Composable
private fun SuccessPreview() = CieloTheme { WeatherContent(WeatherUiState.Success(previewForecast), PlaceUiState(), {}, {}, {}, {}, {}, {}) }

@Preview(showBackground = true)
@Composable
private fun LoadingPreview() = CieloTheme { WeatherContent(WeatherUiState.Loading, PlaceUiState(), {}, {}, {}, {}, {}, {}) }

@Preview(showBackground = true)
@Composable
private fun ErrorPreview() = CieloTheme {
    WeatherContent(
        WeatherUiState.Error(R.string.error_no_connection),
        PlaceUiState(message = R.string.location_denied_permanently, permissionPermanentlyDenied = true),
        {}, {}, {}, {}, {}, {},
    )
}

@Preview(showBackground = true, locale = "en")
@Composable
private fun EmptyPreview() = CieloTheme { WeatherContent(WeatherUiState.Empty, PlaceUiState(), {}, {}, {}, {}, {}, {}) }

/** «18:42» con el formato de hora del idioma del sistema. */
private fun Instant.toLocalTimeText(): String =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).format(atZone(ZoneId.systemDefault()))
