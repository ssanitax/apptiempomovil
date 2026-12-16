package com.example.cielo

import android.app.Application
import com.example.cielo.work.RainCheckWorker
import com.example.cielo.work.RainNotifier

/** Se crea antes que cualquier pantalla y vive lo mismo que el proceso. */
class CieloApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        RainNotifier.createChannel(this)
        RainCheckWorker.schedule(this)
    }
}
