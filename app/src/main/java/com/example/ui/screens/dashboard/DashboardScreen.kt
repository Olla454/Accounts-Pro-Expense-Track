package com.example.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MyApplication
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.presentation.dashboard.DashboardUiState
import com.example.presentation.dashboard.DashboardViewModel
import com.example.presentation.dashboard.DashboardViewModelFactory
import com.example.ui.components.AmountStyle
import com.example.ui.components.FintechCard
import com.example.ui.components.MoneyAmount
import com.example.ui.components.PrimaryButton
import com.example.ui.components.TransactionRow
import com.example.ui.theme.FintechTheme
import com.example.ui.theme.MyApplicationTheme

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    onAddBalanceClick: () -> Unit = {},
    onSwapClick: () -> Unit = {},
    onSavingsClick: () -> Unit = {},
    onAddSpendingClick: () -> Unit = {},
    onEarnsTodayClick: () -> Unit = {},
    onSendsTodayClick: () -> Unit = {},
    onLostClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    val viewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModelFactory(
            appContainer.walletRepository,
            appContainer.financialRepository,
            appContainer.transactionRepository,
            appContainer.categoryRepository
        )
    )
    
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    DashboardContent(
        uiState = uiState,
        modifier = modifier,
        onAddBalanceClick = onAddBalanceClick,
        onSwapClick = onSwapClick,
        onSavingsClick = onSavingsClick,
        onAddSpendingClick = onAddSpendingClick,
        onEarnsTodayClick = onEarnsTodayClick,
        onSendsTodayClick = onSendsTodayClick,
        onLostClick = onLostClick,
        onHistoryClick = onHistoryClick
    )
}

@Composable
fun DashboardContent(
    uiState: DashboardUiState,
    modifier: Modifier = Modifier,
    onAddBalanceClick: () -> Unit = {},
    onSwapClick: () -> Unit = {},
    onSavingsClick: () -> Unit = {},
    onAddSpendingClick: () -> Unit = {},
    onEarnsTodayClick: () -> Unit = {},
    onSendsTodayClick: () -> Unit = {},
    onLostClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {}
) {
    if (uiState.isLoading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    if (uiState.error != null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(FintechTheme.spacing.lg)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(FintechTheme.spacing.md))
                Text(
                    text = uiState.error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        return
    }

    // Check if empty state
    val isEmpty = uiState.primaryWallet == null && uiState.recentTransactions.isEmpty()

    // Determine derived values for empty/production state
    val activeWalletName = uiState.primaryWallet?.name ?: "My Main Wallet"
    val primaryBalance = if (isEmpty) 0L else uiState.primaryBalance
    val todayIncome = if (isEmpty) 0L else uiState.todayIncome
    val todayExpense = if (isEmpty) 0L else uiState.todayExpense
    val todaySent = if (isEmpty) 0L else uiState.todaySent
    val savingsBalance = if (isEmpty) 0L else uiState.savingsBalance

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = FintechTheme.spacing.xl)
    ) {
        // 1. Header Section
        item {
            DashboardHeader(
                walletName = activeWalletName,
                onProfileClick = {}
            )
        }

        // 2. Primary Financial Surface
        item {
            PrimaryBalanceSurface(
                balance = primaryBalance,
                todayEarnings = todayIncome,
                currency = uiState.displayCurrency,
                modifier = Modifier.padding(horizontal = FintechTheme.spacing.md)
            )
        }

        // 3. Quick Actions
        item {
            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))
            DashboardQuickActions(
                onAddSpendingClick = onAddSpendingClick,
                onAddTBClick = onAddBalanceClick,
                onSwapClick = onSwapClick,
                onEarnsTodayClick = onEarnsTodayClick,
                onSendsTodayClick = onSendsTodayClick,
                onLostClick = onLostClick
            )
        }

        // 4. Today Overview
        item {
            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))
            Text(
                text = "Today's Activity",
                style = MaterialTheme.typography.titleMedium,
                color = FintechTheme.colors.textPrimary,
                modifier = Modifier.padding(horizontal = FintechTheme.spacing.md, vertical = FintechTheme.spacing.xs)
            )
            TodaySummary(
                income = todayIncome,
                expense = todayExpense,
                sent = todaySent,
                currency = uiState.displayCurrency,
                modifier = Modifier.padding(horizontal = FintechTheme.spacing.md)
            )
        }

        // 5. Wallet Area
        item {
            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))
            Text(
                text = "Main Accounts",
                style = MaterialTheme.typography.titleMedium,
                color = FintechTheme.colors.textPrimary,
                modifier = Modifier.padding(horizontal = FintechTheme.spacing.md, vertical = FintechTheme.spacing.xs)
            )
            WalletBalanceRow(
                walletName = activeWalletName,
                balance = primaryBalance,
                currency = uiState.displayCurrency,
                modifier = Modifier.padding(horizontal = FintechTheme.spacing.md)
            )
        }

        // 6. Savings Section
        item {
            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))
            Text(
                text = "Target Savings",
                style = MaterialTheme.typography.titleMedium,
                color = FintechTheme.colors.textPrimary,
                modifier = Modifier.padding(horizontal = FintechTheme.spacing.md, vertical = FintechTheme.spacing.xs)
            )
            SavingsSection(
                savingsBalance = savingsBalance,
                currency = uiState.displayCurrency,
                onClick = onSavingsClick,
                modifier = Modifier.padding(horizontal = FintechTheme.spacing.md)
            )
        }

        // 7. Recent Transactions / Empty Action Section
        if (isEmpty) {
            item {
                Spacer(modifier = Modifier.height(FintechTheme.spacing.lg))
                EmptyStateCard(
                    onActionClick = onAddBalanceClick,
                    modifier = Modifier.padding(horizontal = FintechTheme.spacing.md)
                )
            }
        } else {
            item {
                Spacer(modifier = Modifier.height(FintechTheme.spacing.lg))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = FintechTheme.spacing.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Transactions",
                        style = MaterialTheme.typography.titleMedium,
                        color = FintechTheme.colors.textPrimary
                    )
                    if (uiState.hasMoreTransactions) {
                        TextButton(
                            onClick = onHistoryClick,
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "See All",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(FintechTheme.spacing.xs))
            }

            items(uiState.recentTransactions) { transaction ->
                TransactionRowItem(uiItem = transaction, currency = uiState.displayCurrency)
                HorizontalDivider(
                    color = FintechTheme.colors.textMuted.copy(alpha = 0.12f),
                    modifier = Modifier.padding(horizontal = FintechTheme.spacing.md),
                    thickness = 0.5.dp
                )
            }
        }
    }
}

@Composable
fun DashboardHeader(
    walletName: String,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = FintechTheme.spacing.md, vertical = FintechTheme.spacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Welcome Back",
                style = MaterialTheme.typography.bodySmall,
                color = FintechTheme.colors.textSecondary
            )
            Text(
                text = walletName,
                style = MaterialTheme.typography.titleMedium,
                color = FintechTheme.colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = {},
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(FintechTheme.colors.surfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsNone,
                    contentDescription = "Notifications",
                    tint = FintechTheme.colors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(FintechTheme.spacing.xs))
            IconButton(
                onClick = onProfileClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(FintechTheme.colors.surfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = FintechTheme.colors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun PrimaryBalanceSurface(
    balance: Long,
    todayEarnings: Long,
    currency: String,
    modifier: Modifier = Modifier
) {
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val currentCurrency = com.example.domain.model.DisplayCurrency.fromCode(currency)
    
    FintechCard(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                // Subtle custom visual pattern matching reference without images
                val path1 = Path().apply {
                    moveTo(0f, size.height * 0.65f)
                    quadraticTo(
                        size.width * 0.35f, size.height * 0.85f,
                        size.width * 0.7f, size.height * 0.35f
                    )
                    quadraticTo(
                        size.width * 0.85f, size.height * 0.1f,
                        size.width, size.height * 0.2f
                    )
                }
                drawPath(
                    path = path1,
                    color = onSurfaceColor.copy(alpha = 0.015f), // extremely subtle
                    style = Stroke(width = 1.dp.toPx())
                )

                val path2 = Path().apply {
                    moveTo(0f, size.height * 0.8f)
                    quadraticTo(
                        size.width * 0.3f, size.height * 0.95f,
                        size.width * 0.65f, size.height * 0.45f
                    )
                    quadraticTo(
                        size.width * 0.8f, size.height * 0.2f,
                        size.width, size.height * 0.3f
                    )
                }
                drawPath(
                    path = path2,
                    color = onSurfaceColor.copy(alpha = 0.010f), // extremely subtle
                    style = Stroke(width = 1.dp.toPx())
                )
            },
        backgroundColor = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FintechTheme.spacing.lg)
        ) {
            Text(
                text = "Total Balance",
                style = MaterialTheme.typography.titleSmall,
                color = FintechTheme.colors.textSecondary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(FintechTheme.spacing.xs))
            
            // Primary Active Currency Amount dominates the visual hierarchy
            MoneyAmount(
                amount = balance,
                currencySymbol = currentCurrency.symbol,
                style = AmountStyle.NEUTRAL,
                textStyle = MaterialTheme.typography.displayMedium,
                isBdtAmount = true
            )
            
            Spacer(modifier = Modifier.height(FintechTheme.spacing.xxs))
            
            // Secondary currency conversion display
            if (!currency.equals("BDT", ignoreCase = true)) {
                val bdtFormatted = com.example.domain.MoneyFormatter.formatMinorUnits(balance, includeSymbol = true, symbol = "৳")
                Text(
                    text = "≈ $bdtFormatted BDT",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = FintechTheme.colors.textMuted,
                    fontWeight = FontWeight.Medium
                )
            } else {
                val usdCurr = com.example.domain.DisplayCurrencyManager.getCurrency("USD")
                val usdFormatted = com.example.domain.MoneyFormatter.formatDisplay(balance, usdCurr, includeSymbol = true)
                Text(
                    text = "≈ $usdFormatted USD",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = FintechTheme.colors.textMuted,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(
                        color = FintechTheme.colors.positive.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = FintechTheme.spacing.sm, vertical = FintechTheme.spacing.xs)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Income",
                    tint = FintechTheme.colors.positive,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(FintechTheme.spacing.xxs))
                Text(
                    text = "Today's Earnings: ",
                    style = MaterialTheme.typography.bodySmall,
                    color = FintechTheme.colors.textSecondary
                )
                MoneyAmount(
                    amount = todayEarnings,
                    currencySymbol = currentCurrency.symbol,
                    style = AmountStyle.POSITIVE,
                    textStyle = MaterialTheme.typography.bodySmall,
                    isBdtAmount = true
                )
            }
        }
    }
}

@Composable
fun DashboardQuickActions(
    onAddSpendingClick: () -> Unit,
    onAddTBClick: () -> Unit,
    onSwapClick: () -> Unit,
    onEarnsTodayClick: () -> Unit,
    onSendsTodayClick: () -> Unit,
    onLostClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(vertical = FintechTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(FintechTheme.spacing.md)
    ) {
        // Precise start padding using 0.dp spacer and spacedBy
        Spacer(modifier = Modifier.width(0.dp))
        
        val spendSpec = com.example.ui.components.getTransactionVisualSpec(com.example.domain.model.TransactionType.EXPENSE)
        QuickActionItem(
            label = spendSpec.label,
            icon = spendSpec.icon,
            iconColor = spendSpec.color,
            onClick = onAddSpendingClick
        )
        val balanceSpec = com.example.ui.components.getTransactionVisualSpec(com.example.domain.model.TransactionType.BALANCE_ADDITION)
        QuickActionItem(
            label = balanceSpec.label,
            icon = balanceSpec.icon,
            iconColor = balanceSpec.color,
            onClick = onAddTBClick
        )
        QuickActionItem(
            label = "Swap",
            icon = Icons.AutoMirrored.Filled.CompareArrows,
            iconColor = FintechTheme.colors.textPrimary,
            onClick = onSwapClick
        )
        val incomeSpec = com.example.ui.components.getTransactionVisualSpec(com.example.domain.model.TransactionType.INCOME)
        QuickActionItem(
            label = incomeSpec.label,
            icon = incomeSpec.icon,
            iconColor = incomeSpec.color,
            onClick = onEarnsTodayClick
        )
        val sendSpec = com.example.ui.components.getTransactionVisualSpec(com.example.domain.model.TransactionType.SENT_MONEY)
        QuickActionItem(
            label = sendSpec.label,
            icon = sendSpec.icon,
            iconColor = sendSpec.color,
            onClick = onSendsTodayClick
        )
        val lostSpec = com.example.ui.components.getTransactionVisualSpec(com.example.domain.model.TransactionType.LOST)
        QuickActionItem(
            label = lostSpec.label,
            icon = lostSpec.icon,
            iconColor = lostSpec.color,
            onClick = onLostClick
        )
        
        // Precise end padding using 0.dp spacer and spacedBy
        Spacer(modifier = Modifier.width(0.dp))
    }
}

@Composable
fun QuickActionItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(76.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = FintechTheme.spacing.xs)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(FintechTheme.colors.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(FintechTheme.spacing.xs))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = FintechTheme.colors.textSecondary,
            maxLines = 1,
            fontWeight = FontWeight.Medium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun TodaySummary(
    income: Long,
    expense: Long,
    sent: Long,
    currency: String,
    modifier: Modifier = Modifier
) {
    FintechCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = FintechTheme.colors.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FintechTheme.spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TodaySummaryItem(
                label = "Earns",
                amount = income,
                style = AmountStyle.POSITIVE,
                currency = currency,
                modifier = Modifier.weight(1f)
            )
            TodaySummaryDivider()
            TodaySummaryItem(
                label = "Spends",
                amount = expense,
                style = AmountStyle.NEGATIVE,
                currency = currency,
                modifier = Modifier.weight(1f)
            )
            TodaySummaryDivider()
            TodaySummaryItem(
                label = "Sends",
                amount = sent,
                style = AmountStyle.NEGATIVE,
                currency = currency,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun RowScopeTodaySummaryDivider() {
    // Left for empty, we can just use TodaySummaryDivider directly inside Row
}

@Composable
fun TodaySummaryDivider() {
    Box(
        modifier = Modifier
            .height(28.dp)
            .width(0.5.dp)
            .background(color = FintechTheme.colors.textMuted.copy(alpha = 0.15f))
    )
}

@Composable
fun TodaySummaryItem(
    label: String,
    amount: Long,
    style: AmountStyle,
    currency: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = FintechTheme.colors.textSecondary,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(FintechTheme.spacing.xxs))
        MoneyAmount(
            amount = amount,
            currencySymbol = currency,
            style = style,
            textStyle = MaterialTheme.typography.titleMedium,
            isBdtAmount = true
        )
    }
}

@Composable
fun WalletBalanceRow(
    walletName: String,
    balance: Long,
    currency: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = FintechTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = "Wallet Icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(FintechTheme.spacing.sm))
            Column {
                Text(
                    text = walletName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = FintechTheme.colors.textPrimary
                )
                Text(
                    text = "Primary Account · $currency",
                    style = MaterialTheme.typography.bodySmall,
                    color = FintechTheme.colors.textSecondary
                )
            }
        }
        MoneyAmount(
            amount = balance,
            currencySymbol = currency,
            style = AmountStyle.NEUTRAL,
            textStyle = MaterialTheme.typography.titleMedium,
            isBdtAmount = true
        )
    }
}

@Composable
fun SavingsSection(
    savingsBalance: Long,
    currency: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = FintechTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(FintechTheme.colors.savings.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Savings,
                    contentDescription = "Savings",
                    tint = FintechTheme.colors.savings,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(FintechTheme.spacing.sm))
            Column {
                Text(
                    text = "Total Savings",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = FintechTheme.colors.textPrimary
                )
                Text(
                    text = "Savings Vault · $currency",
                    style = MaterialTheme.typography.bodySmall,
                    color = FintechTheme.colors.textSecondary
                )
            }
        }
        
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            MoneyAmount(
                amount = savingsBalance,
                currencySymbol = currency,
                style = AmountStyle.SAVINGS,
                textStyle = MaterialTheme.typography.titleMedium,
                isBdtAmount = true
            )
            Spacer(modifier = Modifier.width(FintechTheme.spacing.md))
            Surface(
                onClick = onClick,
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                modifier = Modifier.testTag("target_savings_view_button")
            ) {
                Text(
                    text = "View",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = FintechTheme.spacing.md, vertical = FintechTheme.spacing.xs)
                )
            }
        }
    }
}

@Composable
fun TransactionRowItem(
    uiItem: com.example.presentation.model.TransactionUiItem,
    currency: String
) {
    val transaction = uiItem.transaction
    val amountStyle = when (transaction.type) {
        com.example.domain.model.TransactionType.INCOME, com.example.domain.model.TransactionType.BALANCE_ADDITION -> com.example.ui.components.AmountStyle.POSITIVE
        com.example.domain.model.TransactionType.EXPENSE -> com.example.ui.components.AmountStyle.NEGATIVE
        com.example.domain.model.TransactionType.SENT_MONEY -> com.example.ui.components.AmountStyle.SENT
        com.example.domain.model.TransactionType.LOST -> com.example.ui.components.AmountStyle.LOST
        com.example.domain.model.TransactionType.TRANSFER -> com.example.ui.components.AmountStyle.NEUTRAL
        com.example.domain.model.TransactionType.SAVINGS_TRANSFER -> com.example.ui.components.AmountStyle.SAVINGS
    }
    
    val visualSpec = com.example.ui.components.getTransactionVisualSpec(transaction.type)
    
    val subtitle = when (transaction.type) {
        com.example.domain.model.TransactionType.EXPENSE -> uiItem.categoryName ?: transaction.note ?: "Expense"
        com.example.domain.model.TransactionType.INCOME -> uiItem.categoryName ?: transaction.note ?: "Income"
        com.example.domain.model.TransactionType.SENT_MONEY -> transaction.recipient ?: "Sent Money"
        com.example.domain.model.TransactionType.LOST -> transaction.recipient ?: transaction.note ?: "Lost Money"
        com.example.domain.model.TransactionType.TRANSFER, com.example.domain.model.TransactionType.SAVINGS_TRANSFER -> "${uiItem.fromWalletName ?: "Wallet"} → ${uiItem.toWalletName ?: "Wallet"}"
        com.example.domain.model.TransactionType.BALANCE_ADDITION -> transaction.note ?: "Balance Added"
    }
    
    val transactionTitle = transaction.title ?: ""
    val finalSubtitle = if (transactionTitle.isNotBlank()) {
        "$transactionTitle${if (subtitle.isNotBlank() && subtitle != "Expense" && subtitle != "Income" && subtitle != "Balance Added") " • $subtitle" else ""}"
    } else {
        subtitle
    }

    val symbol = com.example.domain.DisplayCurrencyManager.getCurrencySymbol(currency)
    
    com.example.ui.components.TransactionRow(
        title = visualSpec.label,
        subtitle = finalSubtitle,
        amount = transaction.amount,
        amountStyle = amountStyle,
        icon = visualSpec.icon,
        iconTint = visualSpec.color,
        currencySymbol = symbol,
        isBdtAmount = true
    )
}

@Composable
fun EmptyStateCard(
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FintechCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Color(0xFF2E333D).copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FintechTheme.spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalanceWallet,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(FintechTheme.spacing.sm))
            Text(
                text = "No financial activity yet",
                style = MaterialTheme.typography.titleMedium,
                color = FintechTheme.colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(FintechTheme.spacing.xxs))
            Text(
                text = "Start tracking your finances by adding your first wallet balance. Once added, you will see recent activity, target savings, and trends here.",
                style = MaterialTheme.typography.bodySmall,
                color = FintechTheme.colors.textSecondary,
                modifier = Modifier.padding(horizontal = FintechTheme.spacing.sm),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))
            PrimaryButton(
                text = "Add Balance",
                onClick = onActionClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

private fun getPopulatedPreviewState() = DashboardUiState(
    isLoading = false,
    primaryBalance = 3000000L, // ৳30,000.00
    todayIncome = 25000L,     // ৳250.00
    todayExpense = 50000L,    // ৳500.00
    todaySent = 100000L,      // ৳1,000.00
    savingsBalance = 800000L, // ৳8,000.00
    displayCurrency = "BDT",
    primaryWallet = com.example.domain.model.Wallet(
        id = "w1",
        name = "Main Wallet",
        type = com.example.domain.model.WalletType.BANK,
        currency = "BDT",
        isActive = true,
        createdAt = 0L,
        updatedAt = 0L
    ),
    recentTransactions = emptyList()
)

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun DashboardDarkPopulatedPreview() {
    MyApplicationTheme(darkTheme = true) {
        DashboardContent(uiState = getPopulatedPreviewState())
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun DashboardLightPopulatedPreview() {
    MyApplicationTheme(darkTheme = false) {
        DashboardContent(uiState = getPopulatedPreviewState())
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun DashboardEmptyPreview() {
    MyApplicationTheme(darkTheme = true) {
        DashboardContent(
            uiState = DashboardUiState(
                isLoading = false,
                primaryWallet = null,
                recentTransactions = emptyList()
            )
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun DashboardLoadingPreview() {
    MyApplicationTheme(darkTheme = true) {
        DashboardContent(uiState = DashboardUiState(isLoading = true))
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun DashboardErrorPreview() {
    MyApplicationTheme(darkTheme = true) {
        DashboardContent(
            uiState = DashboardUiState(
                isLoading = false,
                error = "Connection timeout. Please check your network and try again."
            )
        )
    }
}
