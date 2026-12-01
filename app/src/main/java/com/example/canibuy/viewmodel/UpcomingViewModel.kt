package com.example.canibuy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.canibuy.data.CanIBuyRepository
import com.example.canibuy.model.UpcomingPayment
import kotlinx.coroutines.flow.*
import java.text.NumberFormat
import java.util.Locale

data class UpcomingUiState(
    val payments: List<UpcomingPayment> = emptyList(),
    val editingPayment: UpcomingPayment? = null,
    val deletingPayment: UpcomingPayment? = null
) {
    val totalSummaryText: String
        get() {
            val total = payments.sumOf { payment ->
                payment.amount.filter { it.isDigit() }.toLongOrNull() ?: 0L
            }
            val formatted = NumberFormat.getInstance(Locale("id", "ID")).format(total)
            return "${payments.size} payments · Rp$formatted"
        }
}

class UpcomingViewModel : ViewModel() {
    private val _editingPayment = MutableStateFlow<UpcomingPayment?>(null)
    private val _deletingPayment = MutableStateFlow<UpcomingPayment?>(null)

    val uiState: StateFlow<UpcomingUiState> = combine(
        CanIBuyRepository.upcomingPayments,
        _editingPayment,
        _deletingPayment
    ) { payments, editing, deleting ->
        UpcomingUiState(
            payments = payments,
            editingPayment = editing,
            deletingPayment = deleting
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UpcomingUiState(payments = CanIBuyRepository.upcomingPayments.value)
    )

    fun onEditClick(payment: UpcomingPayment) {
        _editingPayment.value = payment
    }

    fun onDismissEdit() {
        _editingPayment.value = null
    }

    fun onConfirmEdit(id: Int, title: String, amountDigits: String, date: String, status: String, iconName: String) {
        if (title.isBlank() || amountDigits.isBlank() || date.isBlank()) return
        val numericAmount = amountDigits.filter { it.isDigit() }.toLongOrNull() ?: 0L
        val formattedRupiah = "Rp" + NumberFormat.getInstance(Locale("id", "ID")).format(numericAmount)

        CanIBuyRepository.updatePayment(
            UpcomingPayment(
                id = id,
                title = title.trim(),
                date = date.trim(),
                amount = formattedRupiah,
                status = status,
                iconName = iconName
            )
        )
        _editingPayment.value = null
    }

    fun onDeleteClick(payment: UpcomingPayment) {
        _deletingPayment.value = payment
    }

    fun onDismissDelete() {
        _deletingPayment.value = null
    }

    fun onConfirmDelete() {
        _deletingPayment.value?.let {
            CanIBuyRepository.deletePayment(it.id)
        }
        _deletingPayment.value = null
    }
}