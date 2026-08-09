package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "wallets",
    indices = [
        Index(value = ["isActive"])
    ]
)
data class WalletEntity(
    @PrimaryKey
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
