package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.repository.CurrencyRate
import com.example.canibuy.repository.CurrencyRepository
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
import java.time.YearMonth

data class ActivityUiState(
    val selectedFilter: String = "All",
    val month: YearMonth = YearMonth.now(),
    val transactions: List<Transaction> = emptyList(),
    val totalIncome: String = "-",
    val totalExpense: String = "-",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val editing: Transaction? = null,
    /** The transaction the user tapped, asking whether to delete it. */
    val deleting: Transaction? = null,
    val currency: CurrencyRate = CurrencyRate()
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
    private val month = MutableStateFlow(YearMonth.now())
    private val selection = combine(filter, month) { selected, shownMonth -> selected to shownMonth }
    private val editing = MutableStateFlow<Transaction?>(null)
    private val deleting = MutableStateFlow<Transaction?>(null)
    private val dialogs = combine(editing, deleting) { toEdit, toDelete -> toEdit to toDelete }
    private val transactions = combine(TransactionRepository.transactions, CurrencyRepository.rate) { list, currency -> list to currency }
    private val actionError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ActivityUiState> = combine(
        transactions,
        TransactionRepository.monthSummary,
        selection,
        dialogs,
        actionError
    ) { (list, currency), cashflow, (selected, shownMonth), (toEdit, toDelete), error ->
        ActivityUiState(
            selectedFilter = selected,
            month = shownMonth,
            transactions = list.data.orEmpty().map { it.toUi(currency) },
            totalIncome = cashflow.data?.let { Formatters.money(it.income, currency) } ?: "-",
            totalExpense = cashflow.data?.let { Formatters.money(it.expense, currency) } ?: "-",
            isLoading = list.isLoading && list.data == null,
            errorMessage = error ?: list.error,
            editing = toEdit,
            deleting = toDelete,
            currency = currency
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityUiState(isLoading = true))

    fun refresh() {
        viewModelScope.launch { TransactionRepository.refreshTransactions(month.value) }
        viewModelScope.launch { TransactionRepository.refreshMonthSummary(month.value) }
    }

    fun onMonthChange(value: YearMonth) {
        if (value.isAfter(YearMonth.now()) || value == month.value) return
        month.value = value
        refresh()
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
        val value = Formatters.inputToRupiah(amount, CurrencyRepository.rate.value, target.amountValue)?.takeIf { it > 0 } ?: return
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
