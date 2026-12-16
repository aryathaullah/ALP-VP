package com.example.canibuy.service.notification.parser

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
 * Result of parsing one bank or e-wallet notification. Every parser returns this same shape,
 * so the rest of the app (sync, Home, the grabber screen) never needs to know which bank it was.
 *
 * [amount] is in whole Rupiah (sen are rounded half-up), e.g. "Rp1.250.000,00" -> 1_250_000.
 * [date] / [time] are only filled when the notification text itself contains them;
 * callers fall back to the notification's post time otherwise.
 */
data class ParsedBankTransaction(
    val amount: Long,
    val direction: TransactionDirection,
    val type: BankTransactionType,
    val counterparty: String?,
    val date: LocalDate?,
    val time: LocalTime?,
    val balanceAfter: Long?,
    /** Id of the parser that read it, e.g. "bca". Saved as the transaction's source. */
    val source: String,
    /** Name shown in the UI, e.g. "BCA". */
    val sourceName: String,
    /** Raw transaction kind from the bank's text, e.g. "QRIS" or "Transfer BI-FAST". */
    val transactionLabel: String? = null,
    /** Destination account, e.g. from "ke rekening [XXXX]". */
    val accountNumber: String? = null,
    /** The bank's own category, e.g. myBCA's "Belanja" or "Transfer Rekening". */
    val category: String? = null,
    /** True when the text matched one of the bank's known formats exactly (not keyword guessing). */
    val matchedKnownFormat: Boolean = false
) {
    val isIncome: Boolean get() = direction == TransactionDirection.INCOME
}
