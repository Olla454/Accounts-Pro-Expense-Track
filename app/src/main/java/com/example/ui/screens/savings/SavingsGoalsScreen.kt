package com.example.ui.screens.savings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MyApplication
import com.example.domain.DisplayCurrencyManager
import com.example.domain.Money
import com.example.domain.MoneyFormatter
import com.example.presentation.savings.SavingsGoalUiState
import com.example.presentation.savings.SavingsGoalViewModel
import com.example.presentation.savings.SavingsGoalViewModelFactory
import com.example.presentation.settings.SettingsViewModel
import com.example.presentation.settings.SettingsViewModelFactory
import com.example.ui.theme.FintechTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsGoalsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCreateGoal: () -> Unit,
    onNavigateToEditGoal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    
    val viewModel: SavingsGoalViewModel = viewModel(
        factory = SavingsGoalViewModelFactory(
            appContainer.savingsGoalRepository,
            appContainer.walletRepository,
            appContainer.financialRepository
        )
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(appContainer.settingsRepository)
    )

    val uiState by viewModel.uiState.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    val displayCurrency = settings.displayCurrency

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Savings Goals",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("savings_goals_back_button")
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
            FloatingActionButton(
                onClick = onNavigateToCreateGoal,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("create_savings_goal_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Goal")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        when (val state = uiState) {
            is SavingsGoalUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is SavingsGoalUiState.Success -> {
                if (state.goals.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(FintechTheme.spacing.xl),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No savings goals. Click + to set a target!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = FintechTheme.colors.textSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(FintechTheme.spacing.md)
                    ) {
                        items(state.goals) { goalWithProgress ->
                            SavingsGoalItemCard(
                                goalWithProgress = goalWithProgress,
                                displayCurrency = displayCurrency,
                                onEditClick = { onNavigateToEditGoal(goalWithProgress.goal.id) },
                                onDeleteClick = { viewModel.deleteSavingsGoal(goalWithProgress.goal.id) }
                            )
                        }
                    }
                }
            }
            is SavingsGoalUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = state.message, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun SavingsGoalItemCard(
    goalWithProgress: com.example.presentation.savings.SavingsGoalWithProgress,
    displayCurrency: String,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goal = goalWithProgress.goal
    val rate = DisplayCurrencyManager.getExchangeRate(displayCurrency)
    val symbol = DisplayCurrencyManager.getCurrencySymbol(displayCurrency)

    fun formatMoney(amount: Long): String {
        return if (displayCurrency == "BDT") {
            MoneyFormatter.formatMinorUnits(amount, symbol = symbol)
        } else {
            MoneyFormatter.formatDisplayConversion(Money(amount), rate, symbol)
        }
    }

    val targetStr = formatMoney(goalWithProgress.targetAmount)
    val currentStr = formatMoney(goalWithProgress.currentAmount)
    val remainingStr = formatMoney(goalWithProgress.remainingAmount)

    val progressFraction = (goalWithProgress.percentageProgress / 100f).coerceIn(0f, 1f)

    val (statusColor, statusBg, statusLabel) = when (goalWithProgress.status) {
        "COMPLETED" -> Triple(FintechTheme.colors.positive, FintechTheme.colors.positive.copy(alpha = 0.1f), "Completed")
        "OVERDUE" -> Triple(FintechTheme.colors.negative, FintechTheme.colors.negative.copy(alpha = 0.1f), "Overdue")
        else -> Triple(FintechTheme.colors.savings, FintechTheme.colors.savings.copy(alpha = 0.1f), "Active")
    }

    val deadlineStr = goal.deadline?.let {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        "By " + sdf.format(Date(it))
    } ?: "No Deadline"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag("savings_goal_card_${goal.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FintechTheme.spacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(statusBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = "Goal",
                        tint = statusColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(FintechTheme.spacing.sm))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = goal.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Wallet: ${goalWithProgress.linkedWalletName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = FintechTheme.colors.textSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(statusBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(text = "CURRENT SAVED", style = MaterialTheme.typography.labelSmall, color = FintechTheme.colors.textMuted)
                    Text(text = currentStr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = statusColor)
                }
                Spacer(modifier = Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "TARGET GOAL", style = MaterialTheme.typography.labelSmall, color = FintechTheme.colors.textMuted)
                    Text(text = targetStr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            Spacer(modifier = Modifier.height(FintechTheme.spacing.xs))

            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.xs))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${String.format("%.1f", goalWithProgress.percentageProgress)}% Saved • $deadlineStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = FintechTheme.colors.textSecondary
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("goal_edit_button_${goal.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Goal",
                        tint = FintechTheme.colors.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("goal_delete_button_${goal.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Goal",
                        tint = FintechTheme.colors.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
