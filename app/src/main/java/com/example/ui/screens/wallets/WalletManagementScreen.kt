package com.example.ui.screens.wallets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MyApplication
import com.example.domain.DisplayCurrencyManager
import com.example.domain.Money
import com.example.domain.MoneyFormatter
import com.example.domain.model.Wallet
import com.example.domain.model.WalletType
import com.example.presentation.settings.SettingsViewModel
import com.example.presentation.settings.SettingsViewModelFactory
import com.example.presentation.wallets.WalletUiState
import com.example.presentation.wallets.WalletViewModel
import com.example.presentation.wallets.WalletViewModelFactory
import com.example.ui.theme.FintechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletManagementScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCreateWallet: () -> Unit,
    onNavigateToEditWallet: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    
    val viewModel: WalletViewModel = viewModel(
        factory = WalletViewModelFactory(appContainer.walletRepository, appContainer.financialRepository)
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(appContainer.settingsRepository)
    )

    val uiState by viewModel.uiState.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    val displayCurrency = settings.displayCurrency

    var selectedTabIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Wallet Management",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("wallet_management_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            if (selectedTabIndex == 0) {
                FloatingActionButton(
                    onClick = onNavigateToCreateWallet,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("create_wallet_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Wallet")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Active") },
                    modifier = Modifier.testTag("wallet_tab_active")
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Archived") },
                    modifier = Modifier.testTag("wallet_tab_archived")
                )
            }

            when (val state = uiState) {
                is WalletUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is WalletUiState.Success -> {
                    val walletsToShow = if (selectedTabIndex == 0) state.activeWallets else state.archivedWallets
                    
                    if (walletsToShow.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(FintechTheme.spacing.xl),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (selectedTabIndex == 0) "No active wallets found. Click + to add one." else "No archived wallets.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = FintechTheme.colors.textSecondary
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(FintechTheme.spacing.md)
                        ) {
                            items(walletsToShow) { walletWithBal ->
                                WalletItemCard(
                                    wallet = walletWithBal.wallet,
                                    balance = walletWithBal.balance,
                                    displayCurrency = displayCurrency,
                                    isArchived = selectedTabIndex == 1,
                                    onEditClick = { onNavigateToEditWallet(walletWithBal.wallet.id) },
                                    onArchiveClick = { viewModel.archiveWallet(walletWithBal.wallet.id) },
                                    onRestoreClick = { viewModel.restoreWallet(walletWithBal.wallet) }
                                )
                            }
                        }
                    }
                }
                is WalletUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = state.message, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun WalletItemCard(
    wallet: Wallet,
    balance: Long,
    displayCurrency: String,
    isArchived: Boolean,
    onEditClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onRestoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rate = DisplayCurrencyManager.getExchangeRate(displayCurrency)
    val symbol = DisplayCurrencyManager.getCurrencySymbol(displayCurrency)
    
    val formattedBalance = if (displayCurrency == "BDT") {
        MoneyFormatter.formatMinorUnits(balance, symbol = symbol)
    } else {
        MoneyFormatter.formatDisplayConversion(Money(balance), rate, symbol)
    }

    val icon = when (wallet.type) {
        WalletType.CASH -> Icons.Default.LocalAtm
        WalletType.BANK -> Icons.Default.AccountBalance
        WalletType.MOBILE_MONEY -> Icons.Default.PhoneAndroid
        WalletType.SAVINGS -> Icons.Default.Savings
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("wallet_card_${wallet.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FintechTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = wallet.type.name,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(FintechTheme.spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = wallet.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = wallet.type.name.replace("_", " "),
                    style = MaterialTheme.typography.bodySmall,
                    color = FintechTheme.colors.textSecondary
                )
            }
            Spacer(modifier = Modifier.width(FintechTheme.spacing.sm))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formattedBalance,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (balance >= 0) FintechTheme.colors.positive else FintechTheme.colors.negative
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isArchived) {
                        IconButton(
                            onClick = onEditClick,
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("wallet_edit_button_${wallet.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Wallet",
                                tint = FintechTheme.colors.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onArchiveClick,
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("wallet_archive_button_${wallet.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Archive,
                                contentDescription = "Archive Wallet",
                                tint = FintechTheme.colors.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onRestoreClick,
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("wallet_restore_button_${wallet.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Restore,
                                contentDescription = "Restore Wallet",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
