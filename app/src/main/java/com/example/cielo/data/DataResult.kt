package com.example.cielo.data

/** Resultado de pedir datos: o llegan, o sabemos exactamente qué falló. */
sealed interface DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>
    data class Failure(val error: DataError) : DataResult<Nothing>
}

/** Los fallos que la app sabe explicar al usuario. */
enum class DataError {
    /** Sin red: modo avión, sin Wi-Fi ni datos (no se resuelve el nombre del servidor). */
    NO_CONNECTION,

    /** Hay red, pero el servidor tarda más de lo configurado en OkHttp. */
    TIMEOUT,

    /** El servidor contesta con un código HTTP de error (4xx o 5xx). */
    SERVER,

    /** Llega un 200, pero el JSON no tiene la forma esperada. */
    MALFORMED_RESPONSE,

    /** Otro problema de comunicación (TLS, conexión cortada, http bloqueado…). */
    COMMUNICATION,
}
