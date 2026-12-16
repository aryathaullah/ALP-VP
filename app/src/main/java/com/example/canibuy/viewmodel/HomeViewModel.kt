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
    val recentTransactions: List<Transaction> = emptyList()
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
}
