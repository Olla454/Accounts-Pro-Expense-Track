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

    fun addIncome(amountMinor: Long?, walletId: String, categoryId: String, title: String?, note: String?) {
        if (amountMinor == null || amountMinor <= 0L) {
            _status.value = AddIncomeStatus.Error("Please enter a valid amount greater than zero.")
            return
        }
        if (walletId.isBlank()) {
            _status.value = AddIncomeStatus.Error("Please select a target wallet.")
            return
        }
        if (categoryId.isBlank()) {
            _status.value = AddIncomeStatus.Error("Please select a category.")
            return
        }

        _status.value = AddIncomeStatus.Loading

        viewModelScope.launch {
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
