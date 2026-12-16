package com.example.cielo.work

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.example.cielo.CieloApplication
import com.example.cielo.domain.Place
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Ejecuta el worker de verdad (red, Room, DataStore y notificación) en el
 * emulador. WorkManager no deja forzar un trabajo periódico antes de su hora,
 * así que se lanza directamente con TestListenableWorkerBuilder.
 * Necesita conexión a Internet.
 */
@RunWith(AndroidJUnit4::class)
class RainCheckWorkerTest {

    @Test
    fun descargaLaPrevisionDelUltimoSitioYTerminaBien() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<CieloApplication>()
        app.container.preferencesRepository.setLastPlace(Place.DEFAULT)

        val worker = TestListenableWorkerBuilder<RainCheckWorker>(app).build()

        assertEquals(ListenableWorker.Result.success(), worker.doWork())
        // El worker también deja la previsión guardada para abrir sin red.
        assertNotNull(app.container.weatherRepository.getCachedForecast())
    }
}
