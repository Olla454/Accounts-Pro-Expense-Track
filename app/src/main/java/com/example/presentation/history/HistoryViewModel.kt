package com.example.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.DateTimeUtils
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.domain.repository.CategoryRepository
import com.example.domain.repository.TransactionRepository
import com.example.domain.repository.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HistoryFilter {
    ALL, INCOME, EXPENSE, SENT, TRANSFER
}

sealed class HistoryStatus {
    object Loading : HistoryStatus()
    object Success : HistoryStatus()
    data class Error(val message: String) : HistoryStatus()
}

class HistoryViewModel(
    private val transactionRepository: TransactionRepository,
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _status = MutableStateFlow<HistoryStatus>(HistoryStatus.Loading)
    val status: StateFlow<HistoryStatus> = _status.asStateFlow()

    private val _currentFilter = MutableStateFlow(HistoryFilter.ALL)
    val currentFilter: StateFlow<HistoryFilter> = _currentFilter.asStateFlow()

    val transactions = combine(
        transactionRepository.observeAllTransactions(),
        _currentFilter,
        walletRepository.observeActiveWallets(),
        categoryRepository.observeCategories()
    ) { txs: List<Transaction>, filter: HistoryFilter, wallets: List<com.example.domain.model.Wallet>, categories: List<com.example.domain.model.Category> ->
        _status.value = HistoryStatus.Loading
        try {
            val filtered = txs.filter { tx ->
                when (filter) {
                    HistoryFilter.ALL -> true
                    HistoryFilter.INCOME -> tx.type == TransactionType.INCOME || tx.type == TransactionType.BALANCE_ADDITION
                    HistoryFilter.EXPENSE -> tx.type == TransactionType.EXPENSE
                    HistoryFilter.SENT -> tx.type == TransactionType.SENT_MONEY
                    HistoryFilter.TRANSFER -> tx.type == TransactionType.TRANSFER || tx.type == TransactionType.SAVINGS_TRANSFER
                }
            }
            
            val walletMap = wallets.associateBy { it.id }
            val categoryMap = categories.associateBy { it.id }
            
            // Map into UI items and group
            val uiItems = filtered.map { tx ->
                val fromWallet = tx.fromWalletId?.let { walletMap[it] }
                val toWallet = tx.toWalletId?.let { walletMap[it] }
                val category = tx.categoryId?.let { categoryMap[it] }
                
                TransactionUiItem(
                    transaction = tx,
                    fromWalletName = fromWallet?.name,
                    toWalletName = toWallet?.name,
                    categoryName = category?.name,
                    dateGroup = DateTimeUtils.getRelativeDateGroup(tx.timestamp)
                )
            }
            
            val grouped = uiItems.groupBy { it.dateGroup }
            
            _status.value = HistoryStatus.Success
            grouped
        } catch (e: Exception) {
            _status.value = HistoryStatus.Error("Failed to load history")
            emptyMap()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun setFilter(filter: HistoryFilter) {
        _currentFilter.value = filter
    }
}

data class TransactionUiItem(
    val transaction: Transaction,
    val fromWalletName: String?,
    val toWalletName: String?,
    val categoryName: String?,
    val dateGroup: String
)

class HistoryViewModelFactory(
    private val transactionRepository: TransactionRepository,
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HistoryViewModel(transactionRepository, walletRepository, categoryRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
