package com.example.cielo

import android.content.Context
import android.util.Log
import com.example.cielo.data.OpenMeteoWeatherRepository
import com.example.cielo.data.WeatherRepository
import com.example.cielo.data.local.AppDatabase
import com.example.cielo.data.location.LocationRepository
import com.example.cielo.data.prefs.UserPreferencesRepository
import com.example.cielo.data.prefs.settingsDataStore
import com.example.cielo.data.remote.GeocodingApi
import com.example.cielo.data.remote.OpenMeteoApi
import com.example.cielo.data.remote.redactSensitiveQuery
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Inyección de dependencias manual: crea una sola vez los objetos que
 * comparte toda la app. Vive en [CieloApplication].
 */
class AppContainer(context: Context) {

    // ignoreUnknownKeys: Open-Meteo manda más campos de los que modelamos.
    private val json = Json { ignoreUnknownKeys = true }

    private val okHttpClient = OkHttpClient.Builder()
        // Sin estos límites, una red muy lenta deja la pantalla cargando mucho tiempo.
        .connectTimeout(10, TimeUnit.SECONDS) // establecer la conexión TCP/TLS
        .readTimeout(15, TimeUnit.SECONDS) // tiempo máximo esperando datos
        .writeTimeout(10, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS) // la llamada completa
        .apply {
            // Logs de red solo en debug, y sin coordenadas ni ciudad buscada.
            if (BuildConfig.DEBUG) {
                val logger = HttpLoggingInterceptor { message ->
                    Log.d("CieloHttp", redactSensitiveQuery(message))
                }
                addInterceptor(logger.apply { level = HttpLoggingInterceptor.Level.BASIC })
            }
        }
        .build()

    private val converter = json.asConverterFactory("application/json".toMediaType())

    // Un Retrofit por URL base; los dos comparten el mismo OkHttpClient (y su caché de conexiones).
    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(converter)
        .build()

    // Una sola instancia de la base de datos para toda la app (abrirla es caro).
    private val database = AppDatabase.build(context.applicationContext)

    val weatherRepository: WeatherRepository = OpenMeteoWeatherRepository(
        api = retrofit(OpenMeteoApi.BASE_URL).create(OpenMeteoApi::class.java),
        geocodingApi = retrofit(GeocodingApi.BASE_URL).create(GeocodingApi::class.java),
        forecastDao = database.forecastDao(),
    )

    val preferencesRepository = UserPreferencesRepository(context.applicationContext.settingsDataStore)

    // applicationContext: el contenedor vive más que cualquier Activity.
    val locationRepository = LocationRepository(context.applicationContext)
}
