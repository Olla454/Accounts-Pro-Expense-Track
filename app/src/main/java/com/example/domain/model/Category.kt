package com.example.domain.model

data class Category(
    val id: String,
    val name: String,
    val type: CategoryType,
    val iconName: String,
    val colorHex: String,
    val isDefault: Boolean,
    val isActive: Boolean = true,
    val createdAt: Long,
    val updatedAt: Long
)

enum class CategoryType {
    EXPENSE,
    INCOME
}
