package com.example.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MyApplication
import com.example.domain.DisplayCurrencyManager
import com.example.domain.model.TransactionType
import com.example.presentation.history.HistoryFilter
import com.example.presentation.history.HistoryStatus
import com.example.presentation.history.HistoryViewModel
import com.example.presentation.history.HistoryViewModelFactory
import com.example.presentation.model.TransactionUiItem
import com.example.ui.components.AmountStyle
import com.example.ui.components.PrimaryButton
import com.example.ui.components.TransactionRow
import com.example.ui.theme.FintechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onTransactionClick: (String) -> Unit,
    onAddTransactionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    val viewModel: HistoryViewModel = viewModel(
        factory = HistoryViewModelFactory(
            appContainer.transactionRepository,
            appContainer.walletRepository,
            appContainer.categoryRepository
        )
    )

    val currentFilter by viewModel.currentFilter.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()
    val transactionsMap by viewModel.transactions.collectAsStateWithLifecycle()
    
    val displayCurrency by DisplayCurrencyManager.displayCurrency.collectAsStateWithLifecycle()
    val currencySymbol = DisplayCurrencyManager.getCurrencySymbol(displayCurrency)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("All transactions", style = MaterialTheme.typography.labelSmall, color = FintechTheme.colors.textSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Filters
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = FintechTheme.spacing.md, vertical = 8.dp),
                modifier = Modifier.fillMaxWidth().testTag("history_filters")
            ) {
                item {
                    FilterChip(
                        selected = currentFilter == HistoryFilter.ALL,
                        onClick = { viewModel.setFilter(HistoryFilter.ALL) },
                        label = { Text("All") },
                        modifier = Modifier.testTag("filter_all")
                    )
                }
                item {
                    FilterChip(
                        selected = currentFilter == HistoryFilter.INCOME,
                        onClick = { viewModel.setFilter(HistoryFilter.INCOME) },
                        label = { Text("Income") },
                        modifier = Modifier.testTag("filter_income")
                    )
                }
                item {
                    FilterChip(
                        selected = currentFilter == HistoryFilter.EXPENSE,
                        onClick = { viewModel.setFilter(HistoryFilter.EXPENSE) },
                        label = { Text("Expense") },
                        modifier = Modifier.testTag("filter_expense")
                    )
                }
                item {
                    FilterChip(
                        selected = currentFilter == HistoryFilter.SENT,
                        onClick = { viewModel.setFilter(HistoryFilter.SENT) },
                        label = { Text("Sent") },
                        modifier = Modifier.testTag("filter_sent")
                    )
                }
                item {
                    FilterChip(
                        selected = currentFilter == HistoryFilter.LOST,
                        onClick = { viewModel.setFilter(HistoryFilter.LOST) },
                        label = { Text("Lost") },
                        modifier = Modifier.testTag("filter_lost")
                    )
                }
                item {
                    FilterChip(
                        selected = currentFilter == HistoryFilter.TRANSFER,
                        onClick = { viewModel.setFilter(HistoryFilter.TRANSFER) },
                        label = { Text("Transfer") },
                        modifier = Modifier.testTag("filter_transfer")
                    )
                }
                item {
                    FilterChip(
                        selected = currentFilter == HistoryFilter.SAVINGS,
                        onClick = { viewModel.setFilter(HistoryFilter.SAVINGS) },
                        label = { Text("Savings") },
                        modifier = Modifier.testTag("filter_savings")
                    )
                }
            }
            
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

            when (status) {
                is HistoryStatus.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                is HistoryStatus.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = (status as HistoryStatus.Error).message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            PrimaryButton(text = "Try Again", onClick = { viewModel.setFilter(currentFilter) })
                        }
                    }
                }
                is HistoryStatus.Success -> {
                    if (transactionsMap.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "No transactions yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Your financial activity will appear here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = FintechTheme.colors.textSecondary
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                PrimaryButton(
                                    text = "Add Transaction",
                                    onClick = onAddTransactionClick,
                                    modifier = Modifier.testTag("add_transaction_button")
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = FintechTheme.spacing.xl)
                        ) {
                            transactionsMap.forEach { (dateGroup, items) ->
                                item {
                                    Text(
                                        text = dateGroup,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = FintechTheme.colors.textSecondary,
                                        modifier = Modifier.padding(
                                            start = FintechTheme.spacing.md,
                                            end = FintechTheme.spacing.md,
                                            top = FintechTheme.spacing.md,
                                            bottom = FintechTheme.spacing.xs
                                        )
                                    )
                                }
                                items(items) { uiItem ->
                                    val amountStyle = when (uiItem.transaction.type) {
                                        TransactionType.INCOME, TransactionType.BALANCE_ADDITION -> AmountStyle.POSITIVE
                                        TransactionType.EXPENSE -> AmountStyle.NEGATIVE
                                        TransactionType.SENT_MONEY -> AmountStyle.SENT
                                        TransactionType.LOST -> AmountStyle.LOST
                                        TransactionType.TRANSFER -> AmountStyle.NEUTRAL
                                        TransactionType.SAVINGS_TRANSFER -> AmountStyle.SAVINGS
                                    }
                                    
                                    val visualSpec = com.example.ui.components.getTransactionVisualSpec(uiItem.transaction.type)
                                    val icon = visualSpec.icon
                                    val iconTint = visualSpec.color
                                    val typeLabel = visualSpec.label
                                    
                                    val subtitle = when (uiItem.transaction.type) {
                                        TransactionType.EXPENSE -> uiItem.categoryName ?: uiItem.transaction.note ?: "Expense"
                                        TransactionType.INCOME -> uiItem.categoryName ?: uiItem.transaction.note ?: "Income"
                                        TransactionType.SENT_MONEY -> uiItem.transaction.recipient ?: "Sent Money"
                                        TransactionType.LOST -> uiItem.transaction.recipient ?: uiItem.transaction.note ?: "Lost Money"
                                        TransactionType.TRANSFER, TransactionType.SAVINGS_TRANSFER -> "${uiItem.fromWalletName ?: "Wallet"} → ${uiItem.toWalletName ?: "Vault"}"
                                        TransactionType.BALANCE_ADDITION -> "Balance Added"
                                    }
                                    
                                    val transactionTitle = uiItem.transaction.title
                                    val finalSubtitle = if (!transactionTitle.isNullOrBlank()) {
                                        "$transactionTitle${if (subtitle.isNotBlank() && subtitle != "Expense" && subtitle != "Income" && subtitle != "Balance Added") " • $subtitle" else ""}"
                                    } else {
                                        subtitle
                                    }
                                    
                                    TransactionRow(
                                        title = typeLabel,
                                        subtitle = finalSubtitle,
                                        amount = uiItem.transaction.amount,
                                        amountStyle = amountStyle,
                                        icon = icon,
                                        iconTint = iconTint,
                                        currencySymbol = currencySymbol,
                                        modifier = Modifier
                                            .clickable { onTransactionClick(uiItem.transaction.id) }
                                            .testTag("transaction_row_${uiItem.transaction.id}")
                                    )
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                                        modifier = Modifier.padding(horizontal = FintechTheme.spacing.md)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
