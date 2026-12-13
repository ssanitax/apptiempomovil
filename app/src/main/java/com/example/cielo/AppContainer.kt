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

/**
 * Inyección de dependencias manual: crea una sola vez los objetos que
 * comparte toda la app. Vive en [CieloApplication].
 */
class AppContainer {

    // ignoreUnknownKeys: Open-Meteo manda más campos de los que modelamos.
    private val json = Json { ignoreUnknownKeys = true }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(OpenMeteoApi.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val weatherRepository: WeatherRepository =
        OpenMeteoWeatherRepository(retrofit.create(OpenMeteoApi::class.java))
}
