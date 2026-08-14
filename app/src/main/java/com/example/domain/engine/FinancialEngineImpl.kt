package com.example.domain.engine

import com.example.domain.DateTimeUtils
import com.example.domain.model.Category
import com.example.domain.model.CategoryType
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.domain.model.Wallet
import com.example.domain.model.WalletType
import com.example.domain.repository.CategoryRepository
import com.example.domain.repository.FinancialRepository
import com.example.domain.repository.TransactionRepository
import com.example.domain.repository.WalletRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class FinancialEngineImpl(
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val financialRepository: FinancialRepository
) : FinancialEngine {

    override suspend fun addExpense(command: FinancialCommand.AddExpense): FinancialResult<Transaction> {
        if (command.amount <= 0) return FinancialResult.Failure(FinancialError.InvalidAmount)

        val wallet = getWalletOrError(command.walletId)
            ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
        if (!wallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

        val category = getCategoryOrError(command.categoryId)
            ?: return FinancialResult.Failure(FinancialError.CategoryNotFound)
        if (category.type != CategoryType.EXPENSE) return FinancialResult.Failure(FinancialError.CategoryTypeMismatch)

        val balance = financialRepository.observeWalletBalance(command.walletId).first()
        if (balance < command.amount) {
            return FinancialResult.Failure(FinancialError.InsufficientBalance)
        }

        val transaction = Transaction(
            id = generateId(),
            type = TransactionType.EXPENSE,
            amount = command.amount,
            fromWalletId = command.walletId,
            toWalletId = null,
            categoryId = command.categoryId,
            title = command.title,
            recipient = null,
            note = command.note,
            timestamp = command.timestamp,
            createdAt = currentTime(),
            updatedAt = currentTime()
        )

        return saveTransaction(transaction)
    }

    override suspend fun addIncome(command: FinancialCommand.AddIncome): FinancialResult<Transaction> {
        if (command.amount <= 0) return FinancialResult.Failure(FinancialError.InvalidAmount)

        val wallet = getWalletOrError(command.walletId)
            ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
        if (!wallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

        val category = getCategoryOrError(command.categoryId)
            ?: return FinancialResult.Failure(FinancialError.CategoryNotFound)
        if (category.type != CategoryType.INCOME) return FinancialResult.Failure(FinancialError.CategoryTypeMismatch)

        val transaction = Transaction(
            id = generateId(),
            type = TransactionType.INCOME,
            amount = command.amount,
            fromWalletId = null,
            toWalletId = command.walletId,
            categoryId = command.categoryId,
            title = command.title,
            recipient = null,
            note = command.note,
            timestamp = command.timestamp,
            createdAt = currentTime(),
            updatedAt = currentTime()
        )

        return saveTransaction(transaction)
    }

    override suspend fun addBalance(command: FinancialCommand.AddBalance): FinancialResult<Transaction> {
        if (command.amount <= 0) return FinancialResult.Failure(FinancialError.InvalidAmount)

        val wallet = getWalletOrError(command.walletId)
            ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
        if (!wallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

        val transaction = Transaction(
            id = generateId(),
            type = TransactionType.BALANCE_ADDITION,
            amount = command.amount,
            fromWalletId = null,
            toWalletId = command.walletId,
            categoryId = null,
            title = command.title,
            recipient = null,
            note = command.note,
            timestamp = command.timestamp,
            createdAt = currentTime(),
            updatedAt = currentTime()
        )

        return saveTransaction(transaction)
    }

    override suspend fun sendMoney(command: FinancialCommand.SendMoney): FinancialResult<Transaction> {
        if (command.amount <= 0) return FinancialResult.Failure(FinancialError.InvalidAmount)
        if (command.recipient.isBlank()) return FinancialResult.Failure(FinancialError.RecipientRequired)

        val wallet = getWalletOrError(command.walletId)
            ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
        if (!wallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

        val balance = financialRepository.observeWalletBalance(command.walletId).first()
        if (balance < command.amount) {
            return FinancialResult.Failure(FinancialError.InsufficientBalance)
        }

        val transaction = Transaction(
            id = generateId(),
            type = TransactionType.SENT_MONEY,
            amount = command.amount,
            fromWalletId = command.walletId,
            toWalletId = null,
            categoryId = null,
            title = command.title,
            recipient = command.recipient,
            note = command.note,
            timestamp = command.timestamp,
            createdAt = currentTime(),
            updatedAt = currentTime()
        )

        return saveTransaction(transaction)
    }

    override suspend fun recordLost(command: FinancialCommand.RecordLost): FinancialResult<Transaction> {
        if (command.amount <= 0) return FinancialResult.Failure(FinancialError.InvalidAmount)

        val wallet = getWalletOrError(command.walletId)
            ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
        if (!wallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

        val balance = financialRepository.observeWalletBalance(command.walletId).first()
        if (balance < command.amount) {
            return FinancialResult.Failure(FinancialError.InsufficientBalance)
        }

        val howStr = command.how.orEmpty()
        val whereStr = command.where.orEmpty()
        val recipientSummary = when {
            howStr.isNotBlank() && whereStr.isNotBlank() -> "$howStr ($whereStr)"
            howStr.isNotBlank() -> howStr
            whereStr.isNotBlank() -> "Lost at $whereStr"
            else -> "Lost Money"
        }

        val transaction = Transaction(
            id = generateId(),
            type = TransactionType.LOST,
            amount = command.amount,
            fromWalletId = command.walletId,
            toWalletId = null,
            categoryId = null,
            title = command.title,
            recipient = recipientSummary,
            note = command.note,
            timestamp = command.timestamp,
            createdAt = currentTime(),
            updatedAt = currentTime()
        )

        return saveTransaction(transaction)
    }

    override suspend fun transferMoney(command: FinancialCommand.TransferMoney): FinancialResult<Transaction> {
        if (command.amount <= 0) return FinancialResult.Failure(FinancialError.InvalidAmount)
        if (command.fromWalletId == command.toWalletId) return FinancialResult.Failure(FinancialError.SameWalletTransfer)

        val fromWallet = getWalletOrError(command.fromWalletId)
            ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
        if (!fromWallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

        val toWallet = getWalletOrError(command.toWalletId)
            ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
        if (!toWallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

        val balance = financialRepository.observeWalletBalance(command.fromWalletId).first()
        if (balance < command.amount) {
            return FinancialResult.Failure(FinancialError.InsufficientBalance)
        }

        val transaction = Transaction(
            id = generateId(),
            type = TransactionType.TRANSFER,
            amount = command.amount,
            fromWalletId = command.fromWalletId,
            toWalletId = command.toWalletId,
            categoryId = null,
            title = null,
            recipient = null,
            note = command.note,
            timestamp = command.timestamp,
            createdAt = currentTime(),
            updatedAt = currentTime()
        )

        return saveTransaction(transaction)
    }

    override suspend fun transferToSavings(command: FinancialCommand.TransferToSavings): FinancialResult<Transaction> {
        if (command.amount <= 0) return FinancialResult.Failure(FinancialError.InvalidAmount)
        if (command.fromWalletId == command.toSavingsWalletId) return FinancialResult.Failure(FinancialError.SameWalletTransfer)

        val fromWallet = getWalletOrError(command.fromWalletId)
            ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
        if (!fromWallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

        val toWallet = getWalletOrError(command.toSavingsWalletId)
            ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
        if (!toWallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)
        if (toWallet.type != WalletType.SAVINGS) return FinancialResult.Failure(FinancialError.InvalidSavingsDestination)

        val balance = financialRepository.observeWalletBalance(command.fromWalletId).first()
        if (balance < command.amount) {
            return FinancialResult.Failure(FinancialError.InsufficientBalance)
        }

        val transaction = Transaction(
            id = generateId(),
            type = TransactionType.SAVINGS_TRANSFER,
            amount = command.amount,
            fromWalletId = command.fromWalletId,
            toWalletId = command.toSavingsWalletId,
            categoryId = null,
            title = null,
            recipient = null,
            note = command.note,
            timestamp = command.timestamp,
            createdAt = currentTime(),
            updatedAt = currentTime()
        )

        return saveTransaction(transaction)
    }

    override suspend fun editTransaction(command: FinancialCommand.EditTransaction): FinancialResult<Transaction> {
        if (command.amount <= 0) return FinancialResult.Failure(FinancialError.InvalidAmount)

        val existing = transactionRepository.observeTransaction(command.transactionId).firstOrNull()
            ?: return FinancialResult.Failure(FinancialError.TransactionNotFound)

        when (command.type) {
            TransactionType.EXPENSE -> {
                if (command.fromWalletId == null || command.toWalletId != null || command.categoryId == null) {
                    return FinancialResult.Failure(FinancialError.InvalidTransactionSemantics)
                }
                val wallet = getWalletOrError(command.fromWalletId) ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
                if (!wallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

                val category = getCategoryOrError(command.categoryId) ?: return FinancialResult.Failure(FinancialError.CategoryNotFound)
                if (category.type != CategoryType.EXPENSE) return FinancialResult.Failure(FinancialError.CategoryTypeMismatch)

                val balance = financialRepository.observeWalletBalance(command.fromWalletId).first()
                val adjustment = if (existing.fromWalletId == command.fromWalletId) existing.amount else 0L
                if (balance + adjustment < command.amount) {
                    return FinancialResult.Failure(FinancialError.InsufficientBalance)
                }
            }
            TransactionType.INCOME -> {
                if (command.fromWalletId != null || command.toWalletId == null || command.categoryId == null) {
                    return FinancialResult.Failure(FinancialError.InvalidTransactionSemantics)
                }
                val wallet = getWalletOrError(command.toWalletId) ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
                if (!wallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

                val category = getCategoryOrError(command.categoryId) ?: return FinancialResult.Failure(FinancialError.CategoryNotFound)
                if (category.type != CategoryType.INCOME) return FinancialResult.Failure(FinancialError.CategoryTypeMismatch)
            }
            TransactionType.BALANCE_ADDITION -> {
                if (command.fromWalletId != null || command.toWalletId == null || command.categoryId != null) {
                    return FinancialResult.Failure(FinancialError.InvalidTransactionSemantics)
                }
                val wallet = getWalletOrError(command.toWalletId) ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
                if (!wallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)
            }
            TransactionType.SENT_MONEY -> {
                if (command.fromWalletId == null || command.toWalletId != null || command.categoryId != null) {
                    return FinancialResult.Failure(FinancialError.InvalidTransactionSemantics)
                }
                if (command.recipient.isNullOrBlank()) return FinancialResult.Failure(FinancialError.RecipientRequired)
                val wallet = getWalletOrError(command.fromWalletId) ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
                if (!wallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

                val balance = financialRepository.observeWalletBalance(command.fromWalletId).first()
                val adjustment = if (existing.fromWalletId == command.fromWalletId) existing.amount else 0L
                if (balance + adjustment < command.amount) {
                    return FinancialResult.Failure(FinancialError.InsufficientBalance)
                }
            }
            TransactionType.TRANSFER -> {
                if (command.fromWalletId == null || command.toWalletId == null || command.categoryId != null) {
                    return FinancialResult.Failure(FinancialError.InvalidTransactionSemantics)
                }
                if (command.fromWalletId == command.toWalletId) return FinancialResult.Failure(FinancialError.SameWalletTransfer)

                val fromWallet = getWalletOrError(command.fromWalletId) ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
                if (!fromWallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

                val toWallet = getWalletOrError(command.toWalletId) ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
                if (!toWallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

                val balance = financialRepository.observeWalletBalance(command.fromWalletId).first()
                val adjustment = if (existing.fromWalletId == command.fromWalletId) existing.amount else 0L
                if (balance + adjustment < command.amount) {
                    return FinancialResult.Failure(FinancialError.InsufficientBalance)
                }
            }
            TransactionType.SAVINGS_TRANSFER -> {
                if (command.fromWalletId == null || command.toWalletId == null || command.categoryId != null) {
                    return FinancialResult.Failure(FinancialError.InvalidTransactionSemantics)
                }
                if (command.fromWalletId == command.toWalletId) return FinancialResult.Failure(FinancialError.SameWalletTransfer)

                val fromWallet = getWalletOrError(command.fromWalletId) ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
                if (!fromWallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

                val toWallet = getWalletOrError(command.toWalletId) ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
                if (!toWallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)
                if (toWallet.type != WalletType.SAVINGS) return FinancialResult.Failure(FinancialError.InvalidSavingsDestination)

                val balance = financialRepository.observeWalletBalance(command.fromWalletId).first()
                val adjustment = if (existing.fromWalletId == command.fromWalletId) existing.amount else 0L
                if (balance + adjustment < command.amount) {
                    return FinancialResult.Failure(FinancialError.InsufficientBalance)
                }
            }
            TransactionType.LOST -> {
                if (command.fromWalletId == null || command.toWalletId != null || command.categoryId != null) {
                    return FinancialResult.Failure(FinancialError.InvalidTransactionSemantics)
                }
                val wallet = getWalletOrError(command.fromWalletId) ?: return FinancialResult.Failure(FinancialError.WalletNotFound)
                if (!wallet.isActive) return FinancialResult.Failure(FinancialError.WalletInactive)

                val balance = financialRepository.observeWalletBalance(command.fromWalletId).first()
                val adjustment = if (existing.fromWalletId == command.fromWalletId) existing.amount else 0L
                if (balance + adjustment < command.amount) {
                    return FinancialResult.Failure(FinancialError.InsufficientBalance)
                }
            }
        }

        val updatedTransaction = existing.copy(
            type = command.type,
            amount = command.amount,
            fromWalletId = command.fromWalletId,
            toWalletId = command.toWalletId,
            categoryId = command.categoryId,
            title = command.title,
            recipient = command.recipient,
            note = command.note,
            timestamp = command.timestamp,
            updatedAt = currentTime()
        )

        val result = transactionRepository.updateTransaction(updatedTransaction)
        return if (result.isSuccess) {
            FinancialResult.Success(updatedTransaction)
        } else {
            FinancialResult.Failure(FinancialError.DatabaseFailure(result.exceptionOrNull()?.message))
        }
    }

    override suspend fun deleteTransaction(transactionId: String): FinancialResult<Unit> {
        val existing = transactionRepository.observeTransaction(transactionId).firstOrNull()
            ?: return FinancialResult.Failure(FinancialError.TransactionNotFound)

        val result = transactionRepository.deleteTransaction(transactionId)
        return if (result.isSuccess) {
            FinancialResult.Success(Unit)
        } else {
            FinancialResult.Failure(FinancialError.DatabaseFailure(result.exceptionOrNull()?.message))
        }
    }

    private suspend fun getWalletOrError(id: String): Wallet? {
        return try {
            walletRepository.observeWallet(id).firstOrNull()
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun getCategoryOrError(id: String): Category? {
        return try {
            categoryRepository.observeCategory(id).firstOrNull()
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun saveTransaction(transaction: Transaction): FinancialResult<Transaction> {
        val result = transactionRepository.addTransaction(transaction)
        return if (result.isSuccess) {
            FinancialResult.Success(transaction)
        } else {
            FinancialResult.Failure(FinancialError.DatabaseFailure(result.exceptionOrNull()?.message))
        }
    }

    private fun generateId(): String = UUID.randomUUID().toString()
    private fun currentTime(): Long = DateTimeUtils.now().toEpochMilli()
}
