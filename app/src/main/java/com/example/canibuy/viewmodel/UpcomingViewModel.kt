package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import com.example.canibuy.data.CanIBuySampleData
import com.example.canibuy.model.UpcomingPayment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UpcomingUiState(
    val payments: List<UpcomingPayment> = CanIBuySampleData.upcomingPayments
)

class UpcomingViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(UpcomingUiState())
    val uiState: StateFlow<UpcomingUiState> = _uiState.asStateFlow()
}
