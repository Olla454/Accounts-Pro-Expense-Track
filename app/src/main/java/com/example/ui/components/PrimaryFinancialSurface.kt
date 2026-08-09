package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.ui.theme.FintechTheme

@Composable
fun PrimaryFinancialSurface(
    title: String,
    amount: Long,
    modifier: Modifier = Modifier
) {
    FintechCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = MaterialTheme.colorScheme.surface,
        border = null, // Can add subtle border if required for light theme later
        elevation = FintechTheme.spacing.xxs
    ) {
        Column(
            modifier = Modifier
                .padding(FintechTheme.spacing.lg)
                .fillMaxWidth()
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = FintechTheme.colors.textSecondary
            )
            
            Spacer(modifier = Modifier.height(FintechTheme.spacing.xs))
            
            MoneyAmount(
                amount = amount,
                style = AmountStyle.NEUTRAL,
                textStyle = MaterialTheme.typography.displayMedium
            )
        }
    }
}
