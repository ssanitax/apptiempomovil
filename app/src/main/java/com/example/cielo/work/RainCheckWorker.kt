package com.example.cielo.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.cielo.CieloApplication
import com.example.cielo.R
import com.example.cielo.data.DataError
import com.example.cielo.data.DataResult
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Se ejecuta en segundo plano aunque la app esté cerrada: descarga la
 * previsión del último sitio consultado y avisa si mañana va a llover.
 */
class RainCheckWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as CieloApplication).container
        val repository = container.weatherRepository
        val preferences = container.preferencesRepository

        // El último sitio que miró el usuario. Si nunca miró ninguno, no hay de qué avisar.
        val place = preferences.preferences.first().lastPlace
            ?: repository.getCachedForecast()?.place
            ?: return Result.success()

        return when (val result = repository.getForecast(place)) {
            is DataResult.Success -> {
                val tomorrow = result.data.tomorrow
                if (tomorrow != null &&
                    tomorrow.rainProbability >= RAIN_THRESHOLD &&
                    !preferences.wasRainAlertShownFor(tomorrow.date) && // un aviso por día, no cada 3 h
                    RainNotifier.canNotify(applicationContext)
                ) {
                    val name = place.name ?: applicationContext.getString(R.string.my_location)
                    RainNotifier.showRainTomorrow(applicationContext, name, tomorrow.rainProbability)
                    preferences.markRainAlertShown(tomorrow.date)
                }
                Result.success()
            }
            // Fallos pasajeros: WorkManager lo reintenta más tarde (con espera creciente).
            is DataResult.Failure -> when (result.error) {
                DataError.NO_CONNECTION, DataError.TIMEOUT, DataError.COMMUNICATION -> Result.retry()
                DataError.SERVER, DataError.MALFORMED_RESPONSE -> Result.failure()
            }
        }
    }

    companion object {
        /** A partir de este % de probabilidad de lluvia mañana, se avisa. */
        const val RAIN_THRESHOLD = 60
        private const val WORK_NAME = "rain_check"

        /**
         * Programa la comprobación cada 3 horas, solo con conexión.
         * Trabajo ÚNICO con KEEP: aunque se abra la app 100 veces, solo hay uno.
         */
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<RainCheckWorker>(3, TimeUnit.HOURS)
                .setConstraints(
                    Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build(),
                )
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}
