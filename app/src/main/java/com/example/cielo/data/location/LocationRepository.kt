package com.example.cielo.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.annotation.RequiresPermission
import com.example.cielo.domain.Place
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Obtiene la ubicación aproximada con el Fused Location Provider y el nombre
 * de la localidad con el Geocoder del sistema.
 *
 * Nunca escribe la ubicación en Logcat.
 */
class LocationRepository(private val context: Context) {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    /** Devuelve el sitio actual, o null si el sistema no da una ubicación. */
    @RequiresPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
    suspend fun currentPlace(): Place? {
        val location = try {
            currentLocation() ?: fusedClient.lastLocation.awaitOrNull()
        } catch (e: SecurityException) {
            // El usuario quitó el permiso desde Ajustes entre la comprobación y la llamada.
            null
        } ?: return null

        return Place(
            name = localityName(location.latitude, location.longitude),
            latitude = location.latitude,
            longitude = location.longitude,
        )
    }

    /** Pide una ubicación nueva con precisión «de barrio», que gasta poca batería. */
    @RequiresPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
    private suspend fun currentLocation(): Location? {
        val cancellation = CancellationTokenSource()
        return fusedClient
            .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellation.token)
            .awaitOrNull { cancellation.cancel() }
    }

    /** Nombre de la localidad (p. ej. «Madrid»), o null si no se puede saber. */
    private suspend fun localityName(lat: Double, lon: Double): String? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.getDefault())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<android.location.Address>) {
                        cont.resume(addresses.firstOrNull()?.let { it.locality ?: it.subAdminArea })
                    }

                    override fun onError(errorMessage: String?) = cont.resume(null)
                })
            }
        } else {
            withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()?.let { it.locality ?: it.subAdminArea }
                } catch (e: IOException) {
                    null // Sin red el Geocoder falla: nos quedamos sin nombre.
                }
            }
        }
    }
}

/** Convierte una Task de Play Services en una función suspend. */
@SuppressLint("MissingPermission")
private suspend fun <T> Task<T>.awaitOrNull(onCancel: () -> Unit = {}): T? =
    suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) }
        addOnFailureListener { cont.resume(null) }
        addOnCanceledListener { cont.resume(null) }
        cont.invokeOnCancellation { onCancel() }
    }
