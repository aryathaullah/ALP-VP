package com.example.canibuy.notification

import java.time.LocalDate
import java.time.LocalTime

enum class TransactionDirection { INCOME, EXPENSE, UNKNOWN }

enum class BankTransactionType(val label: String) {
    TRANSFER_IN("Transfer In"),
    TRANSFER_OUT("Transfer Out"),
    QRIS_PAYMENT("QRIS Payment"),
    BILL_PAYMENT("Bill Payment"),
    TOP_UP("Top Up"),
    PURCHASE("Purchase"),
    CASH_WITHDRAWAL("Cash Withdrawal"),
    UNKNOWN("Transaction")
}

/**
 * Result of parsing one bank notification.
 *
 * [amount] is in whole Rupiah (sen are rounded half-up), e.g. "Rp1.250.000,00" -> 1_250_000.
 * [date] / [time] are only filled when the notification text itself contains them;
 * callers should fall back to the notification's post time otherwise.
 */
data class ParsedBankTransaction(
    val amount: Long,
    val direction: TransactionDirection,
    val type: BankTransactionType,
    val counterparty: String?,
    val date: LocalDate?,
    val time: LocalTime?,
    val balanceAfter: Long?,
    val isFromBca: Boolean,
    /** Raw "[Jenis Transaksi]" text from the myBCA template, e.g. "QRIS" or "Transfer BI-FAST". */
    val transactionLabel: String? = null,
    /** Destination account from "ke rekening [XXXX]" in the myBCA incoming template. */
    val accountNumber: String? = null,
    /** myBCA "Catatan Finansial" category, e.g. "Belanja" or "Transfer Rekening". */
    val category: String? = null,
    /** True when the text matched one of the known myBCA formats exactly. */
    val matchedMyBcaTemplate: Boolean = false
) {
    val isIncome: Boolean get() = direction == TransactionDirection.INCOME
}

/**
 * Parses myBCA / BCA mobile style push notifications into a [ParsedBankTransaction].
 *
 * The parser is keyword based and tolerant of both Indonesian and English wording, so it also
 * gives sensible results for other e-wallet notifications that mention a Rupiah amount.
 * It is pure Kotlin (no Android types) so it can be unit tested on the JVM.
 */
object BcaNotificationParser {

    /** Known package names of BCA apps (myBCA and the older BCA mobile). */
    val BCA_PACKAGES = setOf(
        "com.bca.mybca.omni.android",
        "com.bca"
    )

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

    /**
     * Official myBCA templates (per bca.co.id):
     *   "Dana masuk sebesar Rp[Nominal] ke rekening [XXXX] dari [Nama Pengirim] pada [Tanggal & Jam]."
     *   "Transaksi [Jenis Transaksi] sebesar Rp[Nominal] ke [Nama Penerima/Merchant] berhasil."
     */
    private val myBcaIncomingRegex = Regex(
        """(?i)dana\s+masuk\s+sebesar\s+(?:Rp\.?|IDR)\s*[\d.,]+\s+ke\s+rekening\s+([\w*\-]+)\s+dari\s+(.+?)\s+pada\s+"""
    )
    private val myBcaOutgoingRegex = Regex(
        """(?i)transaksi\s+(.+?)\s+sebesar\s+(?:Rp\.?|IDR)\s*[\d.,]+\s+ke\s+(.+?)\s+berhasil"""
    )

    /**
     * Real myBCA "Catatan Finansial" notifications (captured from a device, Dec 2026):
     *   "Pengeluaran sebesar IDR 20,000.00 di kategori Belanja."
     *   "Pemasukan sebesar IDR 5,000.00 dari ***PAY INTE*****ON di kategori Transfer Rekening."
     * The "dari/ke [name]" part is optional; the collapsed text may be cut off ("Transf...").
     */
    private val catatanFinansialRegex = Regex(
        """(?im)\b(pengeluaran|pemasukan)\s+sebesar\s+(?:IDR|Rp\.?)\s*[\d.,]*\d(?:\s+(?:dari|ke|kepada)\s+(.+?))?(?:\s+di\s+kategori\s+([^\n]*?))?\s*$"""
    )

    private val stopWords = listOf(
        "berhasil", "telah", "sudah", "sukses", "pada", "tanggal", "tgl", "via", "dengan",
        "sebesar", "senilai", "succeeded", "successful", "success", "on", "using", "with",
        "melalui", "jam", "pukul", "saldo", "balance", "ref", "no.", "for"
    )

    fun isBcaSource(packageName: String, title: String, text: String): Boolean {
        if (packageName in BCA_PACKAGES || packageName.startsWith("com.bca.")) return true
        val combined = "$title $text".lowercase()
        return Regex("""\b(my)?bca\b""").containsMatchIn(combined) || "klikbca" in combined
    }

    /**
     * Returns null when no Rupiah amount can be found (e.g. promo or OTP notifications).
     */
    fun parse(
        packageName: String,
        title: String,
        text: String,
        subText: String = ""
    ): ParsedBankTransaction? {
        val full = listOf(title, text, subText).filter { it.isNotBlank() }.joinToString("\n")
        val lower = full.lowercase()

        if (looksLikeNonTransaction(lower)) return null

        val amounts = amountRegex.findAll(full).toList()
        if (amounts.isEmpty()) return null

        var mainAmount: Long? = null
        var balance: Long? = null
        for (match in amounts) {
            val value = parseRupiahNumber(match.groupValues[1]) ?: continue
            val before = full.substring(maxOf(0, match.range.first - 24), match.range.first).lowercase()
            when {
                balanceWords.any { it in before } -> if (balance == null) balance = value
                feeWords.any { it in before } -> Unit
                mainAmount == null -> mainAmount = value
            }
        }
        val amount = mainAmount ?: return null

        val (date, time) = extractDateTime(full)
        val isFromBca = isBcaSource(packageName, title, text)

        // 1. Real myBCA "Catatan Finansial" format (Pengeluaran / Pemasukan ... di kategori ...).
        catatanFinansialRegex.find(full)?.let { m ->
            val direction = if (m.groupValues[1].equals("pemasukan", ignoreCase = true)) {
                TransactionDirection.INCOME
            } else {
                TransactionDirection.EXPENSE
            }
            val category = m.groupValues[3].trim().trimEnd('.', '…', ' ').takeIf { it.isNotEmpty() }
            return ParsedBankTransaction(
                amount = amount,
                direction = direction,
                type = categoryToType(category, direction),
                counterparty = m.groupValues[2].trim().trimEnd('.', '…').takeIf { it.isNotEmpty() },
                date = date,
                time = time,
                balanceAfter = balance,
                isFromBca = isFromBca,
                category = category,
                matchedMyBcaTemplate = true
            )
        }

        // 2. Templates published on bca.co.id: these give exact type, counterparty and account.
        myBcaIncomingRegex.find(full)?.let { m ->
            return ParsedBankTransaction(
                amount = amount,
                direction = TransactionDirection.INCOME,
                type = BankTransactionType.TRANSFER_IN,
                counterparty = m.groupValues[2].trim().takeIf { it.isNotEmpty() },
                date = date,
                time = time,
                balanceAfter = balance,
                isFromBca = isFromBca,
                transactionLabel = "Dana masuk",
                accountNumber = m.groupValues[1].trim(),
                matchedMyBcaTemplate = true
            )
        }
        myBcaOutgoingRegex.find(full)?.let { m ->
            val label = m.groupValues[1].trim()
            // Classify from the [Jenis Transaksi] text only, so merchant names can't skew it.
            val labelType = detectType(label.lowercase(), label)
            val outgoingType = when (labelType) {
                BankTransactionType.UNKNOWN, BankTransactionType.TRANSFER_IN -> BankTransactionType.PURCHASE
                else -> labelType
            }
            return ParsedBankTransaction(
                amount = amount,
                direction = TransactionDirection.EXPENSE,
                type = outgoingType,
                counterparty = m.groupValues[2].trim().takeIf { it.isNotEmpty() },
                date = date,
                time = time,
                balanceAfter = balance,
                isFromBca = isFromBca,
                transactionLabel = label,
                matchedMyBcaTemplate = true
            )
        }

        // 2. Fallback: keyword heuristics for other wordings and other apps.
        val type = detectType(lower, full)
        val direction = detectDirection(type, lower, full)

        return ParsedBankTransaction(
            amount = amount,
            direction = direction,
            type = type,
            counterparty = extractCounterparty(full, direction),
            date = date,
            time = time,
            balanceAfter = balance,
            isFromBca = isFromBca
        )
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

    private fun looksLikeNonTransaction(lower: String): Boolean {
        val otp = listOf("otp", "kode verifikasi", "verification code", "jangan berikan")
        return otp.any { it in lower }
    }

    private fun detectType(lower: String, full: String): BankTransactionType {
        fun has(vararg words: String) = words.any { it in lower }
        val incoming = has(
            "dana masuk", "uang masuk", "transfer masuk", "menerima", "diterima dari", "terima dana",
            "received", "incoming"
        ) || Regex("""\b(CR|KR)\b""").containsMatchIn(full)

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

    /** Maps a myBCA "Catatan Finansial" category to a transaction type. */
    private fun categoryToType(category: String?, direction: TransactionDirection): BankTransactionType {
        val c = category?.lowercase().orEmpty()
        val isIncome = direction == TransactionDirection.INCOME
        return when {
            c.startsWith("transf") || "kirim" in c ->
                if (isIncome) BankTransactionType.TRANSFER_IN else BankTransactionType.TRANSFER_OUT
            "tarik tunai" in c || "penarikan" in c -> BankTransactionType.CASH_WITHDRAWAL
            "top up" in c || "topup" in c || "e-wallet" in c || "dompet" in c -> BankTransactionType.TOP_UP
            "qris" in c -> BankTransactionType.QRIS_PAYMENT
            listOf("tagihan", "utilitas", "listrik", "pulsa", "internet", "asuransi", "cicilan").any { it in c } ->
                BankTransactionType.BILL_PAYMENT
            isIncome -> BankTransactionType.UNKNOWN
            else -> BankTransactionType.PURCHASE
        }
    }

    private fun detectDirection(type: BankTransactionType, lower: String, full: String): TransactionDirection {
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
                Regex("""\bDB\b""").containsMatchIn(full) ||
                    listOf("keluar", "debit", "dipotong", "terdebet").any { it in lower } ->
                    TransactionDirection.EXPENSE
                else -> TransactionDirection.UNKNOWN
            }
        }
    }

    private fun extractCounterparty(full: String, direction: TransactionDirection): String? {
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

    private fun extractDateTime(full: String): Pair<LocalDate?, LocalTime?> {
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

    /** Formats whole Rupiah in Indonesian style, e.g. 1250000 -> "Rp1.250.000". */
    fun formatRupiah(amount: Long): String {
        val digits = kotlin.math.abs(amount).toString()
        val grouped = digits.reversed().chunked(3).joinToString(".").reversed()
        return (if (amount < 0) "-Rp" else "Rp") + grouped
    }
}
