package com.example.canibuy.model

data class UpcomingPayment(
    val id: Int,
    val title: String,
    val date: String,
    val amount: String,
    val status: String,
    val iconName: String
)
