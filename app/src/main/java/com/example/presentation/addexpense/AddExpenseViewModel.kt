package com.example.presentation.addexpense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.engine.FinancialCommand
import com.example.domain.engine.FinancialEngineImpl
import com.example.domain.engine.FinancialResult
import com.example.domain.model.Category
import com.example.domain.model.CategoryType
import com.example.domain.model.Wallet
import com.example.domain.repository.CategoryRepository
import com.example.domain.repository.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.example.domain.engine.toUserMessage

import kotlinx.coroutines.flow.first
import java.util.UUID

class AddExpenseViewModel(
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

    val expenseCategories: StateFlow<List<Category>> = categoryRepository.observeCategories()
        .map { list -> list.filter { it.type == CategoryType.EXPENSE } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _status = MutableStateFlow<AddExpenseStatus>(AddExpenseStatus.Idle)
    val status: StateFlow<AddExpenseStatus> = _status.asStateFlow()

    private suspend fun resolveCategoryId(input: String, type: CategoryType): String {
        val trimmed = input.trim()
        if (trimmed.isBlank()) return ""
        val currentCategories = categoryRepository.observeCategories().first()
        val matchById = currentCategories.find { it.id == trimmed }
        if (matchById != null) return matchById.id

        val matchByName = currentCategories.find { it.name.equals(trimmed, ignoreCase = true) && it.type == type }
        if (matchByName != null) return matchByName.id

        val newId = UUID.randomUUID().toString()
        val newCategory = Category(
            id = newId,
            name = trimmed,
            type = type,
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

    fun addExpense(amountMinor: Long?, walletId: String, categoryInput: String, title: String?, note: String?) {
        val trimmedCategory = categoryInput.trim()
        if (amountMinor == null || amountMinor <= 0L) {
            _status.value = AddExpenseStatus.Error("Please enter a valid amount greater than zero.")
            return
        }
        if (walletId.isBlank()) {
            _status.value = AddExpenseStatus.Error("Please select a source wallet.")
            return
        }
        if (trimmedCategory.isBlank()) {
            _status.value = AddExpenseStatus.Error("Please enter a category.")
            return
        }

        _status.value = AddExpenseStatus.Loading

        viewModelScope.launch {
            val categoryId = resolveCategoryId(trimmedCategory, CategoryType.EXPENSE)
            val command = FinancialCommand.AddExpense(
                amount = amountMinor,
                walletId = walletId,
                categoryId = categoryId,
                title = if (title.isNullOrBlank()) "Expense Spend" else title,
                note = note,
                timestamp = System.currentTimeMillis()
            )

            when (val result = financialEngine.addExpense(command)) {
                is FinancialResult.Success -> {
                    _status.value = AddExpenseStatus.Success
                }
                is FinancialResult.Failure -> {
                    _status.value = AddExpenseStatus.Error(result.error.toUserMessage())
                }
            }
        }
    }

    fun resetStatus() {
        _status.value = AddExpenseStatus.Idle
    }
}

sealed interface AddExpenseStatus {
    object Idle : AddExpenseStatus
    object Loading : AddExpenseStatus
    object Success : AddExpenseStatus
    data class Error(val message: String) : AddExpenseStatus
}

class AddExpenseViewModelFactory(
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository,
    private val financialEngine: FinancialEngineImpl
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddExpenseViewModel::class.java)) {
            return AddExpenseViewModel(walletRepository, categoryRepository, financialEngine) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
