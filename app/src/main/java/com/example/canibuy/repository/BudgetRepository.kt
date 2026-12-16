package com.example.canibuy.repository

import com.example.canibuy.model.BudgetToday
import com.example.canibuy.service.ApiClient

class BudgetRepository {
    private val budgetService = ApiClient.budgetService

    suspend fun getToday(): BudgetToday {
        return budgetService.getToday(AuthRepository.token)
    }
}
