package com.example.canibuy.repository

import com.example.canibuy.model.UpcomingPayment
import com.example.canibuy.service.ApiClient

class PaymentRepository {
    private val paymentService = ApiClient.paymentService

    suspend fun getUpcoming(): List<UpcomingPayment> {
        return paymentService.getAll(AuthRepository.token)
            .filter { it.status != "Paid" }
            .mapIndexed { index, payment ->
                UpcomingPayment(
                    id = index + 1,
                    title = payment.name,
                    date = isoToLocalDate(payment.dueDate).format(displayDateFormat),
                    amount = formatRupiah(payment.amount),
                    status = payment.status,
                    iconName = payment.icon
                )
            }
    }
}
