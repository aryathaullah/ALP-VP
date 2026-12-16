package com.example.canibuy.model

import kotlinx.serialization.Serializable

// JSON bodies of the CanIBuy backend (see the backend's src/validations/open-api.ts).
// Amounts are whole Rupiah. Dates are ISO-8601 strings.

@Serializable
data class CredentialsDto(val email: String, val password: String)

@Serializable
data class AuthDto(val accessToken: String)

@Serializable
data class RegistrationDto(val name: String, val email: String, val password: String)

// ---- Transactions ----

@Serializable
data class TransactionDto(
    val id: String,
    val type: String,
    val amount: Long,
    val description: String,
    val category: String,
    val date: String,
    val source: String = "MANUAL",
    val externalId: String? = null
) {
    val isIncome: Boolean get() = type == TransactionType.INCOME
}

object TransactionType {
    const val INCOME = "INCOME"
    const val EXPENSE = "EXPENSE"
}

@Serializable
data class NewTransactionDto(
    val type: String,
    val amount: Long,
    val description: String,
    val category: String,
    val date: String? = null,
    /** "MANUAL", or the id of the bank parser that read the notification (e.g. "bca"). */
    val source: String? = null,
    /** Unique id of the bank notification. The backend saves each externalId only once. */
    val externalId: String? = null
)

@Serializable
data class TransactionPatchDto(
    val type: String? = null,
    val amount: Long? = null,
    val description: String? = null,
    val category: String? = null,
    val date: String? = null
)

@Serializable
data class TransactionListDto(val items: List<TransactionDto>, val total: Int)

@Serializable
data class CashflowSummaryDto(
    val income: Long,
    val expense: Long,
    val balance: Long,
    val count: Int,
    val recent: List<TransactionDto>
)

// ---- Budget prediction ----

@Serializable
data class BudgetTodayDto(
    val userName: String,
    val balance: Long,
    val committed: Long,
    val emergencyReserve: Long,
    val freeMoney: Long,
    val daysLeft: Int,
    val nextAllowanceDate: String,
    val safeToSpendToday: Long,
    val spentToday: Long,
    val remainingToday: Long,
    val predictedSpending: Long,
    val projectedEndBalance: Long,
    val status: String,
    val method: String,
    val trainingDays: Int
)

@Serializable
data class SimulationRequestDto(val price: Long)

@Serializable
data class SimulationDto(
    val price: Long,
    val verdict: String,
    val remainingTodayBefore: Long,
    val remainingTodayAfter: Long,
    val tomorrowBudget: Long,
    val projectedEndBalance: Long,
    val nextAllowanceDate: String
)



// ---- Upcoming payments ----

@Serializable
data class UpcomingPaymentDto(
    val id: String,
    val name: String,
    val amount: Long,
    val dueDate: String,
    val status: String,
    val icon: String
)

@Serializable
data class UpcomingPaymentListDto(
    val items: List<UpcomingPaymentDto>,
    val total: Int,
    val totalAmount: Long
)

@Serializable
data class NewUpcomingPaymentDto(
    val name: String,
    val amount: Long,
    /** "2026-12-20" */
    val dueDate: String,
    val status: String,
    val icon: String
)

@Serializable
data class UpcomingPaymentPatchDto(
    val name: String? = null,
    val amount: Long? = null,
    val dueDate: String? = null,
    val status: String? = null,
    val icon: String? = null
)

// ---- Profile ----

@Serializable
data class ProfileDto(
    val id: String,
    val email: String,
    val name: String,
    val currency: String,
    val allowanceDay: Int,
    val emergencyReserve: Long,
    val notificationsEnabled: Boolean
)

@Serializable
data class ProfilePatchDto(
    val name: String? = null,
    val email: String? = null,
    val currency: String? = null,
    val allowanceDay: Int? = null,
    val emergencyReserve: Long? = null,
    val notificationsEnabled: Boolean? = null
)

@Serializable
data class ExchangeRateDto(
    val date: String,
    val base: String,
    val quote: String,
    val rate: Double
)
