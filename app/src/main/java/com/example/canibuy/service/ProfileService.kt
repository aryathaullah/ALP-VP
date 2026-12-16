package com.example.canibuy.service

import com.example.canibuy.model.ProfileRequest
import com.example.canibuy.model.ProfileResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT

interface ProfileService {
    @GET("profile")
    suspend fun get(@Header("Authorization") token: String): ProfileResponse

    @PUT("profile")
    suspend fun update(
        @Header("Authorization") token: String,
        @Body request: ProfileRequest
    ): ProfileResponse
}
