package com.example.canibuy.repository

import com.example.canibuy.model.Transaction
import com.example.canibuy.service.ApiClient
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class TransactionRepository {
    private val transactionService = ApiClient.transactionService

    suspend fun getRecent(): List<Transaction> {
        return transactionService.getAll(AuthRepository.token).mapIndexed { index, transaction ->
            val isIncome = transaction.type == "INCOME"
            Transaction(
                id = index + 1,
                title = transaction.description,
                category = transaction.category,
                date = formatDate(transaction.date),
                amount = (if (isIncome) "+" else "-") + formatRupiah(transaction.amount),
                isIncome = isIncome
            )
        }
    }

    private fun formatDate(iso: String): String {
        val dateTime = Instant.parse(iso).atZone(ZoneId.systemDefault())
        val time = dateTime.format(DateTimeFormatter.ofPattern("HH:mm"))
        val today = LocalDate.now()
        return when (dateTime.toLocalDate()) {
            today -> "Today, $time"
            today.minusDays(1) -> "Yesterday, $time"
            else -> dateTime.toLocalDate().format(displayDateFormat)
        }
    }
}
