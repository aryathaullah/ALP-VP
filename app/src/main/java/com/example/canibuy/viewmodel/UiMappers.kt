package com.example.canibuy.viewmodel

import com.example.canibuy.model.TransactionDto
import com.example.canibuy.model.UpcomingPaymentDto
import com.example.canibuy.model.Transaction
import com.example.canibuy.model.UpcomingPayment
import com.example.canibuy.repository.CurrencyRate

/** Backend JSON -> what the screens show. */

fun UpcomingPaymentDto.toUi(currency: CurrencyRate): UpcomingPayment = UpcomingPayment(
    id = id,
    title = name,
    date = Formatters.displayDate(dueDate),
    amount = Formatters.money(amount, currency),
    status = status,
    iconName = icon,
    amountValue = amount,
    dueDate = Formatters.toLocalDate(dueDate)
)

fun TransactionDto.toUi(currency: CurrencyRate): Transaction = Transaction(
    id = id,
    title = description,
    category = category,
    date = Formatters.displayDateTime(date),
    amount = (if (isIncome) "+" else "-") + Formatters.money(amount, currency),
    isIncome = isIncome,
    source = source,
    amountValue = amount
)
