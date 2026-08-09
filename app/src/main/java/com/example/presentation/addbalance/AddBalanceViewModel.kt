package com.example.presentation.addbalance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.engine.FinancialCommand
import com.example.domain.engine.FinancialEngineImpl
import com.example.domain.engine.FinancialResult
import com.example.domain.model.Wallet
import com.example.domain.repository.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.example.domain.engine.toUserMessage

class AddBalanceViewModel(
    private val walletRepository: WalletRepository,
    private val financialEngine: FinancialEngineImpl
) : ViewModel() {

    val activeWallets: StateFlow<List<Wallet>> = walletRepository.observeActiveWallets()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _status = MutableStateFlow<AddBalanceStatus>(AddBalanceStatus.Idle)
    val status: StateFlow<AddBalanceStatus> = _status.asStateFlow()

    fun addBalance(amountMinor: Long?, walletId: String, title: String?, note: String?) {
        if (amountMinor == null || amountMinor <= 0L) {
            _status.value = AddBalanceStatus.Error("Please enter a valid amount greater than zero.")
            return
        }
        if (walletId.isBlank()) {
            _status.value = AddBalanceStatus.Error("Please select a target wallet.")
            return
        }

        _status.value = AddBalanceStatus.Loading

        viewModelScope.launch {
            val command = FinancialCommand.AddBalance(
                amount = amountMinor,
                walletId = walletId,
                title = if (title.isNullOrBlank()) "Balance Top Up" else title,
                note = note,
                timestamp = System.currentTimeMillis()
            )

            when (val result = financialEngine.addBalance(command)) {
                is FinancialResult.Success -> {
                    _status.value = AddBalanceStatus.Success
                }
                is FinancialResult.Failure -> {
                    _status.value = AddBalanceStatus.Error(result.error.toUserMessage())
                }
            }
        }
    }

    fun resetStatus() {
        _status.value = AddBalanceStatus.Idle
    }
}

sealed interface AddBalanceStatus {
    object Idle : AddBalanceStatus
    object Loading : AddBalanceStatus
    object Success : AddBalanceStatus
    data class Error(val message: String) : AddBalanceStatus
}

class AddBalanceViewModelFactory(
    private val walletRepository: WalletRepository,
    private val financialEngine: FinancialEngineImpl
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddBalanceViewModel::class.java)) {
            return AddBalanceViewModel(walletRepository, financialEngine) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
