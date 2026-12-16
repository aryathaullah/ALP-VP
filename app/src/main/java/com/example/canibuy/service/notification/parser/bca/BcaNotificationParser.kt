package com.example.canibuy.service.notification.parser.bca

import com.example.canibuy.service.notification.parser.BankNotification
import com.example.canibuy.service.notification.parser.BankNotificationParser
import com.example.canibuy.service.notification.parser.BankTransactionType
import com.example.canibuy.service.notification.parser.NotificationText
import com.example.canibuy.service.notification.parser.ParsedBankTransaction
import com.example.canibuy.service.notification.parser.TransactionDirection

/**
 * myBCA / BCA mobile notifications.
 *
 * Tries the exact formats first (real "Catatan Finansial" notifications captured from a phone,
 * then the templates published on bca.co.id) and falls back to [NotificationText.parseByKeywords].
 */
object BcaNotificationParser : BankNotificationParser {

    override val id = "bca"
    override val displayName = "BCA"

    /** myBCA (confirmed on a device, Dec 2026) and the older BCA mobile. */
    override val packageNames = setOf(
        "com.bca.mybca.omni.android",
        "com.bca"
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

    /**
     * Templates published on bca.co.id (not yet seen on a device):
     *   "Dana masuk sebesar Rp[Nominal] ke rekening [XXXX] dari [Nama Pengirim] pada [Tanggal & Jam]."
     *   "Transaksi [Jenis Transaksi] sebesar Rp[Nominal] ke [Nama Penerima/Merchant] berhasil."
     */
    private val incomingRegex = Regex(
        """(?i)dana\s+masuk\s+sebesar\s+(?:Rp\.?|IDR)\s*[\d.,]+\s+ke\s+rekening\s+([\w*\-]+)\s+dari\s+(.+?)\s+pada\s+"""
    )
    private val outgoingRegex = Regex(
        """(?i)transaksi\s+(.+?)\s+sebesar\s+(?:Rp\.?|IDR)\s*[\d.,]+\s+ke\s+(.+?)\s+berhasil"""
    )

    /** Convenience for tests and previews. */
    fun parse(packageName: String, title: String, text: String, subText: String = ""): ParsedBankTransaction? =
        parse(BankNotification(packageName, title, text, subText))

    override fun parse(notification: BankNotification): ParsedBankTransaction? {
        val full = notification.fullText
        if (NotificationText.looksLikeNonTransaction(full)) return null
        val amounts = NotificationText.findAmounts(full) ?: return null
        val (date, time) = NotificationText.extractDateTime(full)

        fun result(
            direction: TransactionDirection,
            type: BankTransactionType,
            counterparty: String?,
            label: String? = null,
            account: String? = null,
            category: String? = null
        ) = ParsedBankTransaction(
            amount = amounts.main,
            direction = direction,
            type = type,
            counterparty = counterparty,
            date = date,
            time = time,
            balanceAfter = amounts.balance,
            source = id,
            sourceName = displayName,
            transactionLabel = label,
            accountNumber = account,
            category = category,
            matchedKnownFormat = true
        )

        // 1. Real "Catatan Finansial" format (Pengeluaran / Pemasukan ... di kategori ...).
        catatanFinansialRegex.find(full)?.let { m ->
            val direction = if (m.groupValues[1].equals("pemasukan", ignoreCase = true)) {
                TransactionDirection.INCOME
            } else {
                TransactionDirection.EXPENSE
            }
            val category = m.groupValues[3].trim().trimEnd('.', '…', ' ').takeIf { it.isNotEmpty() }
            return result(
                direction = direction,
                type = categoryToType(category, direction),
                counterparty = m.groupValues[2].trim().trimEnd('.', '…').takeIf { it.isNotEmpty() },
                category = category
            )
        }

        // 2. Templates published on bca.co.id: exact type, counterparty and account.
        incomingRegex.find(full)?.let { m ->
            return result(
                direction = TransactionDirection.INCOME,
                type = BankTransactionType.TRANSFER_IN,
                counterparty = m.groupValues[2].trim().takeIf { it.isNotEmpty() },
                label = "Dana masuk",
                account = m.groupValues[1].trim()
            )
        }
        outgoingRegex.find(full)?.let { m ->
            val label = m.groupValues[1].trim()
            // Classify from the [Jenis Transaksi] text only, so merchant names can't skew it.
            val outgoingType = when (val labelType = NotificationText.detectType(label)) {
                BankTransactionType.UNKNOWN, BankTransactionType.TRANSFER_IN -> BankTransactionType.PURCHASE
                else -> labelType
            }
            return result(
                direction = TransactionDirection.EXPENSE,
                type = outgoingType,
                counterparty = m.groupValues[2].trim().takeIf { it.isNotEmpty() },
                label = label
            )
        }

        // 3. Other wordings: keyword heuristics.
        return NotificationText.parseByKeywords(notification, id, displayName)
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
}
