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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.example.ui.theme.FintechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    onNavigateBack: () -> Unit,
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

    var amountStr by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedWalletId by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf("") }
    
    var walletDropdownExpanded by remember { mutableStateOf(false) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(wallets) {
        if (wallets.isNotEmpty() && selectedWalletId.isEmpty()) {
            selectedWalletId = wallets.first().id
        }
    }

    LaunchedEffect(categories) {
        if (categories.isNotEmpty() && selectedCategoryId.isEmpty()) {
            selectedCategoryId = categories.first().id
        }
    }

    LaunchedEffect(status) {
        if (status is AddExpenseStatus.Success) {
            onNavigateBack()
            viewModel.resetStatus()
        }
    }

    val selectedWallet = wallets.find { it.id == selectedWalletId }
    val selectedCategory = categories.find { it.id == selectedCategoryId }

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

            // Category Selector Dropdown
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { categoryDropdownExpanded = true }
                    .padding(FintechTheme.spacing.md)
                    .testTag("add_expense_category_selector")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Category",
                            style = MaterialTheme.typography.labelSmall,
                            color = FintechTheme.colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = selectedCategory?.name ?: "Select Category",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown"
                    )
                }

                DropdownMenu(
                    expanded = categoryDropdownExpanded,
                    onDismissRequest = { categoryDropdownExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f).heightIn(max = 240.dp)
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.name) },
                            onClick = {
                                selectedCategoryId = category.id
                                categoryDropdownExpanded = false
                            },
                            modifier = Modifier.testTag("category_option_${category.id}")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // Wallet Selector Dropdown
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { walletDropdownExpanded = true }
                    .padding(FintechTheme.spacing.md)
                    .testTag("add_expense_wallet_selector")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Source Wallet",
                            style = MaterialTheme.typography.labelSmall,
                            color = FintechTheme.colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = selectedWallet?.name ?: "Select Wallet",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown"
                    )
                }

                DropdownMenu(
                    expanded = walletDropdownExpanded,
                    onDismissRequest = { walletDropdownExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f).heightIn(max = 240.dp)
                ) {
                    wallets.forEach { wallet ->
                        DropdownMenuItem(
                            text = { Text("${wallet.name} (${wallet.currency})") },
                            onClick = {
                                selectedWalletId = wallet.id
                                walletDropdownExpanded = false
                            },
                            modifier = Modifier.testTag("wallet_option_${wallet.id}")
                        )
                    }
                }
            }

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
                        val amountMinor = com.example.domain.Money.parseFromInput(amountStr)
                        viewModel.addExpense(
                            amountMinor = amountMinor,
                            walletId = selectedWalletId,
                            categoryId = selectedCategoryId,
                            title = title,
                            note = note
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
