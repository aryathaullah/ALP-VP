package com.example.canibuy.service

import com.example.canibuy.model.BudgetToday
import com.example.canibuy.model.Simulation
import com.example.canibuy.model.SimulationRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface BudgetService {
    @GET("budget/today")
    suspend fun getToday(@Header("Authorization") token: String): BudgetToday

    @POST("budget/simulate")
    suspend fun simulate(
        @Header("Authorization") token: String,
        @Body request: SimulationRequest
    ): Simulation
}
