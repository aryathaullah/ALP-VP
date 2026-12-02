package com.example.canibuy.ui.screen

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.canibuy.notification.CanIBuyNotificationListener
import com.example.canibuy.notification.CapturedNotification
import com.example.canibuy.notification.NotificationGrabberStore
import com.example.canibuy.notification.TestNotificationSender
import com.example.canibuy.ui.theme.BackgroundAlabaster
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.DividerLight
import com.example.canibuy.ui.theme.EmeraldDark
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.GreenSoftBg
import com.example.canibuy.ui.theme.GreenSuccess
import com.example.canibuy.ui.theme.LimeSoft
import com.example.canibuy.ui.theme.RedExpense
import com.example.canibuy.ui.theme.RedSoftBg
import com.example.canibuy.ui.theme.SurfaceStone
import com.example.canibuy.ui.theme.TextPrimary
import com.example.canibuy.ui.theme.TextSecondary
import com.example.canibuy.ui.theme.YellowSoftBg
import com.example.canibuy.ui.theme.YellowWarning

@Composable
fun NotificationDemoScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val captured by NotificationGrabberStore.captured.collectAsStateWithLifecycle()
    val isListenerConnected by NotificationGrabberStore.isListenerConnected.collectAsStateWithLifecycle()

    var canPost by remember { mutableStateOf(TestNotificationSender.canPostNotifications(context)) }
    var isAccessEnabled by remember { mutableStateOf(CanIBuyNotificationListener.isNotificationAccessEnabled(context)) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        canPost = TestNotificationSender.canPostNotifications(context)
        isAccessEnabled = CanIBuyNotificationListener.isNotificationAccessEnabled(context)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        canPost = granted
        statusMessage = if (granted) {
            "Post notification permission granted."
        } else {
            "Post notification permission denied."
        }
    }

    NotificationDemoContent(
        captured = captured,
        canPost = canPost,
        isAccessEnabled = isAccessEnabled,
        isListenerConnected = isListenerConnected,
        statusMessage = statusMessage,
        onBack = onBack,
        onRequestPostPermission = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onOpenListenerSettings = {
            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        },
        onSendTestNotification = {
            if (!canPost) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else {
                val sent = TestNotificationSender.sendSampleNotification(context)
                statusMessage = if (sent) {
                    if (isAccessEnabled) {
                        "Test notification sent! The grabber handle should capture it above/below."
                    } else {
                        "Test notification sent, but Notification Access is OFF so the grabber can't read it yet."
                    }
                } else {
                    "Unable to send notification."
                }
            }
        },
        onGrabActive = {
            val grabbed = CanIBuyNotificationListener.grabActiveNotificationsNow()
            statusMessage = if (grabbed) {
                "Fetched active notifications from the system shade."
            } else {
                "Listener is not connected yet. Enable Notification Access in Settings first."
            }
        },
        onClear = {
            NotificationGrabberStore.clear()
            statusMessage = "Cleared captured list."
        }
    )
}

@Composable
fun NotificationDemoContent(
    captured: List<CapturedNotification>,
    canPost: Boolean,
    isAccessEnabled: Boolean,
    isListenerConnected: Boolean,
    statusMessage: String?,
    onBack: () -> Unit,
    onRequestPostPermission: () -> Unit,
    onOpenListenerSettings: () -> Unit,
    onSendTestNotification: () -> Unit,
    onGrabActive: () -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundAlabaster)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column {
                Text("Notification Grabber", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text("Live NotificationListenerService demo", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            }
        }

        // Permissions & Listener Handle Status
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            border = BorderStroke(1.dp, DividerLight)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("GRABBER HANDLE STATUS", color = TextSecondary, style = MaterialTheme.typography.labelSmall)

                StatusRow(
                    label = "Post Notifications",
                    statusText = if (canPost) "Allowed" else "Needed",
                    isOk = canPost,
                    actionLabel = if (canPost) null else "Allow",
                    onAction = onRequestPostPermission
                )
                HorizontalDivider(color = DividerLight)
                StatusRow(
                    label = "Notification Access",
                    statusText = when {
                        isListenerConnected -> "Connected"
                        isAccessEnabled -> "Enabled (binding)"
                        else -> "Off"
                    },
                    isOk = isListenerConnected || isAccessEnabled,
                    actionLabel = if (isAccessEnabled) "Settings" else "Enable",
                    onAction = onOpenListenerSettings
                )
            }
        }

        // Action Controls
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            border = BorderStroke(1.dp, DividerLight)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("PLAYGROUND CONTROLS", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                Button(
                    onClick = onSendTestNotification,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send Test Notification", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onGrabActive,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DividerLight)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Grab Active", color = EmeraldPrimary)
                    }
                    OutlinedButton(
                        onClick = onClear,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DividerLight)
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = RedExpense, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Clear", color = RedExpense)
                    }
                }
                if (statusMessage != null) {
                    Surface(
                        color = SurfaceStone,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            statusMessage,
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Captured Output Table
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Grabber Output (${captured.size})", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            border = BorderStroke(1.dp, DividerLight)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Table Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceStone)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TIME / EVENT", color = TextSecondary, style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(86.dp))
                    Text("NOTIFICATION DATA", color = TextSecondary, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                }

                if (captured.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(SurfaceStone),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = EmeraldPrimary)
                        }
                        Text("No notifications grabbed yet", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text(
                            "Enable Notification Access above, then tap \"Send Test Notification\" or trigger a notification from any app.",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                } else {
                    captured.forEachIndexed { index, item ->
                        CapturedNotificationRow(item)
                        if (index != captured.lastIndex) {
                            HorizontalDivider(color = DividerLight)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusRow(
    label: String,
    statusText: String,
    isOk: Boolean,
    actionLabel: String?,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Surface(
                color = if (isOk) GreenSoftBg else YellowSoftBg,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    statusText,
                    color = if (isOk) GreenSuccess else YellowWarning,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        if (actionLabel != null) {
            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, DividerLight)
            ) {
                Text(actionLabel, color = EmeraldPrimary, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun CapturedNotificationRow(item: CapturedNotification) {
    val (eventBg, eventColor) = when (item.eventType) {
        "Posted" -> LimeSoft to EmeraldDark
        "Removed" -> RedSoftBg to RedExpense
        else -> GreenSoftBg to GreenSuccess
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.width(86.dp)) {
            Text(
                item.postTimeFormatted,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(color = eventBg, shape = RoundedCornerShape(50)) {
                Text(
                    item.eventType,
                    color = eventColor,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                item.title,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                item.text,
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                if (item.subText.isNotBlank()) "${item.packageName} · ${item.subText}" else item.packageName,
                color = EmeraldPrimary,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NotificationDemoContentPreview() {
    CanIBuyTheme {
        NotificationDemoContent(
            captured = listOf(
                CapturedNotification(
                    key = "1",
                    packageName = "com.example.canibuy",
                    title = "GoPay · Payment Successful",
                    text = "You paid Rp28.000 at Kopi Kenangan via QRIS.",
                    subText = "E-Wallet",
                    postTimeFormatted = "22:20:15",
                    eventType = "Posted"
                )
            ),
            canPost = true,
            isAccessEnabled = true,
            isListenerConnected = true,
            statusMessage = null,
            onBack = {},
            onRequestPostPermission = {},
            onOpenListenerSettings = {},
            onSendTestNotification = {},
            onGrabActive = {},
            onClear = {}
        )
    }
}
