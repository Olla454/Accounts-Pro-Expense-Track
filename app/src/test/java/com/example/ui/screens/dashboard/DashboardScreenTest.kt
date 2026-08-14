package com.example.ui.screens.dashboard

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.presentation.dashboard.DashboardUiState
import com.example.presentation.model.TransactionUiItem
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(instrumentedPackages = ["androidx.loader.content"], qualifiers = "w411dp-h1200dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DashboardScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `Empty state is rendered correctly`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                DashboardContent(
                    uiState = DashboardUiState(
                        isLoading = false,
                        primaryWallet = null,
                        recentTransactions = emptyList()
                    )
                )
            }
        }

        composeTestRule.onNodeWithText("No financial activity yet").assertExists()
        composeTestRule.onAllNodesWithText("Add Balance").onFirst().assertExists()
    }

    @Test
    fun `Populated state renders financial values`() {
        val testState = DashboardUiState(
            isLoading = false,
            primaryBalance = 30500L,
            todayIncome = 2000L,
            todayExpense = 500L,
            todaySent = 1000L,
            savingsBalance = 5000L,
            displayCurrency = "BDT",
            primaryWallet = com.example.domain.model.Wallet("w1", "Main", com.example.domain.model.WalletType.BANK, "BDT", true, 0L, 0L),
            recentTransactions = listOf(
                TransactionUiItem(
                    transaction = Transaction("1", TransactionType.INCOME, 2000L, null, "w1", "c1", "Salary", null, "Note", 0L, 0L, 0L),
                    fromWalletName = null,
                    toWalletName = "Main Wallet",
                    categoryName = "Salary",
                    dateGroup = "Today"
                )
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                DashboardContent(uiState = testState)
            }
        }

        // Check for specific labels
        composeTestRule.onNodeWithText("Total Balance").assertExists()
        composeTestRule.onNodeWithText("Earns").assertExists()
        composeTestRule.onNodeWithText("Spends").assertExists()
        composeTestRule.onNodeWithText("Sends").assertExists()
        composeTestRule.onNodeWithText("Total Savings").assertExists()
    }

    @Test
    fun `Target Savings View button invokes onSavingsClick callback`() {
        var savingsClicked = false
        val testState = DashboardUiState(
            isLoading = false,
            primaryBalance = 10000L,
            savingsBalance = 2500L,
            primaryWallet = com.example.domain.model.Wallet("w1", "Main", com.example.domain.model.WalletType.BANK, "BDT", true, 0L, 0L),
            recentTransactions = emptyList()
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                DashboardContent(
                    uiState = testState,
                    onSavingsClick = { savingsClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("View").assertExists()
        composeTestRule.onNodeWithTag("target_savings_view_button").performClick()
        org.junit.Assert.assertTrue("onSavingsClick should be called when View button is tapped", savingsClicked)
    }

    @Test
    fun `Recent Transactions renders existing SAVINGS_TRANSFER correctly`() {
        val testState = DashboardUiState(
            isLoading = false,
            primaryBalance = 20000L,
            savingsBalance = 5000L,
            primaryWallet = com.example.domain.model.Wallet("w1", "Main", com.example.domain.model.WalletType.BANK, "BDT", true, 0L, 0L),
            recentTransactions = listOf(
                TransactionUiItem(
                    transaction = Transaction("s1", TransactionType.SAVINGS_TRANSFER, 5000L, "w1", "w2", null, "Emergency Fund", null, "Monthly Savings", 100L, 100L, 100L),
                    fromWalletName = "Main Wallet",
                    toWalletName = "Savings Vault",
                    categoryName = null,
                    dateGroup = "Today"
                )
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                DashboardContent(uiState = testState)
            }
        }

        composeTestRule.onNodeWithText("Recent Transactions").assertExists()
        composeTestRule.onNodeWithText("Savings").assertExists()
        composeTestRule.onNodeWithText("Emergency Fund • Main Wallet → Savings Vault").assertExists()
    }
}
