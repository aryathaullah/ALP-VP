package com.example.canibuy.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Where the CanIBuy backend lives.
 *
 * "localhost" works on a USB phone or emulator after running `adb reverse tcp:3000 tcp:3000`
 * on the PC. On an emulator without adb reverse, use "http://10.0.2.2:3000".
 */
object ApiConfig {
    const val BASE_URL = "http://localhost:3000"

    // The app has no login screen yet, so it signs in with the account created by the
    // backend's `pnpm prisma:seed` (see prisma/seed.ts in the backend).
    const val DEMO_EMAIL = "demo@canibuy.app"
    const val DEMO_PASSWORD = "canibuy-demo"
}

@Serializable
data class CredentialsDto(val email: String, val password: String)

@Serializable
data class AuthDto(val accessToken: String)

@Serializable
data class TransactionDto(
    val id: String,
    val type: String,
    val amount: Long,
    val description: String,
    val category: String,
    val date: String
)

@Serializable
data class NewTransactionDto(
    val type: String,
    val amount: Long,
    val description: String,
    val category: String,
    val date: String? = null
)

@Serializable
data class TransactionPatchDto(
    val type: String? = null,
    val amount: Long? = null,
    val description: String? = null,
    val category: String? = null,
    val date: String? = null
)

@Serializable
data class TransactionListDto(val items: List<TransactionDto>, val total: Int)

@Serializable
data class CashflowSummaryDto(
    val income: Long,
    val expense: Long,
    val balance: Long,
    val count: Int,
    val recent: List<TransactionDto>
)

class ApiException(val status: Int, message: String) : IOException(message)

/**
 * Small HTTP client for the CanIBuy backend, built on HttpURLConnection so it needs no extra
 * libraries. Every call runs on Dispatchers.IO and throws [IOException] when it fails.
 */
class CanIBuyApi(private val baseUrl: String = ApiConfig.BASE_URL) {

    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    suspend fun login(email: String, password: String): AuthDto =
        json.decodeFromString(request("POST", "/auth/login", body = json.encodeToString(CredentialsDto(email, password))))

    suspend fun summary(token: String, recent: Int = 5): CashflowSummaryDto =
        json.decodeFromString(request("GET", "/transactions/summary?recent=$recent", token))

    suspend fun listTransactions(token: String, limit: Int = 50, offset: Int = 0): TransactionListDto =
        json.decodeFromString(request("GET", "/transactions?limit=$limit&offset=$offset", token))

    suspend fun createTransaction(token: String, transaction: NewTransactionDto): TransactionDto =
        json.decodeFromString(request("POST", "/transactions", token, json.encodeToString(transaction)))

    suspend fun updateTransaction(token: String, id: String, patch: TransactionPatchDto): TransactionDto =
        json.decodeFromString(request("PATCH", "/transactions/$id", token, json.encodeToString(patch)))

    suspend fun deleteTransaction(token: String, id: String) {
        request("DELETE", "/transactions/$id", token)
    }

    private suspend fun request(
        method: String,
        path: String,
        token: String? = null,
        body: String? = null
    ): String = withContext(Dispatchers.IO) {
        val connection = URL(baseUrl + path).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")
            if (token != null) connection.setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (status !in 200..299) throw ApiException(status, "HTTP $status on $method $path: $text")
            text
        } finally {
            connection.disconnect()
        }
    }
}
