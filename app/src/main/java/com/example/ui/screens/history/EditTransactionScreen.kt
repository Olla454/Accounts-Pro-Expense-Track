package com.example.ui.screens.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MyApplication
import com.example.domain.Money
import com.example.domain.model.CategoryType
import com.example.domain.model.TransactionType
import com.example.presentation.history.EditTransactionStatus
import com.example.presentation.history.EditTransactionViewModel
import com.example.presentation.history.EditTransactionViewModelFactory
import com.example.ui.components.PrimaryButton
import com.example.ui.components.WalletSelector
import com.example.ui.theme.FintechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTransactionScreen(
    transactionId: String,
    onNavigateBack: () -> Unit,
    onNavigateToCreateWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    val viewModel: EditTransactionViewModel = viewModel(
        factory = EditTransactionViewModelFactory(
            transactionId,
            appContainer.transactionRepository,
            appContainer.walletRepository,
            appContainer.categoryRepository,
            appContainer.financialEngine
        )
    )

    val tx by viewModel.transaction.collectAsStateWithLifecycle()
    val wallets by viewModel.activeWallets.collectAsStateWithLifecycle()
    val allCategories by viewModel.categories.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()

    var amountInput by remember { mutableStateOf("") }
    var titleInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var recipientInput by remember { mutableStateOf("") }

    var selectedFromWalletId by remember { mutableStateOf<String?>(null) }
    var selectedToWalletId by remember { mutableStateOf<String?>(null) }
    var categoryInput by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }

    var previousWallets by remember { mutableStateOf<List<com.example.domain.model.Wallet>>(emptyList()) }
    LaunchedEffect(wallets) {
        if (wallets.isNotEmpty()) {
            if (previousWallets.isNotEmpty()) {
                val addedWallet = wallets.find { w -> previousWallets.none { it.id == w.id } }
                if (addedWallet != null) {
                    if (selectedFromWalletId != null) {
                        selectedFromWalletId = addedWallet.id
                    }
                    if (selectedToWalletId != null) {
                        selectedToWalletId = addedWallet.id
                    }
                }
            }
        }
        previousWallets = wallets
    }

    // Initialize fields once transaction is loaded
    LaunchedEffect(tx, allCategories) {
        tx?.let { transaction ->
            if (amountInput.isEmpty()) {
                amountInput = (transaction.amount / 100.0).toString()
                titleInput = transaction.title ?: ""
                noteInput = transaction.note ?: ""
                recipientInput = transaction.recipient ?: ""
                selectedFromWalletId = transaction.fromWalletId
                selectedToWalletId = transaction.toWalletId
            }
            if (categoryInput.isEmpty() && transaction.categoryId != null) {
                categoryInput = allCategories.firstOrNull { it.id == transaction.categoryId }?.name ?: transaction.categoryId
            }
        }
    }

    LaunchedEffect(status) {
        if (status is EditTransactionStatus.Success) {
            onNavigateBack()
        } else if (status is EditTransactionStatus.Error) {
            snackbarHostState.showSnackbar((status as EditTransactionStatus.Error).message)
            viewModel.resetStatus()
        }
    }

    val filteredCategories = remember(tx, allCategories) {
        val currentTx = tx ?: return@remember emptyList()
        val expectedType = when (currentTx.type) {
            TransactionType.EXPENSE -> CategoryType.EXPENSE
            TransactionType.INCOME -> CategoryType.INCOME
            else -> null
        }
        if (expectedType != null) {
            allCategories.filter { it.type == expectedType }
        } else {
            emptyList()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Edit Transaction", fontWeight = FontWeight.Bold) },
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        if (tx == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            val transaction = tx!!
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(FintechTheme.spacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Read-only indicator of Transaction Type
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Transaction Type",
                            style = MaterialTheme.typography.labelSmall,
                            color = FintechTheme.colors.textSecondary
                        )
                        Text(
                            text = transaction.type.name.replace("_", " "),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Amount
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("Amount (BDT)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("edit_amount_input"),
                    singleLine = true
                )

                // Title / Reason
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text(if (transaction.type == TransactionType.SENT_MONEY) "Title / Reason" else "Title") },
                    modifier = Modifier.fillMaxWidth().testTag("edit_title_input"),
                    singleLine = true
                )

                // Note
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("Note (Optional)") },
                    modifier = Modifier.fillMaxWidth().testTag("edit_note_input"),
                    maxLines = 3
                )

                // Recipient / To Whom (only for Sent Money)
                if (transaction.type == TransactionType.SENT_MONEY) {
                    OutlinedTextField(
                        value = recipientInput,
                        onValueChange = { recipientInput = it },
                        label = { Text("To Whom") },
                        modifier = Modifier.fillMaxWidth().testTag("edit_recipient_input"),
                        singleLine = true
                    )
                }

                // Source Wallet Selector (Expense, Sent Money, Transfer, Savings Transfer)
                val needsSourceWallet = transaction.type == TransactionType.EXPENSE ||
                        transaction.type == TransactionType.SENT_MONEY ||
                        transaction.type == TransactionType.TRANSFER ||
                        transaction.type == TransactionType.SAVINGS_TRANSFER

                if (needsSourceWallet) {
                    val selectedFromWallet = wallets.find { it.id == selectedFromWalletId }
                    WalletSelector(
                        label = "Source Wallet",
                        selectedWallet = selectedFromWallet,
                        wallets = wallets,
                        onWalletSelected = { selectedFromWalletId = it.id },
                        testTag = "edit_source_wallet_selector",
                        onCreateWalletClick = onNavigateToCreateWallet
                    )
                }

                // Destination Wallet Selector (Income, Balance Addition, Transfer, Savings Transfer)
                val needsDestinationWallet = transaction.type == TransactionType.INCOME ||
                        transaction.type == TransactionType.BALANCE_ADDITION ||
                        transaction.type == TransactionType.TRANSFER ||
                        transaction.type == TransactionType.SAVINGS_TRANSFER

                if (needsDestinationWallet) {
                    val selectedToWallet = wallets.find { it.id == selectedToWalletId }
                    WalletSelector(
                        label = "Destination Wallet",
                        selectedWallet = selectedToWallet,
                        wallets = wallets,
                        onWalletSelected = { selectedToWalletId = it.id },
                        testTag = "edit_destination_wallet_selector",
                        onCreateWalletClick = onNavigateToCreateWallet
                    )
                }

                // Category Selector (Expense, Income)
                val needsCategory = transaction.type == TransactionType.EXPENSE ||
                        transaction.type == TransactionType.INCOME

                if (needsCategory) {
                    OutlinedTextField(
                        value = categoryInput,
                        onValueChange = { categoryInput = it },
                        label = { Text("Category") },
                        placeholder = { Text("Enter category") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_category_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Submit button
                if (status is EditTransactionStatus.Loading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                } else {
                    PrimaryButton(
                        text = "Save Changes",
                        onClick = {
                            val parsedAmount = Money.parseFromInput(amountInput)
                            viewModel.editTransaction(
                                amountMinor = parsedAmount,
                                fromWalletId = selectedFromWalletId,
                                toWalletId = selectedToWalletId,
                                categoryInput = categoryInput,
                                title = titleInput,
                                recipient = recipientInput,
                                note = noteInput,
                                timestamp = transaction.timestamp // Preserve original effective timestamp
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_changes_button")
                    )
                }
            }
        }
    }
}
