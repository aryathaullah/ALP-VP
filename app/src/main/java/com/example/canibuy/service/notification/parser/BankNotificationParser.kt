package com.example.canibuy.service.notification.parser

/** The parts of an Android notification a parser needs. */
data class BankNotification(
    val packageName: String,
    val title: String,
    val text: String,
    val subText: String = ""
) {
    /** Title, text and sub text joined by new lines, skipping blank parts. */
    val fullText: String
        get() = listOf(title, text, subText).filter { it.isNotBlank() }.joinToString("\n")
}

/**
 * One bank or e-wallet. To support a new one:
 *  1. Create a class or object implementing this interface (see [com.example.canibuy.service.notification.parser.bca.BcaNotificationParser]).
 *     [NotificationText] has the shared helpers: Rupiah amounts, dates, keyword based type,
 *     direction and counterparty detection, so a parser only needs its bank's exact formats.
 *  2. Add it to [BankParserRegistry.parsers].
 *  3. Add JVM tests with real notification texts (pull them from the phone with
 *     `adb shell dumpsys notification --noredact`).
 */
interface BankNotificationParser {
    /** Short stable id, saved as the transaction's source on the backend, e.g. "bca". Letters, digits, - and _. */
    val id: String

    /** Name shown in the app, e.g. "BCA". */
    val displayName: String

    /** Android package names of the bank's apps. Only notifications from these are parsed. */
    val packageNames: Set<String>

    /**
     * Turns the notification into a transaction, or returns null when it isn't one
     * (promos, OTPs, login alerts, no amount).
     */
    fun parse(notification: BankNotification): ParsedBankTransaction?
}
