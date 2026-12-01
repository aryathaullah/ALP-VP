package com.example.canibuy.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.canibuy.ui.theme.BackgroundLight
import com.example.canibuy.ui.theme.BluePrimary
import com.example.canibuy.ui.theme.TextSecondary
import com.example.canibuy.viewmodel.ProfileEditField
import com.example.canibuy.viewmodel.ProfileUiState
import com.example.canibuy.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(viewModel: ProfileViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileContent(
        uiState = uiState,
        onNotificationChange = viewModel::onNotificationChange,
        onOpenEdit = viewModel::onOpenEdit,
        onDismissEdit = viewModel::onDismissEdit,
        onSaveUserInfo = viewModel::onSaveUserInfo,
        onSaveCurrency = viewModel::onSaveCurrency,
        onSaveAllowanceCycle = viewModel::onSaveAllowanceCycle,
        onSaveEmergencyReserve = viewModel::onSaveEmergencyReserve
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
    onSaveEmergencyReserve: (String) -> Unit
) {
    val profile = uiState.profile
    val initialLetter = profile.name.firstOrNull()?.uppercase() ?: "U"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Profile", style = MaterialTheme.typography.headlineSmall)

        // Kartu User Info (Klik untuk Edit Nama & Email)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenEdit(ProfileEditField.USER_INFO) },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(62.dp).clip(CircleShape).background(Color(0xFFE5E9FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(initialLetter, color = BluePrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
                Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(profile.name, style = MaterialTheme.typography.titleLarge)
                    Text(profile.email, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                }
                Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = TextSecondary, modifier = Modifier.size(20.dp))
            }
        }

        Text("Financial settings", style = MaterialTheme.typography.titleMedium)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                ProfileSettingRow(
                    icon = { Icon(Icons.Filled.CurrencyExchange, contentDescription = null, tint = BluePrimary) },
                    title = "Currency",
                    value = profile.currency,
                    onClick = { onOpenEdit(ProfileEditField.CURRENCY) }
                )
                HorizontalDivider(color = Color(0xFFF0F1F5))
                ProfileSettingRow(
                    icon = { Icon(Icons.Filled.Wallet, contentDescription = null, tint = BluePrimary) },
                    title = "Allowance cycle",
                    value = profile.allowanceCycle,
                    onClick = { onOpenEdit(ProfileEditField.ALLOWANCE_CYCLE) }
                )
                HorizontalDivider(color = Color(0xFFF0F1F5))
                ProfileSettingRow(
                    icon = { Icon(Icons.Filled.Security, contentDescription = null, tint = BluePrimary) },
                    title = "Emergency reserve",
                    value = profile.emergencyReserve,
                    onClick = { onOpenEdit(ProfileEditField.EMERGENCY_RESERVE) }
                )
            }
        }

        Text("Preferences", style = MaterialTheme.typography.titleMedium)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.NotificationsNone, contentDescription = null, tint = BluePrimary)
                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Notifications", fontWeight = FontWeight.SemiBold)
                    Text("Payment and spending reminders", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Switch(
                    checked = profile.notificationsEnabled,
                    onCheckedChange = onNotificationChange
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("About CanIBuy", fontWeight = FontWeight.SemiBold)
                    Text("Version 1.0 · Functional CRUD", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }

    // Dialog Update Profile & Financial Settings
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
                confirmButton = { TextButton(onClick = { onSaveUserInfo(name, email) }) { Text("Save") } },
                dismissButton = { TextButton(onClick = onDismissEdit) { Text("Cancel") } }
            )
        }

        ProfileEditField.CURRENCY -> {
            var selectedCurrency by remember { mutableStateOf(profile.currency) }
            AlertDialog(
                onDismissRequest = onDismissEdit,
                title = { Text("Select Currency") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("IDR (Rupiah)", "USD (US Dollar)", "SGD (Singapore Dollar)").forEach { curr ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { selectedCurrency = curr }.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedCurrency == curr, onClick = { selectedCurrency = curr })
                                Text(curr, modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { onSaveCurrency(selectedCurrency) }) { Text("Save") } },
                dismissButton = { TextButton(onClick = onDismissEdit) { Text("Cancel") } }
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
                        label = { Text("Cycle (e.g. Every 20th, Weekly)") },
                        singleLine = true
                    )
                },
                confirmButton = { TextButton(onClick = { onSaveAllowanceCycle(cycle) }) { Text("Save") } },
                dismissButton = { TextButton(onClick = onDismissEdit) { Text("Cancel") } }
            )
        }

        ProfileEditField.EMERGENCY_RESERVE -> {
            var reserve by remember { mutableStateOf(profile.emergencyReserve.filter { it.isDigit() }) }
            AlertDialog(
                onDismissRequest = onDismissEdit,
                title = { Text("Emergency Reserve") },
                text = {
                    OutlinedTextField(
                        value = reserve,
                        onValueChange = { reserve = it.filter { c -> c.isDigit() } },
                        label = { Text("Amount (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                },
                confirmButton = { TextButton(onClick = { onSaveEmergencyReserve(reserve) }) { Text("Save") } },
                dismissButton = { TextButton(onClick = onDismissEdit) { Text("Cancel") } }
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
        icon()
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(value, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileContentPreview() {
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