package com.example.canibuy.ui.screen

import com.example.canibuy.viewmodel.Formatters
import com.example.canibuy.repository.CurrencyRate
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.repository.CanIBuySampleData
import com.example.canibuy.model.UpcomingPayment
import com.example.canibuy.ui.theme.BackgroundAlabaster
import com.example.canibuy.ui.widgets.AddFab
import com.example.canibuy.ui.widgets.NavBarSpacer
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.DividerLight
import com.example.canibuy.ui.theme.EmeraldDark
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.GreenSoftBg
import com.example.canibuy.ui.theme.GreenSuccess
import com.example.canibuy.ui.theme.LimeAccent
import com.example.canibuy.ui.theme.LimeSoft
import com.example.canibuy.ui.theme.RedExpense
import com.example.canibuy.ui.theme.SurfaceStone
import com.example.canibuy.ui.theme.TextPrimary
import com.example.canibuy.ui.theme.TextSecondary
import com.example.canibuy.viewmodel.UpcomingUiState
import com.example.canibuy.viewmodel.UpcomingViewModel

@Composable
fun UpcomingScreen(
    onAddPaymentClick: () -> Unit,
    viewModel: UpcomingViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    UpcomingContent(
        uiState = uiState,
        onAddPaymentClick = onAddPaymentClick,
        onEditClick = viewModel::onEditClick,
        onDismissEdit = viewModel::onDismissEdit,
        onConfirmEdit = viewModel::onConfirmEdit,
        onDeleteClick = viewModel::onDeleteClick,
        onDismissDelete = viewModel::onDismissDelete,
        onConfirmDelete = viewModel::onConfirmDelete
    )
}

@Composable
fun UpcomingContent(
    uiState: UpcomingUiState,
    onAddPaymentClick: () -> Unit,
    onEditClick: (UpcomingPayment) -> Unit,
    onDismissEdit: () -> Unit,
    onConfirmEdit: (String, String, String, String, String, String) -> Unit,
    onDeleteClick: (UpcomingPayment) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundAlabaster)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bills", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    Text("Payments you don't want to forget.", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(colors = listOf(EmeraldPrimary, EmeraldDark)))
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(LimeAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = EmeraldDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.padding(start = 14.dp)) {
                        Text("COMING UP", color = LimeSoft, style = MaterialTheme.typography.labelSmall)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(uiState.totalSummaryText, color = Color.White, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Text("Your payments", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, DividerLight)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp)) {
                    if (uiState.payments.isEmpty()) {
                        Text(
                            if (uiState.isLoading) "Loading…" else "No upcoming payments yet. Tap + Add to create one.",
                            modifier = Modifier.padding(vertical = 16.dp),
                            color = TextSecondary
                        )
                    } else {
                        uiState.payments.forEachIndexed { index, payment ->
                            PaymentRow(
                                payment = payment,
                                onEditClick = { onEditClick(payment) },
                                onDeleteClick = { onDeleteClick(payment) }
                            )
                            if (index != uiState.payments.lastIndex) {
                                HorizontalDivider(color = DividerLight)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(72.dp))
            NavBarSpacer()
        }

        AddFab(
            onClick = onAddPaymentClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 116.dp)
        )
    }

    uiState.editingPayment?.let { payment ->
        EditPaymentDialog(
            payment = payment,
            currency = uiState.currency,
            onDismiss = onDismissEdit,
            onSave = { title, amount, date, status, iconName ->
                onConfirmEdit(payment.id, title, amount, date, status, iconName)
            }
        )
    }

    uiState.deletingPayment?.let { payment ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("Delete payment?") },
            text = { Text("Are you sure you want to remove \"${payment.title}\" (${payment.amount})?") },
            confirmButton = {
                TextButton(onClick = onConfirmDelete) {
                    Text("Delete", color = RedExpense, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDelete) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun PaymentRow(
    payment: UpcomingPayment,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val icon = when (payment.iconName) {
        "home" -> Icons.Filled.Home
        "wifi" -> Icons.Filled.Wifi
        "school" -> Icons.Filled.School
        else -> Icons.Filled.MusicNote
    }

    val (badgeBg, badgeText) = when (payment.status) {
        "AI suggested" -> LimeSoft to EmeraldDark
        "Confirmed" -> GreenSoftBg to GreenSuccess
        else -> SurfaceStone to TextSecondary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEditClick() }
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(SurfaceStone),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(payment.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(payment.date, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = badgeBg,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    payment.status,
                    color = badgeText,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(payment.amount, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Row {
                IconButton(onClick = onEditClick, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = RedExpense, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun EditPaymentDialog(
    payment: UpcomingPayment,
    currency: CurrencyRate,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(payment.title) }
    var amount by remember { mutableStateOf(Formatters.amountInput(payment.amountValue, currency)) }
    var date by remember { mutableStateOf(payment.date) }
    var status by remember { mutableStateOf(payment.status) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Payment name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = Formatters.cleanAmountInput(it, currency) },
                    label = { Text("Amount (${Formatters.currencySymbol(currency)})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Due date") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Planned", "Confirmed", "Paid").forEach { item ->
                        FilterChip(
                            selected = status == item,
                            onClick = { status = item },
                            label = { Text(item) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(title, amount, date, status, payment.iconName) }) {
                Text("Save", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun UpcomingContentPreview() {
    CanIBuyTheme {
        UpcomingContent(
            uiState = UpcomingUiState(payments = CanIBuySampleData.upcomingPayments),
            onAddPaymentClick = {},
            onEditClick = {},
            onDismissEdit = {},
            onConfirmEdit = { _, _, _, _, _, _ -> },
            onDeleteClick = {},
            onDismissDelete = {},
            onConfirmDelete = {}
        )
    }
}
