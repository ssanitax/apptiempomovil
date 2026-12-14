package com.example.cielo.domain

import com.example.cielo.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CityQueryTest {
    @Test fun `vacio o solo espacios`() {
        assertEquals(R.string.search_error_empty, CityQuery.validate(""))
        assertEquals(R.string.search_error_empty, CityQuery.validate("   "))
    }

    @Test fun `demasiado corto`() = assertEquals(R.string.search_error_too_short, CityQuery.validate("a"))

    @Test fun `demasiado largo`() =
        assertEquals(R.string.search_error_too_long, CityQuery.validate("a".repeat(CityQuery.MAX_LENGTH + 1)))

    @Test fun `caracteres raros`() =
        assertEquals(R.string.search_error_invalid_chars, CityQuery.validate("Madrid&count=100"))

    @Test fun `nombres reales validos`() {
        listOf("Madrid", " A Coruña ", "L'Hospitalet", "Castellón de la Plana", "Zürich", "St. Moritz")
            .forEach { assertNull(it, CityQuery.validate(it)) }
    }
}
