package com.example.cielo.domain

import androidx.annotation.StringRes
import com.example.cielo.R

/**
 * Estado del cielo propio de la app. Guarda el id del texto (no el texto),
 * así se traduce solo al cambiar el idioma del sistema.
 */
enum class WeatherCondition(@StringRes val labelRes: Int) {
    CLEAR(R.string.condition_clear),
    PARTLY_CLOUDY(R.string.condition_partly_cloudy),
    CLOUDY(R.string.condition_cloudy),
    FOG(R.string.condition_fog),
    DRIZZLE(R.string.condition_drizzle),
    RAIN(R.string.condition_rain),
    SNOW(R.string.condition_snow),
    STORM(R.string.condition_storm),
    UNKNOWN(R.string.condition_unknown);

    companion object {
        /**
         * Traduce el código WMO que devuelve Open-Meteo («weather_code»).
         * Tabla en https://open-meteo.com/en/docs (WMO Weather interpretation codes).
         */
        fun fromWmoCode(code: Int?): WeatherCondition = when (code) {
            0 -> CLEAR
            1, 2 -> PARTLY_CLOUDY
            3 -> CLOUDY
            45, 48 -> FOG
            in 51..57 -> DRIZZLE
            in 61..67, in 80..82 -> RAIN
            in 71..77, 85, 86 -> SNOW
            in 95..99 -> STORM
            else -> UNKNOWN
        }
    }
}
