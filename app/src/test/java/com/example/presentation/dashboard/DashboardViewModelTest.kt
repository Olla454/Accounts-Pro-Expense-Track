package com.example.presentation.dashboard

import com.example.domain.model.Category
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.domain.model.Wallet
import com.example.domain.model.WalletType
import com.example.domain.repository.CategoryExpense
import com.example.domain.repository.CategoryRepository
import com.example.domain.repository.FinancialRepository
import com.example.domain.repository.TransactionRepository
import com.example.domain.repository.WalletRepository
import com.example.presentation.model.TransactionUiItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private lateinit var viewModel: DashboardViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val walletsFlow = MutableStateFlow<List<Wallet>>(emptyList())
    private val savingsBalanceFlow = MutableStateFlow(0L)
    private val recentTransactionsFlow = MutableStateFlow<List<Transaction>>(emptyList())
    private val walletBalanceFlow = MutableStateFlow(0L)
    private val incomeTotalFlow = MutableStateFlow(0L)
    private val expenseTotalFlow = MutableStateFlow(0L)
    private val sentTotalFlow = MutableStateFlow(0L)

    private val walletRepository = object : WalletRepository {
        override fun observeActiveWallets() = walletsFlow
        override fun observeAllWallets() = walletsFlow
        override fun observeWallet(walletId: String) = flowOf(null)
        override suspend fun createWallet(wallet: Wallet) = Result.success(Unit)
        override suspend fun updateWallet(wallet: Wallet) = Result.success(Unit)
        override suspend fun archiveWallet(walletId: String, timestamp: Long) = Result.success(Unit)
    }

    private val financialRepository = object : FinancialRepository {
        override fun observeWalletBalance(walletId: String) = walletBalanceFlow
        override fun observeTotalAssets() = flowOf(0L)
        override fun observeSavingsBalance() = savingsBalanceFlow
        override fun observeExpenseTotal(startTimestamp: Long, endTimestamp: Long) = expenseTotalFlow
        override fun observeIncomeTotal(startTimestamp: Long, endTimestamp: Long) = incomeTotalFlow
        override fun observeSentTotal(startTimestamp: Long, endTimestamp: Long) = sentTotalFlow
        override fun observeLostTotal(startTimestamp: Long, endTimestamp: Long) = flowOf(0L)
        override fun observeBalanceAdditionTotal(startTimestamp: Long, endTimestamp: Long) = flowOf(0L)
        override fun observeExpenseByCategory(startTimestamp: Long, endTimestamp: Long) = flowOf(emptyList<CategoryExpense>())
        override fun observeIncomeByCategory(startTimestamp: Long, endTimestamp: Long) = flowOf(emptyList<CategoryExpense>())
    }

    private val transactionRepository = object : TransactionRepository {
        override fun observeRecentTransactions(limit: Int) = recentTransactionsFlow
        override fun observeAllTransactions() = flowOf(emptyList<Transaction>())
        override fun observeTransaction(transactionId: String) = flowOf(null)
        override fun observeTransactionsByDateRange(startTimestamp: Long, endTimestamp: Long) = flowOf(emptyList<Transaction>())
        override fun observeTransactionsByWallet(walletId: String) = flowOf(emptyList<Transaction>())
        override suspend fun addTransaction(transaction: Transaction) = Result.success(Unit)
        override suspend fun updateTransaction(transaction: Transaction) = Result.success(Unit)
        override suspend fun deleteTransaction(transactionId: String) = Result.success(Unit)
    }

    private val categoryRepository = object : CategoryRepository {
        override fun observeCategories() = flowOf(emptyList<Category>())
        override fun observeAllCategories() = flowOf(emptyList<Category>())
        override fun observeCategory(categoryId: String) = flowOf(null)
        override suspend fun createCategory(category: Category) = Result.success(Unit)
        override suspend fun updateCategory(category: Category) = Result.success(Unit)
        override suspend fun deleteCategory(categoryId: String) = Result.success(Unit)
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = DashboardViewModel(walletRepository, financialRepository, transactionRepository, categoryRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `Empty new user state`() = runTest(testDispatcher) {
        val emptyState = viewModel.uiState.first { !it.isLoading }
        
        assertNull(emptyState.primaryWallet)
        assertEquals(0L, emptyState.primaryBalance)
        assertEquals(0L, emptyState.todayIncome)
        assertEquals(0L, emptyState.todayExpense)
        assertEquals(0L, emptyState.todaySent)
        assertEquals(0L, emptyState.savingsBalance)
        assertEquals(emptyList<TransactionUiItem>(), emptyState.recentTransactions)
    }

    @Test
    fun `Populated state`() = runTest(testDispatcher) {
        val w1 = Wallet("w1", "Main", WalletType.BANK, "BDT", true, 0L, 0L)
        walletsFlow.value = listOf(w1)
        savingsBalanceFlow.value = 5000L
        walletBalanceFlow.value = 25000L
        incomeTotalFlow.value = 2000L
        expenseTotalFlow.value = 500L
        sentTotalFlow.value = 1000L
        
        // Let flow combiners settle
        val state = viewModel.uiState.first { !it.isLoading && it.primaryBalance == 25000L }

        assertEquals("w1", state.primaryWallet?.id)
        assertEquals(25000L, state.primaryBalance)
        assertEquals(5000L, state.savingsBalance)
        assertEquals(2000L, state.todayIncome)
        assertEquals(500L, state.todayExpense)
        assertEquals(1000L, state.todaySent)
    }
}
