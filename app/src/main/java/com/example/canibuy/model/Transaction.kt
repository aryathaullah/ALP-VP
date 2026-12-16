package com.example.canibuy.model

data class Transaction(
    val id: String,
    val title: String,
    val category: String,
    val date: String,
    val amount: String,
    val isIncome: Boolean,
    /** "MANUAL" or the bank parser id, e.g. "bca". */
    val source: String = "MANUAL",
    val amountValue: Long = 0L
)
