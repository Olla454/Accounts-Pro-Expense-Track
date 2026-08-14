package com.example.presentation.sendmoney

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

class SendMoneyViewModel(
    private val walletRepository: WalletRepository,
    private val financialEngine: FinancialEngineImpl
) : ViewModel() {

    val activeWallets: StateFlow<List<Wallet>> = walletRepository.observeActiveWallets()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _status = MutableStateFlow<SendMoneyStatus>(SendMoneyStatus.Idle)
    val status: StateFlow<SendMoneyStatus> = _status.asStateFlow()

    fun sendMoney(amountMinor: Long?, walletId: String, recipient: String, recipientNumber: String? = null, title: String?, note: String?) {
        if (amountMinor == null || amountMinor <= 0L) {
            _status.value = SendMoneyStatus.Error("Please enter a valid amount greater than zero.")
            return
        }
        if (walletId.isBlank()) {
            _status.value = SendMoneyStatus.Error("Please select a source wallet.")
            return
        }
        if (recipient.isBlank()) {
            _status.value = SendMoneyStatus.Error("To Whom field is required.")
            return
        }

        _status.value = SendMoneyStatus.Loading

        viewModelScope.launch {
            val fullRecipient = if (!recipientNumber.isNullOrBlank()) "$recipient ($recipientNumber)" else recipient
            val command = FinancialCommand.SendMoney(
                amount = amountMinor,
                walletId = walletId,
                recipient = fullRecipient,
                title = title.takeUnless { it.isNullOrBlank() },
                note = note.takeUnless { it.isNullOrBlank() },
                timestamp = System.currentTimeMillis()
            )

            when (val result = financialEngine.sendMoney(command)) {
                is FinancialResult.Success -> {
                    _status.value = SendMoneyStatus.Success
                }
                is FinancialResult.Failure -> {
                    _status.value = SendMoneyStatus.Error(result.error.toUserMessage())
                }
            }
        }
    }

    fun resetStatus() {
        _status.value = SendMoneyStatus.Idle
    }
}

sealed interface SendMoneyStatus {
    object Idle : SendMoneyStatus
    object Loading : SendMoneyStatus
    object Success : SendMoneyStatus
    data class Error(val message: String) : SendMoneyStatus
}

class SendMoneyViewModelFactory(
    private val walletRepository: WalletRepository,
    private val financialEngine: FinancialEngineImpl
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SendMoneyViewModel::class.java)) {
            return SendMoneyViewModel(walletRepository, financialEngine) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
