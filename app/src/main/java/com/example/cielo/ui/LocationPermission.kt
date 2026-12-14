package com.example.cielo.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import com.example.cielo.R

private const val LOCATION_PERMISSION = Manifest.permission.ACCESS_COARSE_LOCATION

fun Context.hasLocationPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, LOCATION_PERMISSION) == PackageManager.PERMISSION_GRANTED

/**
 * Flujo del permiso de ubicación. Devuelve la acción del botón «Usar mi ubicación»:
 *  1. Si ya está concedido → [onGranted].
 *  2. Si no → primero un diálogo propio que explica para qué se usa.
 *  3. Si acepta ese diálogo → el diálogo del sistema.
 *  4. Si lo deniega → [onDenied], diciendo si ha sido «para siempre».
 */
@Composable
fun rememberLocationPermissionAction(
    onGranted: () -> Unit,
    onDenied: (permanently: Boolean) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val activity = LocalActivity.current
    // rememberSaveable: si se gira con el diálogo abierto, sigue abierto.
    var showRationale by rememberSaveable { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            onGranted()
        } else {
            // Tras denegar, si el sistema ya no «recomienda explicar», es que no
            // volverá a mostrar el diálogo (segunda denegación o «no preguntar más»).
            val canAskAgain = activity?.shouldShowRequestPermissionRationale(LOCATION_PERMISSION) == true
            onDenied(!canAskAgain)
        }
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = { showRationale = false },
            title = { Text(stringResource(R.string.location_rationale_title)) },
            text = { Text(stringResource(R.string.location_rationale_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showRationale = false
                    launcher.launch(LOCATION_PERMISSION)
                }) { Text(stringResource(R.string.action_continue)) }
            },
            dismissButton = {
                TextButton(onClick = { showRationale = false }) { Text(stringResource(R.string.action_not_now)) }
            },
        )
    }

    return {
        if (context.hasLocationPermission()) onGranted() else showRationale = true
    }
}
