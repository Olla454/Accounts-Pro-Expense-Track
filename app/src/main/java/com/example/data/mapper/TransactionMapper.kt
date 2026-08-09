package com.example.data.mapper

import com.example.data.local.entity.TransactionEntity
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType

fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        id = id,
        type = TransactionType.valueOf(type.name),
        amount = amount,
        fromWalletId = fromWalletId,
        toWalletId = toWalletId,
        categoryId = categoryId,
        title = title,
        recipient = recipient,
        note = note,
        timestamp = timestamp,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = id,
        type = com.example.data.local.entity.TransactionType.valueOf(type.name),
        amount = amount,
        fromWalletId = fromWalletId,
        toWalletId = toWalletId,
        categoryId = categoryId,
        title = title,
        recipient = recipient,
        note = note,
        timestamp = timestamp,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
