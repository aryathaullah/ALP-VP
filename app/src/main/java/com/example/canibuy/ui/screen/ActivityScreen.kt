package com.example.canibuy.ui.screen

import com.example.canibuy.viewmodel.Formatters
import com.example.canibuy.repository.CurrencyRate
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.canibuy.repository.CanIBuySampleData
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.model.Transaction
import com.example.canibuy.ui.theme.BackgroundAlabaster
import com.example.canibuy.ui.widgets.AddFab
import com.example.canibuy.ui.widgets.NavBarSpacer
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.DividerLight
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.GreenSoftBg
import com.example.canibuy.ui.theme.GreenSuccess
import com.example.canibuy.ui.theme.RedExpense
import com.example.canibuy.ui.theme.RedSoftBg
import com.example.canibuy.ui.theme.SurfaceStone
import com.example.canibuy.ui.theme.TextPrimary
import com.example.canibuy.ui.theme.TextSecondary
import com.example.canibuy.viewmodel.ActivityUiState
import com.example.canibuy.viewmodel.ActivityViewModel

@Composable
fun ActivityScreen(
    onAddTransactionClick: () -> Unit,
    viewModel: ActivityViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    ActivityContent(
        uiState = uiState,
        onFilterChange = viewModel::onFilterChange,
        onAddTransactionClick = onAddTransactionClick,
        onTransactionClick = viewModel::onTransactionClick
    )

    uiState.editing?.let { transaction ->
        EditTransactionDialog(
            transaction = transaction,
            currency = uiState.currency,
            onDismiss = viewModel::onDismissEdit,
            onSave = viewModel::onConfirmEdit,
            onDelete = viewModel::onDeleteFromEdit
        )
    }

    uiState.deleting?.let { transaction ->
        AlertDialog(
            onDismissRequest = viewModel::onDismissDelete,
            title = { Text("Delete transaction?") },
            text = { Text("\"${transaction.title}\" (${transaction.amount}) will be removed from your history.") },
            confirmButton = {
                TextButton(onClick = viewModel::onConfirmDelete) { Text("Delete", color = RedExpense) }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissDelete) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
fun ActivityContent(
    uiState: ActivityUiState,
    onFilterChange: (String) -> Unit,
    onAddTransactionClick: () -> Unit,
    onTransactionClick: (Transaction) -> Unit = {}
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
                    Text("Transaction", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    Text("Your recent money movement.", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    title = "TOTAL INCOME",
                    amount = uiState.totalIncome,
                    iconUp = true,
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "TOTAL EXPENSE",
                    amount = uiState.totalExpense,
                    iconUp = false,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Transactions", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            uiState.errorMessage?.let { Text(it, color = RedExpense, style = MaterialTheme.typography.bodySmall) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Income", "Expense").forEach { filter ->
                    FilterChip(
                        selected = uiState.selectedFilter == filter,
                        onClick = { onFilterChange(filter) },
                        label = { Text(filter, style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = CardWhite,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = uiState.selectedFilter == filter,
                            borderColor = DividerLight
                        )
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, DividerLight)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp)) {
                    uiState.visibleTransactions.forEachIndexed { index, transaction ->
                        TransactionRow(transaction, onClick = { onTransactionClick(transaction) })
                        if (index != uiState.visibleTransactions.lastIndex) {
                            HorizontalDivider(color = DividerLight)
                        }
                    }
                    if (uiState.visibleTransactions.isEmpty()) {
                        Text(
                            if (uiState.isLoading) "Loading…" else "No transactions to show.",
                            modifier = Modifier.padding(16.dp),
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(72.dp))
            NavBarSpacer()
        }

        AddFab(
            onClick = onAddTransactionClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 116.dp)
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    amount: String,
    iconUp: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, DividerLight)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (iconUp) GreenSoftBg else RedSoftBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (iconUp) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                        contentDescription = null,
                        tint = if (iconUp) GreenSuccess else RedExpense,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Spacer(modifier = Modifier.size(6.dp))
                Text(title, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(amount, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
    }
}

@Composable
private fun EditTransactionDialog(
    transaction: Transaction,
    currency: CurrencyRate,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
    onDelete: () -> Unit
) {
    var title by remember { mutableStateOf(transaction.title) }
    var amount by remember { mutableStateOf(Formatters.amountInput(transaction.amountValue, currency)) }
    var category by remember { mutableStateOf(transaction.category) }
    val canSave = title.isNotBlank() && category.isNotBlank() && (Formatters.inputToRupiah(amount, currency) ?: 0) > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit transaction") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = { Text("Description") },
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
                    value = category,
                    onValueChange = { category = it.take(50) },
                    label = { Text("Category") },
                    singleLine = true
                )
                TextButton(onClick = onDelete) { Text("Delete transaction", color = RedExpense) }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(title, amount, category) }, enabled = canSave) {
                Text("Save", color = if (canSave) EmeraldPrimary else TextSecondary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun TransactionRow(transaction: Transaction, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (transaction.isIncome) GreenSoftBg else SurfaceStone),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (transaction.isIncome) Icons.Filled.ArrowDownward else Icons.AutoMirrored.Filled.ReceiptLong,
                contentDescription = null,
                tint = if (transaction.isIncome) GreenSuccess else EmeraldPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(transaction.title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(
                listOfNotNull(
                    transaction.category,
                    transaction.date,
                    transaction.source.takeIf { it != "MANUAL" }?.uppercase()
                ).joinToString(" · "),
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Text(
            transaction.amount,
            color = if (transaction.isIncome) GreenSuccess else RedExpense,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ActivityContentPreview() {
    CanIBuyTheme {
        ActivityContent(ActivityUiState(transactions = CanIBuySampleData.transactions), {}, {})
    }
}
