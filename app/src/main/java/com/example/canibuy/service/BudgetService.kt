package com.example.canibuy.service

import com.example.canibuy.model.BudgetToday
import retrofit2.http.GET
import retrofit2.http.Header

interface BudgetService {
    @GET("budget/today")
    suspend fun getToday(@Header("Authorization") token: String): BudgetToday
}
