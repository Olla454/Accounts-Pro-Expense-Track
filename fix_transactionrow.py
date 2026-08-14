with open("app/src/main/java/com/example/ui/screens/dashboard/DashboardScreen.kt", "r") as f:
    content = f.read()

start_index = content.find("fun TransactionRowItem(")
end_index = content.find("@Composable\nfun EmptyStateCard", start_index)

replacement = """fun TransactionRowItem(
    uiItem: com.example.presentation.model.TransactionUiItem,
    currency: String
) {
    val transaction = uiItem.transaction
    val amountStyle = when (transaction.type) {
        com.example.domain.model.TransactionType.INCOME, com.example.domain.model.TransactionType.BALANCE_ADDITION -> com.example.ui.components.AmountStyle.POSITIVE
        com.example.domain.model.TransactionType.EXPENSE, com.example.domain.model.TransactionType.SENT_MONEY -> com.example.ui.components.AmountStyle.NEGATIVE
        com.example.domain.model.TransactionType.TRANSFER, com.example.domain.model.TransactionType.SAVINGS_TRANSFER -> com.example.ui.components.AmountStyle.NEUTRAL
    }
    
    val visualSpec = com.example.ui.components.getTransactionVisualSpec(transaction.type)
    
    val subtitle = when (transaction.type) {
        com.example.domain.model.TransactionType.EXPENSE -> uiItem.categoryName ?: transaction.note ?: "Expense"
        com.example.domain.model.TransactionType.INCOME -> uiItem.categoryName ?: transaction.note ?: "Income"
        com.example.domain.model.TransactionType.SENT_MONEY -> transaction.recipient ?: "Sent Money"
        com.example.domain.model.TransactionType.TRANSFER, com.example.domain.model.TransactionType.SAVINGS_TRANSFER -> "${uiItem.fromWalletName ?: "Wallet"} → ${uiItem.toWalletName ?: "Wallet"}"
        com.example.domain.model.TransactionType.BALANCE_ADDITION -> transaction.note ?: "Balance Added"
    }
    
    val transactionTitle = transaction.title ?: ""
    val finalSubtitle = if (transactionTitle.isNotBlank()) {
        "$transactionTitle${if (subtitle.isNotBlank() && subtitle != "Expense" && subtitle != "Income" && subtitle != "Balance Added") " • $subtitle" else ""}"
    } else {
        subtitle
    }

    val symbol = com.example.domain.DisplayCurrencyManager.getCurrencySymbol(currency)
    
    com.example.ui.components.TransactionRow(
        title = visualSpec.label,
        subtitle = finalSubtitle,
        amount = transaction.amount,
        amountStyle = amountStyle,
        icon = visualSpec.icon,
        iconTint = visualSpec.color,
        currencySymbol = symbol,
        isBdtAmount = false
    )
}

"""

new_content = content[:start_index] + replacement + content[end_index:]

with open("app/src/main/java/com/example/ui/screens/dashboard/DashboardScreen.kt", "w") as f:
    f.write(new_content)
