package com.example.canibuy.ui.screen

import com.example.canibuy.ui.widgets.FormDateField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import com.example.canibuy.ui.widgets.FormLabel
import com.example.canibuy.ui.widgets.FormChips
import com.example.canibuy.ui.widgets.FormField
import com.example.canibuy.ui.widgets.FormDialog
import com.example.canibuy.R
import com.example.canibuy.viewmodel.Formatters
import com.example.canibuy.repository.CurrencyRate
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canibuy.ui.theme.DividerNeutral
import com.example.canibuy.ui.theme.QuicksandFontFamily
import com.example.canibuy.ui.theme.TextNeutral
import com.example.canibuy.ui.theme.TextNeutralMuted
import com.example.canibuy.ui.theme.TextNeutralSoft
import com.example.canibuy.ui.theme.UrbanistFontFamily
import com.example.canibuy.ui.theme.withFontFamily
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.repository.CanIBuySampleData
import com.example.canibuy.model.UpcomingPayment
import com.example.canibuy.ui.theme.BackgroundNeutral
import com.example.canibuy.ui.widgets.AddFab
import com.example.canibuy.ui.widgets.NavBarSpacer
import com.example.canibuy.ui.widgets.SegmentedFilter
import com.example.canibuy.ui.widgets.moneyText
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.RedExpense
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
    var showPaid by rememberSaveable { mutableStateOf(false) }
    val unpaid = uiState.payments.filter { it.status != "Paid" }
    val shown = if (showPaid) uiState.payments.filter { it.status == "Paid" } else unpaid

    MaterialTheme(typography = MaterialTheme.typography.withFontFamily(QuicksandFontFamily)) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundNeutral)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Bills",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
                    color = TextNeutralSoft,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 8.dp)
                )
                uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

                if (uiState.payments.isNotEmpty() || uiState.isLoading) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            moneyText(Formatters.money(unpaid.sumOf { it.amountValue }, uiState.currency)),
                            color = TextNeutral,
                            style = MaterialTheme.typography.displaySmall.copy(fontFamily = UrbanistFontFamily, fontSize = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp, fontFeatureSettings = "tnum"),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Text("Unpaid Bills", color = TextNeutralMuted, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold))
                    }
                }

                if (uiState.payments.isEmpty() && !uiState.isLoading) {
                    EmptyBills(onAddPaymentClick)
                } else {

                    SegmentedFilter(listOf("Unpaid", "Paid"), if (showPaid) "Paid" else "Unpaid") { showPaid = it == "Paid" }

                    if (shown.isEmpty() && !uiState.isLoading) {
                        if (showPaid) {
                            FilterEmptyState(R.drawable.illus_no_paid, "Bills you mark as paid will show up here.")
                        } else {
                            FilterEmptyState(R.drawable.illus_all_paid, "Nice! You have no bills waiting to be paid.")
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(CardWhite)
                        ) {
                            if (shown.isEmpty()) {
                                Text(
                                    "Loading…",
                                    color = TextNeutralMuted,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else {
                                shown.forEachIndexed { index, payment ->
                                    PaymentRow(payment = payment, onClick = { onEditClick(payment) })
                                    if (index != shown.lastIndex) {
                                        HorizontalDivider(color = DividerNeutral, modifier = Modifier.padding(horizontal = 16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(72.dp))
                NavBarSpacer()
            }

            if (uiState.payments.isNotEmpty() || uiState.isLoading) {
                AddFab(
                    onClick = onAddPaymentClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 20.dp, bottom = 116.dp)
                )
            }
        }

        uiState.editingPayment?.let { payment ->
            EditPaymentDialog(
                payment = payment,
                currency = uiState.currency,
                onDismiss = onDismissEdit,
                onDelete = {
                    onDismissEdit()
                    onDeleteClick(payment)
                },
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
}

@Composable
private fun FilterEmptyState(image: Int, text: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painterResource(image), contentDescription = null, modifier = Modifier.size(width = 192.dp, height = 160.dp))
        Text(
            text,
            color = TextNeutralMuted,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, start = 24.dp, end = 24.dp)
        )
    }
}

@Composable
private fun EmptyBills(onAddClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 120.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painterResource(R.drawable.illus_empty_bills), contentDescription = null, modifier = Modifier.size(width = 240.dp, height = 200.dp))
        Text(
            "No Bills Yet",
            color = TextNeutral,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            "Add rent, Wi-Fi or subscriptions and we'll keep them out of your spendable money.",
            color = TextNeutralMuted,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp, start = 24.dp, end = 24.dp)
        )
        Button(
            onClick = onAddClick,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            contentPadding = PaddingValues(horizontal = 28.dp),
            modifier = Modifier.padding(top = 24.dp).height(48.dp)
        ) {
            Text("Add Here", color = CardWhite, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
private fun PaymentRow(
    payment: UpcomingPayment,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                payment.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
                color = TextNeutral
            )
            Text(
                "${payment.date} · ${payment.status}",
                color = TextNeutralMuted,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
            )
        }
        Text(
            payment.amount,
            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = UrbanistFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = TextNeutral
        )
    }
}

@Composable
private fun EditPaymentDialog(
    payment: UpcomingPayment,
    currency: CurrencyRate,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(payment.title) }
    var amount by remember { mutableStateOf(Formatters.amountInput(payment.amountValue, currency)) }
    var date by remember { mutableStateOf(payment.date) }
    var status by remember { mutableStateOf(payment.status) }

    FormDialog(
        title = "Edit Bill",
        onDismiss = onDismiss,
        confirmText = "Save",
        onConfirm = { onSave(title, amount, date, status, payment.iconName) },
        deleteText = "Delete",
        onDelete = onDelete
    ) {
        FormField(title, { title = it }, "Bill name", label = "Bill name", icon = Icons.AutoMirrored.Outlined.ReceiptLong)
        FormField(
            amount,
            { amount = Formatters.cleanAmountInput(it, currency) },
            "0",
            label = "Amount (${Formatters.currencySymbol(currency)})",
            icon = Icons.Outlined.Payments,
            keyboardType = KeyboardType.Decimal
        )
        FormDateField(date, { date = it }, label = "Due date")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormLabel("Status")
            FormChips(listOf("Planned", "Confirmed", "Paid").map { it to it }, status) { status = it }
        }
    }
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
