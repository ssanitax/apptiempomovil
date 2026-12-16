package com.example.cielo.data

import com.example.cielo.data.local.ForecastDao
import com.example.cielo.data.local.toDomain
import com.example.cielo.data.local.toEntity
import com.example.cielo.data.remote.ForecastResponse
import com.example.cielo.data.remote.GeocodingApi
import com.example.cielo.data.remote.OpenMeteoApi
import com.example.cielo.data.remote.safeApiCall
import com.example.cielo.domain.CurrentWeather
import com.example.cielo.domain.DailyForecast
import com.example.cielo.domain.Forecast
import com.example.cielo.domain.Place
import com.example.cielo.domain.WeatherCondition
import java.time.LocalDate
import java.util.Locale

/** Repositorio real: pide la previsión a Open-Meteo y la pasa a modelos propios. */
class OpenMeteoWeatherRepository(
    private val api: OpenMeteoApi,
    private val geocodingApi: GeocodingApi,
    private val forecastDao: ForecastDao,
) : WeatherRepository {

    // Room ejecuta las consultas suspend fuera del hilo principal.
    override suspend fun getCachedForecast(): Forecast? {
        val forecast = forecastDao.getForecast() ?: return null
        return forecast.toDomain(forecastDao.getDays())
    }

    // Retrofit ya ejecuta las funciones suspend fuera del hilo principal.
    override suspend fun getForecast(place: Place): DataResult<Forecast> {
        val result = safeApiCall { api.getForecast(place.latitude, place.longitude).toDomain(place) }
        if (result is DataResult.Success) {
            forecastDao.replace(result.data.toEntity(), result.data.days.map { it.toEntity() })
        }
        return result
    }

    override suspend fun findPlace(query: String): DataResult<Place?> = safeApiCall {
        // Los nombres vienen en el idioma del sistema («Londres» / «London»).
        geocodingApi.search(name = query, language = Locale.getDefault().language)
            .results
            .firstOrNull()
            ?.let { Place(name = it.name, latitude = it.latitude, longitude = it.longitude) }
    }
}

/** DTO → dominio. Pasa las «columnas» de Open-Meteo a una lista de días. */
internal fun ForecastResponse.toDomain(place: Place): Forecast {
    val days = daily.time.indices.mapNotNull { i ->
        val max = daily.maxTemp.getOrNull(i) ?: return@mapNotNull null
        val min = daily.minTemp.getOrNull(i) ?: return@mapNotNull null
        DailyForecast(
            date = LocalDate.parse(daily.time[i]),
            maxTempC = max,
            minTempC = min,
            rainProbability = daily.rainProbability.getOrNull(i) ?: 0,
            condition = WeatherCondition.fromWmoCode(daily.weatherCode.getOrNull(i)),
        )
    }
    return Forecast(
        place = place,
        current = CurrentWeather(
            temperatureC = current.temperature,
            condition = WeatherCondition.fromWmoCode(current.weatherCode),
        ),
        days = days,
    )
}
