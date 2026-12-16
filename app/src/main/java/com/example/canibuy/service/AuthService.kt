package com.example.canibuy.service

import com.example.canibuy.model.AuthResponse
import com.example.canibuy.model.LoginRequest
import com.example.canibuy.model.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse
}
