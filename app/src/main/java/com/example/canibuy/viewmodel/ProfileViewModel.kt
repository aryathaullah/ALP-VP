package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ProfileUiState(
    val name: String = "Arya Athaulllah Rafi",
    val email: String = "aathaullah@student.ciputra.ac.id",
    val currency: String = "IDR (Rupiah)",
    val allowanceCycle: String = "Every 20th",
    val emergencyReserve: String = "Rp500.000",
    val notificationsEnabled: Boolean = true
)

class ProfileViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun onNotificationChange(value: Boolean) {
        _uiState.value = _uiState.value.copy(notificationsEnabled = value)
    }
}
