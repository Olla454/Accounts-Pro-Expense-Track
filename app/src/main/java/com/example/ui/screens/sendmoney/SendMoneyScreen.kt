package com.example.ui.screens.sendmoney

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
import com.example.presentation.sendmoney.SendMoneyStatus
import com.example.presentation.sendmoney.SendMoneyViewModel
import com.example.presentation.sendmoney.SendMoneyViewModelFactory
import com.example.ui.components.PrimaryButton
import com.example.ui.components.WalletSelector
import com.example.ui.theme.FintechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendMoneyScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCreateWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    val viewModel: SendMoneyViewModel = viewModel(
        factory = SendMoneyViewModelFactory(
            appContainer.walletRepository,
            appContainer.financialEngine
        )
    )

    val wallets by viewModel.activeWallets.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()

    var amountStr by remember { mutableStateOf("") }
    var recipient by remember { mutableStateOf("") }
    var recipientNumber by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedWalletId by remember { mutableStateOf("") }
    
    var walletDropdownExpanded by remember { mutableStateOf(false) }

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

    LaunchedEffect(status) {
        if (status is SendMoneyStatus.Success) {
            onNavigateBack()
            viewModel.resetStatus()
        }
    }

    val selectedWallet = wallets.find { it.id == selectedWalletId }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Send Money", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("send_money_back_button")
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
                    .testTag("send_money_amount_input"),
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
                testTag = "send_money_wallet_selector",
                onCreateWalletClick = onNavigateToCreateWallet
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // To Whom Field
            OutlinedTextField(
                value = recipient,
                onValueChange = { recipient = it },
                label = { Text("To Whom") },
                placeholder = { Text("e.g. John Doe") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("send_money_recipient_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // Recipient Number Field
            OutlinedTextField(
                value = recipientNumber,
                onValueChange = { recipientNumber = it },
                label = { Text("Recipient Number") },
                placeholder = { Text("e.g. 017XXXXXXXX") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("send_money_recipient_number_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // Title / Reason Field
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title / Reason") },
                placeholder = { Text("e.g. Dinner share, Rent, Gift") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("send_money_title_input"),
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
                    .testTag("send_money_note_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.lg))

            // Status feedback
            if (status is SendMoneyStatus.Error) {
                Text(
                    text = (status as SendMoneyStatus.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = FintechTheme.spacing.md)
                )
            }

            // Save Button
            if (status is SendMoneyStatus.Loading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("send_money_loading_indicator")
                )
            } else {
                PrimaryButton(
                    text = "Send Money",
                    onClick = {
                        val amountMinor = com.example.domain.Money.parseFromInput(amountStr)
                        viewModel.sendMoney(
                            amountMinor = amountMinor,
                            walletId = selectedWalletId,
                            recipient = recipient,
                            recipientNumber = recipientNumber,
                            title = title,
                            note = note
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("send_money_submit_button")
                )
            }
        }
    }
}
