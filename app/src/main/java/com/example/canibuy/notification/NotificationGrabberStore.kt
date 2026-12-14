package com.example.canibuy.notification

import android.app.Notification
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CapturedNotification(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val subText: String,
    val postTimeFormatted: String,
    val eventType: String,
    val parsed: ParsedBankTransaction? = null,
    /** Raw post time in epoch millis, used to build a unique id for syncing. */
    val postTime: Long = 0L
)

object NotificationGrabberStore {
    private val _captured = MutableStateFlow<List<CapturedNotification>>(emptyList())
    val captured: StateFlow<List<CapturedNotification>> = _captured.asStateFlow()

    private val _isListenerConnected = MutableStateFlow(false)
    val isListenerConnected: StateFlow<Boolean> = _isListenerConnected.asStateFlow()

    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    fun setListenerConnected(connected: Boolean) {
        _isListenerConnected.value = connected
    }

    fun recordNotification(sbn: StatusBarNotification, eventType: String) {
        val item = sbn.toCapturedNotification(eventType)
        val updated = listOf(item) + _captured.value.filterNot {
            it.key == item.key && it.eventType == eventType && eventType == "Active"
        }
        _captured.value = updated.take(50)
    }

    fun recordActiveSnapshot(notifications: Array<StatusBarNotification>?) {
        if (notifications == null) return
        val activeItems = notifications.map { it.toCapturedNotification("Active") }
        val existingNonActive = _captured.value.filterNot { it.eventType == "Active" }
        _captured.value = (activeItems + existingNonActive).take(50)
    }

    fun clear() {
        _captured.value = emptyList()
    }

    private fun StatusBarNotification.toCapturedNotification(eventType: String): CapturedNotification {
        val extras = notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        val normalText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty()

        val resolvedText = (bigText ?: normalText).orEmpty()
        val parsed = BcaNotificationParser.parse(packageName, title, resolvedText, subText)

        return CapturedNotification(
            key = key,
            packageName = packageName,
            title = title.ifBlank { "(no title)" },
            text = resolvedText.ifBlank { "(no body text)" },
            subText = subText,
            postTimeFormatted = timeFormatter.format(Date(postTime)),
            eventType = eventType,
            parsed = parsed,
            postTime = postTime
        )
    }
}
