package com.example.ui.navigation

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.presentation.dashboard.DashboardUiState
import com.example.ui.screens.dashboard.DashboardContent
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(instrumentedPackages = ["androidx.loader.content"], qualifiers = "w411dp-h1200dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SavingsNavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `Home Target Savings View button navigates to SavingsGoals and back navigates to Dashboard`() {
        val testState = DashboardUiState(
            isLoading = false,
            primaryBalance = 15000L,
            savingsBalance = 3000L,
            primaryWallet = com.example.domain.model.Wallet("w1", "Main", com.example.domain.model.WalletType.BANK, "BDT", true, 0L, 0L),
            recentTransactions = emptyList()
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = Screen.Dashboard.route
                ) {
                    composable(Screen.Dashboard.route) {
                        DashboardContent(
                            uiState = testState,
                            onSavingsClick = { navController.navigate(Screen.SavingsGoals.route) }
                        )
                    }
                    composable(Screen.SavingsGoals.route) {
                        androidx.compose.foundation.layout.Column {
                            Text("Savings Goals Screen Content")
                            Button(onClick = { navController.popBackStack() }) {
                                Text("Back to Home")
                            }
                        }
                    }
                }
            }
        }

        // On Home screen initially
        composeTestRule.onNodeWithText("Total Savings").assertExists()
        composeTestRule.onNodeWithTag("target_savings_view_button").assertExists()

        // Tap View button
        composeTestRule.onNodeWithTag("target_savings_view_button").performClick()

        // Verify destination is SavingsGoals
        composeTestRule.onNodeWithText("Savings Goals Screen Content").assertExists()

        // Tap back
        composeTestRule.onNodeWithText("Back to Home").performClick()

        // Verify returned to Dashboard
        composeTestRule.onNodeWithText("Total Savings").assertExists()
        composeTestRule.onNodeWithTag("target_savings_view_button").assertExists()
    }
}
