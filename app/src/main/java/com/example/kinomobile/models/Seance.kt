package com.example.kinomobile.models

data class Seance(
    val id: Int,
    val title: String,
    val hall_name: String,
    val start_time: String,
    val base_price: Double
)