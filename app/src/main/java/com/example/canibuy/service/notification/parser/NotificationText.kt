package com.example.canibuy.service.notification.parser

import java.time.LocalDate
import java.time.LocalTime

/**
 * Helpers shared by every bank parser: Rupiah amounts, dates and times, and keyword based
 * guesses for type, direction and counterparty that work for most Indonesian and English
 * wordings. Pure Kotlin (no Android types), so it is unit tested on the JVM.
 */
object NotificationText {

    /** The main amount and the balance after the transaction, if the text mentions one. */
    data class Amounts(val main: Long, val balance: Long?)

    // "Rp1.250.000,00", "Rp 150.000", "IDR 1,250,000.00", "Rp. 50.000", "Rp50000"
    private val amountRegex = Regex(
        """(?i)(?:\bRp\.?|\bIDR)\s*(\d{1,3}(?:[.,]\d{3})+(?:[.,]\d{1,2})?(?!\d)|\d+(?:[.,]\d{1,2})?(?!\d))"""
    )

    private val balanceWords = listOf("saldo", "balance", "sisa", "tersisa", "left")
    private val feeWords = listOf("biaya", "fee", "admin")

    private val monthNames = mapOf(
        "jan" to 1, "januari" to 1, "january" to 1,
        "feb" to 2, "februari" to 2, "february" to 2,
        "mar" to 3, "maret" to 3, "march" to 3,
        "apr" to 4, "april" to 4,
        "mei" to 5, "may" to 5,
        "jun" to 6, "juni" to 6, "june" to 6,
        "jul" to 7, "juli" to 7, "july" to 7,
        "agu" to 8, "agt" to 8, "agus" to 8, "agustus" to 8, "aug" to 8, "august" to 8,
        "sep" to 9, "sept" to 9, "september" to 9,
        "okt" to 10, "oct" to 10, "oktober" to 10, "october" to 10,
        "nov" to 11, "nopember" to 11, "november" to 11,
        "des" to 12, "dec" to 12, "desember" to 12, "december" to 12
    )

    private val numericDateRegex = Regex("""\b(\d{1,2})[/-](\d{1,2})[/-](\d{4}|\d{2})\b""")
    private val isoDateRegex = Regex("""\b(\d{4})-(\d{2})-(\d{2})\b""")
    private val textDateRegex = Regex("""(?i)\b(\d{1,2})\s+([a-z]{3,9})\.?\s+(\d{4})\b""")
    private val colonTimeRegex = Regex("""\b([01]?\d|2[0-3]):([0-5]\d)(?::([0-5]\d))?\b""")
    private val dottedTimeWithZoneRegex = Regex("""(?i)\b([01]?\d|2[0-3])\.([0-5]\d)(?:\.([0-5]\d))?\s*(?:WIB|WITA|WIT)\b""")

    private val stopWords = listOf(
        "berhasil", "telah", "sudah", "sukses", "pada", "tanggal", "tgl", "via", "dengan",
        "sebesar", "senilai", "succeeded", "successful", "success", "on", "using", "with",
        "melalui", "jam", "pukul", "saldo", "balance", "ref", "no.", "for"
    )

    /** OTP and verification messages mention amounts too, but are never transactions. */
    fun looksLikeNonTransaction(text: String): Boolean {
        val lower = text.lowercase()
        return listOf("otp", "kode verifikasi", "verification code", "jangan berikan").any { it in lower }
    }

    /**
     * Finds the transaction amount and the balance. An amount right after "saldo"/"balance"
     * is the balance, and one after "biaya"/"fee" is skipped. Null when there is no amount.
     */
    fun findAmounts(full: String): Amounts? {
        var main: Long? = null
        var balance: Long? = null
        for (match in amountRegex.findAll(full)) {
            val value = parseRupiahNumber(match.groupValues[1]) ?: continue
            val before = full.substring(maxOf(0, match.range.first - 24), match.range.first).lowercase()
            when {
                balanceWords.any { it in before } -> if (balance == null) balance = value
                feeWords.any { it in before } -> Unit
                main == null -> main = value
            }
        }
        return main?.let { Amounts(it, balance) }
    }

    /**
     * Converts the numeric part of a Rupiah string to whole Rupiah.
     * Handles Indonesian ("1.250.000,00"), English ("1,250,000.00") and plain ("1250000") styles.
     */
    fun parseRupiahNumber(raw: String): Long? {
        val s = raw.trim().trimEnd('.', ',')
        if (s.isEmpty() || !s.first().isDigit()) return null

        val lastDot = s.lastIndexOf('.')
        val lastComma = s.lastIndexOf(',')
        val decimalSep: Char? = when {
            lastDot >= 0 && lastComma >= 0 -> if (lastDot > lastComma) '.' else ','
            lastDot >= 0 -> decimalOrNull(s, '.')
            lastComma >= 0 -> decimalOrNull(s, ',')
            else -> null
        }

        val integerPart: String
        val fractionPart: String
        if (decimalSep != null) {
            val idx = s.lastIndexOf(decimalSep)
            integerPart = s.substring(0, idx)
            fractionPart = s.substring(idx + 1)
        } else {
            integerPart = s
            fractionPart = ""
        }

        val digits = integerPart.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        var whole = digits.toLongOrNull() ?: return null
        val fraction = fractionPart.filter { it.isDigit() }.padEnd(2, '0').take(2).toIntOrNull() ?: 0
        if (fraction >= 50) whole += 1
        return whole
    }

    /** A lone separator is a decimal mark only when it appears once and has 1-2 digits after it. */
    private fun decimalOrNull(s: String, sep: Char): Char? {
        if (s.count { it == sep } != 1) return null
        val after = s.length - s.lastIndexOf(sep) - 1
        return if (after in 1..2) sep else null
    }

    fun detectType(text: String): BankTransactionType {
        val lower = text.lowercase()
        fun has(vararg words: String) = words.any { it in lower }
        val incoming = has(
            "dana masuk", "uang masuk", "transfer masuk", "menerima", "diterima dari", "terima dana",
            "received", "incoming"
        ) || Regex("""\b(CR|KR)\b""").containsMatchIn(text)

        return when {
            has("tarik tunai", "penarikan tunai", "cardless", "cash withdrawal", "atm withdrawal") ->
                BankTransactionType.CASH_WITHDRAWAL
            has("top up", "top-up", "topup", "isi ulang", "isi saldo") -> BankTransactionType.TOP_UP
            incoming -> BankTransactionType.TRANSFER_IN
            has("qris") -> BankTransactionType.QRIS_PAYMENT
            has(
                "tagihan", "virtual account", "bayar tagihan", "pln", "bpjs", "listrik", "pdam",
                "indihome", "pulsa", "paket data", "bill payment", "token listrik"
            ) -> BankTransactionType.BILL_PAYMENT
            has("transfer", "m-transfer", "bi-fast", "bifast", "kirim uang", "dana keluar", "uang keluar") ->
                BankTransactionType.TRANSFER_OUT
            has(
                "pembelian", "belanja", "kartu debit", "debit card", "pembayaran", "payment", "paid",
                "bayar", "checkout", "purchase"
            ) -> BankTransactionType.PURCHASE
            else -> BankTransactionType.UNKNOWN
        }
    }

    fun detectDirection(type: BankTransactionType, text: String): TransactionDirection {
        val lower = text.lowercase()
        return when (type) {
            BankTransactionType.TRANSFER_IN -> TransactionDirection.INCOME
            BankTransactionType.TRANSFER_OUT,
            BankTransactionType.QRIS_PAYMENT,
            BankTransactionType.BILL_PAYMENT,
            BankTransactionType.TOP_UP,
            BankTransactionType.PURCHASE,
            BankTransactionType.CASH_WITHDRAWAL -> TransactionDirection.EXPENSE
            BankTransactionType.UNKNOWN -> when {
                listOf("refund", "pengembalian dana", "cashback", "masuk").any { it in lower } ->
                    TransactionDirection.INCOME
                Regex("""\bDB\b""").containsMatchIn(text) ||
                    listOf("keluar", "debit", "dipotong", "terdebet").any { it in lower } ->
                    TransactionDirection.EXPENSE
                else -> TransactionDirection.UNKNOWN
            }
        }
    }

    fun extractCounterparty(full: String, direction: TransactionDirection): String? {
        // 1. Labeled fields, e.g. "Penerima: JOHN DOE" or "Merchant : Kopi Kenangan"
        val labels = when (direction) {
            TransactionDirection.INCOME -> listOf("pengirim", "dari", "sender", "from", "nama")
            else -> listOf("penerima", "merchant", "tujuan", "recipient", "kepada", "nama merchant", "nama")
        }
        for (label in labels) {
            val m = Regex("""(?im)\b$label\s*:\s*([^\n]+)""").find(full)
            if (m != null) cleanName(m.groupValues[1])?.let { return it }
        }

        // 2. "a.n. JOHN DOE" (atas nama = account holder name)
        Regex("""(?i)\ba\.\s?n\.?\s+([^\n,;]+)""").find(full)?.let { m ->
            cleanName(m.groupValues[1])?.let { return it }
        }

        // 3. Prepositions, e.g. "dari BUDI SANTOSO", "ke Kos Ibu Sari", "di Kopi Kenangan", "at Indomaret"
        val preps = when (direction) {
            TransactionDirection.INCOME -> listOf("dari", "from")
            else -> listOf("kepada", "ke", "to", "di", "at", "merchant")
        }
        for (prep in preps) {
            val m = Regex("""(?i)\b$prep\s+([^\n.,;!()]+)""").findAll(full)
                .firstOrNull { !it.groupValues[1].trim().startsWith("rp", ignoreCase = true) }
            if (m != null) cleanName(m.groupValues[1])?.let { return it }
        }
        return null
    }

    private fun cleanName(raw: String): String? {
        var words = raw.trim().split(Regex("""\s+""")).filter { it.isNotEmpty() }
        // Cut at the first stop word ("berhasil", "pada", "via", ...)
        val stopIdx = words.indexOfFirst { w -> w.lowercase().trimEnd('.', ',', ':') in stopWords }
        if (stopIdx >= 0) words = words.take(stopIdx)
        // Drop leading account numbers / masked numbers such as "1234567890" or "****1234"
        words = words.dropWhile { w -> w.all { it.isDigit() || it == '*' || it == 'x' || it == '-' } }
        // Drop a trailing "Rp..." amount fragment if any
        val rpIdx = words.indexOfFirst { it.startsWith("Rp", ignoreCase = true) }
        if (rpIdx >= 0) words = words.take(rpIdx)
        val name = words.joinToString(" ").trim().trimEnd('.', ',', ':', '-')
        return name.takeIf { it.length >= 2 && it.any { c -> c.isLetter() } }
    }

    fun extractDateTime(full: String): Pair<LocalDate?, LocalTime?> {
        val date = extractDate(full)
        val timeMatch = colonTimeRegex.find(full) ?: dottedTimeWithZoneRegex.find(full)
        val time = timeMatch?.let {
            runCatching {
                LocalTime.of(
                    it.groupValues[1].toInt(),
                    it.groupValues[2].toInt(),
                    it.groupValues[3].ifEmpty { "0" }.toInt()
                )
            }.getOrNull()
        }
        return date to time
    }

    private fun extractDate(full: String): LocalDate? {
        isoDateRegex.find(full)?.let { m ->
            runCatching {
                return LocalDate.of(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt())
            }
        }
        numericDateRegex.find(full)?.let { m ->
            val day = m.groupValues[1].toInt()
            val month = m.groupValues[2].toInt()
            var year = m.groupValues[3].toInt()
            if (year < 100) year += 2000
            runCatching { return LocalDate.of(year, month, day) }
        }
        textDateRegex.findAll(full).forEach { m ->
            val month = monthNames[m.groupValues[2].lowercase()] ?: return@forEach
            runCatching { return LocalDate.of(m.groupValues[3].toInt(), month, m.groupValues[1].toInt()) }
        }
        return null
    }

    /**
     * Keyword based parse for wordings no parser knows exactly. A new parser can call this as its
     * fallback, after trying its bank's exact formats.
     */
    fun parseByKeywords(
        notification: BankNotification,
        source: String,
        sourceName: String
    ): ParsedBankTransaction? {
        val full = notification.fullText
        if (looksLikeNonTransaction(full)) return null
        val amounts = findAmounts(full) ?: return null
        val (date, time) = extractDateTime(full)
        val type = detectType(full)
        val direction = detectDirection(type, full)
        return ParsedBankTransaction(
            amount = amounts.main,
            direction = direction,
            type = type,
            counterparty = extractCounterparty(full, direction),
            date = date,
            time = time,
            balanceAfter = amounts.balance,
            source = source,
            sourceName = sourceName
        )
    }
}
