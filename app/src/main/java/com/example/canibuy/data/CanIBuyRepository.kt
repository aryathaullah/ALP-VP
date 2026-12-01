package com.example.canibuy.data

import com.example.canibuy.model.UpcomingPayment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class UserProfile(
    val name: String = "Arya Athaulllah Rafi",
    val email: String = "aathaullah@student.ciputra.ac.id",
    val currency: String = "IDR (Rupiah)",
    val allowanceCycle: String = "Every 20th",
    val emergencyReserve: String = "Rp500.000",
    val notificationsEnabled: Boolean = true
)

object CanIBuyRepository {
    private val _upcomingPayments = MutableStateFlow(CanIBuySampleData.upcomingPayments)
    val upcomingPayments: StateFlow<List<UpcomingPayment>> = _upcomingPayments.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    // UPCOMING PAYMENTS CRUD
    fun addPayment(title: String, date: String, amount: String, status: String, iconName: String) {
        _upcomingPayments.update { currentList ->
            val nextId = (currentList.maxOfOrNull { it.id } ?: 0) + 1
            val formattedAmount = if (amount.startsWith("Rp")) amount else "Rp$amount"
            currentList + UpcomingPayment(
                id = nextId,
                title = title,
                date = date,
                amount = formattedAmount,
                status = status,
                iconName = iconName
            )
        }
    }

    fun updatePayment(updated: UpcomingPayment) {
        _upcomingPayments.update { currentList ->
            currentList.map { if (it.id == updated.id) updated else it }
        }
    }

    fun deletePayment(id: Int) {
        _upcomingPayments.update { currentList ->
            currentList.filterNot { it.id == id }
        }
    }

    // PROFILE READ & UPDATE
    fun updateProfile(
        name: String? = null,
        email: String? = null,
        currency: String? = null,
        allowanceCycle: String? = null,
        emergencyReserve: String? = null,
        notificationsEnabled: Boolean? = null
    ) {
        _userProfile.update { current ->
            current.copy(
                name = name ?: current.name,
                email = email ?: current.email,
                currency = currency ?: current.currency,
                allowanceCycle = allowanceCycle ?: current.allowanceCycle,
                emergencyReserve = emergencyReserve ?: current.emergencyReserve,
                notificationsEnabled = notificationsEnabled ?: current.notificationsEnabled
            )
        }
    }
}