package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.repository.CurrencyRate
import com.example.canibuy.repository.CurrencyRepository
import com.example.canibuy.repository.UpcomingPaymentRepository
import com.example.canibuy.model.NewUpcomingPaymentDto
import com.example.canibuy.service.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddPaymentUiState(
    val name: String = "",
    val amount: String = "",
    val dueDate: String = "",
    val status: String = "Planned",
    val iconName: String = "home",
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val currency: CurrencyRate = CurrencyRepository.rate.value
)

class AddPaymentViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddPaymentUiState())
    val uiState: StateFlow<AddPaymentUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value.take(100), errorMessage = null) }
    }

    fun onAmountChange(value: String) {
        _uiState.update { it.copy(amount = Formatters.cleanAmountInput(value, it.currency), errorMessage = null) }
    }

    fun onDateChange(value: String) {
        _uiState.update { it.copy(dueDate = value, errorMessage = null) }
    }

    fun onStatusChange(value: String) {
        _uiState.update { it.copy(status = value) }
    }

    fun onIconChange(value: String) {
        _uiState.update { it.copy(iconName = value) }
    }

    fun onSaveClick(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.isSaving) return
        if (state.name.isBlank() || state.amount.isBlank() || state.dueDate.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please fill in all fields.") }
            return
        }
        val amount = Formatters.inputToRupiah(state.amount, state.currency)?.takeIf { it > 0 }
        if (amount == null) {
            _uiState.update { it.copy(errorMessage = "Enter an amount above ${Formatters.currencySymbol(state.currency)}0.") }
            return
        }
        val dueDate = Formatters.parseDateInput(state.dueDate)
        if (dueDate == null) {
            _uiState.update { it.copy(errorMessage = "Use a date like 20 Dec 2026 or 20/12/2026.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val payment = NewUpcomingPaymentDto(
                name = state.name.trim(),
                amount = amount,
                dueDate = dueDate.toString(),
                status = state.status,
                icon = state.iconName
            )
            runCatching { UpcomingPaymentRepository.create(payment) }.fold(
                onSuccess = {
                    _uiState.update { it.copy(isSaving = false) }
                    onSuccess()
                },
                onFailure = { e -> _uiState.update { it.copy(isSaving = false, errorMessage = e.toUserMessage()) } }
            )
        }
    }
}
