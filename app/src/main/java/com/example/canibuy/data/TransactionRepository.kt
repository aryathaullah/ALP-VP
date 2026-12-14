package com.example.canibuy.data

import com.example.canibuy.data.remote.ApiConfig
import com.example.canibuy.data.remote.ApiException
import com.example.canibuy.data.remote.CanIBuyApi
import com.example.canibuy.data.remote.CashflowSummaryDto
import com.example.canibuy.data.remote.NewTransactionDto
import com.example.canibuy.data.remote.TransactionDto
import com.example.canibuy.data.remote.TransactionPatchDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface CashflowState {
    data object Loading : CashflowState
    data class Ready(val summary: CashflowSummaryDto) : CashflowState
    data class Error(val message: String, val lastKnown: CashflowSummaryDto? = null) : CashflowState
}

/**
 * Single place the app reads and writes transactions on the backend.
 * It keeps the access token in memory and logs in again when the token expires (1 hour).
 */
object TransactionRepository {
    private val api = CanIBuyApi()
    private val tokenMutex = Mutex()
    private var token: String? = null

    private val _cashflow = MutableStateFlow<CashflowState>(CashflowState.Loading)
    val cashflow: StateFlow<CashflowState> = _cashflow.asStateFlow()

    suspend fun refreshCashflow() {
        val lastKnown = when (val current = _cashflow.value) {
            is CashflowState.Ready -> current.summary
            is CashflowState.Error -> current.lastKnown
            CashflowState.Loading -> null
        }
        _cashflow.value = runCatching { authorized { api.summary(it, recent = 5) } }.fold(
            onSuccess = { CashflowState.Ready(it) },
            onFailure = { CashflowState.Error(friendlyMessage(it), lastKnown) }
        )
    }

    suspend fun list(limit: Int = 50, offset: Int = 0): List<TransactionDto> =
        authorized { api.listTransactions(it, limit, offset) }.items

    suspend fun create(transaction: NewTransactionDto): TransactionDto =
        authorized { api.createTransaction(it, transaction) }.also { refreshCashflow() }

    suspend fun update(id: String, patch: TransactionPatchDto): TransactionDto =
        authorized { api.updateTransaction(it, id, patch) }.also { refreshCashflow() }

    suspend fun delete(id: String) {
        authorized { api.deleteTransaction(it, id) }
        refreshCashflow()
    }

    /** Runs [call] with a valid token, logging in first if needed and once more on HTTP 401. */
    private suspend fun <T> authorized(call: suspend (String) -> T): T {
        val current = currentToken(forceLogin = false)
        return try {
            call(current)
        } catch (e: ApiException) {
            if (e.status != 401) throw e
            call(currentToken(forceLogin = true))
        }
    }

    private suspend fun currentToken(forceLogin: Boolean): String = tokenMutex.withLock {
        token?.takeUnless { forceLogin }
            ?: api.login(ApiConfig.DEMO_EMAIL, ApiConfig.DEMO_PASSWORD).accessToken.also { token = it }
    }

    private fun friendlyMessage(error: Throwable): String = when {
        error is ApiException && error.status == 401 -> "Can't sign in to the CanIBuy server"
        error is ApiException -> "Server error (${error.status})"
        else -> "Can't reach the CanIBuy server"
    }
}
