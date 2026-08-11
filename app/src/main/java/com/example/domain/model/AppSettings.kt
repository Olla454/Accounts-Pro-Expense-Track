package com.example.domain.model

data class AppSettings(
    val theme: String = "SYSTEM",
    val primaryCurrency: String = "BDT",
    val displayCurrency: String = "BDT",
    val notificationsEnabled: Boolean = true
)
