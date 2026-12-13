package com.example.cielo

import com.example.cielo.data.OpenMeteoWeatherRepository
import com.example.cielo.data.WeatherRepository
import com.example.cielo.data.remote.OpenMeteoApi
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
class AppContainer {

    // ignoreUnknownKeys: Open-Meteo manda más campos de los que modelamos.
    private val json = Json { ignoreUnknownKeys = true }

    private val okHttpClient = OkHttpClient.Builder()
        // Sin estos límites, una red muy lenta deja la pantalla cargando mucho tiempo.
        .connectTimeout(10, TimeUnit.SECONDS) // establecer la conexión TCP/TLS
        .readTimeout(15, TimeUnit.SECONDS) // tiempo máximo esperando datos
        .writeTimeout(10, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS) // la llamada completa
        .apply {
            // Logs de red solo en debug: en release no se añade el interceptor.
            if (BuildConfig.DEBUG) {
                addInterceptor(
                    HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC },
                )
            }
        }
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(OpenMeteoApi.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val weatherRepository: WeatherRepository =
        OpenMeteoWeatherRepository(retrofit.create(OpenMeteoApi::class.java))
}
