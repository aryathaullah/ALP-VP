package com.example.canibuy.data

import com.example.canibuy.data.remote.ApiClient
import com.example.canibuy.data.remote.CanIBuyApiService
import com.example.canibuy.data.remote.NewUpcomingPaymentDto
import com.example.canibuy.data.remote.UpcomingPaymentDto
import com.example.canibuy.data.remote.UpcomingPaymentPatchDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Upcoming payments (bills) CRUD on the backend. Home and Upcoming share [payments]. */
object UpcomingPaymentRepository {
    private val api: CanIBuyApiService get() = ApiClient.service

    private val _payments = MutableStateFlow(RemoteData<List<UpcomingPaymentDto>>())
    val payments: StateFlow<RemoteData<List<UpcomingPaymentDto>>> = _payments.asStateFlow()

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
