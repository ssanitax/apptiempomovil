package com.example.cielo.data.local

import com.example.cielo.domain.CurrentWeather
import com.example.cielo.domain.DailyForecast
import com.example.cielo.domain.Forecast
import com.example.cielo.domain.Place
import java.time.Instant

fun Forecast.toEntity() = ForecastEntity(
    placeName = place.name,
    latitude = place.latitude,
    longitude = place.longitude,
    currentTempC = current.temperatureC,
    currentCondition = current.condition,
    fetchedAtMillis = fetchedAt.toEpochMilli(),
)

fun DailyForecast.toEntity() = DailyForecastEntity(date, maxTempC, minTempC, rainProbability, condition)

fun ForecastEntity.toDomain(days: List<DailyForecastEntity>) = Forecast(
    place = Place(placeName, latitude, longitude),
    current = CurrentWeather(currentTempC, currentCondition),
    days = days.map { DailyForecast(it.date, it.maxTempC, it.minTempC, it.rainProbability, it.condition) },
    fetchedAt = Instant.ofEpochMilli(fetchedAtMillis),
)
