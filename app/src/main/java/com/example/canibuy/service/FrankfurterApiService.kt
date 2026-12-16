package com.example.canibuy.service

import com.example.canibuy.model.ExchangeRateDto
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface FrankfurterApiService {
    @GET("v2/rates")
    suspend fun rates(@Query("base") base: String, @Query("quotes") quotes: String): List<ExchangeRateDto>
}

object FrankfurterClient {
    val service: FrankfurterApiService = Retrofit.Builder()
        .baseUrl("https://api.frankfurter.dev/")
        .addConverterFactory(ApiClient.json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(FrankfurterApiService::class.java)
}
