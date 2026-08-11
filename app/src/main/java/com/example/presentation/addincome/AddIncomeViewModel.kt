package com.example.presentation.addincome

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

class AddIncomeViewModel(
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

    val incomeCategories: StateFlow<List<Category>> = categoryRepository.observeCategories()
        .map { list -> list.filter { it.type == CategoryType.INCOME } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _status = MutableStateFlow<AddIncomeStatus>(AddIncomeStatus.Idle)
    val status: StateFlow<AddIncomeStatus> = _status.asStateFlow()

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
            colorHex = "#10B981",
            isDefault = false,
            isActive = true,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        categoryRepository.createCategory(newCategory)
        return newId
    }

    fun addIncome(amountMinor: Long?, walletId: String, categoryInput: String, title: String?, note: String?) {
        val trimmedCategory = categoryInput.trim()
        if (amountMinor == null || amountMinor <= 0L) {
            _status.value = AddIncomeStatus.Error("Please enter a valid amount greater than zero.")
            return
        }
        if (walletId.isBlank()) {
            _status.value = AddIncomeStatus.Error("Please select a target wallet.")
            return
        }
        if (trimmedCategory.isBlank()) {
            _status.value = AddIncomeStatus.Error("Please enter a category.")
            return
        }

        _status.value = AddIncomeStatus.Loading

        viewModelScope.launch {
            val categoryId = resolveCategoryId(trimmedCategory, CategoryType.INCOME)
            val command = FinancialCommand.AddIncome(
                amount = amountMinor,
                walletId = walletId,
                categoryId = categoryId,
                title = if (title.isNullOrBlank()) "Income Deposit" else title,
                note = note,
                timestamp = System.currentTimeMillis()
            )

            when (val result = financialEngine.addIncome(command)) {
                is FinancialResult.Success -> {
                    _status.value = AddIncomeStatus.Success
                }
                is FinancialResult.Failure -> {
                    _status.value = AddIncomeStatus.Error(result.error.toUserMessage())
                }
            }
        }
    }

    fun resetStatus() {
        _status.value = AddIncomeStatus.Idle
    }
}

sealed interface AddIncomeStatus {
    object Idle : AddIncomeStatus
    object Loading : AddIncomeStatus
    object Success : AddIncomeStatus
    data class Error(val message: String) : AddIncomeStatus
}

class AddIncomeViewModelFactory(
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository,
    private val financialEngine: FinancialEngineImpl
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddIncomeViewModel::class.java)) {
            return AddIncomeViewModel(walletRepository, categoryRepository, financialEngine) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
