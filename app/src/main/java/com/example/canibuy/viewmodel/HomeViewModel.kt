package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.model.Transaction
import com.example.canibuy.model.UpcomingPayment
import com.example.canibuy.repository.BudgetRepository
import com.example.canibuy.repository.PaymentRepository
import com.example.canibuy.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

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

class HomeViewModel(
    private val repository: BudgetRepository = BudgetRepository(),
    private val paymentRepository: PaymentRepository = PaymentRepository(),
    private val transactionRepository: TransactionRepository = TransactionRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun loadBudget() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val budget = repository.getToday()
                val payments = paymentRepository.getUpcoming().take(3)
                val transactions = transactionRepository.getRecent().take(5)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    upcomingPayments = payments,
                    recentTransactions = transactions,
                    userName = budget.userName,
                    nextAllowance = formatDate(budget.nextAllowanceDate),
                    daysRemaining = "${budget.daysLeft} days",
                    safeToSpend = formatRupiah(budget.remainingToday),
                    projectedEndBalance = formatRupiah(kotlin.math.abs(budget.projectedEndBalance)),
                    isOnTrack = budget.status == "ON_TRACK"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Can't reach the server. Make sure the backend is running."
                )
            }
        }
    }

    private fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
        val sign = if (amount < 0) "-" else ""
        return "${sign}Rp${formatter.format(kotlin.math.abs(amount))}"
    }

    private fun formatDate(isoDate: String): String {
        val date = Instant.parse(isoDate).atZone(ZoneId.systemDefault()).toLocalDate()
        return date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH))
    }
}
