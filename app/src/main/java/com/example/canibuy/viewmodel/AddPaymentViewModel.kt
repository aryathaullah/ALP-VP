package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AddPaymentUiState(
    val name: String = "",
    val amount: String = "",
    val dueDate: String = "",
    val showPreviewMessage: Boolean = false
)

class AddPaymentViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddPaymentUiState())
    val uiState: StateFlow<AddPaymentUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.value = _uiState.value.copy(name = value)
    }

    fun onAmountChange(value: String) {
        _uiState.value = _uiState.value.copy(amount = value)
    }

    fun onDateChange(value: String) {
        _uiState.value = _uiState.value.copy(dueDate = value)
    }

    fun onSaveClick() {
        _uiState.value = _uiState.value.copy(showPreviewMessage = true)
    }

    fun onCloseMessage() {
        _uiState.value = _uiState.value.copy(showPreviewMessage = false)
    }
}
