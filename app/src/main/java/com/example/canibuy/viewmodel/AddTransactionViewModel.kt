package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AddTransactionUiState(
    val type: String = "Expense",
    val amount: String = "",
    val description: String = "",
    val category: String = "Food",
    val showPreviewMessage: Boolean = false
)

class AddTransactionViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    fun onTypeChange(value: String) {
        _uiState.value = _uiState.value.copy(type = value)
    }

    fun onAmountChange(value: String) {
        _uiState.value = _uiState.value.copy(amount = value)
    }

    fun onDescriptionChange(value: String) {
        _uiState.value = _uiState.value.copy(description = value)
    }

    fun onCategoryChange(value: String) {
        _uiState.value = _uiState.value.copy(category = value)
    }

    fun onSaveClick() {
        _uiState.value = _uiState.value.copy(showPreviewMessage = true)
    }

    fun onCloseMessage() {
        _uiState.value = _uiState.value.copy(showPreviewMessage = false)
    }
}
