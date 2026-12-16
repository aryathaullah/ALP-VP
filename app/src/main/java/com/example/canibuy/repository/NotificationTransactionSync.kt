package com.example.canibuy.repository

import android.content.Context
import android.util.Log
import com.example.canibuy.model.NewTransactionDto
import com.example.canibuy.service.notification.CapturedNotification
import com.example.canibuy.service.notification.NotificationGrabberStore
import com.example.canibuy.service.notification.parser.ParsedBankTransaction
import com.example.canibuy.service.notification.parser.TransactionDirection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Sends every parsed bank notification to the backend as a transaction, once.
 *
 * It watches [NotificationGrabberStore.captured], so it sees notifications from the listener
 * service and from "Grab Active". Only notifications a registered bank parser understood are
 * sent (see BankParserRegistry). A notification is identified by its key and post time:
 *  - here, in SharedPreferences, so "Posted", "Active" and "Removed" events of the same
 *    notification don't each make a request, and
 *  - on the backend, as the transaction's externalId, so even after reinstalling the app the
 *    same notification is never saved twice.
 * Failed sends are retried the next time the list changes or [retryPending] is called.
 */
object NotificationTransactionSync {
    private const val TAG = "NotificationSync"
    private const val PREFS = "notification_sync"
    private const val KEY_SENT = "sent_ids"
    private const val MAX_REMEMBERED = 500

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()
    private var started = false
    private lateinit var appContext: Context

    /** Safe to call many times, from the Activity and from the listener service. */
    @Synchronized
    fun start(context: Context) {
        if (started) return
        started = true
        appContext = context.applicationContext
        scope.launch {
            NotificationGrabberStore.captured.collect { syncAll(it) }
        }
    }

    fun retryPending() {
        if (!started) return
        scope.launch { syncAll(NotificationGrabberStore.captured.value) }
    }

    private suspend fun syncAll(items: List<CapturedNotification>) = mutex.withLock {
        val prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val sent = LinkedHashSet(prefs.getString(KEY_SENT, "").orEmpty().split('\n').filter { it.isNotEmpty() })
        var changed = false

        // Oldest first, so the backend receives them in the order they happened.
        for (item in items.asReversed()) {
            val id = syncId(item)
            if (id in sent) continue
            val transaction = toNewTransaction(item.parsed ?: continue, item.postTime, externalId = id) ?: continue
            try {
                TransactionRepository.create(transaction)
                sent += id
                changed = true
            } catch (e: Exception) {
                Log.w(TAG, "Could not send notification transaction, will retry later", e)
                break
            }
        }

        if (changed) {
            val trimmed = sent.toList().takeLast(MAX_REMEMBERED)
            prefs.edit().putString(KEY_SENT, trimmed.joinToString("\n")).apply()
        }
    }

    fun syncId(item: CapturedNotification): String = "${item.key}@${item.postTime}"

    /**
     * Turns a parsed notification into a backend transaction, or null when it shouldn't be saved
     * (no amount, or the parser couldn't tell income from expense).
     */
    fun toNewTransaction(
        parsed: ParsedBankTransaction,
        postTimeMillis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
        externalId: String? = null
    ): NewTransactionDto? {
        if (parsed.amount <= 0) return null
        val type = when (parsed.direction) {
            TransactionDirection.INCOME -> "INCOME"
            TransactionDirection.EXPENSE -> "EXPENSE"
            TransactionDirection.UNKNOWN -> return null
        }

        val posted = Instant.ofEpochMilli(postTimeMillis).atZone(zone)
        val local = when {
            parsed.date != null && parsed.time != null -> LocalDateTime.of(parsed.date, parsed.time)
            parsed.date != null -> LocalDateTime.of(parsed.date, posted.toLocalTime())
            else -> posted.toLocalDateTime()
        }
        val date = local.atZone(zone).truncatedTo(ChronoUnit.SECONDS)
            .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

        // "Kopi Kenangan", else the bank's own label or category ("Belanja"), else the type ("Purchase").
        val description = (parsed.counterparty ?: parsed.transactionLabel ?: parsed.category ?: parsed.type.label).take(200)
        val category = (parsed.category ?: parsed.type.label).take(60)
        return NewTransactionDto(
            type = type,
            amount = parsed.amount,
            description = description,
            category = category,
            date = date,
            source = parsed.source,
            externalId = externalId?.take(200)
        )
    }
}
