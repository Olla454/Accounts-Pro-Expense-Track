package com.example.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.engine.FinancialEngine
import com.example.domain.engine.FinancialResult
import com.example.domain.engine.toUserMessage
import com.example.domain.model.Transaction
import com.example.domain.repository.CategoryRepository
import com.example.domain.repository.TransactionRepository
import com.example.domain.repository.WalletRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class TransactionDetailState {
    object Loading : TransactionDetailState()
    data class Success(
        val transaction: Transaction,
        val fromWalletName: String?,
        val toWalletName: String?,
        val categoryName: String?
    ) : TransactionDetailState()
    object NotFound : TransactionDetailState()
}

class TransactionDetailViewModel(
    private val transactionId: String,
    private val transactionRepository: TransactionRepository,
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository,
    private val financialEngine: FinancialEngine
) : ViewModel() {

    private val _uiEvent = MutableSharedFlow<TransactionDetailEvent>()
    val uiEvent: SharedFlow<TransactionDetailEvent> = _uiEvent.asSharedFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    val state: StateFlow<TransactionDetailState> = combine(
        transactionRepository.observeTransaction(transactionId),
        walletRepository.observeActiveWallets(),
        categoryRepository.observeCategories()
    ) { transaction, wallets, categories ->
        if (transaction == null) {
            TransactionDetailState.NotFound
        } else {
            val walletMap = wallets.associateBy { it.id }
            val categoryMap = categories.associateBy { it.id }
            TransactionDetailState.Success(
                transaction = transaction,
                fromWalletName = transaction.fromWalletId?.let { walletMap[it]?.name ?: "Unknown Wallet" },
                toWalletName = transaction.toWalletId?.let { walletMap[it]?.name ?: "Unknown Wallet" },
                categoryName = transaction.categoryId?.let { categoryMap[it]?.name ?: "Unknown Category" }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TransactionDetailState.Loading)

    fun deleteTransaction() {
        if (_isDeleting.value) return
        _isDeleting.value = true
        viewModelScope.launch {
            when (val result = financialEngine.deleteTransaction(transactionId)) {
                is FinancialResult.Success -> {
                    _uiEvent.emit(TransactionDetailEvent.DeleteSuccess)
                }
                is FinancialResult.Failure -> {
                    _isDeleting.value = false
                    _uiEvent.emit(TransactionDetailEvent.DeleteError(result.error.toUserMessage()))
                }
            }
        }
    }
}

sealed class TransactionDetailEvent {
    object DeleteSuccess : TransactionDetailEvent()
    data class DeleteError(val message: String) : TransactionDetailEvent()
}

class TransactionDetailViewModelFactory(
    private val transactionId: String,
    private val transactionRepository: TransactionRepository,
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository,
    private val financialEngine: FinancialEngine
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransactionDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TransactionDetailViewModel(
                transactionId,
                transactionRepository,
                walletRepository,
                categoryRepository,
                financialEngine
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
