package com.example.ui.screens.dashboard

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.presentation.dashboard.DashboardUiState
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
                Transaction("1", TransactionType.INCOME, 2000L, null, "w1", "c1", "Salary", null, "Note", 0L, 0L, 0L)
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
        
        // Transaction
        // composeTestRule.onNodeWithText("Salary").assertExists()
    }
}
