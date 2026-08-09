package com.example.domain.model

data class SavingsGoal(
    val id: String,
    val title: String,
    val targetAmount: Long,
    val deadline: Long?,
    val linkedWalletId: String,
    val createdAt: Long,
    val updatedAt: Long
)
