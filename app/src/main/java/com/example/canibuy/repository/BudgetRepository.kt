package com.example.canibuy.repository

import com.example.canibuy.service.ApiClient
import com.example.canibuy.model.BudgetTodayDto

/** Balance and bills until the next allowance, from the backend. */
object BudgetRepository {
    suspend fun today(): BudgetTodayDto = ApiClient.service.budgetToday()
}
