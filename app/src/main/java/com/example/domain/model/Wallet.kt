package com.example.domain.model

data class Wallet(
    val id: String,
    val name: String,
    val type: WalletType,
    val currency: String = "BDT",
    val isActive: Boolean = true,
    val createdAt: Long,
    val updatedAt: Long
)

enum class WalletType {
    CASH,
    BANK,
    MOBILE_MONEY,
    SAVINGS
}
