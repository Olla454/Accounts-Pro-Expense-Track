package com.example.ui.screens.savings

import android.widget.Toast
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MyApplication
import com.example.domain.model.Wallet
import com.example.presentation.savings.SavingsGoalOperationStatus
import com.example.presentation.savings.SavingsGoalUiState
import com.example.presentation.savings.SavingsGoalViewModel
import com.example.presentation.savings.SavingsGoalViewModelFactory
import com.example.ui.theme.FintechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSavingsGoalScreen(
    goalId: String?,
    onNavigateBack: () -> Unit,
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

    val uiState by viewModel.uiState.collectAsState()
    val activeWallets by viewModel.activeWallets.collectAsState()
    val operationStatus by viewModel.operationStatus.collectAsState()

    var title by remember { mutableStateOf("") }
    var targetAmountStr by remember { mutableStateOf("") }
    var selectedWallet by remember { mutableStateOf<Wallet?>(null) }
    var daysToComplete by remember { mutableStateOf("90") } // Default to 90 days deadline helper

    var isEditMode by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }
    var expandedWalletDropdown by remember { mutableStateOf(false) }

    // Pre-populate if in Edit mode
    if (goalId != null && !initialized) {
        isEditMode = true
        when (val state = uiState) {
            is SavingsGoalUiState.Success -> {
                val existing = state.goals.find { it.goal.id == goalId }
                if (existing != null) {
                    title = existing.goal.title
                    targetAmountStr = String.format(java.util.Locale.US, "%.2f", existing.goal.targetAmount / 100.0)
                    selectedWallet = activeWallets.find { it.id == existing.goal.linkedWalletId }
                    
                    val currentTs = System.currentTimeMillis()
                    val dl = existing.goal.deadline
                    daysToComplete = if (dl != null && dl > currentTs) {
                        val diffDays = ((dl - currentTs) / (1000 * 60 * 60 * 24)).coerceAtLeast(1)
                        diffDays.toString()
                    } else {
                        "90"
                    }
                    initialized = true
                }
            }
            else -> {}
        }
    }

    // Set default wallet if none selected
    LaunchedEffect(activeWallets) {
        if (selectedWallet == null && activeWallets.isNotEmpty() && !isEditMode) {
            selectedWallet = activeWallets.first()
        }
    }

    LaunchedEffect(operationStatus) {
        when (val status = operationStatus) {
            is SavingsGoalOperationStatus.Success -> {
                Toast.makeText(context, if (isEditMode) "Savings goal updated!" else "Savings goal created!", Toast.LENGTH_SHORT).show()
                viewModel.resetOperationStatus()
                onNavigateBack()
            }
            is SavingsGoalOperationStatus.Error -> {
                Toast.makeText(context, status.message, Toast.LENGTH_LONG).show()
                viewModel.resetOperationStatus()
            }
            else -> {}
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Savings Goal" else "Create Savings Goal",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("create_savings_goal_back_button")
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
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        if (isEditMode && !initialized) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(FintechTheme.spacing.md)
            ) {
                Text(
                    text = "SAVINGS GOAL DETAILS",
                    style = MaterialTheme.typography.labelMedium,
                    color = FintechTheme.colors.textMuted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = FintechTheme.spacing.sm)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Savings Goal Title") },
                    placeholder = { Text("e.g. New Car Fund, Emergency Savings") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = FintechTheme.spacing.md)
                        .testTag("goal_title_input")
                )

                OutlinedTextField(
                    value = targetAmountStr,
                    onValueChange = { targetAmountStr = it },
                    label = { Text("Target Amount (BDT)") },
                    placeholder = { Text("e.g. 50000") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = FintechTheme.spacing.md)
                        .testTag("goal_target_amount_input")
                )

                Text(
                    text = "LINKED WALLET (WHERE SAVINGS ARE DEPOSITED)",
                    style = MaterialTheme.typography.labelMedium,
                    color = FintechTheme.colors.textMuted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = FintechTheme.spacing.sm)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = FintechTheme.spacing.md)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedWalletDropdown = true }
                            .testTag("goal_wallet_selector"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(FintechTheme.spacing.md),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedWallet?.name ?: "Select compatible Wallet",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selectedWallet != null) MaterialTheme.colorScheme.onSurface else FintechTheme.colors.textMuted
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                    }

                    DropdownMenu(
                        expanded = expandedWalletDropdown,
                        onDismissRequest = { expandedWalletDropdown = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        activeWallets.forEach { wallet ->
                            DropdownMenuItem(
                                text = { Text(wallet.name + " (" + wallet.type.name + ")") },
                                onClick = {
                                    selectedWallet = wallet
                                    expandedWalletDropdown = false
                                },
                                modifier = Modifier.testTag("goal_wallet_option_${wallet.id}")
                            )
                        }
                    }
                }

                Text(
                    text = "DEADLINE (DAYS FROM NOW)",
                    style = MaterialTheme.typography.labelMedium,
                    color = FintechTheme.colors.textMuted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = FintechTheme.spacing.sm)
                )

                OutlinedTextField(
                    value = daysToComplete,
                    onValueChange = { daysToComplete = it },
                    label = { Text("Days from today") },
                    placeholder = { Text("e.g. 90") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = FintechTheme.spacing.xl)
                        .testTag("goal_deadline_days_input")
                )

                Button(
                    onClick = {
                        val amountDouble = targetAmountStr.toDoubleOrNull()
                        if (amountDouble == null || amountDouble <= 0.0) {
                            Toast.makeText(context, "Please enter a valid target amount.", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val amountMinor = (amountDouble * 100.0).toLong()

                        val days = daysToComplete.toLongOrNull()
                        val deadlineTs = if (days != null && days > 0) {
                            System.currentTimeMillis() + (days * 24 * 60 * 60 * 1000)
                        } else null

                        val walletId = selectedWallet?.id
                        if (walletId == null) {
                            Toast.makeText(context, "Please select a compatible wallet.", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        if (isEditMode && goalId != null) {
                            viewModel.updateSavingsGoal(goalId, title, amountMinor, deadlineTs, walletId)
                        } else {
                            viewModel.createSavingsGoal(title, amountMinor, deadlineTs, walletId)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("goal_save_button"),
                    enabled = operationStatus !is SavingsGoalOperationStatus.Loading
                ) {
                    if (operationStatus is SavingsGoalOperationStatus.Loading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(text = if (isEditMode) "Save Goal" else "Create Savings Goal", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
