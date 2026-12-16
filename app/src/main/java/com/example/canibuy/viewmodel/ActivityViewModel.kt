package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.repository.TransactionRepository
import com.example.canibuy.service.toUserMessage
import com.example.canibuy.model.Transaction
import com.example.canibuy.model.TransactionPatchDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActivityUiState(
    val selectedFilter: String = "All",
    val transactions: List<Transaction> = emptyList(),
    val totalIncome: String = "-",
    val totalExpense: String = "-",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val editing: Transaction? = null,
    /** The transaction the user tapped, asking whether to delete it. */
    val deleting: Transaction? = null
) {
    val visibleTransactions: List<Transaction>
        get() = when (selectedFilter) {
            "Income" -> transactions.filter { it.isIncome }
            "Expense" -> transactions.filter { !it.isIncome }
            else -> transactions
        }
}

class ActivityViewModel : ViewModel() {
    private val filter = MutableStateFlow("All")
    private val editing = MutableStateFlow<Transaction?>(null)
    private val deleting = MutableStateFlow<Transaction?>(null)
    private val dialogs = combine(editing, deleting) { toEdit, toDelete -> toEdit to toDelete }
    private val actionError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ActivityUiState> = combine(
        TransactionRepository.transactions,
        TransactionRepository.cashflow,
        filter,
        dialogs,
        actionError
    ) { list, cashflow, selected, (toEdit, toDelete), error ->
        ActivityUiState(
            selectedFilter = selected,
            transactions = list.data.orEmpty().map { it.toUi() },
            totalIncome = cashflow.data?.let { Formatters.rupiah(it.income) } ?: "-",
            totalExpense = cashflow.data?.let { Formatters.rupiah(it.expense) } ?: "-",
            isLoading = list.isLoading && list.data == null,
            errorMessage = error ?: list.error,
            editing = toEdit,
            deleting = toDelete
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityUiState(isLoading = true))

    fun refresh() {
        viewModelScope.launch { TransactionRepository.refreshTransactions() }
        viewModelScope.launch { TransactionRepository.refreshCashflow() }
    }

    fun onFilterChange(value: String) {
        filter.value = value
    }

    fun onTransactionClick(transaction: Transaction) {
        editing.value = transaction
    }

    fun onDismissEdit() {
        editing.value = null
    }

    fun onConfirmEdit(title: String, amount: String, category: String) {
        val target = editing.value ?: return
        val value = amount.toLongOrNull() ?: return
        editing.value = null
        viewModelScope.launch {
            actionError.value = null
            runCatching {
                TransactionRepository.update(
                    target.id,
                    TransactionPatchDto(amount = value, description = title.trim(), category = category.trim())
                )
            }.onFailure { actionError.value = it.toUserMessage() }
        }
    }

    fun onDeleteFromEdit() {
        deleting.value = editing.value
        editing.value = null
    }

    fun onDismissDelete() {
        deleting.value = null
    }

    fun onConfirmDelete() {
        val target = deleting.value ?: return
        deleting.value = null
        viewModelScope.launch {
            actionError.value = null
            runCatching { TransactionRepository.delete(target.id) }
                .onFailure { actionError.value = it.toUserMessage() }
        }
    }
}
