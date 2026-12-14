package com.example.canibuy.model

import java.time.LocalDate

data class UpcomingPayment(
    val id: String,
    val title: String,
    /** Display date, e.g. "05 Dec 2026". */
    val date: String,
    /** Display amount, e.g. "Rp800.000". */
    val amount: String,
    val status: String,
    val iconName: String,
    val amountValue: Long = 0L,
    val dueDate: LocalDate? = null
)
