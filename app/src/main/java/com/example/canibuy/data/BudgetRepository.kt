package com.example.canibuy.data

import com.example.canibuy.data.remote.ApiClient
import com.example.canibuy.data.remote.BudgetTodayDto
import com.example.canibuy.data.remote.SimulationDto
import com.example.canibuy.data.remote.SimulationRequestDto

/** The backend's safe-to-spend prediction and the "Can I buy this?" check. */
object BudgetRepository {
    suspend fun today(): BudgetTodayDto = ApiClient.service.budgetToday()

    suspend fun simulate(price: Long): SimulationDto = ApiClient.service.simulate(SimulationRequestDto(price))
}
