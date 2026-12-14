package com.example.cielo.data.remote

private val SENSITIVE_QUERY = Regex("""\b(latitude|longitude|name)=[^&\s]*""")

/**
 * Tapa en los logs de red las coordenadas y el nombre buscado: dicen dónde
 * está el usuario. Ejemplo: «latitude=40.41» → «latitude=***».
 */
fun redactSensitiveQuery(message: String): String =
    SENSITIVE_QUERY.replace(message) { "${it.groupValues[1]}=***" }
