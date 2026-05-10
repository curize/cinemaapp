package com.example.kinomobile.models

data class TicketHistory(
    val id: Int,
    val film_title: String,
    val hall_name: String,
    val start_time: String,
    val seat_row: Int,
    val seat_number: Int,
    val final_price: Double,
    val status: String,
    val discount_applied: Int
)