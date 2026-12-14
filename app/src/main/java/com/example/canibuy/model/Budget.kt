package com.example.canibuy.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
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
data class SimulationRequest(
    val price: Long
)

@Serializable
data class Simulation(
    val price: Long,
    val verdict: String,
    val safeToSpendBefore: Long,
    val safeToSpendAfter: Long,
    val projectedEndBalance: Long,
    val nextAllowanceDate: String
)
