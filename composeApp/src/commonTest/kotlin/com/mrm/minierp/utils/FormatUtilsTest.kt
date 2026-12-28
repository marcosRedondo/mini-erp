package com.mrm.minierp.utils

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FormatUtilsTest {

    @Test
    fun testFormatCurrency() {
        assertEquals("0,00 €", formatCurrency(0.0))
        assertEquals("19,99 €", formatCurrency(19.99))
        assertEquals("1.234,50 €", formatCurrency(1234.5))
        assertEquals("-45,10 €", formatCurrency(-45.10))
    }

    @Test
    fun testToDisplayString() {
        assertEquals("1", 1.0.toDisplayString())
        assertEquals("1.5", 1.5.toDisplayString())
        assertEquals("0", 0.0.toDisplayString())
    }

    @Test
    fun testToSpanishFormat() {
        assertEquals("05/03/2026", LocalDate(2026, 3, 5).toSpanishFormat())
        assertEquals("15/12/2026", LocalDate(2026, 12, 15).toSpanishFormat())
    }

    @Test
    fun testParseLocalDateOrNull() {
        assertEquals(LocalDate(2026, 12, 15), parseLocalDateOrNull("2026-12-15"))
        assertEquals(LocalDate(2026, 1, 5), parseLocalDateOrNull(" 2026-01-05 "))
        assertNull(parseLocalDateOrNull("15/12/2026"))
        assertNull(parseLocalDateOrNull("2026-13-01"))
        assertNull(parseLocalDateOrNull(""))
    }
}
