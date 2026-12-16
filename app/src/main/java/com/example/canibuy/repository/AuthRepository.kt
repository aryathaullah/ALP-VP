package com.example.canibuy.repository

import com.example.canibuy.model.CredentialsDto
import com.example.canibuy.model.RegistrationDto
import com.example.canibuy.service.ApiClient
import com.example.canibuy.service.Session

object AuthRepository {
    suspend fun login(email: String, password: String) {
        Session.token = ApiClient.service.login(CredentialsDto(email, password)).accessToken
    }

    suspend fun register(name: String, email: String, password: String) {
        Session.token = ApiClient.service.register(RegistrationDto(name, email, password)).accessToken
    }

    fun logout() {
        Session.token = null
        ProfileRepository.clear()
        TransactionRepository.clear()
        UpcomingPaymentRepository.clear()
    }
}
