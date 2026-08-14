package com.example.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.engine.FinancialCommand
import com.example.domain.engine.FinancialEngineImpl
import com.example.domain.engine.FinancialResult
import com.example.domain.engine.toUserMessage
import com.example.domain.model.Category
import com.example.domain.model.CategoryType
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.domain.model.Wallet
import com.example.domain.repository.CategoryRepository
import com.example.domain.repository.TransactionRepository
import com.example.domain.repository.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import java.util.UUID

sealed interface EditTransactionStatus {
    object Idle : EditTransactionStatus
    object Loading : EditTransactionStatus
    object Success : EditTransactionStatus
    data class Error(val message: String) : EditTransactionStatus
}

class EditTransactionViewModel(
    private val transactionId: String,
    private val transactionRepository: TransactionRepository,
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository,
    private val financialEngine: FinancialEngineImpl
) : ViewModel() {

    val activeWallets: StateFlow<List<Wallet>> = walletRepository.observeActiveWallets()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val categories: StateFlow<List<Category>> = categoryRepository.observeCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _status = MutableStateFlow<EditTransactionStatus>(EditTransactionStatus.Idle)
    val status: StateFlow<EditTransactionStatus> = _status.asStateFlow()

    private val _transaction = MutableStateFlow<Transaction?>(null)
    val transaction: StateFlow<Transaction?> = _transaction.asStateFlow()

    init {
        viewModelScope.launch {
            _transaction.value = transactionRepository.observeTransaction(transactionId).first()
        }
    }

    private suspend fun resolveCategoryId(input: String?, type: CategoryType?): String? {
        if (input.isNullOrBlank()) return null
        val trimmed = input.trim()
        val currentCategories = categoryRepository.observeCategories().first()
        val matchById = currentCategories.find { it.id == trimmed }
        if (matchById != null) return matchById.id

        val catType = type ?: CategoryType.EXPENSE
        val matchByName = currentCategories.find { it.name.equals(trimmed, ignoreCase = true) && it.type == catType }
        if (matchByName != null) return matchByName.id

        val newId = UUID.randomUUID().toString()
        val newCategory = Category(
            id = newId,
            name = trimmed,
            type = catType,
            iconName = "category",
            colorHex = "#6366F1",
            isDefault = false,
            isActive = true,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        categoryRepository.createCategory(newCategory)
        return newId
    }

    fun editTransaction(
        amountMinor: Long?,
        fromWalletId: String?,
        toWalletId: String?,
        categoryInput: String?,
        title: String?,
        recipient: String?,
        note: String?,
        timestamp: Long
    ) {
        val tx = _transaction.value ?: return

        if (amountMinor == null || amountMinor <= 0L) {
            _status.value = EditTransactionStatus.Error("Please enter a valid amount greater than zero.")
            return
        }

        // Validate fields based on type
        when (tx.type) {
            TransactionType.EXPENSE -> {
                if (fromWalletId.isNullOrBlank()) {
                    _status.value = EditTransactionStatus.Error("Please select a source wallet.")
                    return
                }
                if (categoryInput.isNullOrBlank()) {
                    _status.value = EditTransactionStatus.Error("Please enter a category.")
                    return
                }
            }
            TransactionType.INCOME -> {
                if (toWalletId.isNullOrBlank()) {
                    _status.value = EditTransactionStatus.Error("Please select a destination wallet.")
                    return
                }
                if (categoryInput.isNullOrBlank()) {
                    _status.value = EditTransactionStatus.Error("Please enter a category.")
                    return
                }
            }
            TransactionType.BALANCE_ADDITION -> {
                if (toWalletId.isNullOrBlank()) {
                    _status.value = EditTransactionStatus.Error("Please select a destination wallet.")
                    return
                }
            }
            TransactionType.SENT_MONEY -> {
                if (fromWalletId.isNullOrBlank()) {
                    _status.value = EditTransactionStatus.Error("Please select a source wallet.")
                    return
                }
                if (recipient.isNullOrBlank()) {
                    _status.value = EditTransactionStatus.Error("Please enter a recipient.")
                    return
                }
            }
            TransactionType.LOST -> {
                if (fromWalletId.isNullOrBlank()) {
                    _status.value = EditTransactionStatus.Error("Please select a source wallet.")
                    return
                }
            }
            TransactionType.TRANSFER, TransactionType.SAVINGS_TRANSFER -> {
                if (fromWalletId.isNullOrBlank() || toWalletId.isNullOrBlank()) {
                    _status.value = EditTransactionStatus.Error("Please select source and destination wallets.")
                    return
                }
                if (fromWalletId == toWalletId) {
                    _status.value = EditTransactionStatus.Error("Cannot transfer to the same wallet.")
                    return
                }
            }
        }

        _status.value = EditTransactionStatus.Loading

        viewModelScope.launch {
            val catType = if (tx.type == TransactionType.INCOME) CategoryType.INCOME else CategoryType.EXPENSE
            val resolvedCategoryId = resolveCategoryId(categoryInput, catType)

            val command = FinancialCommand.EditTransaction(
                transactionId = transactionId,
                type = tx.type,
                amount = amountMinor,
                fromWalletId = fromWalletId,
                toWalletId = toWalletId,
                categoryId = resolvedCategoryId,
                title = if (title.isNullOrBlank()) tx.type.name.lowercase().replaceFirstChar { it.uppercase() } else title,
                recipient = recipient,
                note = note,
                timestamp = timestamp
            )

            when (val result = financialEngine.editTransaction(command)) {
                is FinancialResult.Success -> {
                    _status.value = EditTransactionStatus.Success
                }
                is FinancialResult.Failure -> {
                    _status.value = EditTransactionStatus.Error(result.error.toUserMessage())
                }
            }
        }
    }

    fun resetStatus() {
        _status.value = EditTransactionStatus.Idle
    }
}

class EditTransactionViewModelFactory(
    private val transactionId: String,
    private val transactionRepository: TransactionRepository,
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository,
    private val financialEngine: FinancialEngineImpl
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EditTransactionViewModel::class.java)) {
            return EditTransactionViewModel(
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
