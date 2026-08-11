package com.example.data.mapper

import com.example.data.local.entity.SettingsEntity
import com.example.domain.model.AppSettings

fun SettingsEntity.toDomain(): AppSettings {
    return AppSettings(
        theme = theme,
        primaryCurrency = primaryCurrency,
        displayCurrency = displayCurrency,
        notificationsEnabled = notificationsEnabled
    )
}

fun AppSettings.toEntity(): SettingsEntity {
    return SettingsEntity(
        id = "app_settings",
        theme = theme,
        primaryCurrency = primaryCurrency,
        displayCurrency = displayCurrency,
        notificationsEnabled = notificationsEnabled
    )
}
