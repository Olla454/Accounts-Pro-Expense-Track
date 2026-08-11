package com.example.ui.screens.wallets

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.domain.model.WalletType
import com.example.presentation.wallets.WalletOperationStatus
import com.example.presentation.wallets.WalletUiState
import com.example.presentation.wallets.WalletViewModel
import com.example.presentation.wallets.WalletViewModelFactory
import com.example.ui.theme.FintechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateWalletScreen(
    walletId: String?,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    
    val viewModel: WalletViewModel = viewModel(
        factory = WalletViewModelFactory(appContainer.walletRepository, appContainer.financialRepository)
    )

    val uiState by viewModel.uiState.collectAsState()
    val operationStatus by viewModel.operationStatus.collectAsState()

    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(WalletType.CASH) }
    var isEditMode by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }

    // Pre-populate if in Edit mode
    if (walletId != null && !initialized) {
        isEditMode = true
        when (val state = uiState) {
            is WalletUiState.Success -> {
                val existing = (state.activeWallets + state.archivedWallets)
                    .find { it.wallet.id == walletId }
                if (existing != null) {
                    name = existing.wallet.name
                    selectedType = existing.wallet.type
                    initialized = true
                }
            }
            else -> {}
        }
    }

    LaunchedEffect(operationStatus) {
        when (val status = operationStatus) {
            is WalletOperationStatus.Success -> {
                Toast.makeText(context, if (isEditMode) "Wallet updated!" else "Wallet created!", Toast.LENGTH_SHORT).show()
                viewModel.resetOperationStatus()
                onNavigateBack()
            }
            is WalletOperationStatus.Error -> {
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
                        text = if (isEditMode) "Edit Wallet" else "Create Wallet",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("create_wallet_back_button")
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
                    text = "WALLET INFORMATION",
                    style = MaterialTheme.typography.labelMedium,
                    color = FintechTheme.colors.textMuted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = FintechTheme.spacing.sm)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Wallet Name") },
                    placeholder = { Text("e.g. My Pocket Cash, Bank Account") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = FintechTheme.spacing.lg)
                        .testTag("wallet_name_input")
                )

                Text(
                    text = "WALLET TYPE",
                    style = MaterialTheme.typography.labelMedium,
                    color = FintechTheme.colors.textMuted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = FintechTheme.spacing.sm)
                )

                val types = listOf(
                    WalletType.CASH to Pair(Icons.Default.LocalAtm, "Cash"),
                    WalletType.BANK to Pair(Icons.Default.AccountBalance, "Bank"),
                    WalletType.MOBILE_MONEY to Pair(Icons.Default.PhoneAndroid, "Mobile Money"),
                    WalletType.SAVINGS to Pair(Icons.Default.Savings, "Savings")
                )

                types.forEach { (type, info) ->
                    val isSelected = selectedType == type
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { selectedType = type }
                            .testTag("wallet_type_option_${type.name}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = if (isSelected) {
                            androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        } else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(FintechTheme.spacing.md),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = info.first,
                                contentDescription = info.second,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else FintechTheme.colors.textSecondary
                            )
                            Spacer(modifier = Modifier.width(FintechTheme.spacing.md))
                            Text(
                                text = info.second,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(FintechTheme.spacing.lg))

                Text(
                    text = "Ledger Currency is locked to BDT.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FintechTheme.colors.textMuted,
                    modifier = Modifier.padding(bottom = FintechTheme.spacing.md)
                )

                Button(
                    onClick = {
                        if (isEditMode && walletId != null) {
                            viewModel.renameAndChangeType(walletId, name, selectedType)
                        } else {
                            viewModel.createWallet(name, selectedType)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("wallet_save_button"),
                    enabled = operationStatus !is WalletOperationStatus.Loading
                ) {
                    if (operationStatus is WalletOperationStatus.Loading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(text = if (isEditMode) "Save Changes" else "Create Wallet", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
