package com.example.project_for_ca4.data.model

data class LaundryConfig(
    val openingTime: String = "06:00",
    val closingTime: String = "22:00",
    val allowedDurationsMinutes: List<Int> = listOf(30, 60),
    val maxBookingsPerDay: Int = 2,
    val cancellationDeadlineMinutes: Int = 15
)
