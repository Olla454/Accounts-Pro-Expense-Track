package com.example.data.mapper

import com.example.data.local.entity.WalletEntity
import com.example.domain.model.Wallet
import com.example.domain.model.WalletType

fun WalletEntity.toDomain(): Wallet {
    return Wallet(
        id = id,
        name = name,
        type = WalletType.valueOf(type.name),
        currency = currency,
        isActive = isActive,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Wallet.toEntity(): WalletEntity {
    return WalletEntity(
        id = id,
        name = name,
        type = com.example.data.local.entity.WalletType.valueOf(type.name),
        currency = currency,
        isActive = isActive,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
