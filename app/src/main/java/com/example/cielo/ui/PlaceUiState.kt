package com.example.cielo.ui

import androidx.annotation.StringRes

/** Estado de la parte de arriba: buscador y botón «Usar mi ubicación». */
data class PlaceUiState(
    /** Buscando la ciudad o la ubicación: se desactivan los botones. */
    val isBusy: Boolean = false,
    /** Mensaje bajo el buscador (texto no válido, ciudad no encontrada, permiso denegado…). */
    @StringRes val message: Int? = null,
    /** El mensaje es por culpa del texto buscado: solo entonces se marca el campo en rojo. */
    val isSearchError: Boolean = false,
    /** El usuario denegó el permiso y marcó (o el sistema dio por) «no volver a preguntar». */
    val permissionPermanentlyDenied: Boolean = false,
)
