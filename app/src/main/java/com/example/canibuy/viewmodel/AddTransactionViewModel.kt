package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.repository.CurrencyRate
import com.example.canibuy.repository.CurrencyRepository
import com.example.canibuy.repository.TransactionRepository
import com.example.canibuy.model.NewTransactionDto
import com.example.canibuy.model.TransactionType
import com.example.canibuy.service.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class AddTransactionUiState(
    val type: String = "Expense",
    val amount: String = "",
    val description: String = "",
    val category: String = "Food",
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val saved: Boolean = false,
    val currency: CurrencyRate = CurrencyRepository.rate.value
)

class AddTransactionViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    fun onTypeChange(value: String) {
        _uiState.update {
            // Income has its own category so it isn't filed under Food.
            val category = if (value == "Income") "Income" else it.category.takeUnless { c -> c == "Income" } ?: "Food"
            it.copy(type = value, category = category, errorMessage = null)
        }
    }

    fun onAmountChange(value: String) {
        _uiState.update { it.copy(amount = Formatters.cleanAmountInput(value, it.currency), errorMessage = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value.take(200), errorMessage = null) }
    }

    fun onCategoryChange(value: String) {
        _uiState.update { it.copy(category = value) }
    }

    fun onSaveClick() {
        val state = _uiState.value
        if (state.isSaving) return
        val amount = Formatters.inputToRupiah(state.amount, state.currency)
        val error = when {
            amount == null || amount <= 0 -> "Enter an amount."
            state.description.isBlank() -> "Enter a description."
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val transaction = NewTransactionDto(
                type = if (state.type == "Income") TransactionType.INCOME else TransactionType.EXPENSE,
                amount = amount!!,
                description = state.description.trim(),
                category = state.category,
                date = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                source = "MANUAL"
            )
            runCatching { TransactionRepository.create(transaction) }.fold(
                onSuccess = { _uiState.update { it.copy(isSaving = false, saved = true) } },
                onFailure = { e -> _uiState.update { it.copy(isSaving = false, errorMessage = e.toUserMessage()) } }
            )
        }
    }
}
