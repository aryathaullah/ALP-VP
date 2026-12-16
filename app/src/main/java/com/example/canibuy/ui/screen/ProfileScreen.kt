package com.example.canibuy.ui.screen

import com.example.canibuy.viewmodel.Formatters
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.ui.widgets.NavBarSpacer
import com.example.canibuy.ui.theme.BackgroundAlabaster
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.DividerLight
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.LimeAccent
import com.example.canibuy.ui.theme.RedExpense
import com.example.canibuy.ui.theme.SurfaceStone
import com.example.canibuy.ui.theme.TextPrimary
import com.example.canibuy.ui.theme.TextSecondary
import com.example.canibuy.viewmodel.ProfileEditField
import com.example.canibuy.viewmodel.ProfileUiState
import com.example.canibuy.viewmodel.ProfileViewModel
import com.example.canibuy.viewmodel.currencyNames

@Composable
fun ProfileScreen(
    onNotificationDemoClick: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    ProfileContent(
        uiState = uiState,
        onNotificationChange = viewModel::onNotificationChange,
        onOpenEdit = viewModel::onOpenEdit,
        onDismissEdit = viewModel::onDismissEdit,
        onSaveUserInfo = viewModel::onSaveUserInfo,
        onSaveCurrency = viewModel::onSaveCurrency,
        onSaveAllowanceCycle = viewModel::onSaveAllowanceCycle,
        onSaveEmergencyReserve = viewModel::onSaveEmergencyReserve,
        onNotificationDemoClick = onNotificationDemoClick,
        onLogoutClick = onLogout
    )
}

@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onNotificationChange: (Boolean) -> Unit,
    onOpenEdit: (ProfileEditField) -> Unit,
    onDismissEdit: () -> Unit,
    onSaveUserInfo: (String, String) -> Unit,
    onSaveCurrency: (String) -> Unit,
    onSaveAllowanceCycle: (String) -> Unit,
    onSaveEmergencyReserve: (String) -> Unit,
    onNotificationDemoClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val profile = uiState.profile
    val initialLetter = profile.name.firstOrNull()?.uppercase() ?: "U"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundAlabaster)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Profile", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenEdit(ProfileEditField.USER_INFO) },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            border = BorderStroke(1.dp, DividerLight)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(60.dp).clip(CircleShape).background(EmeraldPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(initialLetter, color = LimeAccent, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
                Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(profile.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(profile.email, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                }
                Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = TextSecondary, modifier = Modifier.size(20.dp))
            }
        }

        Text("Financial settings", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            border = BorderStroke(1.dp, DividerLight)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                ProfileSettingRow(
                    icon = { Icon(Icons.Filled.CurrencyExchange, contentDescription = null, tint = EmeraldPrimary) },
                    title = "Currency",
                    value = profile.currency,
                    onClick = { onOpenEdit(ProfileEditField.CURRENCY) }
                )
                HorizontalDivider(color = DividerLight)
                ProfileSettingRow(
                    icon = { Icon(Icons.Filled.Wallet, contentDescription = null, tint = EmeraldPrimary) },
                    title = "Allowance cycle",
                    value = profile.allowanceCycle,
                    onClick = { onOpenEdit(ProfileEditField.ALLOWANCE_CYCLE) }
                )
                HorizontalDivider(color = DividerLight)
                ProfileSettingRow(
                    icon = { Icon(Icons.Filled.Security, contentDescription = null, tint = EmeraldPrimary) },
                    title = "Emergency reserve",
                    value = profile.emergencyReserve,
                    onClick = { onOpenEdit(ProfileEditField.EMERGENCY_RESERVE) }
                )
            }
        }

        Text("Preferences", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            border = BorderStroke(1.dp, DividerLight)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(SurfaceStone),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.NotificationsNone, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Notifications", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("Payment and spending reminders", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Switch(
                    checked = profile.notificationsEnabled,
                    onCheckedChange = onNotificationChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = EmeraldPrimary
                    )
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            border = BorderStroke(1.dp, DividerLight),
            onClick = onNotificationDemoClick
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Notification Grabber Demo", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("Test NotificationListenerService & output table", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            border = BorderStroke(1.dp, DividerLight)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("About CanIBuy", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("Version 1.0 · Functional CRUD", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            border = BorderStroke(1.dp, DividerLight),
            onClick = onLogoutClick
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Log out", fontWeight = FontWeight.SemiBold, color = RedExpense, modifier = Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = RedExpense)
            }
        }
        NavBarSpacer()
    }

    when (uiState.activeEditField) {
        ProfileEditField.USER_INFO -> {
            var name by remember { mutableStateOf(profile.name) }
            var email by remember { mutableStateOf(profile.email) }
            AlertDialog(
                onDismissRequest = onDismissEdit,
                title = { Text("Edit Profile") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                    }
                },
                confirmButton = { TextButton(onClick = { onSaveUserInfo(name, email) }) { Text("Save", color = EmeraldPrimary) } },
                dismissButton = { TextButton(onClick = onDismissEdit) { Text("Cancel", color = TextSecondary) } }
            )
        }

        ProfileEditField.CURRENCY -> {
            var selectedCurrency by remember { mutableStateOf(currencyNames.values.firstOrNull { profile.currency.startsWith(it) } ?: profile.currency) }
            AlertDialog(
                onDismissRequest = onDismissEdit,
                title = { Text("Select Currency") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        currencyNames.values.forEach { curr ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { selectedCurrency = curr }.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedCurrency == curr,
                                    onClick = { selectedCurrency = curr },
                                    colors = RadioButtonDefaults.colors(selectedColor = EmeraldPrimary)
                                )
                                Text(curr, modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { onSaveCurrency(selectedCurrency) }) { Text("Save", color = EmeraldPrimary) } },
                dismissButton = { TextButton(onClick = onDismissEdit) { Text("Cancel", color = TextSecondary) } }
            )
        }

        ProfileEditField.ALLOWANCE_CYCLE -> {
            var cycle by remember { mutableStateOf(profile.allowanceCycle) }
            AlertDialog(
                onDismissRequest = onDismissEdit,
                title = { Text("Allowance Cycle") },
                text = {
                    OutlinedTextField(
                        value = cycle,
                        onValueChange = { cycle = it },
                        label = { Text("Day of the month (e.g. 20)") },
                        singleLine = true
                    )
                },
                confirmButton = { TextButton(onClick = { onSaveAllowanceCycle(cycle) }) { Text("Save", color = EmeraldPrimary) } },
                dismissButton = { TextButton(onClick = onDismissEdit) { Text("Cancel", color = TextSecondary) } }
            )
        }

        ProfileEditField.EMERGENCY_RESERVE -> {
            var reserve by remember { mutableStateOf(profile.emergencyReserveInput) }
            AlertDialog(
                onDismissRequest = onDismissEdit,
                title = { Text("Emergency Reserve") },
                text = {
                    OutlinedTextField(
                        value = reserve,
                        onValueChange = { reserve = Formatters.cleanAmountInput(it, profile.currencyRate) },
                        label = { Text("Amount (${Formatters.currencySymbol(profile.currencyRate)})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                },
                confirmButton = { TextButton(onClick = { onSaveEmergencyReserve(reserve) }) { Text("Save", color = EmeraldPrimary) } },
                dismissButton = { TextButton(onClick = onDismissEdit) { Text("Cancel", color = TextSecondary) } }
            )
        }

        null -> Unit
    }
}

@Composable
private fun ProfileSettingRow(
    icon: @Composable () -> Unit,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(SurfaceStone),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(value, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileContentPreview() {
    CanIBuyTheme {
        ProfileContent(
            uiState = ProfileUiState(),
            onNotificationChange = {},
            onOpenEdit = {},
            onDismissEdit = {},
            onSaveUserInfo = { _, _ -> },
            onSaveCurrency = {},
            onSaveAllowanceCycle = {},
            onSaveEmergencyReserve = {}
        )
    }
}
