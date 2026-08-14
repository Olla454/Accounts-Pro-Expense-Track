package com.example.presentation.addlost

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.engine.FinancialCommand
import com.example.domain.engine.FinancialEngineImpl
import com.example.domain.engine.FinancialResult
import com.example.domain.engine.toUserMessage
import com.example.domain.model.Wallet
import com.example.domain.repository.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AddLostStatus {
    object Idle : AddLostStatus
    object Loading : AddLostStatus
    object Success : AddLostStatus
    data class Error(val message: String) : AddLostStatus
}

class AddLostViewModel(
    private val walletRepository: WalletRepository,
    private val financialEngine: FinancialEngineImpl
) : ViewModel() {

    val activeWallets: StateFlow<List<Wallet>> = walletRepository.observeActiveWallets()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _status = MutableStateFlow<AddLostStatus>(AddLostStatus.Idle)
    val status: StateFlow<AddLostStatus> = _status.asStateFlow()

    fun recordLost(
        amountMinor: Long?,
        walletId: String,
        how: String,
        where: String,
        title: String?,
        note: String?
    ) {
        if (amountMinor == null || amountMinor <= 0L) {
            _status.value = AddLostStatus.Error("Please enter a valid amount greater than zero.")
            return
        }
        if (walletId.isBlank()) {
            _status.value = AddLostStatus.Error("Please select a source wallet.")
            return
        }
        if (how.isBlank()) {
            _status.value = AddLostStatus.Error("Please select or enter how the money was lost.")
            return
        }
        if (where.isBlank()) {
            _status.value = AddLostStatus.Error("Please enter where the money was lost.")
            return
        }

        _status.value = AddLostStatus.Loading

        viewModelScope.launch {
            val command = FinancialCommand.RecordLost(
                amount = amountMinor,
                walletId = walletId,
                how = how.trim(),
                where = where.trim(),
                title = title.takeUnless { it.isNullOrBlank() }?.trim(),
                note = note.takeUnless { it.isNullOrBlank() }?.trim(),
                timestamp = System.currentTimeMillis()
            )

            when (val result = financialEngine.recordLost(command)) {
                is FinancialResult.Success -> {
                    _status.value = AddLostStatus.Success
                }
                is FinancialResult.Failure -> {
                    _status.value = AddLostStatus.Error(result.error.toUserMessage())
                }
            }
        }
    }

    fun resetStatus() {
        _status.value = AddLostStatus.Idle
    }
}

class AddLostViewModelFactory(
    private val walletRepository: WalletRepository,
    private val financialEngine: FinancialEngineImpl
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddLostViewModel::class.java)) {
            return AddLostViewModel(walletRepository, financialEngine) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
