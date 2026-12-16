package com.example.canibuy.service

import com.example.canibuy.model.TransactionResponse
import retrofit2.http.GET
import retrofit2.http.Header

interface TransactionService {
    @GET("transactions")
    suspend fun getAll(@Header("Authorization") token: String): List<TransactionResponse>
}
