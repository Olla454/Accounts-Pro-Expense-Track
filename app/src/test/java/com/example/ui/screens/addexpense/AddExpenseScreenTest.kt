package com.example.ui.screens.addexpense

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.domain.model.Category
import com.example.domain.model.CategoryType
import com.example.domain.model.Wallet
import com.example.domain.model.WalletType
import com.example.presentation.addexpense.AddExpenseStatus
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(instrumentedPackages = ["androidx.loader.content"], qualifiers = "w411dp-h1200dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AddExpenseScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `Source Wallet Selector reveals and selects all wallets`() {
        val wallets = listOf(
            Wallet("w1", "Main Wallet", WalletType.BANK, "BDT", true, 0L, 0L),
            Wallet("w2", "Savings Wallet", WalletType.BANK, "BDT", true, 0L, 0L),
            Wallet("w3", "Pocket Money", WalletType.CASH, "BDT", true, 0L, 0L)
        )
        val categories = listOf(
            Category("c1", "Food", CategoryType.EXPENSE, "ic_food", "#FF0000", true, true, 0L, 0L)
        )

        var selectedAmount = -1L
        var selectedWalletId = ""
        var selectedCategoryId = ""

        composeTestRule.setContent {
            MyApplicationTheme {
                AddExpenseContent(
                    wallets = wallets,
                    categories = categories,
                    status = AddExpenseStatus.Idle,
                    onNavigateBack = {},
                    onAddExpense = { amount, walletId, categoryId, _, _ ->
                        selectedAmount = amount
                        selectedWalletId = walletId
                        selectedCategoryId = categoryId
                    },
                    onResetStatus = {},
                    onNavigateToCreateWallet = {}
                )
            }
        }

        // Open the wallet selector dropdown
        composeTestRule.onNodeWithText("Source Wallet").performClick()

        // Verify all three wallets are present in the popup
        composeTestRule.onNodeWithTag("wallet_option_w1").assertExists()
        composeTestRule.onNodeWithTag("wallet_option_w2").assertExists()
        composeTestRule.onNodeWithTag("wallet_option_w3").assertExists()

        // Select the third wallet
        composeTestRule.onNodeWithTag("wallet_option_w3").performClick()

        // Verify the UI shows the new selection
        composeTestRule.onNodeWithText("Pocket Money (BDT)").assertIsDisplayed()

        // Submit the form
        composeTestRule.onNodeWithTag("add_expense_amount_input").performClick()
        // ... well wait, amount needs input. We can skip inputting amount because we just want to verify if selectedWalletId gets passed correctly? No, AddSpend will parse amount. If empty, Money.parseFromInput returns 0. 
        composeTestRule.onNodeWithTag("add_expense_submit_button").performClick()

        // Verify the callback got the selected wallet
        assert(selectedWalletId == "w3")
    }
}
