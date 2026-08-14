package com.example.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.example.domain.MoneyFormatter
import com.example.ui.theme.FintechTheme

enum class AmountStyle {
    POSITIVE, NEGATIVE, NEUTRAL, SAVINGS, SENT, ADDED, LOST
}

@Composable
fun MoneyAmount(
    amount: Long,
    modifier: Modifier = Modifier,
    style: AmountStyle = AmountStyle.NEUTRAL,
    textStyle: TextStyle = MaterialTheme.typography.titleLarge,
    currencySymbol: String? = null,
    isBdtAmount: Boolean = true
) {
    val currentCurrency by com.example.domain.DisplayCurrencyManager.currentCurrency.collectAsState()
    
    val color = when (style) {
        AmountStyle.POSITIVE -> FintechTheme.colors.positive
        AmountStyle.NEGATIVE -> FintechTheme.colors.negative
        AmountStyle.SAVINGS -> FintechTheme.colors.savings
        AmountStyle.SENT -> FintechTheme.colors.sent
        AmountStyle.ADDED -> FintechTheme.colors.added
        AmountStyle.LOST -> FintechTheme.colors.lost
        AmountStyle.NEUTRAL -> MaterialTheme.colorScheme.onSurface
    }

    val symbol = currencySymbol ?: currentCurrency.symbol
    
    val formattedAmount = if (isBdtAmount) {
        MoneyFormatter.formatDisplay(Math.abs(amount), currentCurrency, includeSymbol = false)
    } else {
        val absAmount = Math.abs(amount)
        if (currentCurrency.decimalDigits == 0) {
            val wholePart = absAmount / 100
            MoneyFormatter.formatThousands(wholePart.toString())
        } else {
            val majorPart = absAmount / 100
            val minorPart = absAmount % 100
            val formattedMajor = MoneyFormatter.formatThousands(majorPart.toString())
            val minorString = minorPart.toString().padStart(2, '0')
            "$formattedMajor.$minorString"
        }
    }

    val sign = when {
        amount < 0 -> "-"
        style == AmountStyle.NEGATIVE && amount > 0 -> "-"
        style == AmountStyle.SENT && amount > 0 -> "-"
        style == AmountStyle.LOST && amount > 0 -> "-"
        style == AmountStyle.POSITIVE && amount > 0 -> "+"
        else -> ""
    }

    Row(modifier = modifier) {
        Text(
            text = "$sign$symbol",
            style = textStyle.copy(fontFeatureSettings = "tnum"),
            color = color,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.alignByBaseline()
        )
        Text(
            text = formattedAmount,
            style = textStyle.copy(fontFeatureSettings = "tnum"),
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.alignByBaseline()
        )
    }
}
