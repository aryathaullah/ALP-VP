package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.data.CanIBuyRepository
import com.example.canibuy.data.UserProfile
import com.example.canibuy.model.ProfileRequest
import com.example.canibuy.repository.ProfileRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.*

enum class ProfileEditField {
    USER_INFO, CURRENCY, ALLOWANCE_CYCLE, EMERGENCY_RESERVE
}

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val activeEditField: ProfileEditField? = null
)

class ProfileViewModel(
    private val repository: ProfileRepository = ProfileRepository()
) : ViewModel() {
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

    init {
        viewModelScope.launch {
            try {
                repository.load()
            } catch (e: Exception) {
            }
        }
    }

    private fun save(request: ProfileRequest) {
        viewModelScope.launch {
            try {
                repository.update(request)
            } catch (e: Exception) {
            }
        }
    }

    fun onNotificationChange(value: Boolean) {
        save(ProfileRequest(notificationsEnabled = value))
    }

    fun onOpenEdit(field: ProfileEditField) {
        _activeEditField.value = field
    }

    fun onDismissEdit() {
        _activeEditField.value = null
    }

    fun onSaveUserInfo(name: String, email: String) {
        if (name.isNotBlank() && email.isNotBlank()) {
            save(ProfileRequest(name = name.trim(), email = email.trim()))
        }
        _activeEditField.value = null
    }

    fun onSaveCurrency(currency: String) {
        save(ProfileRequest(currency = currency.substringBefore(" ")))
        _activeEditField.value = null
    }

    fun onSaveAllowanceCycle(cycle: String) {
        val day = cycle.filter { it.isDigit() }.toIntOrNull()
        if (day != null && day in 1..31) {
            save(ProfileRequest(allowanceDay = day))
        }
        _activeEditField.value = null
    }

    fun onSaveEmergencyReserve(amountDigits: String) {
        val numeric = amountDigits.filter { it.isDigit() }.toLongOrNull() ?: 0L
        save(ProfileRequest(emergencyReserve = numeric))
        _activeEditField.value = null
    }
}