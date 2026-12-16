package com.example.canibuy.repository

import com.example.canibuy.data.CanIBuyRepository
import com.example.canibuy.model.ProfileRequest
import com.example.canibuy.model.ProfileResponse
import com.example.canibuy.service.ApiClient

class ProfileRepository {
    private val profileService = ApiClient.profileService

    suspend fun load() {
        show(profileService.get(AuthRepository.token))
    }

    suspend fun update(request: ProfileRequest) {
        show(profileService.update(AuthRepository.token, request))
    }

    private fun show(response: ProfileResponse) {
        CanIBuyRepository.updateProfile(
            name = response.name.ifBlank { response.email.substringBefore("@") },
            email = response.email,
            currency = currencyLabel(response.currency),
            allowanceCycle = "Every ${ordinal(response.allowanceDay)}",
            emergencyReserve = formatRupiah(response.emergencyReserve),
            notificationsEnabled = response.notificationsEnabled
        )
    }

    private fun currencyLabel(code: String): String {
        return when (code) {
            "USD" -> "USD (US Dollar)"
            "SGD" -> "SGD (Singapore Dollar)"
            else -> "IDR (Rupiah)"
        }
    }

    private fun ordinal(day: Int): String {
        val suffix = when {
            day in 11..13 -> "th"
            day % 10 == 1 -> "st"
            day % 10 == 2 -> "nd"
            day % 10 == 3 -> "rd"
            else -> "th"
        }
        return "$day$suffix"
    }
}
