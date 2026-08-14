package com.example.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.DateTimeUtils
import com.example.domain.model.WalletType
import com.example.domain.repository.FinancialRepository
import com.example.domain.repository.TransactionRepository
import com.example.domain.repository.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val walletRepository: WalletRepository,
    private val financialRepository: FinancialRepository,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: com.example.domain.repository.CategoryRepository
) : ViewModel() {

    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DashboardUiState> = combine(
        walletRepository.observeActiveWallets(),
        financialRepository.observeSavingsBalance(),
        transactionRepository.observeRecentTransactions(11),
        categoryRepository.observeCategories(),
        _error
    ) { wallets, savingsBalance, recentTransactions, categories, errorMsg ->
        val primaryWallet = wallets.firstOrNull { it.type != com.example.domain.model.WalletType.SAVINGS }
        val categoryMap = categories.associateBy { it.id }
        val walletMap = wallets.associateBy { it.id }
        
        val hasMoreTransactions = recentTransactions.size > 10
        val displayTransactions = recentTransactions.take(10)
        
        val uiItems = displayTransactions.map { tx ->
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
        Triple(primaryWallet, savingsBalance, Pair(uiItems, hasMoreTransactions)) to errorMsg
    }.flatMapLatest { (triple, errorMsg) ->
        val (primaryWallet, savingsBalance, recentTransactionsPair) = triple
        val (recentTransactions, hasMoreTransactions) = recentTransactionsPair
        
        if (primaryWallet == null) {
            com.example.domain.DisplayCurrencyManager.displayCurrency.flatMapLatest { displayCurrency ->
                flowOf(
                    DashboardUiState(
                        isLoading = false,
                        primaryWallet = null,
                        primaryBalance = 0L,
                        displayCurrency = displayCurrency,
                        todayIncome = 0L,
                        todayExpense = 0L,
                        todaySent = 0L,
                        savingsBalance = savingsBalance,
                        recentTransactions = recentTransactions,
                        hasMoreTransactions = hasMoreTransactions,
                        error = errorMsg
                    )
                )
            }
        } else {
            val startOfDay = DateTimeUtils.startOfDay().toEpochMilli()
            val endOfDay = DateTimeUtils.endOfDay().toEpochMilli()

            combine(
                financialRepository.observeWalletBalance(primaryWallet.id),
                financialRepository.observeIncomeTotal(startOfDay, endOfDay + 1),
                financialRepository.observeExpenseTotal(startOfDay, endOfDay + 1),
                financialRepository.observeSentTotal(startOfDay, endOfDay + 1),
                com.example.domain.DisplayCurrencyManager.displayCurrency
            ) { primaryBalance, todayIncome, todayExpense, todaySent, displayCurrency ->
                DashboardUiState(
                    isLoading = false,
                    primaryWallet = primaryWallet,
                    primaryBalance = primaryBalance,
                    displayCurrency = displayCurrency,
                    todayIncome = todayIncome,
                    todayExpense = todayExpense,
                    todaySent = todaySent,
                    savingsBalance = savingsBalance,
                    recentTransactions = recentTransactions,
                    hasMoreTransactions = hasMoreTransactions,
                    error = errorMsg
                )
            }
        }
    }.catch { e ->
        _error.value = e.message ?: "An unknown error occurred"
        emit(DashboardUiState(isLoading = false, error = e.message ?: "An unknown error occurred"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState(isLoading = true)
    )
}
