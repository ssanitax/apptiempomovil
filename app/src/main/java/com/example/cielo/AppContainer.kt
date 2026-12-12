package com.example.cielo

import com.example.cielo.data.FakeWeatherRepository
import com.example.cielo.data.WeatherRepository

/**
 * Inyección de dependencias manual: crea una sola vez los objetos que
 * comparte toda la app. Vive en [CieloApplication].
 */
class AppContainer {
    val weatherRepository: WeatherRepository = FakeWeatherRepository()
}
