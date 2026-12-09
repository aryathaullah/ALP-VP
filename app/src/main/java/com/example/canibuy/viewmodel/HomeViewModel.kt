package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.data.CanIBuySampleData
import com.example.canibuy.model.Simulation
import com.example.canibuy.model.UpcomingPayment
import com.example.canibuy.repository.BudgetRepository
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
    val availableBalance: String = "-",
    val nextAllowance: String = "-",
    val daysRemaining: String = "-",
    val safeToSpend: String = "-",
    val projectedEndBalance: String = "-",
    val isOnTrack: Boolean = true,
    val upcomingPayments: List<UpcomingPayment> = CanIBuySampleData.upcomingPayments,
    val itemName: String = "",
    val itemPrice: String = "",
    val isChecking: Boolean = false,
    val showResult: Boolean = false,
    val resultTitle: String = "",
    val resultMessage: String = ""
)

class HomeViewModel(
    private val repository: BudgetRepository = BudgetRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun loadBudget() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val budget = repository.getToday()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    userName = budget.userName,
                    availableBalance = formatRupiah(budget.balance),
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

    fun onItemNameChange(value: String) {
        _uiState.value = _uiState.value.copy(itemName = value, showResult = false)
    }

    fun onItemPriceChange(value: String) {
        _uiState.value = _uiState.value.copy(itemPrice = value.filter { it.isDigit() }, showResult = false)
    }

    fun onCheckPurchase() {
        val price = _uiState.value.itemPrice.toLongOrNull() ?: return
        if (price <= 0) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isChecking = true)
            try {
                val simulation = repository.simulate(price)
                _uiState.value = _uiState.value.copy(
                    isChecking = false,
                    showResult = true,
                    resultTitle = resultTitle(simulation),
                    resultMessage = resultMessage(simulation)
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isChecking = false,
                    showResult = true,
                    resultTitle = "Couldn't check",
                    resultMessage = "Can't reach the server. Try again later."
                )
            }
        }
    }

    fun onCloseResult() {
        _uiState.value = _uiState.value.copy(showResult = false)
    }

    private fun resultTitle(simulation: Simulation): String {
        return when (simulation.verdict) {
            "SAFE" -> "Safe to buy"
            "CAREFUL" -> "Possible, but be careful"
            else -> "Not yet"
        }
    }

    private fun resultMessage(simulation: Simulation): String {
        val before = formatRupiah(simulation.safeToSpendBefore)
        val after = formatRupiah(simulation.safeToSpendAfter)
        return when (simulation.verdict) {
            "SAFE" -> "It fits today's budget. Your daily budget goes from $before to $after."
            "CAREFUL" -> "You'll still end the cycle with ${formatRupiah(simulation.projectedEndBalance)}, but your daily budget drops to $after."
            else -> "You'd run short before your allowance on ${formatDate(simulation.nextAllowanceDate)}."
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
