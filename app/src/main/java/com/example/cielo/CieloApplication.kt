package com.example.cielo

import android.app.Application

/** Se crea antes que cualquier pantalla y vive lo mismo que el proceso. */
class CieloApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
