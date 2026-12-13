package com.example.cielo.data.remote

import com.example.cielo.data.DataError
import com.example.cielo.data.DataResult
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.format.DateTimeParseException

/**
 * Ejecuta una llamada de red y convierte cada excepción en un [DataError].
 *
 * El orden de los catch importa: SocketTimeoutException y UnknownHostException
 * son subclases de IOException, así que van antes.
 *
 * No hay un catch (e: Exception): un fallo que no esperamos (un bug) debe
 * verse, y además capturaría la CancellationException de las corrutinas.
 */
suspend fun <T> safeApiCall(block: suspend () -> T): DataResult<T> =
    try {
        DataResult.Success(block())
    } catch (e: SocketTimeoutException) {
        // Conectó, pero no llegó respuesta a tiempo (readTimeout/connectTimeout).
        DataResult.Failure(DataError.TIMEOUT)
    } catch (e: UnknownHostException) {
        // No se puede resolver api.open-meteo.com: lo típico en modo avión.
        DataResult.Failure(DataError.NO_CONNECTION)
    } catch (e: ConnectException) {
        // No hay ruta hasta el servidor.
        DataResult.Failure(DataError.NO_CONNECTION)
    } catch (e: HttpException) {
        // Retrofit lanza HttpException si el código no es 2xx (p. ej. 400 o 503).
        DataResult.Failure(DataError.SERVER)
    } catch (e: SerializationException) {
        // kotlinx.serialization: falta un campo, tipo incorrecto, JSON roto…
        DataResult.Failure(DataError.MALFORMED_RESPONSE)
    } catch (e: DateTimeParseException) {
        // Una fecha de la respuesta no es yyyy-MM-dd.
        DataResult.Failure(DataError.MALFORMED_RESPONSE)
    } catch (e: IOException) {
        // Resto de errores de E/S: TLS, conexión cortada, tráfico http bloqueado…
        DataResult.Failure(DataError.COMMUNICATION)
    }
