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
import com.example.ui.theme.FintechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTransactionScreen(
    transactionId: String,
    onNavigateBack: () -> Unit,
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
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }

    var fromWalletDropdownExpanded by remember { mutableStateOf(false) }
    var toWalletDropdownExpanded by remember { mutableStateOf(false) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Initialize fields once transaction is loaded
    LaunchedEffect(tx) {
        tx?.let { transaction ->
            amountInput = (transaction.amount / 100.0).toString()
            titleInput = transaction.title ?: ""
            noteInput = transaction.note ?: ""
            recipientInput = transaction.recipient ?: ""
            selectedFromWalletId = transaction.fromWalletId
            selectedToWalletId = transaction.toWalletId
            selectedCategoryId = transaction.categoryId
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

                // Title
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Title") },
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

                // Recipient (only for Sent Money)
                if (transaction.type == TransactionType.SENT_MONEY) {
                    OutlinedTextField(
                        value = recipientInput,
                        onValueChange = { recipientInput = it },
                        label = { Text("Recipient") },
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
                    val currentFromWalletName = wallets.firstOrNull { it.id == selectedFromWalletId }?.name ?: "Select Source Wallet"
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = currentFromWalletName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Source Wallet") },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Dropdown") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { fromWalletDropdownExpanded = true }
                                .testTag("edit_source_wallet_selector"),
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        DropdownMenu(
                            expanded = fromWalletDropdownExpanded,
                            onDismissRequest = { fromWalletDropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.9f).heightIn(max = 240.dp)
                        ) {
                            wallets.forEach { wallet ->
                                DropdownMenuItem(
                                    text = { Text(wallet.name) },
                                    onClick = {
                                        selectedFromWalletId = wallet.id
                                        fromWalletDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("edit_source_wallet_${wallet.id}")
                                )
                            }
                        }
                    }
                }

                // Destination Wallet Selector (Income, Balance Addition, Transfer, Savings Transfer)
                val needsDestinationWallet = transaction.type == TransactionType.INCOME ||
                        transaction.type == TransactionType.BALANCE_ADDITION ||
                        transaction.type == TransactionType.TRANSFER ||
                        transaction.type == TransactionType.SAVINGS_TRANSFER

                if (needsDestinationWallet) {
                    val currentToWalletName = wallets.firstOrNull { it.id == selectedToWalletId }?.name ?: "Select Destination Wallet"
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = currentToWalletName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Destination Wallet") },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Dropdown") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { toWalletDropdownExpanded = true }
                                .testTag("edit_destination_wallet_selector"),
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        DropdownMenu(
                            expanded = toWalletDropdownExpanded,
                            onDismissRequest = { toWalletDropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.9f).heightIn(max = 240.dp)
                        ) {
                            wallets.forEach { wallet ->
                                DropdownMenuItem(
                                    text = { Text(wallet.name) },
                                    onClick = {
                                        selectedToWalletId = wallet.id
                                        toWalletDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("edit_destination_wallet_${wallet.id}")
                                )
                            }
                        }
                    }
                }

                // Category Selector (Expense, Income)
                val needsCategory = transaction.type == TransactionType.EXPENSE ||
                        transaction.type == TransactionType.INCOME

                if (needsCategory) {
                    val currentCategoryName = filteredCategories.firstOrNull { it.id == selectedCategoryId }?.name ?: "Select Category"
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = currentCategoryName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Dropdown") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { categoryDropdownExpanded = true }
                                .testTag("edit_category_selector"),
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        DropdownMenu(
                            expanded = categoryDropdownExpanded,
                            onDismissRequest = { categoryDropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.9f).heightIn(max = 240.dp)
                        ) {
                            filteredCategories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.name) },
                                    onClick = {
                                        selectedCategoryId = category.id
                                        categoryDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("edit_category_${category.id}")
                                )
                            }
                        }
                    }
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
                                categoryId = selectedCategoryId,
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
