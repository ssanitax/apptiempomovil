package com.example.cielo.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.cielo.domain.Place
import com.example.cielo.domain.TemperatureUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.LocalDate

/** Un único DataStore por proceso (crear dos sobre el mismo fichero da error). */
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Lo que el usuario ha elegido y queremos recordar entre aperturas. */
data class UserPreferences(
    val unit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val lastPlace: Place? = null,
)

/**
 * Preferencias con Jetpack DataStore: asíncrono (corrutinas/Flow) y seguro
 * ante escrituras a medias, a diferencia de SharedPreferences.
 * El fichero está en el almacenamiento privado de la app.
 */
class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    private object Keys {
        val UNIT = stringPreferencesKey("temperature_unit")
        val PLACE_NAME = stringPreferencesKey("last_place_name")
        val PLACE_LAT = doublePreferencesKey("last_place_lat")
        val PLACE_LON = doublePreferencesKey("last_place_lon")
        val LAST_RAIN_ALERT_DAY = longPreferencesKey("last_rain_alert_epoch_day")
    }

    val preferences: Flow<UserPreferences> = dataStore.data
        // Si el fichero no se puede leer, valores por defecto en vez de cerrar la app.
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            val lat = prefs[Keys.PLACE_LAT]
            val lon = prefs[Keys.PLACE_LON]
            UserPreferences(
                unit = prefs[Keys.UNIT]
                    ?.let { saved -> TemperatureUnit.entries.firstOrNull { it.name == saved } }
                    ?: TemperatureUnit.CELSIUS,
                lastPlace = if (lat != null && lon != null) Place(prefs[Keys.PLACE_NAME], lat, lon) else null,
            )
        }

    suspend fun setUnit(unit: TemperatureUnit) {
        dataStore.edit { it[Keys.UNIT] = unit.name }
    }

    suspend fun setLastPlace(place: Place) {
        dataStore.edit {
            if (place.name != null) it[Keys.PLACE_NAME] = place.name else it.remove(Keys.PLACE_NAME)
            it[Keys.PLACE_LAT] = place.latitude
            it[Keys.PLACE_LON] = place.longitude
        }
    }

    /** Para no repetir el aviso de lluvia del mismo día en cada ejecución del worker. */
    suspend fun wasRainAlertShownFor(day: LocalDate): Boolean =
        dataStore.data.first()[Keys.LAST_RAIN_ALERT_DAY] == day.toEpochDay()

    suspend fun markRainAlertShown(day: LocalDate) {
        dataStore.edit { it[Keys.LAST_RAIN_ALERT_DAY] = day.toEpochDay() }
    }
}
