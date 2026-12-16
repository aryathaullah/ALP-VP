package com.example.canibuy.service

import com.example.canibuy.model.PaymentResponse
import retrofit2.http.GET
import retrofit2.http.Header

interface PaymentService {
    @GET("payments")
    suspend fun getAll(@Header("Authorization") token: String): List<PaymentResponse>
}
