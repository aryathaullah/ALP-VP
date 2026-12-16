package com.example.canibuy.service.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TestNotificationSender {
    private const val CHANNEL_ID = "canibuy_grabber_demo"
    private const val CHANNEL_NAME = "Notification Grabber Demo"

    /**
     * Extra on test notifications naming the app they stand in for. The grabber only reads it
     * from this app's own notifications, so a test notification is parsed like the real one.
     */
    const val EXTRA_SIMULATED_PACKAGE = "com.example.canibuy.SIMULATED_PACKAGE"

    private const val MYBCA = "com.bca.mybca.omni.android"

    private data class SampleAlert(
        val title: String,
        val body: String,
        val subText: String,
        val simulatedPackage: String = MYBCA
    )

    /**
     * myBCA samples first (parsed by BcaNotificationParser), then e-wallet ones that no parser
     * handles yet, so they show up as not parsed and are never saved.
     * Dates are generated from "now" so the parsed date looks realistic.
     */
    private fun buildSamples(): List<SampleAlert> {
        val now = Date()
        val date = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(now)
        val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(now)
        val textDate = SimpleDateFormat("dd", Locale.US).format(now) + " " +
            listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")[
                SimpleDateFormat("M", Locale.US).format(now).toInt() - 1
            ] + " " + SimpleDateFormat("yyyy", Locale.US).format(now)
        val dottedTime = SimpleDateFormat("HH.mm", Locale.US).format(now)

        // Real myBCA "Catatan Finansial" notifications (captured from a device):
        //   Pengeluaran sebesar IDR [Nominal] di kategori [Kategori].
        //   Pemasukan sebesar IDR [Nominal] dari [Nama, masked] di kategori [Kategori].
        // followed by the templates published on bca.co.id:
        //   Dana masuk sebesar Rp[Nominal] ke rekening [XXXX] dari [Nama Pengirim] pada [Tanggal & Jam].
        //   Transaksi [Jenis Transaksi] sebesar Rp[Nominal] ke [Nama Penerima/Merchant] berhasil.
        return listOf(
            SampleAlert(
                title = "Catatan Finansial",
                body = "Pengeluaran sebesar IDR 20,000.00 di kategori Belanja.",
                subText = ""
            ),
            SampleAlert(
                title = "Catatan Finansial",
                body = "Pemasukan sebesar IDR 5,000.00 dari ***PAY INTE*****ON di kategori Transfer Rekening.",
                subText = ""
            ),
            SampleAlert(
                title = "Catatan Finansial",
                // Guessed: outgoing transfer with a masked recipient (not yet seen on a real device)
                body = "Pengeluaran sebesar IDR 1,250,000.00 ke ***BUDI SA****O di kategori Transfer Rekening.",
                subText = ""
            ),
            SampleAlert(
                title = "myBCA",
                body = "Dana masuk sebesar Rp1.250.000,00 ke rekening 1234 dari BUDI SANTOSO pada $date $time.",
                subText = "myBCA"
            ),
            SampleAlert(
                title = "myBCA",
                body = "Transaksi QRIS sebesar Rp28.500,00 ke KOPI KENANGAN berhasil.",
                subText = "myBCA"
            ),
            SampleAlert(
                title = "myBCA",
                body = "Transaksi Transfer sebesar Rp150.000,00 ke KOS IBU SARI berhasil.",
                subText = "myBCA"
            ),
            SampleAlert(
                title = "myBCA",
                body = "Transaksi Top Up GoPay sebesar Rp100.000,00 ke GOPAY CUSTOMER berhasil.",
                subText = "myBCA"
            ),
            SampleAlert(
                title = "myBCA",
                body = "Transaksi Pembayaran Tagihan PLN sebesar Rp345.670,00 ke PLN POSTPAID berhasil.",
                subText = "myBCA"
            ),
            SampleAlert(
                title = "myBCA",
                body = "Dana masuk sebesar Rp50.000,00 ke rekening 1234 dari ANDI WIJAYA pada $textDate $dottedTime WIB.",
                subText = "myBCA"
            ),
            SampleAlert(
                title = "GoPay · Payment Successful",
                body = "You paid Rp28.000 at Kopi Kenangan via QRIS.",
                subText = "E-Wallet",
                simulatedPackage = "com.gojek.app"
            ),
            SampleAlert(
                title = "ShopeePay · Checkout",
                body = "Order #SP-9021 paid Rp89.500. Balance left: Rp410.500.",
                subText = "Shopping",
                simulatedPackage = "com.shopee.id"
            )
        )
    }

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

        val samples = buildSamples()
        val sample = samples[nextIndex % samples.size]
        nextIndex++

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(sample.title)
            .setContentText(sample.body)
            .setSubText(sample.subText.ifBlank { null })
            .setStyle(NotificationCompat.BigTextStyle().bigText(sample.body))
            .setAutoCancel(true)
            .addExtras(Bundle().apply { putString(EXTRA_SIMULATED_PACKAGE, sample.simulatedPackage) })
            .build()

        NotificationManagerCompat.from(context).notify(nextNotificationId++, notification)
        return true
    }
}
