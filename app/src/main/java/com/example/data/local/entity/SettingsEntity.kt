package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey
    val id: String = "app_settings",
    val theme: String = "SYSTEM",
    val primaryCurrency: String = "BDT",
    val displayCurrency: String = "BDT",
    val notificationsEnabled: Boolean = true
)
