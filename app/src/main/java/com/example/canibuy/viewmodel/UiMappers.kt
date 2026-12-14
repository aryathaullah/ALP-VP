package com.example.canibuy.viewmodel

import com.example.canibuy.data.remote.TransactionDto
import com.example.canibuy.data.remote.UpcomingPaymentDto
import com.example.canibuy.model.Transaction
import com.example.canibuy.model.UpcomingPayment
import com.example.canibuy.util.Formatters

/** Backend JSON -> what the screens show. */

fun UpcomingPaymentDto.toUi(): UpcomingPayment = UpcomingPayment(
    id = id,
    title = name,
    date = Formatters.displayDate(dueDate),
    amount = Formatters.rupiah(amount),
    status = status,
    iconName = icon,
    amountValue = amount,
    dueDate = Formatters.toLocalDate(dueDate)
)

fun TransactionDto.toUi(): Transaction = Transaction(
    id = id,
    title = description,
    category = category,
    date = Formatters.displayDateTime(date),
    amount = (if (isIncome) "+" else "-") + Formatters.rupiah(amount),
    isIncome = isIncome,
    source = source
)
