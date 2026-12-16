package com.example.canibuy.repository

import com.example.canibuy.service.FrankfurterClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CurrencyRate(
    val code: String = "IDR",
    val rate: Double = 1.0,
    val unavailable: String? = null
)

object CurrencyRepository {
    private val _rate = MutableStateFlow(CurrencyRate())
    val rate: StateFlow<CurrencyRate> = _rate.asStateFlow()

    fun clear() {
        _rate.value = CurrencyRate()
    }

    suspend fun use(code: String) {
        if (code == _rate.value.code) return
        if (code == "IDR") {
            _rate.value = CurrencyRate()
            return
        }
        runCatching { FrankfurterClient.service.rates(base = "IDR", quotes = code) }
            .onSuccess { rates -> rates.firstOrNull()?.let { _rate.value = CurrencyRate(code, it.rate) } }
            .onFailure { _rate.value = _rate.value.copy(unavailable = code) }
    }
}
