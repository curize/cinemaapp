package com.example.kinomobile.models

data class TicketRequest(
    val seance_id: Int,
    val client_id: Int,
    val seat_row: Int,
    val seat_number: Int,
    val applied_discount: Int
)