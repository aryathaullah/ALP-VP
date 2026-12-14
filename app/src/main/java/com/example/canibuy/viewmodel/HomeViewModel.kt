package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.data.BudgetRepository
import com.example.canibuy.data.NotificationTransactionSync
import com.example.canibuy.data.RemoteData
import com.example.canibuy.data.TransactionRepository
import com.example.canibuy.data.UpcomingPaymentRepository
import com.example.canibuy.data.remote.BudgetTodayDto
import com.example.canibuy.data.remote.CashflowSummaryDto
import com.example.canibuy.data.remote.SimulationDto
import com.example.canibuy.data.remote.toUserMessage
import com.example.canibuy.model.UpcomingPayment
import com.example.canibuy.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecentTransactionUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: String,
    val isIncome: Boolean
)

data class HomeUiState(
    val userName: String = "",
    val availableBalance: String = "-",
    val totalIncome: String = "-",
    val totalExpense: String = "-",
    val recentTransactions: List<RecentTransactionUi> = emptyList(),
    val isCashflowLoading: Boolean = true,
    /** Shown under the cashflow cards when the backend can't be reached. */
    val cashflowMessage: String? = null,
    // Budget prediction (GET /budget/today)
    val isBudgetLoading: Boolean = false,
    val budgetError: String? = null,
    val nextAllowance: String = "-",
    val daysRemaining: String = "-",
    val safeToSpend: String = "-",
    val projectedEndBalance: String = "-",
    val isOnTrack: Boolean = true,
    // Upcoming payments
    val upcomingPayments: List<UpcomingPayment> = emptyList(),
    // "Can I buy this?" (POST /budget/simulate)
    val itemName: String = "",
    val itemPrice: String = "",
    val isChecking: Boolean = false,
    val showResult: Boolean = false,
    val resultTitle: String = "",
    val resultMessage: String = ""
)

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            TransactionRepository.cashflow.collect { state -> _uiState.update { it.withCashflow(state) } }
        }
        viewModelScope.launch {
            UpcomingPaymentRepository.payments.collect { state ->
                state.data?.let { items -> _uiState.update { it.copy(upcomingPayments = items.take(4).map { p -> p.toUi() }) } }
            }
        }
    }

    /** Reloads everything on Home and resends notifications that failed to sync before. */
    fun refresh() {
        NotificationTransactionSync.retryPending()
        viewModelScope.launch { TransactionRepository.refreshCashflow() }
        viewModelScope.launch { UpcomingPaymentRepository.refresh() }
        loadBudget()
    }

    fun loadBudget() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBudgetLoading = true, budgetError = null) }
            runCatching { BudgetRepository.today() }.fold(
                onSuccess = { budget -> _uiState.update { it.withBudget(budget) } },
                onFailure = { e -> _uiState.update { it.copy(isBudgetLoading = false, budgetError = e.toUserMessage()) } }
            )
        }
    }

    fun onItemNameChange(value: String) {
        _uiState.update { it.copy(itemName = value, showResult = false) }
    }

    fun onItemPriceChange(value: String) {
        _uiState.update { it.copy(itemPrice = value.filter { c -> c.isDigit() }.take(15), showResult = false) }
    }

    fun onCheckPurchase() {
        val price = Formatters.digitsToAmount(_uiState.value.itemPrice)
        if (price == null || price <= 0) {
            _uiState.update {
                it.copy(showResult = true, resultTitle = "Enter a price", resultMessage = "Type how much it costs, in Rupiah.")
            }
            return
        }
        if (_uiState.value.isChecking) return

        viewModelScope.launch {
            _uiState.update { it.copy(isChecking = true) }
            runCatching { BudgetRepository.simulate(price) }.fold(
                onSuccess = { simulation ->
                    _uiState.update {
                        it.copy(
                            isChecking = false,
                            showResult = true,
                            resultTitle = resultTitle(simulation),
                            resultMessage = resultMessage(simulation)
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(isChecking = false, showResult = true, resultTitle = "Couldn't check", resultMessage = e.toUserMessage())
                    }
                }
            )
        }
    }

    fun onCloseResult() {
        _uiState.update { it.copy(showResult = false) }
    }

    private fun resultTitle(simulation: SimulationDto): String = when (simulation.verdict) {
        "SAFE" -> "Safe to buy"
        "CAREFUL" -> "Possible, but be careful"
        else -> "Not yet"
    }

    private fun resultMessage(simulation: SimulationDto): String {
        val before = Formatters.rupiah(simulation.safeToSpendBefore)
        val after = Formatters.rupiah(simulation.safeToSpendAfter)
        return when (simulation.verdict) {
            "SAFE" -> "It fits today's budget. Your daily budget goes from $before to $after."
            "CAREFUL" -> "You'll still end the cycle with ${Formatters.rupiah(simulation.projectedEndBalance)}, but your daily budget drops to $after."
            else -> "You'd run short before your allowance on ${Formatters.displayDate(simulation.nextAllowanceDate)}."
        }
    }
}

private fun HomeUiState.withBudget(budget: BudgetTodayDto): HomeUiState = copy(
    isBudgetLoading = false,
    budgetError = null,
    userName = budget.userName,
    nextAllowance = Formatters.displayDate(budget.nextAllowanceDate),
    daysRemaining = if (budget.daysLeft == 1) "1 day" else "${budget.daysLeft} days",
    safeToSpend = Formatters.rupiah(budget.remainingToday),
    projectedEndBalance = Formatters.rupiah(kotlin.math.abs(budget.projectedEndBalance)),
    isOnTrack = budget.status == "ON_TRACK"
)

private fun HomeUiState.withCashflow(state: RemoteData<CashflowSummaryDto>): HomeUiState {
    val withData = state.data?.let { withSummary(it) } ?: this
    return withData.copy(
        isCashflowLoading = state.isLoading && state.data == null,
        cashflowMessage = state.error
    )
}

private fun HomeUiState.withSummary(summary: CashflowSummaryDto): HomeUiState = copy(
    availableBalance = Formatters.rupiah(summary.balance),
    totalIncome = Formatters.rupiah(summary.income),
    totalExpense = Formatters.rupiah(summary.expense),
    recentTransactions = summary.recent.map { dto ->
        val t = dto.toUi()
        RecentTransactionUi(
            id = t.id,
            title = t.title,
            subtitle = listOf(t.category, t.date).filter { it.isNotBlank() }.joinToString(" · "),
            amount = t.amount,
            isIncome = t.isIncome
        )
    }
)
