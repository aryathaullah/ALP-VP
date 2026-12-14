package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import com.example.canibuy.data.CanIBuyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.NumberFormat
import java.util.Locale

data class AddPaymentUiState(
    val name: String = "",
    val amount: String = "",
    val dueDate: String = "",
    val status: String = "Planned",
    val iconName: String = "home",
    val errorMessage: String? = null
)

class AddPaymentViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddPaymentUiState())
    val uiState: StateFlow<AddPaymentUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.value = _uiState.value.copy(name = value, errorMessage = null)
    }

    fun onAmountChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _uiState.value = _uiState.value.copy(amount = digitsOnly, errorMessage = null)
    }

    fun onDateChange(value: String) {
        _uiState.value = _uiState.value.copy(dueDate = value, errorMessage = null)
    }

    fun onStatusChange(value: String) {
        _uiState.value = _uiState.value.copy(status = value)
    }

    fun onIconChange(value: String) {
        _uiState.value = _uiState.value.copy(iconName = value)
    }

    fun onSaveClick(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.name.isBlank() || state.amount.isBlank() || state.dueDate.isBlank()) {
            _uiState.value = state.copy(errorMessage = "Please fill in all fields.")
            return
        }

        val numericAmount = state.amount.toLongOrNull() ?: 0L
        val formattedRupiah = "Rp" + NumberFormat.getInstance(Locale("id", "ID")).format(numericAmount)

        CanIBuyRepository.addPayment(
            title = state.name.trim(),
            date = state.dueDate.trim(),
            amount = formattedRupiah,
            status = state.status,
            iconName = state.iconName
        )
        onSuccess()
    }
}