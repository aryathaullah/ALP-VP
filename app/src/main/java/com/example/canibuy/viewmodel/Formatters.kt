package com.example.canibuy.viewmodel

import com.example.canibuy.repository.CurrencyRate
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Formatting and parsing shared by the screens. Pure Kotlin, so it is unit tested on the JVM. */
object Formatters {

    /** 1250000 -> "Rp1.250.000", -5000 -> "-Rp5.000". */
    fun rupiah(amount: Long): String {
        val digits = kotlin.math.abs(amount).toString()
        val grouped = digits.reversed().chunked(3).joinToString(".").reversed()
        return (if (amount < 0) "-Rp" else "Rp") + grouped
    }

    private val currencySymbols = mapOf(
        "USD" to "$",
        "SGD" to "S$",
        "TWD" to "NT$",
        "CNY" to "¥",
        "AUD" to "A$"
    )

    fun currencySymbol(currency: CurrencyRate): String =
        if (currency.code == "IDR") "Rp" else currencySymbols[currency.code] ?: currency.code

    fun money(amount: Long, currency: CurrencyRate): String {
        if (currency.code == "IDR") return rupiah(amount)
        val value = String.format(Locale.US, "%,.2f", kotlin.math.abs(amount) * currency.rate)
        return (if (amount < 0) "-" else "") + currencySymbol(currency) + value
    }

    fun cleanAmountInput(text: String, currency: CurrencyRate): String {
        if (currency.code == "IDR") return text.filter { it.isDigit() }.take(12)
        val cleaned = text.replace(',', '.').filter { it.isDigit() || it == '.' }
        val whole = cleaned.substringBefore('.').take(12)
        if ('.' !in cleaned) return whole
        return whole + "." + cleaned.substringAfter('.').filter { it.isDigit() }.take(2)
    }

    fun amountInput(amount: Long, currency: CurrencyRate): String =
        if (currency.code == "IDR") amount.toString()
        else String.format(Locale.US, "%.2f", amount * currency.rate)

    fun inputToRupiah(text: String, currency: CurrencyRate, original: Long? = null): Long? {
        if (original != null && text == amountInput(original, currency)) return original
        val amount = if (currency.code == "IDR") digitsToAmount(text)
        else text.toDoubleOrNull()?.let { Math.round(it / currency.rate) }
        return amount?.takeIf { it <= Int.MAX_VALUE }
    }

    /** Keeps only the digits of what the user typed: "Rp 150.000" -> 150000. */
    fun digitsToAmount(text: String): Long? = text.filter { it.isDigit() }.take(15).toLongOrNull()

    private val displayDate = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)
    private val displayDateTime = DateTimeFormatter.ofPattern("dd MMM, HH:mm", Locale.ENGLISH)

    /** An ISO date-time from the backend shown as "05 Dec 2026" in the phone's time zone. */
    fun displayDate(iso: String, zone: ZoneId = ZoneId.systemDefault()): String =
        toLocalDate(iso, zone)?.format(displayDate) ?: iso

    fun displayDate(date: LocalDate): String = date.format(displayDate)

    /** An ISO date-time from the backend shown as "05 Dec, 13:45". */
    fun displayDateTime(iso: String, zone: ZoneId = ZoneId.systemDefault()): String =
        runCatching { Instant.parse(iso).atZone(zone).format(displayDateTime) }
            .recoverCatching { OffsetDateTime.parse(iso).atZoneSameInstant(zone).format(displayDateTime) }
            .getOrDefault(iso)

    fun toLocalDate(iso: String, zone: ZoneId = ZoneId.systemDefault()): LocalDate? =
        runCatching { Instant.parse(iso).atZone(zone).toLocalDate() }
            .recoverCatching { OffsetDateTime.parse(iso).atZoneSameInstant(zone).toLocalDate() }
            .recoverCatching { LocalDate.parse(iso) }
            .getOrNull()

    private val monthNames = mapOf(
        "jan" to 1, "january" to 1, "januari" to 1,
        "feb" to 2, "february" to 2, "februari" to 2,
        "mar" to 3, "march" to 3, "maret" to 3,
        "apr" to 4, "april" to 4,
        "may" to 5, "mei" to 5,
        "jun" to 6, "june" to 6, "juni" to 6,
        "jul" to 7, "july" to 7, "juli" to 7,
        "aug" to 8, "august" to 8, "agu" to 8, "agt" to 8, "agustus" to 8,
        "sep" to 9, "sept" to 9, "september" to 9,
        "oct" to 10, "october" to 10, "okt" to 10, "oktober" to 10,
        "nov" to 11, "november" to 11, "nopember" to 11,
        "dec" to 12, "december" to 12, "des" to 12, "desember" to 12
    )

    /**
     * Reads a date the user typed: "20 Dec 2026", "20 Desember 2026", "20/12/2026", "20-12-2026"
     * or "2026-12-20". A day and month without a year ("20 Dec") means the next such date.
     */
    fun parseDateInput(text: String, today: LocalDate = LocalDate.now()): LocalDate? {
        val s = text.trim().lowercase(Locale.ROOT)
        if (s.isEmpty()) return null
        Regex("""^(\d{4})-(\d{1,2})-(\d{1,2})$""").find(s)?.let { m ->
            return date(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt())
        }
        Regex("""^(\d{1,2})[/.-](\d{1,2})[/.-](\d{2}|\d{4})$""").find(s)?.let { m ->
            val year = m.groupValues[3].toInt().let { if (it < 100) it + 2000 else it }
            return date(year, m.groupValues[2].toInt(), m.groupValues[1].toInt())
        }
        Regex("""^(\d{1,2})\s+([a-z]+)\.?,?(?:\s+(\d{4}))?$""").find(s)?.let { m ->
            val month = monthNames[m.groupValues[2]] ?: return null
            val day = m.groupValues[1].toInt()
            val year = m.groupValues[3].toIntOrNull()
            if (year != null) return date(year, month, day)
            val thisYear = date(today.year, month, day) ?: return null
            return if (thisYear.isBefore(today)) date(today.year + 1, month, day) else thisYear
        }
        return null
    }

    private fun date(year: Int, month: Int, day: Int): LocalDate? =
        runCatching { LocalDate.of(year, month, day) }.getOrNull()

    /** "Every 20th" for day 20, "Every 1st" for day 1. */
    fun allowanceCycle(day: Int): String {
        val suffix = when {
            day % 100 in 11..13 -> "th"
            day % 10 == 1 -> "st"
            day % 10 == 2 -> "nd"
            day % 10 == 3 -> "rd"
            else -> "th"
        }
        return "Every $day$suffix"
    }

    /** Reads the allowance day from "Every 20th", "20" or "tanggal 20". */
    fun parseAllowanceDay(text: String): Int? =
        Regex("""\d{1,2}""").find(text)?.value?.toInt()?.takeIf { it in 1..31 }
}
