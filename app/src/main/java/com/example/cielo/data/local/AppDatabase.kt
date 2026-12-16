package com.example.cielo.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.time.LocalDate

@Database(
    entities = [ForecastEntity::class, DailyForecastEntity::class],
    version = 1,
    // Es una caché: no necesitamos guardar el historial del esquema.
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun forecastDao(): ForecastDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "cielo.db")
                // Si algún día cambia el esquema, se borra la caché: se vuelve a descargar.
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}

/** SQLite no conoce LocalDate: se guarda como número de día (epochDay). */
class Converters {
    @TypeConverter
    fun fromDate(date: LocalDate): Long = date.toEpochDay()

    @TypeConverter
    fun toDate(epochDay: Long): LocalDate = LocalDate.ofEpochDay(epochDay)
}
