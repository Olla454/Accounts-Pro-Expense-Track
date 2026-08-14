import re

with open("app/src/main/java/com/example/presentation/dashboard/DashboardViewModel.kt", "r") as f:
    content = f.read()

content = content.replace("transactionRepository.observeRecentTransactions(10)", "transactionRepository.observeRecentTransactions(11)")

replacement = """        val hasMoreTransactions = recentTransactions.size > 10
        val displayTransactions = recentTransactions.take(10)
        
        val uiItems = displayTransactions.map { tx ->"""
content = content.replace("        val uiItems = recentTransactions.map { tx ->", replacement)

content = content.replace("Triple(primaryWallet, savingsBalance, uiItems) to errorMsg", "Triple(primaryWallet, savingsBalance, Pair(uiItems, hasMoreTransactions)) to errorMsg")

# Also need to change flatMapLatest unpacking
content = content.replace("val (primaryWallet, savingsBalance, recentTransactions) = triple", "val (primaryWallet, savingsBalance, recentTransactionsPair) = triple\n        val (recentTransactions, hasMoreTransactions) = recentTransactionsPair")

# Also add hasMoreTransactions to DashboardUiState instantiation
content = content.replace("                        recentTransactions = convertedTransactions,\n                        error = errorMsg", "                        recentTransactions = convertedTransactions,\n                        hasMoreTransactions = hasMoreTransactions,\n                        error = errorMsg")

with open("app/src/main/java/com/example/presentation/dashboard/DashboardViewModel.kt", "w") as f:
    f.write(content)
