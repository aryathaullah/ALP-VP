package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import com.example.canibuy.data.CanIBuySampleData
import com.example.canibuy.model.UpcomingPayment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class HomeUiState(
    val userName: String = "Arya",
    val availableBalance: String = "Rp3.450.000",
    val nextAllowance: String = "20 Dec 2026",
    val daysRemaining: String = "14 days",
    val safeToSpend: String = "Rp85.000",
    val upcomingTitle: String = "Rent / Kos",
    val upcomingAmount: String = "Rp800.000",
    val upcomingPayments: List<UpcomingPayment> = CanIBuySampleData.upcomingPayments,
    val itemName: String = "",
    val itemPrice: String = "",
    val showResult: Boolean = false
)

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun onItemNameChange(value: String) {
        _uiState.value = _uiState.value.copy(itemName = value, showResult = false)
    }

    fun onItemPriceChange(value: String) {
        _uiState.value = _uiState.value.copy(itemPrice = value, showResult = false)
    }

    fun onCheckPurchase() {
        _uiState.value = _uiState.value.copy(showResult = true)
    }

    fun onCloseResult() {
        _uiState.value = _uiState.value.copy(showResult = false)
    }
}
