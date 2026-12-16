package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.repository.CurrencyRate
import com.example.canibuy.repository.CurrencyRepository
import com.example.canibuy.repository.UpcomingPaymentRepository
import com.example.canibuy.model.UpcomingPaymentPatchDto
import com.example.canibuy.service.toUserMessage
import com.example.canibuy.model.UpcomingPayment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UpcomingUiState(
    val payments: List<UpcomingPayment> = emptyList(),
    val editingPayment: UpcomingPayment? = null,
    val deletingPayment: UpcomingPayment? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currency: CurrencyRate = CurrencyRate()
) {
    val totalSummaryText: String
        get() = "${payments.size} payments · ${Formatters.money(payments.sumOf { it.amountValue }, currency)}"
}

class UpcomingViewModel : ViewModel() {
    private val _editingPayment = MutableStateFlow<UpcomingPayment?>(null)
    private val _deletingPayment = MutableStateFlow<UpcomingPayment?>(null)
    private val _actionError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<UpcomingUiState> = combine(
        UpcomingPaymentRepository.payments,
        _editingPayment,
        _deletingPayment,
        _actionError,
        CurrencyRepository.rate
    ) { payments, editing, deleting, actionError, currency ->
        UpcomingUiState(
            currency = currency,
            payments = payments.data.orEmpty().map { it.toUi(currency) },
            editingPayment = editing,
            deletingPayment = deleting,
            isLoading = payments.isLoading && payments.data == null,
            errorMessage = actionError ?: payments.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UpcomingUiState(isLoading = true)
    )

    fun refresh() {
        viewModelScope.launch { UpcomingPaymentRepository.refresh() }
    }

    fun onEditClick(payment: UpcomingPayment) {
        _actionError.value = null
        _editingPayment.value = payment
    }

    fun onDismissEdit() {
        _editingPayment.value = null
    }

    fun onConfirmEdit(id: String, title: String, amountDigits: String, date: String, status: String, iconName: String) {
        val currency = CurrencyRepository.rate.value
        val original = _editingPayment.value?.takeIf { it.id == id }?.amountValue
        val amount = Formatters.inputToRupiah(amountDigits, currency, original)?.takeIf { it > 0 }
        val dueDate = Formatters.parseDateInput(date)
        when {
            title.isBlank() || amount == null -> {
                _actionError.value = "Enter a name and an amount above ${Formatters.currencySymbol(currency)}0."
                return
            }
            dueDate == null -> {
                _actionError.value = "Use a date like 20 Dec 2026 or 20/12/2026."
                return
            }
        }
        _editingPayment.value = null
        viewModelScope.launch {
            _actionError.value = null
            runCatching {
                UpcomingPaymentRepository.update(
                    id,
                    UpcomingPaymentPatchDto(
                        name = title.trim(),
                        amount = amount,
                        dueDate = dueDate.toString(),
                        status = status,
                        icon = iconName
                    )
                )
            }.onFailure { _actionError.value = it.toUserMessage() }
        }
    }

    fun onDeleteClick(payment: UpcomingPayment) {
        _actionError.value = null
        _deletingPayment.value = payment
    }

    fun onDismissDelete() {
        _deletingPayment.value = null
    }

    fun onConfirmDelete() {
        val target = _deletingPayment.value ?: return
        _deletingPayment.value = null
        viewModelScope.launch {
            _actionError.value = null
            runCatching { UpcomingPaymentRepository.delete(target.id) }
                .onFailure { _actionError.value = it.toUserMessage() }
        }
    }
}
