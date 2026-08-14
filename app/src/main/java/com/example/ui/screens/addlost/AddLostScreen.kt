package com.example.ui.screens.addlost

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MyApplication
import com.example.presentation.addlost.AddLostStatus
import com.example.presentation.addlost.AddLostViewModel
import com.example.presentation.addlost.AddLostViewModelFactory
import com.example.ui.components.PrimaryButton
import com.example.ui.components.WalletSelector
import com.example.ui.theme.FintechTheme

private val DEFAULT_HOW_OPTIONS = listOf(
    "Cash Dropped",
    "Wallet Stolen",
    "Theft",
    "Misplaced",
    "Unexplained Disappearance",
    "Failed Handover",
    "Other"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLostScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCreateWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    val viewModel: AddLostViewModel = viewModel(
        factory = AddLostViewModelFactory(
            appContainer.walletRepository,
            appContainer.financialEngine
        )
    )

    val wallets by viewModel.activeWallets.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()

    var amountStr by remember { mutableStateOf("") }
    var how by remember { mutableStateOf("") }
    var where by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedWalletId by remember { mutableStateOf("") }

    var howDropdownExpanded by remember { mutableStateOf(false) }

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
        if (status is AddLostStatus.Success) {
            onNavigateBack()
            viewModel.resetStatus()
        }
    }

    val selectedWallet = wallets.find { it.id == selectedWalletId }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Lost Money", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("add_lost_back_button")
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
            // 1. Amount Input Field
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
                    .testTag("add_lost_amount_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // 2. How Field (Selection / Dropdown with free text)
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = how,
                    onValueChange = { how = it },
                    label = { Text("How") },
                    placeholder = { Text("e.g. Cash Dropped, Misplaced") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { howDropdownExpanded = true }) {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Select How Option"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_lost_how_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                    )
                )

                DropdownMenu(
                    expanded = howDropdownExpanded,
                    onDismissRequest = { howDropdownExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    DEFAULT_HOW_OPTIONS.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                how = option
                                howDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // 3. Where Field
            OutlinedTextField(
                value = where,
                onValueChange = { where = it },
                label = { Text("Where") },
                placeholder = { Text("e.g. In Taxi, At Market, On Street") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_lost_where_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // 4. Source Wallet Selector
            WalletSelector(
                label = "Source Wallet",
                selectedWallet = selectedWallet,
                wallets = wallets,
                onWalletSelected = { wallet -> selectedWalletId = wallet.id },
                onCreateWalletClick = onNavigateToCreateWallet,
                modifier = Modifier.fillMaxWidth(),
                testTag = "add_lost_wallet_selector"
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // 5. Title / Purpose Field
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title / Purpose") },
                placeholder = { Text("e.g. Bus fare cash lost") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_lost_title_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            )

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // 6. Note (Optional)
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (Optional)") },
                placeholder = { Text("Add any extra details") },
                singleLine = false,
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_lost_note_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            )

            // Error Message
            if (status is AddLostStatus.Error) {
                Spacer(modifier = Modifier.height(FintechTheme.spacing.sm))
                Text(
                    text = (status as AddLostStatus.Error).message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("add_lost_error_text")
                )
            }

            Spacer(modifier = Modifier.height(FintechTheme.spacing.xl))

            // 7. Submit Button
            PrimaryButton(
                text = "Record Lost Money",
                onClick = {
                    val amountDouble = amountStr.toDoubleOrNull()
                    val amountMinor = if (amountDouble != null) (amountDouble * 100).toLong() else null
                    viewModel.recordLost(
                        amountMinor = amountMinor,
                        walletId = selectedWalletId,
                        how = how,
                        where = where,
                        title = title,
                        note = note
                    )
                },
                enabled = status !is AddLostStatus.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_lost_submit_button")
            )

            if (status is AddLostStatus.Loading) {
                Spacer(modifier = Modifier.height(FintechTheme.spacing.md))
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("add_lost_loading")
                )
            }
        }
    }
}
