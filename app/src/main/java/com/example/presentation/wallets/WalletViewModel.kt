package com.example.presentation.wallets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Wallet
import com.example.domain.model.WalletType
import com.example.domain.repository.FinancialRepository
import com.example.domain.repository.WalletRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

data class WalletWithBalance(
    val wallet: Wallet,
    val balance: Long
)

sealed interface WalletUiState {
    object Loading : WalletUiState
    data class Success(
        val activeWallets: List<WalletWithBalance>,
        val archivedWallets: List<WalletWithBalance>
    ) : WalletUiState
    data class Error(val message: String) : WalletUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class WalletViewModel(
    private val walletRepository: WalletRepository,
    private val financialRepository: FinancialRepository
) : ViewModel() {

    val uiState: StateFlow<WalletUiState> = walletRepository.observeAllWallets()
        .flatMapLatest { wallets ->
            if (wallets.isEmpty()) {
                flowOf(WalletUiState.Success(emptyList(), emptyList()))
            } else {
                val balanceFlows = wallets.map { wallet ->
                    financialRepository.observeWalletBalance(wallet.id).map { balance ->
                        WalletWithBalance(wallet, balance)
                    }
                }
                combine(balanceFlows) { walletWithBalancesList ->
                    val grouped = walletWithBalancesList.groupBy { it.wallet.isActive }
                    WalletUiState.Success(
                        activeWallets = grouped[true] ?: emptyList(),
                        archivedWallets = grouped[false] ?: emptyList()
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WalletUiState.Loading
        )

    private val _operationStatus = MutableStateFlow<WalletOperationStatus>(WalletOperationStatus.Idle)
    val operationStatus: StateFlow<WalletOperationStatus> = _operationStatus.asStateFlow()

    fun createWallet(name: String, type: WalletType) {
        if (name.isBlank()) {
            _operationStatus.value = WalletOperationStatus.Error("Wallet name cannot be blank.")
            return
        }

        viewModelScope.launch {
            _operationStatus.value = WalletOperationStatus.Loading
            // Check if name is unique among active wallets
            val allWallets = walletRepository.observeAllWallets().first()
            
            val isDuplicate = allWallets.any { it.isActive && it.name.trim().lowercase() == name.trim().lowercase() }
            if (isDuplicate) {
                _operationStatus.value = WalletOperationStatus.Error("An active wallet with this name already exists.")
                return@launch
            }

            val newWallet = Wallet(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                type = type,
                currency = "BDT",
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            walletRepository.createWallet(newWallet).fold(
                onSuccess = {
                    _operationStatus.value = WalletOperationStatus.Success
                },
                onFailure = {
                    _operationStatus.value = WalletOperationStatus.Error(it.message ?: "Failed to create wallet.")
                }
            )
        }
    }

    fun renameAndChangeType(walletId: String, newName: String, newType: WalletType) {
        if (newName.isBlank()) {
            _operationStatus.value = WalletOperationStatus.Error("Wallet name cannot be blank.")
            return
        }

        viewModelScope.launch {
            _operationStatus.value = WalletOperationStatus.Loading
            
            val allWallets = walletRepository.observeAllWallets().first()
            
            // Duplicate name check, ignoring itself
            val isDuplicate = allWallets.any { 
                it.isActive && it.id != walletId && it.name.trim().lowercase() == newName.trim().lowercase() 
            }
            if (isDuplicate) {
                _operationStatus.value = WalletOperationStatus.Error("An active wallet with this name already exists.")
                return@launch
            }

            // Get existing wallet
            val existing = allWallets.find { it.id == walletId }
            if (existing == null) {
                _operationStatus.value = WalletOperationStatus.Error("Wallet not found.")
                return@launch
            }

            val updatedWallet = existing.copy(
                name = newName.trim(),
                type = newType,
                updatedAt = System.currentTimeMillis()
            )

            walletRepository.updateWallet(updatedWallet).fold(
                onSuccess = {
                    _operationStatus.value = WalletOperationStatus.Success
                },
                onFailure = {
                    _operationStatus.value = WalletOperationStatus.Error(it.message ?: "Failed to update wallet.")
                }
            )
        }
    }

    fun archiveWallet(walletId: String) {
        viewModelScope.launch {
            _operationStatus.value = WalletOperationStatus.Loading
            walletRepository.archiveWallet(walletId, System.currentTimeMillis()).fold(
                onSuccess = {
                    _operationStatus.value = WalletOperationStatus.Success
                },
                onFailure = {
                    _operationStatus.value = WalletOperationStatus.Error(it.message ?: "Failed to archive wallet.")
                }
            )
        }
    }

    fun restoreWallet(wallet: Wallet) {
        viewModelScope.launch {
            _operationStatus.value = WalletOperationStatus.Loading
            val restored = wallet.copy(
                isActive = true,
                updatedAt = System.currentTimeMillis()
            )
            walletRepository.updateWallet(restored).fold(
                onSuccess = {
                    _operationStatus.value = WalletOperationStatus.Success
                },
                onFailure = {
                    _operationStatus.value = WalletOperationStatus.Error(it.message ?: "Failed to restore wallet.")
                }
            )
        }
    }

    fun resetOperationStatus() {
        _operationStatus.value = WalletOperationStatus.Idle
    }
}

sealed interface WalletOperationStatus {
    object Idle : WalletOperationStatus
    object Loading : WalletOperationStatus
    object Success : WalletOperationStatus
    data class Error(val message: String) : WalletOperationStatus
}

class WalletViewModelFactory(
    private val walletRepository: WalletRepository,
    private val financialRepository: FinancialRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WalletViewModel::class.java)) {
            return WalletViewModel(walletRepository, financialRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
