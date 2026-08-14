import re

with open("app/src/main/java/com/example/presentation/dashboard/DashboardViewModel.kt", "r") as f:
    content = f.read()

replacement = """    val uiState: StateFlow<DashboardUiState> = combine(
        walletRepository.observeActiveWallets(),
        financialRepository.observeSavingsBalance(),
        transactionRepository.observeRecentTransactions(10),
        categoryRepository.observeCategories(),
        _error
    ) { wallets, savingsBalance, recentTransactions, categories, errorMsg ->
        val primaryWallet = wallets.firstOrNull { it.type != com.example.domain.model.WalletType.SAVINGS }
        val categoryMap = categories.associateBy { it.id }
        val walletMap = wallets.associateBy { it.id }
        
        val uiItems = recentTransactions.map { tx ->
            val fromWallet = tx.fromWalletId?.let { walletMap[it] }
            val toWallet = tx.toWalletId?.let { walletMap[it] }
            val category = tx.categoryId?.let { categoryMap[it] }
            
            com.example.presentation.model.TransactionUiItem(
                transaction = tx,
                fromWalletName = fromWallet?.name,
                toWalletName = toWallet?.name,
                categoryName = category?.name,
                dateGroup = ""
            )
        }
        Triple(primaryWallet, savingsBalance, uiItems) to errorMsg
    }.flatMapLatest { (triple, errorMsg) ->"""

content = re.sub(r"    val uiState: StateFlow<DashboardUiState> = combine\([\s\S]*?\.flatMapLatest \{ \(triple, errorMsg\) ->", replacement, content)

with open("app/src/main/java/com/example/presentation/dashboard/DashboardViewModel.kt", "w") as f:
    f.write(content)
