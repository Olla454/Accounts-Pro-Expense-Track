package com.example.data.mapper

import com.example.data.local.entity.SavingsGoalEntity
import com.example.domain.model.SavingsGoal

fun SavingsGoalEntity.toDomain(): SavingsGoal {
    return SavingsGoal(
        id = id,
        title = title,
        targetAmount = targetAmount,
        deadline = deadline,
        linkedWalletId = linkedWalletId,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun SavingsGoal.toEntity(): SavingsGoalEntity {
    return SavingsGoalEntity(
        id = id,
        title = title,
        targetAmount = targetAmount,
        deadline = deadline,
        linkedWalletId = linkedWalletId,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
