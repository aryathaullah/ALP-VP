package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.data.CanIBuyRepository
import com.example.canibuy.data.UserProfile
import kotlinx.coroutines.flow.*
import java.text.NumberFormat
import java.util.Locale

enum class ProfileEditField {
    USER_INFO, CURRENCY, ALLOWANCE_CYCLE, EMERGENCY_RESERVE
}

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val activeEditField: ProfileEditField? = null
)

class ProfileViewModel : ViewModel() {
    private val _activeEditField = MutableStateFlow<ProfileEditField?>(null)

    val uiState: StateFlow<ProfileUiState> = combine(
        CanIBuyRepository.userProfile,
        _activeEditField
    ) { profile, editField ->
        ProfileUiState(
            profile = profile,
            activeEditField = editField
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(profile = CanIBuyRepository.userProfile.value)
    )

    fun onNotificationChange(value: Boolean) {
        CanIBuyRepository.updateProfile(notificationsEnabled = value)
    }

    fun onOpenEdit(field: ProfileEditField) {
        _activeEditField.value = field
    }

    fun onDismissEdit() {
        _activeEditField.value = null
    }

    fun onSaveUserInfo(name: String, email: String) {
        if (name.isNotBlank() && email.isNotBlank()) {
            CanIBuyRepository.updateProfile(name = name.trim(), email = email.trim())
        }
        _activeEditField.value = null
    }

    fun onSaveCurrency(currency: String) {
        CanIBuyRepository.updateProfile(currency = currency)
        _activeEditField.value = null
    }

    fun onSaveAllowanceCycle(cycle: String) {
        if (cycle.isNotBlank()) {
            CanIBuyRepository.updateProfile(allowanceCycle = cycle.trim())
        }
        _activeEditField.value = null
    }

    fun onSaveEmergencyReserve(amountDigits: String) {
        val numeric = amountDigits.filter { it.isDigit() }.toLongOrNull() ?: 0L
        val formatted = "Rp" + NumberFormat.getInstance(Locale("id", "ID")).format(numeric)
        CanIBuyRepository.updateProfile(emergencyReserve = formatted)
        _activeEditField.value = null
    }
}