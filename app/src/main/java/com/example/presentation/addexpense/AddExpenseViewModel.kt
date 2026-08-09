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

    fun addExpense(amountMinor: Long?, walletId: String, categoryId: String, title: String?, note: String?) {
        if (amountMinor == null || amountMinor <= 0L) {
            _status.value = AddExpenseStatus.Error("Please enter a valid amount greater than zero.")
            return
        }
        if (walletId.isBlank()) {
            _status.value = AddExpenseStatus.Error("Please select a target wallet.")
            return
        }
        if (categoryId.isBlank()) {
            _status.value = AddExpenseStatus.Error("Please select a category.")
            return
        }

        _status.value = AddExpenseStatus.Loading

        viewModelScope.launch {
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
