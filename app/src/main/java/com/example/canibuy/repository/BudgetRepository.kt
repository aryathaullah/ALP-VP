package com.example.canibuy.repository

import com.example.canibuy.BuildConfig
import com.example.canibuy.model.BudgetToday
import com.example.canibuy.model.LoginRequest
import com.example.canibuy.model.Simulation
import com.example.canibuy.model.SimulationRequest
import com.example.canibuy.service.ApiClient

class BudgetRepository {
    private val authService = ApiClient.authService
    private val budgetService = ApiClient.budgetService

    private suspend fun token(): String {
        val response = authService.login(LoginRequest(BuildConfig.DEMO_EMAIL, BuildConfig.DEMO_PASSWORD))
        return "Bearer ${response.accessToken}"
    }

    suspend fun getToday(): BudgetToday {
        return budgetService.getToday(token())
    }

    suspend fun simulate(price: Long): Simulation {
        return budgetService.simulate(token(), SimulationRequest(price))
    }
}
