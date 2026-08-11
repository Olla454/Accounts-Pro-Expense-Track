package com.example.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MyApplication
import com.example.presentation.settings.SettingsViewModel
import com.example.presentation.settings.SettingsViewModelFactory
import com.example.ui.theme.FintechTheme
import com.example.ui.theme.ThemeSelectionDialog
import com.example.ui.theme.CurrencySelectionDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateToWalletManagement: () -> Unit,
    onNavigateToCategoryManagement: () -> Unit,
    onNavigateToSavingsGoals: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    val viewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(appContainer.settingsRepository)
    )

    val settings by viewModel.settings.collectAsState()

    var showThemeDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(FintechTheme.spacing.md)
        ) {
            // SECTION: MANAGEMENT
            Text(
                text = "MANAGEMENT",
                style = MaterialTheme.typography.labelMedium,
                color = FintechTheme.colors.textMuted,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = FintechTheme.spacing.xs)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = FintechTheme.spacing.lg)
            ) {
                Column {
                    SettingsNavigationRow(
                        icon = Icons.Default.AccountBalanceWallet,
                        title = "Wallet Management",
                        subtitle = "View and manage all active/archived wallets",
                        onClick = onNavigateToWalletManagement,
                        testTag = "settings_wallet_management_row"
                    )
                    SettingsNavigationRow(
                        icon = Icons.Default.Category,
                        title = "Category Management",
                        subtitle = "Add, rename, or archive transaction categories",
                        onClick = onNavigateToCategoryManagement,
                        testTag = "settings_category_management_row"
                    )
                    SettingsNavigationRow(
                        icon = Icons.Default.Savings,
                        title = "Savings Goals",
                        subtitle = "Set up and monitor savings targets",
                        onClick = onNavigateToSavingsGoals,
                        testTag = "settings_savings_goals_row"
                    )
                }
            }

            // SECTION: PREFERENCES
            Text(
                text = "PREFERENCES",
                style = MaterialTheme.typography.labelMedium,
                color = FintechTheme.colors.textMuted,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = FintechTheme.spacing.xs)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsPreferenceRow(
                        icon = Icons.Default.Palette,
                        title = "Theme",
                        value = when (settings.theme) {
                            "LIGHT" -> "Light Mode"
                            "DARK" -> "Dark Mode"
                            else -> "System Settings"
                        },
                        onClick = { showThemeDialog = true },
                        testTag = "settings_theme_row"
                    )

                    SettingsPreferenceRow(
                        icon = Icons.Default.Sell,
                        title = "Display Currency",
                        value = settings.displayCurrency,
                        onClick = { showCurrencyDialog = true },
                        testTag = "settings_currency_row"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(FintechTheme.spacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(FintechTheme.spacing.md))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Notifications",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Receive alerts and updates",
                                style = MaterialTheme.typography.bodySmall,
                                color = FintechTheme.colors.textSecondary
                            )
                        }
                        Switch(
                            checked = settings.notificationsEnabled,
                            onCheckedChange = { viewModel.updateNotifications(it) },
                            modifier = Modifier.testTag("settings_notifications_switch")
                        )
                    }
                }
            }
        }
    }

    if (showThemeDialog) {
        ThemeSelectionDialog(
            currentTheme = settings.theme,
            onDismiss = { showThemeDialog = false },
            onSelect = {
                viewModel.updateTheme(it)
                showThemeDialog = false
            }
        )
    }

    if (showCurrencyDialog) {
        CurrencySelectionDialog(
            currentCurrency = settings.displayCurrency,
            onDismiss = { showCurrencyDialog = false },
            onSelect = {
                viewModel.updateDisplayCurrency(it)
                showCurrencyDialog = false
            }
        )
    }
}

@Composable
fun SettingsNavigationRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(FintechTheme.spacing.md)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(FintechTheme.spacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = FintechTheme.colors.textSecondary
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Navigate",
            tint = FintechTheme.colors.textMuted
        )
    }
}

@Composable
fun SettingsPreferenceRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(FintechTheme.spacing.md)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(FintechTheme.spacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = FintechTheme.colors.textSecondary,
            modifier = Modifier.padding(end = FintechTheme.spacing.xs)
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Change",
            tint = FintechTheme.colors.textMuted
        )
    }
}
