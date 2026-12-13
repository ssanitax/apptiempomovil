package com.example.cielo.data

import com.example.cielo.data.remote.safeApiCall
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Comprueba que cada excepción acaba en su tipo de error. */
class SafeApiCallTest {

    private fun errorOf(e: Throwable): DataError {
        val result = runBlocking { safeApiCall<Unit> { throw e } }
        return (result as DataResult.Failure).error
    }

    @Test fun `modo avion es sin conexion`() =
        assertEquals(DataError.NO_CONNECTION, errorOf(UnknownHostException("api.open-meteo.com")))

    @Test fun `timeout se distingue de sin conexion`() =
        assertEquals(DataError.TIMEOUT, errorOf(SocketTimeoutException()))

    @Test fun `codigo 503 es error del servidor`() {
        val response = Response.error<Unit>(503, "".toResponseBody(null))
        assertEquals(DataError.SERVER, errorOf(HttpException(response)))
    }

    @Test fun `json roto es respuesta mal formada`() =
        assertEquals(DataError.MALFORMED_RESPONSE, errorOf(SerializationException("campo que falta")))

    @Test fun `otro error de E-S es de comunicacion`() =
        assertEquals(DataError.COMMUNICATION, errorOf(IOException("CLEARTEXT communication not permitted")))

    @Test fun `si todo va bien devuelve los datos`() {
        val result = runBlocking { safeApiCall { 42 } }
        assertEquals(DataResult.Success(42), result)
    }
}
