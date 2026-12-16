package com.example.cielo.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.core.net.toUri
import com.example.cielo.R
import com.example.cielo.domain.Forecast
import com.example.cielo.domain.Place
import com.example.cielo.domain.TemperatureUnit
import java.util.Locale

/*
 * Intents implícitos: decimos QUÉ queremos hacer (enviar texto, ver un punto
 * en un mapa) y el sistema busca qué apps lo saben hacer.
 */

/** Resumen del día para compartir. Solo el nombre del sitio, sin coordenadas. */
fun Context.buildShareText(forecast: Forecast, unit: TemperatureUnit): String {
    val placeName = forecast.place.name ?: getString(R.string.my_location)
    val now = getString(R.string.temperature_value, unit.fromCelsius(forecast.current.temperatureC))
    val condition = getString(forecast.current.condition.labelRes)
    val tomorrow = forecast.days.getOrNull(1)
    return if (tomorrow != null) {
        getString(
            R.string.share_text,
            placeName,
            now,
            condition,
            getString(R.string.temperature_value, unit.fromCelsius(tomorrow.maxTempC)),
            tomorrow.rainProbability,
        )
    } else {
        getString(R.string.share_text_today_only, placeName, now, condition)
    }
}

/** ACTION_SEND con el selector del sistema: el usuario elige la app cada vez. */
fun Context.shareText(text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(send, getString(R.string.share_chooser_title)))
}

/**
 * Abre el sitio en la app de mapas que tenga el usuario (geo: URI).
 * Si no hay ninguna, se avisa en vez de cerrarse la app.
 */
fun Context.openInMaps(place: Place) {
    val label = Uri.encode(place.name ?: getString(R.string.my_location))
    // Locale.US: siempre punto decimal, aunque el móvil esté en español («40,41» rompería la URI).
    val coords = String.format(Locale.US, "%.4f,%.4f", place.latitude, place.longitude)
    val uri = "geo:$coords?q=$coords($label)".toUri()
    try {
        startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.error_no_maps_app, Toast.LENGTH_LONG).show()
    }
}

/** Pantalla de «Información de la app» de Cielo, donde se activan los permisos. */
fun Context.openAppSettings() {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", packageName, null),
    )
    startActivity(intent)
}
