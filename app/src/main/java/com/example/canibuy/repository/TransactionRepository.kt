package com.example.canibuy.repository

import com.example.canibuy.service.ApiClient
import com.example.canibuy.service.CanIBuyApiService
import com.example.canibuy.model.CashflowSummaryDto
import com.example.canibuy.model.NewTransactionDto
import com.example.canibuy.model.TransactionDto
import com.example.canibuy.model.TransactionPatchDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Transactions CRUD on the backend, plus the cashflow summary shown on Home. */
object TransactionRepository {
    private val api: CanIBuyApiService get() = ApiClient.service

    private val _cashflow = MutableStateFlow(RemoteData<CashflowSummaryDto>())
    val cashflow: StateFlow<RemoteData<CashflowSummaryDto>> = _cashflow.asStateFlow()

    private val _transactions = MutableStateFlow(RemoteData<List<TransactionDto>>())
    val transactions: StateFlow<RemoteData<List<TransactionDto>>> = _transactions.asStateFlow()

    fun clear() {
        _cashflow.value = RemoteData()
        _transactions.value = RemoteData()
    }

    suspend fun refreshCashflow() = _cashflow.load { api.cashflowSummary(recent = 5) }

    suspend fun refreshTransactions() = _transactions.load { api.listTransactions(limit = 200).items }

    suspend fun create(transaction: NewTransactionDto): TransactionDto =
        api.createTransaction(transaction).also { refreshAll() }

    suspend fun update(id: String, patch: TransactionPatchDto): TransactionDto =
        api.updateTransaction(id, patch).also { refreshAll() }

    suspend fun delete(id: String) {
        api.deleteTransaction(id).orThrow()
        refreshAll()
    }

    private suspend fun refreshAll() {
        refreshCashflow()
        // Only reload the full list if a screen has already loaded it.
        if (_transactions.value.data != null) refreshTransactions()
    }
}
