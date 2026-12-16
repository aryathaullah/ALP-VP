package com.example.canibuy.repository

import com.example.canibuy.data.CanIBuyRepository
import com.example.canibuy.model.LoginRequest
import com.example.canibuy.model.RegisterRequest
import com.example.canibuy.service.ApiClient

object AuthRepository {
    private val authService = ApiClient.authService

    var token: String = ""
        private set

    suspend fun login(email: String, password: String) {
        val response = authService.login(LoginRequest(email, password))
        token = "Bearer ${response.accessToken}"
    }

    suspend fun register(name: String, email: String, password: String) {
        val response = authService.register(RegisterRequest(name, email, password))
        token = "Bearer ${response.accessToken}"
    }

    fun logout() {
        token = ""
        CanIBuyRepository.updateProfile(name = "", email = "")
    }
}
