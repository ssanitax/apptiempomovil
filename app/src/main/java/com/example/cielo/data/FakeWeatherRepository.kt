package com.example.cielo.data

import com.example.cielo.domain.CurrentWeather
import com.example.cielo.domain.DailyForecast
import com.example.cielo.domain.Forecast
import com.example.cielo.domain.Place
import com.example.cielo.domain.WeatherCondition
import kotlinx.coroutines.delay
import java.time.LocalDate

/** Datos de ejemplo para montar la pantalla antes de tener red (paso 1). */
class FakeWeatherRepository : WeatherRepository {

    override suspend fun getForecast(place: Place): Forecast {
        delay(800) // Simula la espera de la red para poder ver el estado «cargando».
        val today = LocalDate.now()
        return Forecast(
            place = place,
            current = CurrentWeather(temperatureC = 18.0, condition = WeatherCondition.PARTLY_CLOUDY),
            days = listOf(
                DailyForecast(today, 21.0, 11.0, 10, WeatherCondition.PARTLY_CLOUDY),
                DailyForecast(today.plusDays(1), 17.0, 10.0, 80, WeatherCondition.RAIN),
                DailyForecast(today.plusDays(2), 15.0, 9.0, 60, WeatherCondition.DRIZZLE),
                DailyForecast(today.plusDays(3), 19.0, 8.0, 5, WeatherCondition.CLEAR),
            ),
        )
    }
}
