package com.example.canibuy.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

@Serializable
data class AuthResponse(
    val accessToken: String
)

@Serializable
data class BudgetToday(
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
data class PaymentResponse(
    val id: String,
    val name: String,
    val amount: Long,
    val dueDate: String,
    val status: String,
    val icon: String
)

@Serializable
data class ProfileResponse(
    val name: String,
    val email: String,
    val currency: String,
    val allowanceDay: Int,
    val emergencyReserve: Long,
    val notificationsEnabled: Boolean
)

@Serializable
data class ProfileRequest(
    val name: String? = null,
    val email: String? = null,
    val currency: String? = null,
    val allowanceDay: Int? = null,
    val emergencyReserve: Long? = null,
    val notificationsEnabled: Boolean? = null
)

@Serializable
data class TransactionResponse(
    val id: String,
    val type: String,
    val amount: Long,
    val description: String,
    val category: String,
    val date: String
)
