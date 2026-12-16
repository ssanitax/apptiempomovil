package com.example.cielo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

@Dao
interface ForecastDao {

    @Query("SELECT * FROM forecast WHERE id = 0")
    suspend fun getForecast(): ForecastEntity?

    @Query("SELECT * FROM forecast_day ORDER BY date")
    suspend fun getDays(): List<DailyForecastEntity>

    @Upsert
    suspend fun upsertForecast(forecast: ForecastEntity)

    @Query("DELETE FROM forecast_day")
    suspend fun deleteDays()

    @Insert
    suspend fun insertDays(days: List<DailyForecastEntity>)

    /** Sustituye la previsión guardada. @Transaction: o se guarda todo, o nada. */
    @Transaction
    suspend fun replace(forecast: ForecastEntity, days: List<DailyForecastEntity>) {
        upsertForecast(forecast)
        deleteDays()
        insertDays(days)
    }
}
