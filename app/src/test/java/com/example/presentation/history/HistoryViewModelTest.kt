package com.example.presentation.history

import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.domain.repository.CategoryRepository
import com.example.domain.repository.TransactionRepository
import com.example.domain.repository.WalletRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val testTransactions = listOf(
        Transaction("1", TransactionType.INCOME, 100L, null, "w1", "c1", "Income", null, null, 1L, 1L, 1L),
        Transaction("2", TransactionType.EXPENSE, 50L, "w1", null, "c2", "Expense", null, null, 2L, 2L, 2L),
        Transaction("3", TransactionType.SENT_MONEY, 20L, "w1", null, null, "Sent", "Bob", null, 3L, 3L, 3L),
        Transaction("4", TransactionType.TRANSFER, 30L, "w1", "w2", null, "Transfer", null, null, 4L, 4L, 4L),
        Transaction("5", TransactionType.SAVINGS_TRANSFER, 10L, "w1", "w3", null, "Savings", null, null, 5L, 5L, 5L),
        Transaction("6", TransactionType.BALANCE_ADDITION, 200L, null, "w1", null, "Bonus", null, null, 6L, 6L, 6L)
    )

    private val transactionRepo = object : TransactionRepository {
        override fun observeRecentTransactions(limit: Int): Flow<List<Transaction>> = flowOf(testTransactions)
        override fun observeAllTransactions(): Flow<List<Transaction>> = flowOf(testTransactions)
        override fun observeTransaction(transactionId: String): Flow<Transaction?> = flowOf(null)
        override fun observeTransactionsByDateRange(startTimestamp: Long, endTimestamp: Long): Flow<List<Transaction>> = flowOf(testTransactions)
        override fun observeTransactionsByWallet(walletId: String): Flow<List<Transaction>> = flowOf(emptyList())
        override suspend fun addTransaction(transaction: Transaction): Result<Unit> = Result.success(Unit)
        override suspend fun updateTransaction(transaction: Transaction): Result<Unit> = Result.success(Unit)
        override suspend fun deleteTransaction(transactionId: String): Result<Unit> = Result.success(Unit)
    }

    private val walletRepo = object : WalletRepository {
        override fun observeActiveWallets() = flowOf(emptyList<com.example.domain.model.Wallet>())
        override fun observeAllWallets() = flowOf(emptyList<com.example.domain.model.Wallet>())
        override fun observeWallet(walletId: String) = flowOf(null)
        override suspend fun createWallet(wallet: com.example.domain.model.Wallet): Result<Unit> = Result.success(Unit)
        override suspend fun updateWallet(wallet: com.example.domain.model.Wallet): Result<Unit> = Result.success(Unit)
        override suspend fun archiveWallet(walletId: String, timestamp: Long): Result<Unit> = Result.success(Unit)
    }

    private val categoryRepo = object : CategoryRepository {
        override fun observeCategories() = flowOf(emptyList<com.example.domain.model.Category>())
        override fun observeAllCategories() = flowOf(emptyList<com.example.domain.model.Category>())
        override fun observeCategory(categoryId: String): Flow<com.example.domain.model.Category?> = flowOf(null)
        override suspend fun createCategory(category: com.example.domain.model.Category): Result<Unit> = Result.success(Unit)
        override suspend fun updateCategory(category: com.example.domain.model.Category): Result<Unit> = Result.success(Unit)
        override suspend fun deleteCategory(categoryId: String): Result<Unit> = Result.success(Unit)
    }

    private lateinit var viewModel: HistoryViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = HistoryViewModel(transactionRepo, walletRepo, categoryRepo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test ALL filter includes all transaction types`() = runTest {
        val collectJob = launch(UnconfinedTestDispatcher()) { viewModel.transactions.collect {} }
        viewModel.setFilter(HistoryFilter.ALL)
        
        // Wait for flow to emit
        testScheduler.advanceUntilIdle()
        
        val transactions = viewModel.transactions.value
        val items = transactions.values.flatten()
        
        assertEquals(6, items.size)
        assertTrue(items.any { it.transaction.type == TransactionType.INCOME })
        assertTrue(items.any { it.transaction.type == TransactionType.EXPENSE })
        assertTrue(items.any { it.transaction.type == TransactionType.SENT_MONEY })
        assertTrue(items.any { it.transaction.type == TransactionType.TRANSFER })
        assertTrue(items.any { it.transaction.type == TransactionType.SAVINGS_TRANSFER })
        assertTrue(items.any { it.transaction.type == TransactionType.BALANCE_ADDITION })
        collectJob.cancel()
    }

    @Test
    fun `test INCOME filter includes INCOME and BALANCE_ADDITION`() = runTest {
        val collectJob = launch(UnconfinedTestDispatcher()) { viewModel.transactions.collect {} }
        viewModel.setFilter(HistoryFilter.INCOME)
        testScheduler.advanceUntilIdle()
        
        val transactions = viewModel.transactions.value
        val items = transactions.values.flatten()
        
        assertEquals(2, items.size)
        assertTrue(items.any { it.transaction.type == TransactionType.INCOME })
        assertTrue(items.any { it.transaction.type == TransactionType.BALANCE_ADDITION })
        collectJob.cancel()
    }

    @Test
    fun `test TRANSFER filter includes only regular TRANSFER`() = runTest {
        val collectJob = launch(UnconfinedTestDispatcher()) { viewModel.transactions.collect {} }
        viewModel.setFilter(HistoryFilter.TRANSFER)
        testScheduler.advanceUntilIdle()
        
        val transactions = viewModel.transactions.value
        val items = transactions.values.flatten()
        
        assertEquals(1, items.size)
        assertEquals(TransactionType.TRANSFER, items.first().transaction.type)
        collectJob.cancel()
    }

    @Test
    fun `test SAVINGS filter includes only SAVINGS_TRANSFER`() = runTest {
        val collectJob = launch(UnconfinedTestDispatcher()) { viewModel.transactions.collect {} }
        viewModel.setFilter(HistoryFilter.SAVINGS)
        testScheduler.advanceUntilIdle()
        
        val transactions = viewModel.transactions.value
        val items = transactions.values.flatten()
        
        assertEquals(1, items.size)
        assertEquals(TransactionType.SAVINGS_TRANSFER, items.first().transaction.type)
        assertTrue(items.none { it.transaction.type == TransactionType.EXPENSE })
        assertTrue(items.none { it.transaction.type == TransactionType.INCOME })
        assertTrue(items.none { it.transaction.type == TransactionType.SENT_MONEY })
        assertTrue(items.none { it.transaction.type == TransactionType.TRANSFER })
        collectJob.cancel()
    }
}
