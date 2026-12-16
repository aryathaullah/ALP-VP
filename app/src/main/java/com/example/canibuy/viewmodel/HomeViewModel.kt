package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.model.Transaction
import com.example.canibuy.model.UpcomingPayment
import com.example.canibuy.repository.BudgetRepository
import com.example.canibuy.repository.TransactionRepository
import com.example.canibuy.repository.UpcomingPaymentRepository
import com.example.canibuy.service.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

data class HomeUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val userName: String = "",
    val nextAllowance: String = "-",
    val daysRemaining: String = "-",
    val safeToSpend: String = "-",
    val projectedEndBalance: String = "-",
    val isOnTrack: Boolean = true,
    val upcomingPayments: List<UpcomingPayment> = emptyList(),
    val recentTransactions: List<Transaction> = emptyList(),
    val priceInput: String = "",
    val isChecking: Boolean = false,
    val canIBuy: CanIBuyResult? = null
)

data class CanIBuyResult(
    val verdict: String,
    val title: String,
    val message: String
)

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun loadBudget() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val budget = BudgetRepository.today()
                UpcomingPaymentRepository.refresh()
                TransactionRepository.refreshCashflow()
                val payments = UpcomingPaymentRepository.payments.value.data.orEmpty()
                    .filter { it.status != "Paid" }
                    .map { it.toUi() }
                    .take(3)
                val transactions = TransactionRepository.cashflow.value.data?.recent.orEmpty()
                    .map { it.toUi() }
                    .take(5)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    upcomingPayments = payments,
                    recentTransactions = transactions,
                    userName = budget.userName,
                    nextAllowance = Formatters.displayDate(budget.nextAllowanceDate),
                    daysRemaining = "${budget.daysLeft} days",
                    safeToSpend = Formatters.rupiah(budget.remainingToday),
                    projectedEndBalance = Formatters.rupiah(abs(budget.projectedEndBalance)),
                    isOnTrack = budget.status == "ON_TRACK"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.toUserMessage())
            }
        }
    }

    fun onPriceChange(value: String) {
        _uiState.value = _uiState.value.copy(priceInput = value.filter { it.isDigit() }.take(12), canIBuy = null)
    }

    fun onCheckPrice() {
        val price = _uiState.value.priceInput.toLongOrNull() ?: 0
        if (price <= 0) {
            _uiState.value = _uiState.value.copy(
                canIBuy = CanIBuyResult("ERROR", "Enter a price", "Type how much the item costs.")
            )
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isChecking = true, canIBuy = null)
            val result = try {
                val simulation = BudgetRepository.simulate(price)
                val date = Formatters.displayDate(simulation.nextAllowanceDate)
                when (simulation.verdict) {
                    "SAFE" -> CanIBuyResult(
                        "SAFE",
                        "Yes, you can buy it",
                        "You'll still have ${Formatters.rupiah(simulation.remainingTodayAfter)} left to spend today."
                    )
                    "CAREFUL" -> CanIBuyResult(
                        "CAREFUL",
                        "You can, but be careful",
                        "It's over today's limit. Your daily budget drops to ${Formatters.rupiah(simulation.tomorrowBudget)} until $date."
                    )
                    else -> CanIBuyResult(
                        "NOT_YET",
                        "Not yet",
                        "You'd run out of money before your allowance on $date."
                    )
                }
            } catch (e: Exception) {
                CanIBuyResult("ERROR", "Couldn't check", e.toUserMessage())
            }
            _uiState.value = _uiState.value.copy(isChecking = false, canIBuy = result)
        }
    }
}
