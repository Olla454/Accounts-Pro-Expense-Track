package com.example.ui.screens.addbalance

import androidx.compose.foundation.BorderStroke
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
import com.example.presentation.addbalance.AddBalanceStatus
import com.example.presentation.addbalance.AddBalanceViewModel
import com.example.presentation.addbalance.AddBalanceViewModelFactory
import com.example.ui.components.PrimaryButton
import com.example.ui.components.WalletSelector
import com.example.ui.theme.FintechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBalanceScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCreateWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    val viewModel: AddBalanceViewModel = viewModel(
        factory = AddBalanceViewModelFactory(
            appContainer.walletRepository,
            appContainer.financialEngine
        )
    )

    val wallets by viewModel.activeWallets.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()

    var amountStr by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedWalletId by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }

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

    // Handle navigation back on successful insertion
    LaunchedEffect(status) {
        if (status is AddBalanceStatus.Success) {
            onNavigateBack()
            viewModel.resetStatus()
        }
    }

    val selectedWallet = wallets.find { it.id == selectedWalletId }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Add Balance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("add_balance_back_button")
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
                    .testTag("add_balance_amount_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // Wallet Selector Dropdown
            WalletSelector(
                label = "Target Wallet",
                selectedWallet = selectedWallet,
                wallets = wallets,
                onWalletSelected = { selectedWalletId = it.id },
                testTag = "add_balance_wallet_selector",
                onCreateWalletClick = onNavigateToCreateWallet
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // Title Field (Optional)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title / Source (Optional)") },
                placeholder = { Text("e.g. Deposit, Top up") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_balance_title_input"),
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
                placeholder = { Text("Add secondary notes here") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_balance_note_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.lg))

            // Status feedback
            if (status is AddBalanceStatus.Error) {
                Text(
                    text = (status as AddBalanceStatus.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = FintechTheme.spacing.md)
                )
            }

            // Save Button
            if (status is AddBalanceStatus.Loading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("add_balance_loading_indicator")
                )
            } else {
                PrimaryButton(
                    text = "Add Balance",
                    onClick = {
                        val amountMinor = com.example.domain.Money.parseFromInput(amountStr)
                        viewModel.addBalance(
                            amountMinor = amountMinor,
                            walletId = selectedWalletId,
                            title = title,
                            note = note
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_balance_submit_button")
                )
            }
        }
    }
}
