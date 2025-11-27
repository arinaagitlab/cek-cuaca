package com.example.tacekcuaca.models

data class HourlyForecast(
    val time: String,
    val temp: Double,
    val icon: String,
    val description: String
)
