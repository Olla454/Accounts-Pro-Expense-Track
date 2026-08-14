package com.example.data.repository

import com.example.data.local.dao.TransactionDao
import com.example.domain.model.TransactionType
import com.example.domain.repository.CategoryExpense
import com.example.domain.repository.FinancialRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FinancialRepositoryImpl(
    private val transactionDao: TransactionDao
) : FinancialRepository {

    override fun observeWalletBalance(walletId: String): Flow<Long> {
        return transactionDao.observeWalletBalance(walletId)
    }

    override fun observeSavingsBalance(): Flow<Long> {
        return transactionDao.observeSavingsBalance()
    }

    override fun observeTotalAssets(): Flow<Long> {
        return transactionDao.observeTotalAssets()
    }

    override fun observeExpenseTotal(startTimestamp: Long, endTimestamp: Long): Flow<Long> {
        return transactionDao.observeAggregationByType(TransactionType.EXPENSE.name, startTimestamp, endTimestamp)
    }

    override fun observeIncomeTotal(startTimestamp: Long, endTimestamp: Long): Flow<Long> {
        return transactionDao.observeAggregationByType(TransactionType.INCOME.name, startTimestamp, endTimestamp)
    }

    override fun observeSentTotal(startTimestamp: Long, endTimestamp: Long): Flow<Long> {
        return transactionDao.observeAggregationByType(TransactionType.SENT_MONEY.name, startTimestamp, endTimestamp)
    }

    override fun observeLostTotal(startTimestamp: Long, endTimestamp: Long): Flow<Long> {
        return transactionDao.observeAggregationByType(TransactionType.LOST.name, startTimestamp, endTimestamp)
    }

    override fun observeBalanceAdditionTotal(startTimestamp: Long, endTimestamp: Long): Flow<Long> {
        return transactionDao.observeAggregationByType(TransactionType.BALANCE_ADDITION.name, startTimestamp, endTimestamp)
    }

    override fun observeExpenseByCategory(
        startTimestamp: Long,
        endTimestamp: Long
    ): Flow<List<CategoryExpense>> {
        return transactionDao.observeCategoryAggregation(TransactionType.EXPENSE.name, startTimestamp, endTimestamp)
            .map { list ->
                list.map { CategoryExpense(it.categoryId, it.totalAmount) }
            }
    }

    override fun observeIncomeByCategory(
        startTimestamp: Long,
        endTimestamp: Long
    ): Flow<List<CategoryExpense>> {
        return transactionDao.observeCategoryAggregation(TransactionType.INCOME.name, startTimestamp, endTimestamp)
            .map { list ->
                list.map { CategoryExpense(it.categoryId, it.totalAmount) }
            }
    }
}
