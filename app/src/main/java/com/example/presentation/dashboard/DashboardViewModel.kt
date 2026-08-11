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
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DashboardUiState> = combine(
        walletRepository.observeActiveWallets(),
        financialRepository.observeSavingsBalance(),
        transactionRepository.observeRecentTransactions(10),
        _error
    ) { wallets, savingsBalance, recentTransactions, errorMsg ->
        val primaryWallet = wallets.firstOrNull { it.type != WalletType.SAVINGS }
        Triple(primaryWallet, savingsBalance, recentTransactions) to errorMsg
    }.flatMapLatest { (triple, errorMsg) ->
        val (primaryWallet, savingsBalance, recentTransactions) = triple
        
        if (primaryWallet == null) {
            com.example.domain.DisplayCurrencyManager.displayCurrency.flatMapLatest { displayCurrency ->
                val rate = com.example.domain.DisplayCurrencyManager.getExchangeRate(displayCurrency)
                val convertedSavings = (savingsBalance * rate).toLong()
                val convertedTransactions = recentTransactions.map { tx ->
                    tx.copy(amount = (tx.amount * rate).toLong())
                }
                flowOf(
                    DashboardUiState(
                        isLoading = false,
                        primaryWallet = null,
                        primaryBalance = 0L,
                        displayCurrency = displayCurrency,
                        todayIncome = 0L,
                        todayExpense = 0L,
                        todaySent = 0L,
                        savingsBalance = convertedSavings,
                        recentTransactions = convertedTransactions,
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
                val rate = com.example.domain.DisplayCurrencyManager.getExchangeRate(displayCurrency)
                val convertedBalance = (primaryBalance * rate).toLong()
                val convertedIncome = (todayIncome * rate).toLong()
                val convertedExpense = (todayExpense * rate).toLong()
                val convertedSent = (todaySent * rate).toLong()
                val convertedSavings = (savingsBalance * rate).toLong()
                val convertedTransactions = recentTransactions.map { tx ->
                    tx.copy(amount = (tx.amount * rate).toLong())
                }

                DashboardUiState(
                    isLoading = false,
                    primaryWallet = primaryWallet,
                    primaryBalance = convertedBalance,
                    displayCurrency = displayCurrency,
                    todayIncome = convertedIncome,
                    todayExpense = convertedExpense,
                    todaySent = convertedSent,
                    savingsBalance = convertedSavings,
                    recentTransactions = convertedTransactions,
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
