package com.example.canibuy.model

data class Transaction(
    val id: Int,
    val title: String,
    val category: String,
    val date: String,
    val amount: String,
    val isIncome: Boolean
)
