package com.example.canibuy.repository

import com.example.canibuy.service.ApiClient
import com.example.canibuy.model.BudgetTodayDto
import com.example.canibuy.model.SimulationDto
import com.example.canibuy.model.SimulationRequestDto

object BudgetRepository {
    suspend fun today(): BudgetTodayDto = ApiClient.service.budgetToday()

    suspend fun simulate(price: Long): SimulationDto = ApiClient.service.simulate(SimulationRequestDto(price))
}
