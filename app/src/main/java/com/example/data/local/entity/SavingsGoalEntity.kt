package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "savings_goals",
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["linkedWalletId"],
            onDelete = ForeignKey.RESTRICT // Prevent accidental deletion of wallet if a goal is linked
        )
    ],
    indices = [
        Index(value = ["linkedWalletId"])
    ]
)
data class SavingsGoalEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val targetAmount: Long,
    val deadline: Long?,
    val linkedWalletId: String,
    val createdAt: Long,
    val updatedAt: Long
)
