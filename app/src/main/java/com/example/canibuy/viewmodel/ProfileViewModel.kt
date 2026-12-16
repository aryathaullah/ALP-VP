package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.repository.CurrencyRate
import com.example.canibuy.repository.CurrencyRepository
import com.example.canibuy.repository.ProfileRepository
import com.example.canibuy.model.ProfileDto
import com.example.canibuy.model.ProfilePatchDto
import com.example.canibuy.service.toUserMessage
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
    val notificationsEnabled: Boolean = true,
    val emergencyReserveInput: String = "",
    val currencyRate: CurrencyRate = CurrencyRate()
)

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val activeEditField: ProfileEditField? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/** Currency codes the backend stores, and how the screen names them. */
val currencyNames = mapOf(
    "IDR" to "IDR (Rupiah)",
    "USD" to "USD (US Dollar)",
    "SGD" to "SGD (Singapore Dollar)",
    "TWD" to "TWD (Taiwan Dollar)",
    "CNY" to "CNY (Chinese Yuan)",
    "AUD" to "AUD (Australian Dollar)"
)

private fun ProfileDto.toUi(rate: CurrencyRate) = UserProfile(
    name = name.ifBlank { "Your name" },
    email = email,
    currency = (currencyNames[currency] ?: currency) +
        if (rate.unavailable == currency) " · rate unavailable, showing ${rate.code}" else "",
    allowanceCycle = Formatters.allowanceCycle(allowanceDay),
    emergencyReserve = Formatters.money(emergencyReserve, rate),
    emergencyReserveInput = Formatters.amountInput(emergencyReserve, rate),
    currencyRate = rate,
    notificationsEnabled = notificationsEnabled
)

class ProfileViewModel : ViewModel() {
    private val _activeEditField = MutableStateFlow<ProfileEditField?>(null)
    private val _actionError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProfileUiState> = combine(
        ProfileRepository.profile,
        _activeEditField,
        _actionError,
        CurrencyRepository.rate
    ) { profile, editField, actionError, rate ->
        ProfileUiState(
            profile = profile.data?.toUi(rate) ?: UserProfile(),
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
        val original = ProfileRepository.profile.value.data?.emergencyReserve
        save(ProfilePatchDto(emergencyReserve = Formatters.inputToRupiah(amountDigits, CurrencyRepository.rate.value, original) ?: 0L))
        _activeEditField.value = null
    }

    private fun save(patch: ProfilePatchDto) {
        viewModelScope.launch {
            _actionError.value = null
            runCatching { ProfileRepository.update(patch) }.onFailure { _actionError.value = it.toUserMessage() }
        }
    }
}
