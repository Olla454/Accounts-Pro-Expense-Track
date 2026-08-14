package com.example.ui.screens.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MyApplication
import com.example.domain.DateTimeUtils
import com.example.domain.DisplayCurrencyManager
import com.example.domain.Money
import com.example.domain.MoneyFormatter
import com.example.domain.model.TransactionType
import com.example.presentation.history.TransactionDetailEvent
import com.example.presentation.history.TransactionDetailState
import com.example.presentation.history.TransactionDetailViewModel
import com.example.presentation.history.TransactionDetailViewModelFactory
import com.example.ui.theme.FintechTheme
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    transactionId: String,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    val viewModel: TransactionDetailViewModel = viewModel(
        factory = TransactionDetailViewModelFactory(
            transactionId,
            appContainer.transactionRepository,
            appContainer.walletRepository,
            appContainer.categoryRepository,
            appContainer.financialEngine
        )
    )

    val state by viewModel.state.collectAsStateWithLifecycle()
    val isDeleting by viewModel.isDeleting.collectAsStateWithLifecycle()
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.uiEvent) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is TransactionDetailEvent.DeleteSuccess -> {
                    onNavigateBack()
                }
                is TransactionDetailEvent.DeleteError -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    val displayCurrency by DisplayCurrencyManager.displayCurrency.collectAsStateWithLifecycle()
    val currencySymbol = DisplayCurrencyManager.getCurrencySymbol(displayCurrency)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Transaction Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    if (state is TransactionDetailState.Success) {
                        IconButton(
                            onClick = { onNavigateToEdit(transactionId) },
                            modifier = Modifier.testTag("edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Transaction"
                            )
                        }
                        IconButton(
                            onClick = { showDeleteConfirmation = true },
                            modifier = Modifier.testTag("delete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Transaction",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val currentState = state) {
                is TransactionDetailState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                is TransactionDetailState.NotFound -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Transaction not found",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = onNavigateBack) {
                                Text("Go Back")
                            }
                        }
                    }
                }
                is TransactionDetailState.Success -> {
                    val tx = currentState.transaction
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(FintechTheme.spacing.md),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Transaction Type Badge
                        val badgeColor = when (tx.type) {
                            TransactionType.INCOME, TransactionType.BALANCE_ADDITION -> FintechTheme.colors.positive
                            TransactionType.EXPENSE -> FintechTheme.colors.negative
                            TransactionType.SENT_MONEY -> FintechTheme.colors.sent
                            TransactionType.LOST -> FintechTheme.colors.lost
                            TransactionType.TRANSFER -> FintechTheme.colors.textSecondary
                            TransactionType.SAVINGS_TRANSFER -> FintechTheme.colors.savings
                        }
                        
                        Surface(
                            color = badgeColor.copy(alpha = 0.12f),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = if (tx.type == TransactionType.SAVINGS_TRANSFER) "SAVINGS" else tx.type.name.replace("_", " "),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor
                            )
                        }

                        // Amount (Primary Dominant)
                        val amountPrefix = when (tx.type) {
                            TransactionType.INCOME, TransactionType.BALANCE_ADDITION -> "+"
                            TransactionType.EXPENSE, TransactionType.SENT_MONEY, TransactionType.LOST -> "−"
                            TransactionType.TRANSFER, TransactionType.SAVINGS_TRANSFER -> ""
                        }
                        val formattedAmount = MoneyFormatter.formatBdt(Money(tx.amount))
                        val displayAmountText = "$amountPrefix$formattedAmount"
                        
                        Text(
                            text = displayAmountText,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (tx.type == TransactionType.LOST) FintechTheme.colors.lost else if (tx.type == TransactionType.SENT_MONEY) FintechTheme.colors.sent else if (amountPrefix == "+") FintechTheme.colors.positive else if (amountPrefix == "−") FintechTheme.colors.negative else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.testTag("detail_amount")
                        )

                        // Secondary currency conversion display
                        if (displayCurrency != "BDT") {
                            val dispCurr = com.example.domain.model.DisplayCurrency.fromCode(displayCurrency)
                            val secondaryFormatted = MoneyFormatter.formatDisplay(tx.amount, dispCurr, includeSymbol = true)
                            Text(
                                text = "≈ $secondaryFormatted",
                                style = MaterialTheme.typography.titleMedium,
                                color = FintechTheme.colors.textSecondary,
                                modifier = Modifier.padding(top = 4.dp).testTag("detail_amount_secondary")
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Details Card/Surface
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(FintechTheme.spacing.md),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                when (tx.type) {
                                    TransactionType.SENT_MONEY -> {
                                        DetailRow(label = "To Whom", value = tx.recipient.takeUnless { it.isNullOrBlank() } ?: "None")
                                        if (!tx.title.isNullOrBlank()) {
                                            DetailRow(label = "Title / Reason", value = tx.title)
                                        }
                                        DetailRow(label = "Source Wallet", value = currentState.fromWalletName ?: "None")
                                    }
                                    TransactionType.LOST -> {
                                        if (!tx.title.isNullOrBlank()) {
                                            DetailRow(label = "Title / Purpose", value = tx.title)
                                        }
                                        if (!tx.recipient.isNullOrBlank()) {
                                            DetailRow(label = "How & Where", value = tx.recipient)
                                        }
                                        DetailRow(label = "Source Wallet", value = currentState.fromWalletName ?: "None")
                                    }
                                    else -> {
                                        DetailRow(label = "Title", value = tx.title.takeUnless { it.isNullOrBlank() } ?: "Untitled")
                                        when (tx.type) {
                                            TransactionType.EXPENSE -> {
                                                DetailRow(label = "Source Wallet", value = currentState.fromWalletName ?: "None")
                                                DetailRow(label = "Category", value = currentState.categoryName ?: "None")
                                            }
                                            TransactionType.INCOME -> {
                                                DetailRow(label = "Destination Wallet", value = currentState.toWalletName ?: "None")
                                                DetailRow(label = "Category", value = currentState.categoryName ?: "None")
                                            }
                                            TransactionType.BALANCE_ADDITION -> {
                                                DetailRow(label = "Destination Wallet", value = currentState.toWalletName ?: "None")
                                            }
                                            TransactionType.TRANSFER, TransactionType.SAVINGS_TRANSFER -> {
                                                DetailRow(label = "From Wallet", value = currentState.fromWalletName ?: "None")
                                                DetailRow(label = "To Wallet", value = currentState.toWalletName ?: "None")
                                            }
                                            else -> {}
                                        }
                                    }
                                }

                                if (!tx.note.isNullOrBlank()) {
                                    DetailRow(label = "Note", value = tx.note)
                                }

                                DetailRow(label = "Effective Date", value = DateTimeUtils.formatDateTime(tx.timestamp))
                                DetailRow(label = "Created At", value = DateTimeUtils.formatDateTime(tx.createdAt))
                            }
                        }
                    }
                }
            }

            if (isDeleting) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete Transaction") },
            text = { Text("Are you sure you want to delete this transaction? Deleting it will automatically recalculate the wallet balances in the ledger.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        viewModel.deleteTransaction()
                    },
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text("Confirm", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmation = false },
                    modifier = Modifier.testTag("cancel_delete_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = FintechTheme.colors.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
