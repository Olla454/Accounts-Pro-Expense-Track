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
import com.example.presentation.model.TransactionUiItem

import kotlinx.coroutines.flow.map

enum class HistoryFilter {
    ALL, INCOME, EXPENSE, SENT, LOST, TRANSFER, SAVINGS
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

    private val _currentFilter = MutableStateFlow(HistoryFilter.ALL)
    val currentFilter: StateFlow<HistoryFilter> = _currentFilter.asStateFlow()

    val uiState: StateFlow<HistoryUiState> = combine(
        transactionRepository.observeAllTransactions(),
        _currentFilter,
        walletRepository.observeAllWallets(),
        categoryRepository.observeAllCategories()
    ) { txs: List<Transaction>, filter: HistoryFilter, wallets: List<com.example.domain.model.Wallet>, categories: List<com.example.domain.model.Category> ->
        try {
            val filtered = txs.filter { tx ->
                when (filter) {
                    HistoryFilter.ALL -> true
                    HistoryFilter.INCOME -> tx.type == TransactionType.INCOME || tx.type == TransactionType.BALANCE_ADDITION
                    HistoryFilter.EXPENSE -> tx.type == TransactionType.EXPENSE
                    HistoryFilter.SENT -> tx.type == TransactionType.SENT_MONEY
                    HistoryFilter.LOST -> tx.type == TransactionType.LOST
                    HistoryFilter.TRANSFER -> tx.type == TransactionType.TRANSFER
                    HistoryFilter.SAVINGS -> tx.type == TransactionType.SAVINGS_TRANSFER
                }
            }
            
            val walletMap = wallets.associateBy { it.id }
            val categoryMap = categories.associateBy { it.id }
            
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
            
            HistoryUiState(status = HistoryStatus.Success, transactionsMap = grouped)
        } catch (e: Exception) {
            HistoryUiState(status = HistoryStatus.Error("Failed to load history"), transactionsMap = emptyMap())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState(status = HistoryStatus.Loading)
    )

    val status: StateFlow<HistoryStatus> = uiState
        .map { it.status }
        .stateIn(viewModelScope, SharingStarted.Eagerly, HistoryStatus.Loading)

    val transactions: StateFlow<Map<String, List<TransactionUiItem>>> = uiState
        .map { it.transactionsMap }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    fun setFilter(filter: HistoryFilter) {
        _currentFilter.value = filter
    }
}

data class HistoryUiState(
    val status: HistoryStatus = HistoryStatus.Loading,
    val transactionsMap: Map<String, List<TransactionUiItem>> = emptyMap()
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
