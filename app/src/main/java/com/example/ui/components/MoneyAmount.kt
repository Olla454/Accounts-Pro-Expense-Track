package com.example.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.example.domain.MoneyFormatter
import com.example.ui.theme.FintechTheme

enum class AmountStyle {
    POSITIVE, NEGATIVE, NEUTRAL, SAVINGS
}

@Composable
fun MoneyAmount(
    amount: Long,
    modifier: Modifier = Modifier,
    style: AmountStyle = AmountStyle.NEUTRAL,
    textStyle: TextStyle = MaterialTheme.typography.titleLarge,
    currencySymbol: String = "৳"
) {
    val color = when (style) {
        AmountStyle.POSITIVE -> FintechTheme.colors.positive
        AmountStyle.NEGATIVE -> FintechTheme.colors.negative
        AmountStyle.SAVINGS -> FintechTheme.colors.savings
        AmountStyle.NEUTRAL -> MaterialTheme.colorScheme.onSurface
    }

    val formattedAmount = MoneyFormatter.formatMinorUnits(Math.abs(amount), includeSymbol = false)
    val sign = if (amount < 0 || style == AmountStyle.NEGATIVE) "-" else if (style == AmountStyle.POSITIVE) "+" else ""

    Row(modifier = modifier) {
        Text(
            text = "$sign$currencySymbol",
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
