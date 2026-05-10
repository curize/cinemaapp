package com.example.kinomobile.models

data class Client(
    val id: Int,
    val full_name: String,
    val email: String,
    val phone: String,
    val discount_type: String,
    val discount_percent: Int,
    val discount_type_label: String
)