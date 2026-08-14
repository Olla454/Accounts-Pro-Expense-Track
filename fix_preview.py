import re

with open("app/src/main/java/com/example/ui/screens/dashboard/DashboardScreen.kt", "r") as f:
    content = f.read()

replacement = """        val previewTransactions = listOf(
            com.example.presentation.model.TransactionUiItem(
                transaction = Transaction(
                    id = "1",
                    type = com.example.domain.model.TransactionType.EXPENSE,
                    amount = 300L,
                    title = "Pizza",
                    note = "Lunch",
                    timestamp = System.currentTimeMillis() - 3600000,
                    walletId = "w1"
                ),
                fromWalletName = null,
                toWalletName = null,
                categoryName = "Eating",
                dateGroup = ""
            )
        )"""

content = re.sub(r"        val previewTransactions = listOf\([\s\S]*?\)\n        \)", replacement, content)

with open("app/src/main/java/com/example/ui/screens/dashboard/DashboardScreen.kt", "w") as f:
    f.write(content)
