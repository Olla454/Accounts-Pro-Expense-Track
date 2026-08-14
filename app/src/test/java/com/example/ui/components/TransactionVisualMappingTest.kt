package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Savings
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.domain.model.TransactionType
import com.example.ui.theme.FintechTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TransactionVisualMappingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testTransactionMappings() {
        var expenseSpec: TransactionVisualSpec? = null
        var balanceAdditionSpec: TransactionVisualSpec? = null
        var incomeSpec: TransactionVisualSpec? = null
        var sentMoneySpec: TransactionVisualSpec? = null
        var transferSpec: TransactionVisualSpec? = null
        var savingsTransferSpec: TransactionVisualSpec? = null

        composeTestRule.setContent {
            com.example.ui.theme.MyApplicationTheme {
                expenseSpec = getTransactionVisualSpec(TransactionType.EXPENSE)
                balanceAdditionSpec = getTransactionVisualSpec(TransactionType.BALANCE_ADDITION)
                incomeSpec = getTransactionVisualSpec(TransactionType.INCOME)
                sentMoneySpec = getTransactionVisualSpec(TransactionType.SENT_MONEY)
                transferSpec = getTransactionVisualSpec(TransactionType.TRANSFER)
                savingsTransferSpec = getTransactionVisualSpec(TransactionType.SAVINGS_TRANSFER)
            }
        }

        assertEquals("Spent", expenseSpec?.label)
        assertEquals(Icons.Default.ArrowDownward, expenseSpec?.icon)
        
        assertEquals("Add Balance", balanceAdditionSpec?.label)
        assertEquals(Icons.Default.AccountBalanceWallet, balanceAdditionSpec?.icon)
        
        assertEquals("Income", incomeSpec?.label)
        assertEquals(Icons.Default.ArrowUpward, incomeSpec?.icon)
        
        assertEquals("Sent", sentMoneySpec?.label)
        assertEquals(Icons.AutoMirrored.Filled.Send, sentMoneySpec?.icon)
        
        assertEquals("Transfer", transferSpec?.label)
        assertEquals("Savings", savingsTransferSpec?.label)
        assertEquals(Icons.Default.Savings, savingsTransferSpec?.icon)
    }
}
