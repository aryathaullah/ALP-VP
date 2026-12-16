package com.example.canibuy.service.notification

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.canibuy.repository.NotificationTransactionSync
import java.lang.ref.WeakReference

class CanIBuyNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        instanceRef = WeakReference(this)
        NotificationTransactionSync.start(this)
        NotificationGrabberStore.setListenerConnected(true)
        NotificationGrabberStore.recordActiveSnapshot(activeNotifications)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationGrabberStore.setListenerConnected(false)
        instanceRef = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn != null) {
            NotificationGrabberStore.recordNotification(sbn, "Posted")
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        if (sbn != null) {
            NotificationGrabberStore.recordNotification(sbn, "Removed")
        }
    }

    companion object {
        private var instanceRef: WeakReference<CanIBuyNotificationListener>? = null

        fun grabActiveNotificationsNow(): Boolean {
            val service = instanceRef?.get() ?: return false
            NotificationGrabberStore.recordActiveSnapshot(service.activeNotifications)
            return true
        }

        fun isNotificationAccessEnabled(context: Context): Boolean {
            val flat = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val component = ComponentName(context, CanIBuyNotificationListener::class.java)
            return flat.split(":").any {
                ComponentName.unflattenFromString(it) == component
            }
        }
    }
}
