package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isRegistered: Boolean = false
)

class RegisterViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.value = _uiState.value.copy(name = value, errorMessage = null)
    }

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(email = value.trim(), errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value, errorMessage = null)
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = value, errorMessage = null)
    }

    fun onRegister() {
        val state = _uiState.value
        val error = when {
            state.name.isBlank() -> "Enter your name."
            !state.email.contains("@") -> "Enter a valid email."
            state.password.length < 9 -> "Password must be at least 9 characters."
            state.confirmPassword != state.password -> "Passwords do not match."
            else -> null
        }
        if (error != null) {
            _uiState.value = state.copy(errorMessage = error)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                AuthRepository.register(state.name.trim(), state.email, state.password)
                _uiState.value = _uiState.value.copy(isLoading = false, isRegistered = true)
            } catch (e: HttpException) {
                val message = if (e.code() == 409) "This email is already registered." else "Please check your details."
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = message)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Can't reach the server. Make sure the backend is running."
                )
            }
        }
    }
}
