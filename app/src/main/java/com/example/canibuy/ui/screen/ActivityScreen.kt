package com.example.canibuy.ui.screen

import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.EditNote
import com.example.canibuy.ui.widgets.FormField
import com.example.canibuy.ui.widgets.FormDialog
import com.example.canibuy.viewmodel.Formatters
import com.example.canibuy.repository.CurrencyRate
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.canibuy.repository.CanIBuySampleData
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.material3.VerticalDivider
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import androidx.compose.ui.unit.sp
import com.example.canibuy.ui.theme.DividerNeutral
import com.example.canibuy.ui.theme.QuicksandFontFamily
import com.example.canibuy.ui.theme.TextNeutral
import com.example.canibuy.ui.theme.TextNeutralMuted
import com.example.canibuy.ui.theme.TextNeutralSoft
import com.example.canibuy.ui.theme.UrbanistFontFamily
import com.example.canibuy.ui.theme.withFontFamily
import com.example.canibuy.ui.widgets.SegmentedFilter
import com.example.canibuy.ui.widgets.moneyText
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.model.Transaction
import com.example.canibuy.ui.theme.BackgroundNeutral
import com.example.canibuy.ui.widgets.AddFab
import com.example.canibuy.ui.widgets.NavBarSpacer
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.GreenSoftBg
import com.example.canibuy.ui.theme.GreenSuccess
import com.example.canibuy.ui.theme.RedExpense
import com.example.canibuy.ui.theme.RedSoftBg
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

    MaterialTheme(typography = MaterialTheme.typography.withFontFamily(QuicksandFontFamily)) {
        ActivityContent(
            uiState = uiState,
            onFilterChange = viewModel::onFilterChange,
            onMonthChange = viewModel::onMonthChange,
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
}

@Composable
fun ActivityContent(
    uiState: ActivityUiState,
    onFilterChange: (String) -> Unit,
    onAddTransactionClick: () -> Unit,
    onTransactionClick: (Transaction) -> Unit = {},
    onMonthChange: (YearMonth) -> Unit = {}
) {
    var pickingMonth by remember { mutableStateOf(false) }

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
                text = "Transaction",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
                color = TextNeutralSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 8.dp)
            )
            uiState.errorMessage?.let { Text(it, color = RedExpense, style = MaterialTheme.typography.bodySmall) }

            MonthSwitcher(
                month = uiState.month,
                onPrevious = { onMonthChange(uiState.month.minusMonths(1)) },
                onNext = { onMonthChange(uiState.month.plusMonths(1)) },
                onPick = { pickingMonth = true }
            )

            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(top = 4.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CashflowTotal(uiState.totalIncome, "Income", Icons.Rounded.ArrowDownward, GreenSuccess, GreenSoftBg, Modifier.weight(1f))
                VerticalDivider(color = DividerNeutral, modifier = Modifier.padding(vertical = 4.dp))
                CashflowTotal(uiState.totalExpense, "Expense", Icons.Rounded.ArrowUpward, RedExpense, RedSoftBg, Modifier.weight(1f))
            }

            SegmentedFilter(listOf("All", "Income", "Expense"), uiState.selectedFilter, onFilterChange)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardWhite)
            ) {
                uiState.visibleTransactions.forEachIndexed { index, transaction ->
                    TransactionRow(transaction, onClick = { onTransactionClick(transaction) })
                    if (index != uiState.visibleTransactions.lastIndex) {
                        HorizontalDivider(color = DividerNeutral, modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
                if (uiState.visibleTransactions.isEmpty()) {
                    Text(
                        if (uiState.isLoading) "Loading…" else "No transactions in ${uiState.month.format(MonthLabel)}.",
                        color = TextNeutralMuted,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                        modifier = Modifier.padding(16.dp)
                    )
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

    if (pickingMonth) {
        MonthPickerDialog(
            selected = uiState.month,
            onDismiss = { pickingMonth = false },
            onPick = {
                pickingMonth = false
                onMonthChange(it)
            }
        )
    }
}

private val MonthLabel = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)

@Composable
private fun MonthSwitcher(month: YearMonth, onPrevious: () -> Unit, onNext: () -> Unit, onPick: () -> Unit) {
    val canGoNext = month.isBefore(YearMonth.now())
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month", tint = TextNeutralMuted)
        }
        Text(
            month.format(MonthLabel),
            color = TextNeutral,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onPick)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
        IconButton(onClick = onNext, enabled = canGoNext) {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Next month",
                tint = if (canGoNext) TextNeutralMuted else DividerNeutral
            )
        }
    }
}

@Composable
private fun MonthPickerDialog(selected: YearMonth, onDismiss: () -> Unit, onPick: (YearMonth) -> Unit) {
    val now = YearMonth.now()
    var year by remember { mutableStateOf(selected.year) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { year-- }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous year", tint = TextNeutralMuted)
                }
                Text(
                    year.toString(),
                    color = TextNeutral,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { year++ }, enabled = year < now.year) {
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next year",
                        tint = if (year < now.year) TextNeutralMuted else DividerNeutral
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..12).chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { monthNumber ->
                            val option = YearMonth.of(year, monthNumber)
                            val isSelected = option == selected
                            val enabled = !option.isAfter(now)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(if (isSelected) EmeraldPrimary else BackgroundNeutral)
                                    .clickable(enabled = enabled) { onPick(option) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    option.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                                    color = when {
                                        isSelected -> CardWhite
                                        enabled -> TextNeutral
                                        else -> DividerNeutral
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = TextSecondary) }
        }
    )
}

@Composable
private fun CashflowTotal(
    amount: String,
    label: String,
    icon: ImageVector,
    iconColor: Color,
    iconBackground: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            moneyText(amount, symbolSize = 16.sp),
            color = TextNeutral,
            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = UrbanistFontFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp, fontFeatureSettings = "tnum")
        )
        Row(
            modifier = Modifier.padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier.size(20.dp).clip(CircleShape).background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(14.dp))
            }
            Text(label, color = TextNeutralMuted, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold))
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

    FormDialog(
        title = "Edit Transaction",
        onDismiss = onDismiss,
        confirmText = "Save",
        onConfirm = { onSave(title, amount, category) },
        confirmEnabled = canSave,
        deleteText = "Delete",
        onDelete = onDelete
    ) {
        FormField(title, { title = it.take(100) }, "Description", label = "Description", icon = Icons.Outlined.EditNote)
        FormField(
            amount,
            { amount = Formatters.cleanAmountInput(it, currency) },
            "0",
            label = "Amount (${Formatters.currencySymbol(currency)})",
            icon = Icons.Outlined.Payments,
            keyboardType = KeyboardType.Decimal
        )
        FormField(category, { category = it.take(50) }, "Category", label = "Category", icon = Icons.Outlined.Category)
    }
}

@Composable
private fun TransactionRow(transaction: Transaction, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                transaction.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
                color = TextNeutral
            )
            Text(
                listOfNotNull(
                    transaction.category,
                    transaction.date,
                    transaction.source.takeIf { it != "MANUAL" }?.uppercase()
                ).joinToString(" · "),
                color = TextNeutralMuted,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
            )
        }
        Text(
            transaction.amount,
            color = if (transaction.isIncome) GreenSuccess else TextNeutral,
            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = UrbanistFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(start = 12.dp)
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
