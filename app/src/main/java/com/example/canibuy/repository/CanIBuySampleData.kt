package com.example.canibuy.repository

import com.example.canibuy.model.Transaction
import com.example.canibuy.model.UpcomingPayment

/** Only used by Compose previews. The app itself reads everything from the backend. */
object CanIBuySampleData {
    val transactions = listOf(
        Transaction("1", "Lunch at Campus", "Food", "Today, 12:30", "-Rp25.000", false),
        Transaction("2", "Monthly Allowance", "Income", "Today, 09:00", "+Rp2.500.000", true),
        Transaction("3", "Coffee", "Food & Drink", "Yesterday", "-Rp18.000", false),
        Transaction("4", "Online Shopping", "Shopping", "28 Nov 2026", "-Rp120.000", false),
        Transaction("5", "Freelance Project", "Income", "26 Nov 2026", "+Rp500.000", true)
    )

    val upcomingPayments = listOf(
        UpcomingPayment("1", "Rent / Kos", "05 Dec 2026", "Rp800.000", "Confirmed", "home", 800_000),
        UpcomingPayment("2", "Internet Bill", "12 Dec 2026", "Rp150.000", "AI suggested", "wifi", 150_000),
        UpcomingPayment("3", "University Fee", "15 Dec 2026", "Rp500.000", "Planned", "school", 500_000),
        UpcomingPayment("4", "Music Subscription", "18 Dec 2026", "Rp55.000", "Confirmed", "music", 55_000)
    )
}
