package com.example.ui.screens.swap

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.DisplayCurrencyManager
import com.example.ui.theme.FintechTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwapScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayCurrency by DisplayCurrencyManager.displayCurrency.collectAsStateWithLifecycle()

    val currencies = listOf(
        CurrencyOption("BDT", "Bangladeshi Taka", "৳", "1.0"),
        CurrencyOption("USD", "US Dollar", "$", "120.00 BDT"),
        CurrencyOption("EUR", "Euro", "€", "130.00 BDT"),
        CurrencyOption("GBP", "British Pound", "£", "150.00 BDT")
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Display Currency", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("swap_back_button")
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
                .padding(FintechTheme.spacing.md)
        ) {
            Text(
                text = "Select display currency. This changes the visual representation of all balances without mutating the underlying BDT transaction ledger.",
                style = MaterialTheme.typography.bodyMedium,
                color = FintechTheme.colors.textSecondary,
                modifier = Modifier.padding(bottom = FintechTheme.spacing.lg)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(FintechTheme.spacing.md)
            ) {
                items(currencies) { currency ->
                    val isSelected = currency.code == displayCurrency
                    CurrencyRowItem(
                        currency = currency,
                        isSelected = isSelected,
                        onClick = {
                            DisplayCurrencyManager.setDisplayCurrency(currency.code)
                            onNavigateBack()
                        },
                        modifier = Modifier.testTag("currency_option_${currency.code}")
                    )
                }
            }
        }
    }
}

data class CurrencyOption(
    val code: String,
    val name: String,
    val symbol: String,
    val rate: String
)

@Composable
fun CurrencyRowItem(
    currency: CurrencyOption,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(FintechTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Currency Symbol circle
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else FintechTheme.colors.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = currency.symbol,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(FintechTheme.spacing.md))

            // Currency details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${currency.name} (${currency.code})",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Rate: 1 ${currency.code} = ${currency.rate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = FintechTheme.colors.textSecondary
                )
            }

            // Check icon if selected
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
