package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import com.example.canibuy.data.CanIBuySampleData
import com.example.canibuy.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActivityUiState(
    val selectedFilter: String = "All",
    val transactions: List<Transaction> = CanIBuySampleData.transactions
) {
    val visibleTransactions: List<Transaction>
        get() = when (selectedFilter) {
            "Income" -> transactions.filter { it.isIncome }
            "Expense" -> transactions.filter { !it.isIncome }
            else -> transactions
        }
}

class ActivityViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ActivityUiState())
    val uiState: StateFlow<ActivityUiState> = _uiState.asStateFlow()

    fun onFilterChange(value: String) {
        _uiState.value = _uiState.value.copy(selectedFilter = value)
    }
}
