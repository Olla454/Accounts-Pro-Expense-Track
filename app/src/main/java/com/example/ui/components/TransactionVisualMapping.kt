package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.domain.model.TransactionType
import com.example.ui.theme.FintechTheme

data class TransactionVisualSpec(
    val label: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun getTransactionVisualSpec(type: TransactionType): TransactionVisualSpec {
    return when (type) {
        TransactionType.EXPENSE -> TransactionVisualSpec(
            label = "Spent",
            icon = Icons.Default.ArrowDownward,
            color = FintechTheme.colors.negative
        )
        TransactionType.BALANCE_ADDITION -> TransactionVisualSpec(
            label = "Add Balance",
            icon = Icons.Default.AccountBalanceWallet,
            color = MaterialTheme.colorScheme.primary // primary is the green color for Add Balance in Dashboard
        )
        TransactionType.INCOME -> TransactionVisualSpec(
            label = "Income",
            icon = Icons.Default.ArrowUpward,
            color = FintechTheme.colors.positive
        )
        TransactionType.SENT_MONEY -> TransactionVisualSpec(
            label = "Sent",
            icon = Icons.AutoMirrored.Filled.Send,
            color = FintechTheme.colors.negative
        )
        TransactionType.TRANSFER -> TransactionVisualSpec(
            label = "Transfer",
            icon = Icons.AutoMirrored.Filled.CompareArrows,
            color = FintechTheme.colors.textPrimary
        )
        TransactionType.SAVINGS_TRANSFER -> TransactionVisualSpec(
            label = "Savings Transfer",
            icon = Icons.Default.Savings,
            color = FintechTheme.colors.savings
        )
    }
}
