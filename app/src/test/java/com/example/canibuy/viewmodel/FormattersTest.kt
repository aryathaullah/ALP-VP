package com.example.canibuy.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import com.example.canibuy.repository.CurrencyRate
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class FormattersTest {
    private val today = LocalDate.of(2026, 12, 14)
    private val jakarta = ZoneId.of("Asia/Jakarta")

    @Test
    fun formatsRupiah() {
        assertEquals("Rp1.250.000", Formatters.rupiah(1_250_000))
        assertEquals("Rp0", Formatters.rupiah(0))
        assertEquals("-Rp5.000", Formatters.rupiah(-5_000))
    }

    @Test
    fun parsesTypedDates() {
        val expected = LocalDate.of(2026, 12, 20)
        assertEquals(expected, Formatters.parseDateInput("20 Dec 2026", today))
        assertEquals(expected, Formatters.parseDateInput("20 Desember 2026", today))
        assertEquals(expected, Formatters.parseDateInput("20/12/2026", today))
        assertEquals(expected, Formatters.parseDateInput("20-12-26", today))
        assertEquals(expected, Formatters.parseDateInput("2026-12-20", today))
        assertEquals(expected, Formatters.parseDateInput("20 dec", today))
        assertEquals(LocalDate.of(2027, 1, 5), Formatters.parseDateInput("5 Jan", today))
    }

    @Test
    fun rejectsBadDates() {
        assertNull(Formatters.parseDateInput("", today))
        assertNull(Formatters.parseDateInput("31/02/2026", today))
        assertNull(Formatters.parseDateInput("next friday", today))
    }

    @Test
    fun showsBackendDates() {
        // Midnight in Jakarta is 17:00 UTC the day before.
        assertEquals("20 Dec 2026", Formatters.displayDate("2026-12-19T17:00:00.000Z", jakarta))
        assertEquals("07 Dec, 13:45", Formatters.displayDateTime("2026-12-07T06:45:00.000Z", jakarta))
    }

    @Test
    fun allowanceDay() {
        assertEquals("Every 1st", Formatters.allowanceCycle(1))
        assertEquals("Every 22nd", Formatters.allowanceCycle(22))
        assertEquals("Every 11th", Formatters.allowanceCycle(11))
        assertEquals(20, Formatters.parseAllowanceDay("Every 20th"))
        assertNull(Formatters.parseAllowanceDay("Weekly"))
        assertNull(Formatters.parseAllowanceDay("45"))
    }

    @Test
    fun moneyConvertsFromRupiah() {
        assertEquals("Rp1.250.000", Formatters.money(1_250_000, CurrencyRate()))
        assertEquals("$67.86", Formatters.money(1_250_000, CurrencyRate("USD", 0.000054291)))
        assertEquals("NT$2,246.63", Formatters.money(1_250_000, CurrencyRate("TWD", 0.0017973)))
        assertEquals("-A$4.20", Formatters.money(-50_000, CurrencyRate("AUD", 0.000083978)))
    }

    @Test
    fun amountInputConvertsBackToRupiah() {
        val usd = CurrencyRate("USD", 0.0000543)
        assertEquals("12.5", Formatters.cleanAmountInput("$12,5", usd))
        assertEquals("1.99", Formatters.cleanAmountInput("1.999", usd))
        assertEquals("150000", Formatters.cleanAmountInput("Rp150.000", CurrencyRate()))
        assertEquals(92081L, Formatters.inputToRupiah("5", usd))
        assertEquals(150000L, Formatters.inputToRupiah("150000", CurrencyRate()))
        assertEquals("8.25", Formatters.amountInput(152_000, usd))
        assertEquals(152_000L, Formatters.inputToRupiah("8.25", usd, original = 152_000))
        assertEquals(151934L, Formatters.inputToRupiah("8.25", usd))
        assertNull(Formatters.inputToRupiah("200000", usd))
        assertNull(Formatters.inputToRupiah("3000000000", CurrencyRate()))
    }
}
