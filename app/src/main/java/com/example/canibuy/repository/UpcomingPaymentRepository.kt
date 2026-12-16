package com.example.canibuy.repository

import com.example.canibuy.service.ApiClient
import com.example.canibuy.service.CanIBuyApiService
import com.example.canibuy.model.NewUpcomingPaymentDto
import com.example.canibuy.model.UpcomingPaymentDto
import com.example.canibuy.model.UpcomingPaymentPatchDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Upcoming payments (bills) CRUD on the backend. Home and Upcoming share [payments]. */
object UpcomingPaymentRepository {
    private val api: CanIBuyApiService get() = ApiClient.service

    private val _payments = MutableStateFlow(RemoteData<List<UpcomingPaymentDto>>())
    val payments: StateFlow<RemoteData<List<UpcomingPaymentDto>>> = _payments.asStateFlow()

    fun clear() {
        _payments.value = RemoteData()
    }

    suspend fun refresh() = _payments.load { api.listUpcomingPayments().items }

    suspend fun create(payment: NewUpcomingPaymentDto): UpcomingPaymentDto =
        api.createUpcomingPayment(payment).also { refresh() }

    suspend fun update(id: String, patch: UpcomingPaymentPatchDto): UpcomingPaymentDto =
        api.updateUpcomingPayment(id, patch).also { refresh() }

    suspend fun delete(id: String) {
        api.deleteUpcomingPayment(id).orThrow()
        refresh()
    }
}
