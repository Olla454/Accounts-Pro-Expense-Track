package com.example.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.Wallet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletSelector(
    label: String,
    selectedWallet: Wallet?,
    wallets: List<Wallet>,
    onWalletSelected: (Wallet) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "wallet_selector",
    onCreateWalletClick: (() -> Unit)? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val activeWallets = remember(wallets) { wallets.filter { it.isActive } }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedWallet?.let { "${it.name} (${it.currency})" } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text("Select Wallet") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f),
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)
            ),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
                .testTag(testTag)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            if (activeWallets.isEmpty()) {
                DropdownMenuItem(
                    text = {
                        androidx.compose.foundation.layout.Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = "No active wallets",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Create a wallet first to record this transaction.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "+ Create Wallet",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        onCreateWalletClick?.invoke()
                    },
                    modifier = Modifier.testTag("create_wallet_option")
                )
            } else {
                activeWallets.forEach { wallet ->
                    DropdownMenuItem(
                        text = { Text("${wallet.name} (${wallet.currency})") },
                        onClick = {
                            onWalletSelected(wallet)
                            expanded = false
                        },
                        modifier = Modifier.testTag("wallet_option_${wallet.id}")
                    )
                }
            }
        }
    }
}
