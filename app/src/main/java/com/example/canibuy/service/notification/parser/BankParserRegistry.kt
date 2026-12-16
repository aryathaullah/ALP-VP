package com.example.canibuy.service.notification.parser

import com.example.canibuy.service.notification.parser.bca.BcaNotificationParser

/**
 * The list of supported banks and e-wallets. A notification is parsed only by the parser that
 * claims its package name, so a chat message that mentions "BCA" and an amount is never
 * mistaken for a bank transaction.
 */
object BankParserRegistry {

    /** Add new banks and e-wallets here. */
    val parsers: List<BankNotificationParser> = listOf(
        BcaNotificationParser
    )

    init {
        val ids = parsers.map { it.id }
        require(ids.size == ids.toSet().size) { "Two parsers share an id: $ids" }
        require(ids.all { Regex("^[A-Za-z0-9_-]{1,30}$").matches(it) }) { "Parser ids must be 1-30 letters, digits, - or _: $ids" }
        val packages = parsers.flatMap { it.packageNames }
        require(packages.size == packages.toSet().size) { "Two parsers claim the same package: $packages" }
    }

    fun parserFor(packageName: String): BankNotificationParser? =
        parsers.firstOrNull { packageName in it.packageNames }

    fun isSupported(packageName: String): Boolean = parserFor(packageName) != null

    /** Null when no parser handles the app, or the notification isn't a transaction. */
    fun parse(notification: BankNotification): ParsedBankTransaction? =
        parserFor(notification.packageName)?.parse(notification)
}
