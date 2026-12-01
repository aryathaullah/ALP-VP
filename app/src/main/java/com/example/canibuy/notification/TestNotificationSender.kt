package com.example.canibuy.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.canibuy.R

object TestNotificationSender {
    private const val CHANNEL_ID = "canibuy_grabber_demo"
    private const val CHANNEL_NAME = "Notification Grabber Demo"

    private data class SampleAlert(
        val title: String,
        val body: String,
        val subText: String
    )

    private val samples = listOf(
        SampleAlert(
            title = "GoPay · Payment Successful",
            body = "You paid Rp28.000 at Kopi Kenangan via QRIS.",
            subText = "E-Wallet"
        ),
        SampleAlert(
            title = "BCA Mobile · m-Transfer",
            body = "Transfer Rp150.000 to Kos Ibu Sari succeeded.",
            subText = "Bank"
        ),
        SampleAlert(
            title = "ShopeePay · Checkout",
            body = "Order #SP-9021 paid Rp89.500. Balance left: Rp410.500.",
            subText = "Shopping"
        ),
        SampleAlert(
            title = "GrabFood · Receipt",
            body = "Paid Rp42.000 for Ayam Geprek + delivery.",
            subText = "Food & Drink"
        )
    )

    private var nextIndex = 0
    private var nextNotificationId = 1001

    fun canPostNotifications(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun sendSampleNotification(context: Context): Boolean {
        if (!canPostNotifications(context)) return false

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Sample notifications for testing the CanIBuy notification grabber."
        }
        manager.createNotificationChannel(channel)

        val sample = samples[nextIndex % samples.size]
        nextIndex++

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(sample.title)
            .setContentText(sample.body)
            .setSubText(sample.subText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(sample.body))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(nextNotificationId++, notification)
        return true
    }
}
