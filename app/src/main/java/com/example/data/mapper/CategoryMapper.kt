package com.example.data.mapper

import com.example.data.local.entity.CategoryEntity
import com.example.domain.model.Category
import com.example.domain.model.CategoryType

fun CategoryEntity.toDomain(): Category {
    return Category(
        id = id,
        name = name,
        type = CategoryType.valueOf(type.name),
        iconName = iconName,
        colorHex = colorHex,
        isDefault = isDefault,
        isActive = isActive,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(
        id = id,
        name = name,
        type = com.example.data.local.entity.CategoryType.valueOf(type.name),
        iconName = iconName,
        colorHex = colorHex,
        isDefault = isDefault,
        isActive = isActive,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
