package com.example.canibuy.service

import com.example.canibuy.model.AuthResponse
import com.example.canibuy.model.LoginRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse
}
