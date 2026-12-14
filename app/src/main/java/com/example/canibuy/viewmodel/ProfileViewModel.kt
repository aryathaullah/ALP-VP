package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.data.ProfileRepository
import com.example.canibuy.data.remote.ProfileDto
import com.example.canibuy.data.remote.ProfilePatchDto
import com.example.canibuy.data.remote.toUserMessage
import com.example.canibuy.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ProfileEditField {
    USER_INFO, CURRENCY, ALLOWANCE_CYCLE, EMERGENCY_RESERVE
}

/** What the Profile screen shows, already formatted. */
data class UserProfile(
    val name: String = "",
    val email: String = "",
    val currency: String = "IDR (Rupiah)",
    val allowanceCycle: String = "-",
    val emergencyReserve: String = "-",
    val notificationsEnabled: Boolean = true
)

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val activeEditField: ProfileEditField? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/** Currency codes the backend stores, and how the screen names them. */
private val currencyNames = mapOf(
    "IDR" to "IDR (Rupiah)",
    "USD" to "USD (US Dollar)",
    "SGD" to "SGD (Singapore Dollar)"
)

private fun ProfileDto.toUi() = UserProfile(
    name = name.ifBlank { "Your name" },
    email = email,
    currency = currencyNames[currency] ?: currency,
    allowanceCycle = Formatters.allowanceCycle(allowanceDay),
    emergencyReserve = Formatters.rupiah(emergencyReserve),
    notificationsEnabled = notificationsEnabled
)

class ProfileViewModel : ViewModel() {
    private val _activeEditField = MutableStateFlow<ProfileEditField?>(null)
    private val _actionError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProfileUiState> = combine(
        ProfileRepository.profile,
        _activeEditField,
        _actionError
    ) { profile, editField, actionError ->
        ProfileUiState(
            profile = profile.data?.toUi() ?: UserProfile(),
            activeEditField = editField,
            isLoading = profile.isLoading && profile.data == null,
            errorMessage = actionError ?: profile.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(isLoading = true)
    )

    fun refresh() {
        viewModelScope.launch { ProfileRepository.refresh() }
    }

    fun onNotificationChange(value: Boolean) = save(ProfilePatchDto(notificationsEnabled = value))

    fun onOpenEdit(field: ProfileEditField) {
        _actionError.value = null
        _activeEditField.value = field
    }

    fun onDismissEdit() {
        _activeEditField.value = null
    }

    fun onSaveUserInfo(name: String, email: String) {
        if (name.isBlank() || email.isBlank()) {
            _actionError.value = "Name and email can't be empty."
        } else {
            save(ProfilePatchDto(name = name.trim(), email = email.trim()))
        }
        _activeEditField.value = null
    }

    fun onSaveCurrency(currency: String) {
        save(ProfilePatchDto(currency = currency.take(3).uppercase()))
        _activeEditField.value = null
    }

    fun onSaveAllowanceCycle(cycle: String) {
        val day = Formatters.parseAllowanceDay(cycle)
        if (day == null) {
            _actionError.value = "Enter the day of the month your allowance arrives (1-31)."
        } else {
            save(ProfilePatchDto(allowanceDay = day))
        }
        _activeEditField.value = null
    }

    fun onSaveEmergencyReserve(amountDigits: String) {
        save(ProfilePatchDto(emergencyReserve = Formatters.digitsToAmount(amountDigits) ?: 0L))
        _activeEditField.value = null
    }

    private fun save(patch: ProfilePatchDto) {
        viewModelScope.launch {
            _actionError.value = null
            runCatching { ProfileRepository.update(patch) }.onFailure { _actionError.value = it.toUserMessage() }
        }
    }
}
