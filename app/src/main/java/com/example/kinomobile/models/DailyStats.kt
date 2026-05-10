package com.example.kinomobile.models

data class DailyStats(
    val tickets_sold: Int,
    val revenue: Double,
    val refunds: Int,
    val top_film: String
)