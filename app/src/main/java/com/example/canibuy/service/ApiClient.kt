package com.example.canibuy.service

import com.example.canibuy.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object ApiClient {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val authService: AuthService = retrofit.create(AuthService::class.java)
    val budgetService: BudgetService = retrofit.create(BudgetService::class.java)
    val paymentService: PaymentService = retrofit.create(PaymentService::class.java)
    val transactionService: TransactionService = retrofit.create(TransactionService::class.java)
    val profileService: ProfileService = retrofit.create(ProfileService::class.java)
}
