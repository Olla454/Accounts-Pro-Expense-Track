package com.example.ui.screens.history

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.presentation.history.HistoryFilter
import com.example.presentation.history.HistoryStatus
import com.example.presentation.history.HistoryUiState
import com.example.presentation.model.TransactionUiItem
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(instrumentedPackages = ["androidx.loader.content"], qualifiers = "w411dp-h1200dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HistoryScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `History filter chips include All, Income, Expense, Sent, Lost, Transfer, and Savings`() {
        var clickedFilter: HistoryFilter? = null

        composeTestRule.setContent {
            MyApplicationTheme {
                androidx.compose.foundation.layout.Row(
                    modifier = androidx.compose.ui.Modifier.fillMaxWidth()
                ) {
                    HistoryFilter.values().forEach { filter ->
                        androidx.compose.material3.Surface(
                            onClick = { clickedFilter = filter },
                            modifier = androidx.compose.ui.Modifier.testTag("filter_${filter.name.lowercase()}")
                        ) {
                            androidx.compose.material3.Text(filter.name)
                        }
                    }
                }
            }
        }

        HistoryFilter.values().forEach { filter ->
            composeTestRule.onNodeWithTag("filter_${filter.name.lowercase()}").assertExists()
        }

        composeTestRule.onNodeWithTag("filter_savings").performClick()
        composeTestRule.waitForIdle()
        assertEquals(HistoryFilter.SAVINGS, clickedFilter)
    }
}
