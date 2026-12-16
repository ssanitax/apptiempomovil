package com.example.cielo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.cielo.domain.WeatherCondition
import java.time.LocalDate

/**
 * La última previsión descargada. Solo hay una fila (id = 0): guardamos
 * lo último que vio el usuario, no un histórico.
 */
@Entity(tableName = "forecast")
data class ForecastEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val placeName: String?,
    val latitude: Double,
    val longitude: Double,
    val currentTempC: Double,
    // Room guarda los enum por su nombre («RAIN») sin conversor.
    val currentCondition: WeatherCondition,
    val fetchedAtMillis: Long,
) {
    companion object {
        const val SINGLE_ROW_ID = 0
    }
}

/** Un día de esa previsión. */
@Entity(tableName = "forecast_day")
data class DailyForecastEntity(
    @PrimaryKey val date: LocalDate,
    val maxTempC: Double,
    val minTempC: Double,
    val rainProbability: Int,
    val condition: WeatherCondition,
)
