package com.example.presentation.savings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.SavingsGoal
import com.example.domain.model.Wallet
import com.example.domain.repository.FinancialRepository
import com.example.domain.repository.SavingsGoalRepository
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import java.util.UUID

data class SavingsGoalWithProgress(
    val goal: SavingsGoal,
    val targetAmount: Long,
    val currentAmount: Long,
    val remainingAmount: Long,
    val percentageProgress: Float,
    val status: String, // ACTIVE, COMPLETED, OVERDUE
    val linkedWalletName: String
)

sealed interface SavingsGoalUiState {
    object Loading : SavingsGoalUiState
    data class Success(val goals: List<SavingsGoalWithProgress>) : SavingsGoalUiState
    data class Error(val message: String) : SavingsGoalUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class SavingsGoalViewModel(
    private val savingsGoalRepository: SavingsGoalRepository,
    private val walletRepository: WalletRepository,
    private val financialRepository: FinancialRepository
) : ViewModel() {

    val activeWallets: StateFlow<List<Wallet>> = walletRepository.observeActiveWallets()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val uiState: StateFlow<SavingsGoalUiState> = combine(
        savingsGoalRepository.observeSavingsGoals(),
        walletRepository.observeAllWallets()
    ) { goals, wallets ->
        Pair(goals, wallets)
    }.flatMapLatest { (goals, wallets) ->
        if (goals.isEmpty()) {
            flowOf(SavingsGoalUiState.Success(emptyList()))
        } else {
            val walletMap = wallets.associateBy { it.id }
            val balanceFlows = goals.map { goal ->
                financialRepository.observeWalletBalance(goal.linkedWalletId).map { balance ->
                    val wallet = walletMap[goal.linkedWalletId]
                    val current = balance.coerceAtLeast(0L)
                    val remaining = (goal.targetAmount - current).coerceAtLeast(0L)
                    val percentage = if (goal.targetAmount > 0) {
                        (current.toFloat() / goal.targetAmount.toFloat() * 100f).coerceIn(0f, 100f)
                    } else {
                        0f
                    }
                    val isCompleted = current >= goal.targetAmount
                    val isOverdue = goal.deadline?.let { it < System.currentTimeMillis() } == true && !isCompleted
                    val status = when {
                        isCompleted -> "COMPLETED"
                        isOverdue -> "OVERDUE"
                        else -> "ACTIVE"
                    }
                    SavingsGoalWithProgress(
                        goal = goal,
                        targetAmount = goal.targetAmount,
                        currentAmount = current,
                        remainingAmount = remaining,
                        percentageProgress = percentage,
                        status = status,
                        linkedWalletName = wallet?.name ?: "Unknown Wallet"
                    )
                }
            }
            combine(balanceFlows) { list ->
                SavingsGoalUiState.Success(list.toList())
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SavingsGoalUiState.Loading
    )

    private val _operationStatus = MutableStateFlow<SavingsGoalOperationStatus>(SavingsGoalOperationStatus.Idle)
    val operationStatus: StateFlow<SavingsGoalOperationStatus> = _operationStatus.asStateFlow()

    fun createSavingsGoal(title: String, targetAmount: Long?, deadline: Long?, linkedWalletId: String) {
        if (title.isBlank()) {
            _operationStatus.value = SavingsGoalOperationStatus.Error("Goal title cannot be blank.")
            return
        }
        if (targetAmount == null || targetAmount <= 0) {
            _operationStatus.value = SavingsGoalOperationStatus.Error("Target amount must be greater than zero.")
            return
        }
        if (linkedWalletId.isBlank()) {
            _operationStatus.value = SavingsGoalOperationStatus.Error("Please select a linked wallet.")
            return
        }

        viewModelScope.launch {
            _operationStatus.value = SavingsGoalOperationStatus.Loading
            
            val goal = SavingsGoal(
                id = UUID.randomUUID().toString(),
                title = title.trim(),
                targetAmount = targetAmount,
                deadline = deadline,
                linkedWalletId = linkedWalletId,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            savingsGoalRepository.createSavingsGoal(goal).fold(
                onSuccess = {
                    _operationStatus.value = SavingsGoalOperationStatus.Success
                },
                onFailure = {
                    _operationStatus.value = SavingsGoalOperationStatus.Error(it.message ?: "Failed to create savings goal.")
                }
            )
        }
    }

    fun updateSavingsGoal(goalId: String, title: String, targetAmount: Long, deadline: Long?, linkedWalletId: String) {
        if (title.isBlank()) {
            _operationStatus.value = SavingsGoalOperationStatus.Error("Goal title cannot be blank.")
            return
        }
        if (targetAmount <= 0) {
            _operationStatus.value = SavingsGoalOperationStatus.Error("Target amount must be greater than zero.")
            return
        }

        viewModelScope.launch {
            _operationStatus.value = SavingsGoalOperationStatus.Loading
            
            val allGoals = savingsGoalRepository.observeSavingsGoals().first()
            val existing = allGoals.find { it.id == goalId }
            if (existing == null) {
                _operationStatus.value = SavingsGoalOperationStatus.Error("Savings goal not found.")
                return@launch
            }

            val updated = existing.copy(
                title = title.trim(),
                targetAmount = targetAmount,
                deadline = deadline,
                linkedWalletId = linkedWalletId,
                updatedAt = System.currentTimeMillis()
            )

            savingsGoalRepository.updateSavingsGoal(updated).fold(
                onSuccess = {
                    _operationStatus.value = SavingsGoalOperationStatus.Success
                },
                onFailure = {
                    _operationStatus.value = SavingsGoalOperationStatus.Error(it.message ?: "Failed to update savings goal.")
                }
            )
        }
    }

    fun deleteSavingsGoal(goalId: String) {
        viewModelScope.launch {
            _operationStatus.value = SavingsGoalOperationStatus.Loading
            savingsGoalRepository.deleteSavingsGoal(goalId).fold(
                onSuccess = {
                    _operationStatus.value = SavingsGoalOperationStatus.Success
                },
                onFailure = {
                    _operationStatus.value = SavingsGoalOperationStatus.Error(it.message ?: "Failed to delete savings goal.")
                }
            )
        }
    }

    fun resetOperationStatus() {
        _operationStatus.value = SavingsGoalOperationStatus.Idle
    }
}

sealed interface SavingsGoalOperationStatus {
    object Idle : SavingsGoalOperationStatus
    object Loading : SavingsGoalOperationStatus
    object Success : SavingsGoalOperationStatus
    data class Error(val message: String) : SavingsGoalOperationStatus
}

class SavingsGoalViewModelFactory(
    private val savingsGoalRepository: SavingsGoalRepository,
    private val walletRepository: WalletRepository,
    private val financialRepository: FinancialRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SavingsGoalViewModel::class.java)) {
            return SavingsGoalViewModel(savingsGoalRepository, walletRepository, financialRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
