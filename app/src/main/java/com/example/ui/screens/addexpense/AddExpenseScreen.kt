package com.example.ui.screens.addexpense

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MyApplication
import com.example.presentation.addexpense.AddExpenseStatus
import com.example.presentation.addexpense.AddExpenseViewModel
import com.example.presentation.addexpense.AddExpenseViewModelFactory
import com.example.ui.components.PrimaryButton
import com.example.ui.components.WalletSelector
import com.example.ui.theme.FintechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCreateWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    val viewModel: AddExpenseViewModel = viewModel(
        factory = AddExpenseViewModelFactory(
            appContainer.walletRepository,
            appContainer.categoryRepository,
            appContainer.financialEngine
        )
    )

    val wallets by viewModel.activeWallets.collectAsStateWithLifecycle()
    val categories by viewModel.expenseCategories.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()

    AddExpenseContent(
        wallets = wallets,
        categories = categories,
        status = status,
        onNavigateBack = onNavigateBack,
        onNavigateToCreateWallet = onNavigateToCreateWallet,
        onAddExpense = { amount, walletId, categoryId, title, note ->
            viewModel.addExpense(amount, walletId, categoryId, title, note)
        },
        onResetStatus = { viewModel.resetStatus() },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseContent(
    wallets: List<com.example.domain.model.Wallet>,
    categories: List<com.example.domain.model.Category>,
    status: AddExpenseStatus,
    onNavigateBack: () -> Unit,
    onNavigateToCreateWallet: () -> Unit,
    onAddExpense: (Long, String, String, String, String) -> Unit,
    onResetStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var amountStr by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedWalletId by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("") }

    var previousWallets by remember { mutableStateOf<List<com.example.domain.model.Wallet>>(emptyList()) }
    LaunchedEffect(wallets) {
        if (wallets.isNotEmpty()) {
            if (previousWallets.isNotEmpty()) {
                val addedWallet = wallets.find { w -> previousWallets.none { it.id == w.id } }
                if (addedWallet != null) {
                    selectedWalletId = addedWallet.id
                }
            } else if (selectedWalletId.isEmpty()) {
                selectedWalletId = wallets.first().id
            }
        }
        previousWallets = wallets
    }

    LaunchedEffect(categories) {
        if (categories.isNotEmpty() && categoryInput.isEmpty()) {
            categoryInput = categories.first().name
        }
    }

    LaunchedEffect(status) {
        if (status is AddExpenseStatus.Success) {
            onNavigateBack()
            onResetStatus()
        }
    }

    val selectedWallet = wallets.find { it.id == selectedWalletId }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Add Spend", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("add_expense_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(FintechTheme.spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Amount Input Field
            OutlinedTextField(
                value = amountStr,
                onValueChange = { amountStr = it },
                label = { Text("Amount") },
                placeholder = { Text("0.00") },
                singleLine = true,
                prefix = { Text(selectedWallet?.currency ?: "৳") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_expense_amount_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // Category Input Field
            OutlinedTextField(
                value = categoryInput,
                onValueChange = { categoryInput = it },
                label = { Text("Category") },
                placeholder = { Text("Enter category") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_expense_category_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // Wallet Selector Dropdown
            WalletSelector(
                label = "Source Wallet",
                selectedWallet = selectedWallet,
                wallets = wallets,
                onWalletSelected = { selectedWalletId = it.id },
                testTag = "add_expense_wallet_selector",
                onCreateWalletClick = onNavigateToCreateWallet
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // Title Field (Optional)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title / Purpose") },
                placeholder = { Text("e.g. Groceries, Dinner") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_expense_title_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // Note Field (Optional)
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (Optional)") },
                placeholder = { Text("Add secondary details here") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_expense_note_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.lg))

            // Status feedback
            if (status is AddExpenseStatus.Error) {
                Text(
                    text = (status as AddExpenseStatus.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = FintechTheme.spacing.md)
                )
            }

            // Save Button
            if (status is AddExpenseStatus.Loading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("add_expense_loading_indicator")
                )
            } else {
                PrimaryButton(
                    text = "Add Spend",
                    onClick = {
                        val amountMinor = com.example.domain.Money.parseFromInput(amountStr) ?: 0L
                        onAddExpense(
                            amountMinor,
                            selectedWalletId,
                            categoryInput,
                            title,
                            note
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_expense_submit_button")
                )
            }
        }
    }
}
