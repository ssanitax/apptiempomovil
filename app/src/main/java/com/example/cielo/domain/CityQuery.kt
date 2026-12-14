package com.example.cielo.domain

import androidx.annotation.StringRes
import com.example.cielo.R

/** Reglas del texto de búsqueda, antes de llamar a la API. */
object CityQuery {
    const val MIN_LENGTH = 2
    const val MAX_LENGTH = 60

    // Letras de cualquier idioma (ñ, á, ü…), espacios, punto, apóstrofo y guion.
    private val ALLOWED = Regex("""^[\p{L}\p{M} .'’-]+$""")

    /** Devuelve el mensaje de error, o null si el texto es válido. */
    @StringRes
    fun validate(raw: String): Int? {
        val query = raw.trim()
        return when {
            query.isEmpty() -> R.string.search_error_empty
            query.length < MIN_LENGTH -> R.string.search_error_too_short
            query.length > MAX_LENGTH -> R.string.search_error_too_long
            !ALLOWED.matches(query) -> R.string.search_error_invalid_chars
            else -> null
        }
    }
}
