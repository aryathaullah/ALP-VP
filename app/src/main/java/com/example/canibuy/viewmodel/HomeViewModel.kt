package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.data.CanIBuySampleData
import com.example.canibuy.data.CashflowState
import com.example.canibuy.data.NotificationTransactionSync
import com.example.canibuy.data.TransactionRepository
import com.example.canibuy.data.remote.CashflowSummaryDto
import com.example.canibuy.data.remote.TransactionDto
import com.example.canibuy.model.UpcomingPayment
import com.example.canibuy.notification.BcaNotificationParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class RecentTransactionUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: String,
    val isIncome: Boolean
)

data class HomeUiState(
    val userName: String = "Arya",
    val availableBalance: String = "Rp0",
    val totalIncome: String = "Rp0",
    val totalExpense: String = "Rp0",
    val recentTransactions: List<RecentTransactionUi> = emptyList(),
    val isCashflowLoading: Boolean = true,
    /** Shown under the cashflow cards when the backend can't be reached. */
    val cashflowMessage: String? = null,
    val nextAllowance: String = "20 Dec 2026",
    val daysRemaining: String = "14 days",
    val safeToSpend: String = "Rp85.000",
    val upcomingTitle: String = "Rent / Kos",
    val upcomingAmount: String = "Rp800.000",
    val upcomingPayments: List<UpcomingPayment> = CanIBuySampleData.upcomingPayments,
    val itemName: String = "",
    val itemPrice: String = "",
    val showResult: Boolean = false
)

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            TransactionRepository.cashflow.collect { state -> _uiState.update { it.withCashflow(state) } }
        }
    }

    /** Reloads the cashflow from the backend and resends any notifications that failed before. */
    fun refresh() {
        NotificationTransactionSync.retryPending()
        viewModelScope.launch { TransactionRepository.refreshCashflow() }
    }

    fun onItemNameChange(value: String) {
        _uiState.value = _uiState.value.copy(itemName = value, showResult = false)
    }

    fun onItemPriceChange(value: String) {
        _uiState.value = _uiState.value.copy(itemPrice = value, showResult = false)
    }

    fun onCheckPurchase() {
        _uiState.value = _uiState.value.copy(showResult = true)
    }

    fun onCloseResult() {
        _uiState.value = _uiState.value.copy(showResult = false)
    }
}

private val recentDateFormat = DateTimeFormatter.ofPattern("dd MMM, HH:mm", Locale.forLanguageTag("id-ID"))

private fun HomeUiState.withCashflow(state: CashflowState): HomeUiState = when (state) {
    CashflowState.Loading -> copy(isCashflowLoading = true, cashflowMessage = null)
    is CashflowState.Ready -> withSummary(state.summary).copy(isCashflowLoading = false, cashflowMessage = null)
    is CashflowState.Error -> (state.lastKnown?.let { withSummary(it) } ?: this)
        .copy(isCashflowLoading = false, cashflowMessage = state.message)
}

private fun HomeUiState.withSummary(summary: CashflowSummaryDto): HomeUiState = copy(
    availableBalance = BcaNotificationParser.formatRupiah(summary.balance),
    totalIncome = BcaNotificationParser.formatRupiah(summary.income),
    totalExpense = BcaNotificationParser.formatRupiah(summary.expense),
    recentTransactions = summary.recent.map { it.toRecentUi() }
)

private fun TransactionDto.toRecentUi(): RecentTransactionUi {
    val isIncome = type == "INCOME"
    val whenText = runCatching {
        OffsetDateTime.parse(date).atZoneSameInstant(ZoneId.systemDefault()).format(recentDateFormat)
    }.getOrDefault("")
    return RecentTransactionUi(
        id = id,
        title = description,
        subtitle = listOf(category, whenText).filter { it.isNotBlank() }.joinToString(" · "),
        amount = (if (isIncome) "+" else "-") + BcaNotificationParser.formatRupiah(amount),
        isIncome = isIncome
    )
}
