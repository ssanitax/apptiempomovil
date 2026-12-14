package com.example.cielo.data

import com.example.cielo.data.remote.redactSensitiveQuery
import org.junit.Assert.assertEquals
import org.junit.Test

class LogRedactionTest {
    @Test fun `tapa coordenadas y ciudad pero deja el resto`() {
        val line = "--> GET https://api.open-meteo.com/v1/forecast?latitude=40.4168&longitude=-3.7038&forecast_days=4"
        assertEquals(
            "--> GET https://api.open-meteo.com/v1/forecast?latitude=***&longitude=***&forecast_days=4",
            redactSensitiveQuery(line),
        )
        assertEquals("GET /v1/search?name=***&count=1", redactSensitiveQuery("GET /v1/search?name=Sevilla&count=1"))
    }
}
