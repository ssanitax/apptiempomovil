package com.example.cielo.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.cielo.work.RainNotifier

/** Si hay que ofrecer activar los avisos, y la acción para pedir el permiso. */
class RainAlertsPermission(val shouldOffer: Boolean, val request: () -> Unit)

/**
 * Android 13+ pide permiso para notificar. No se pide al abrir la app:
 * se ofrece un botón «Avisarme si mañana llueve» y se pide al pulsarlo.
 * En Android 12 o menos no hace falta permiso, así que no se ofrece nada.
 */
@Composable
fun rememberRainAlertsPermission(): RainAlertsPermission {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(RainNotifier.canNotify(context)) }

    // Al volver a la app (p. ej. desde Ajustes) se vuelve a comprobar.
    LifecycleResumeEffect(Unit) {
        granted = RainNotifier.canNotify(context)
        onPauseOrDispose { }
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
    }

    val needsRuntimePermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    return RainAlertsPermission(
        shouldOffer = needsRuntimePermission && !granted,
        request = {
            if (needsRuntimePermission) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        },
    )
}
