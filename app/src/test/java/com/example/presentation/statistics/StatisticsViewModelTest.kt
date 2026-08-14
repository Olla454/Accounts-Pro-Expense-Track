package com.example.presentation.statistics

import com.example.domain.DateTimeUtils
import com.example.domain.DisplayCurrencyManager
import com.example.domain.model.Category
import com.example.domain.model.CategoryType
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.domain.repository.CategoryExpense
import com.example.domain.repository.CategoryRepository
import com.example.domain.repository.FinancialRepository
import com.example.domain.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class StatisticsViewModelTest {

    private lateinit var viewModel: StatisticsViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val categoriesFlow = MutableStateFlow<List<Category>>(emptyList())
    private val totalAssetsFlow = MutableStateFlow(0L)
    private val incomeTotalFlow = MutableStateFlow(0L)
    private val expenseTotalFlow = MutableStateFlow(0L)
    private val sentTotalFlow = MutableStateFlow(0L)
    private val balanceAdditionTotalFlow = MutableStateFlow(0L)
    private val expenseByCategoryFlow = MutableStateFlow<List<CategoryExpense>>(emptyList())
    private val incomeByCategoryFlow = MutableStateFlow<List<CategoryExpense>>(emptyList())
    private val transactionsFlow = MutableStateFlow<List<Transaction>>(emptyList())

    private val categoryRepository = object : CategoryRepository {
        override fun observeCategories() = categoriesFlow
        override fun observeAllCategories() = categoriesFlow
        override fun observeCategory(categoryId: String) = flowOf(null)
        override suspend fun createCategory(category: Category) = Result.success(Unit)
        override suspend fun updateCategory(category: Category) = Result.success(Unit)
        override suspend fun deleteCategory(categoryId: String) = Result.success(Unit)
    }

    private val financialRepository = object : FinancialRepository {
        override fun observeWalletBalance(walletId: String) = flowOf(0L)
        override fun observeTotalAssets() = totalAssetsFlow
        override fun observeSavingsBalance() = flowOf(0L)
        override fun observeIncomeTotal(startTimestamp: Long, endTimestamp: Long) = incomeTotalFlow
        override fun observeExpenseTotal(startTimestamp: Long, endTimestamp: Long) = expenseTotalFlow
        override fun observeSentTotal(startTimestamp: Long, endTimestamp: Long) = sentTotalFlow
        override fun observeLostTotal(startTimestamp: Long, endTimestamp: Long) = flowOf(0L)
        override fun observeBalanceAdditionTotal(startTimestamp: Long, endTimestamp: Long) = balanceAdditionTotalFlow
        override fun observeExpenseByCategory(startTimestamp: Long, endTimestamp: Long) = expenseByCategoryFlow
        override fun observeIncomeByCategory(startTimestamp: Long, endTimestamp: Long) = incomeByCategoryFlow
    }

    private val transactionRepository = object : TransactionRepository {
        override fun observeRecentTransactions(limit: Int) = flowOf(emptyList<Transaction>())
        override fun observeAllTransactions() = flowOf(emptyList<Transaction>())
        override fun observeTransaction(transactionId: String) = flowOf(null)
        override fun observeTransactionsByDateRange(startTimestamp: Long, endTimestamp: Long) = transactionsFlow
        override fun observeTransactionsByWallet(walletId: String) = flowOf(emptyList<Transaction>())
        override suspend fun addTransaction(transaction: Transaction) = Result.success(Unit)
        override suspend fun updateTransaction(transaction: Transaction) = Result.success(Unit)
        override suspend fun deleteTransaction(transactionId: String) = Result.success(Unit)
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = StatisticsViewModel(transactionRepository, financialRepository, categoryRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        DisplayCurrencyManager.setDisplayCurrency("BDT")
    }

    @Test
    fun testDefaultPeriodIsThisMonth() = runTest(testDispatcher) {
        assertEquals(StatisticsPeriod.THIS_MONTH, viewModel.period.value)
    }

    @Test
    fun testPeriodSwapsToday() = runTest(testDispatcher) {
        viewModel.setPeriod(StatisticsPeriod.TODAY)
        assertEquals(StatisticsPeriod.TODAY, viewModel.period.value)
    }

    @Test
    fun testPeriodSwapsThisWeek() = runTest(testDispatcher) {
        viewModel.setPeriod(StatisticsPeriod.THIS_WEEK)
        assertEquals(StatisticsPeriod.THIS_WEEK, viewModel.period.value)
    }

    @Test
    fun testPeriodSwapsThisYear() = runTest(testDispatcher) {
        viewModel.setPeriod(StatisticsPeriod.THIS_YEAR)
        assertEquals(StatisticsPeriod.THIS_YEAR, viewModel.period.value)
    }

    @Test
    fun testNetMovementCalculation() = runTest(testDispatcher) {
        balanceAdditionTotalFlow.value = 30000L
        expenseTotalFlow.value = 20000L
        sentTotalFlow.value = 5000L
        
        val state = viewModel.uiState.first { !it.isLoading }
        // Net Movement = Addition (30000) - Expense (20000) - Sent (5000) = 5000
        assertEquals(5000L, state.netMovement)
    }

    @Test
    fun testIncomeAggregation() = runTest(testDispatcher) {
        incomeTotalFlow.value = 75000L
        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(75000L, state.totalIncome)
    }

    @Test
    fun testExpenseAggregation() = runTest(testDispatcher) {
        expenseTotalFlow.value = 32000L
        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(32000L, state.totalExpense)
    }

    @Test
    fun testSentMoneyExclusion() = runTest(testDispatcher) {
        sentTotalFlow.value = 15000L
        expenseTotalFlow.value = 20000L
        
        val state = viewModel.uiState.first { !it.isLoading }
        // Sent money is NOT counted as normal expense
        assertEquals(20000L, state.totalExpense)
        assertEquals(15000L, state.totalSent)
    }

    @Test
    fun testBalanceAdditionExclusion() = runTest(testDispatcher) {
        balanceAdditionTotalFlow.value = 10000L
        incomeTotalFlow.value = 50000L
        
        val state = viewModel.uiState.first { !it.isLoading }
        // Balance additions are NOT counted as earned income
        assertEquals(50000L, state.totalIncome)
        assertEquals(10000L, state.balanceAdded)
    }

    @Test
    fun testCategoryBreakdownSortingAndPercentages() = runTest(testDispatcher) {
        val cat1 = Category("c1", "Food", CategoryType.EXPENSE, "food", "#FF0000", true, true, 0L, 0L)
        val cat2 = Category("c2", "Transport", CategoryType.EXPENSE, "bus", "#00FF00", true, true, 0L, 0L)
        categoriesFlow.value = listOf(cat1, cat2)

        expenseTotalFlow.value = 10000L
        expenseByCategoryFlow.value = listOf(
            CategoryExpense("c2", 3000L),
            CategoryExpense("c1", 7000L)
        )

        val state = viewModel.uiState.first { !it.isLoading && it.expenseCategoryBreakdown.isNotEmpty() }
        
        assertEquals(2, state.expenseCategoryBreakdown.size)
        // First should be c1 (Food) because 7000 > 3000
        val firstItem = state.expenseCategoryBreakdown[0]
        assertEquals("c1", firstItem.categoryId)
        assertEquals("Food", firstItem.name)
        assertEquals(7000L, firstItem.totalAmount)
        assertEquals(70.0f, firstItem.percentage, 0.01f)

        // Second should be c2 (Transport)
        val secondItem = state.expenseCategoryBreakdown[1]
        assertEquals("c2", secondItem.categoryId)
        assertEquals("Transport", secondItem.name)
        assertEquals(3000L, secondItem.totalAmount)
        assertEquals(30.0f, secondItem.percentage, 0.01f)
    }

    @Test
    fun testEmptyPeriodState() = runTest(testDispatcher) {
        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(0L, state.totalIncome)
        assertEquals(0L, state.totalExpense)
        assertEquals(0L, state.totalSent)
        assertEquals(0L, state.balanceAdded)
        assertEquals(0L, state.netMovement)
        assertTrue(state.expenseCategoryBreakdown.isEmpty())
        assertTrue(state.incomeCategoryBreakdown.isEmpty())
    }

    @Test
    fun testDisplayCurrencyConversionsUSD() = runTest(testDispatcher) {
        DisplayCurrencyManager.setDisplayCurrency("USD") // Exchange rate = 1.0 / 120.0
        incomeTotalFlow.value = 100000L // BDT minor units (i.e. 1000 BDT)

        val state = viewModel.uiState.first { !it.isLoading && it.displayCurrency == "USD" }
        // 100000 / 120 = 833L
        assertEquals(833L, state.totalIncome)
    }

    @Test
    fun testDisplayCurrencyConversionsEUR() = runTest(testDispatcher) {
        DisplayCurrencyManager.setDisplayCurrency("EUR") // Exchange rate = 1.0 / 130.0
        incomeTotalFlow.value = 100000L

        val state = viewModel.uiState.first { !it.isLoading && it.displayCurrency == "EUR" }
        // 100000 / 130 = 769L
        assertEquals(769L, state.totalIncome)
    }

    @Test
    fun testTotalAssetsTracking() = runTest(testDispatcher) {
        totalAssetsFlow.value = 1200000L // 12,000 BDT
        val state = viewModel.uiState.first { !it.isLoading }
        assertEquals(1200000L, state.totalAssets)
    }

    @Test
    fun testUncategorizedCategoryBreakdown() = runTest(testDispatcher) {
        expenseTotalFlow.value = 5000L
        expenseByCategoryFlow.value = listOf(
            CategoryExpense(null, 5000L)
        )

        val state = viewModel.uiState.first { !it.isLoading && it.expenseCategoryBreakdown.isNotEmpty() }
        val breakdown = state.expenseCategoryBreakdown[0]
        assertEquals("Uncategorized", breakdown.name)
        assertEquals(5000L, breakdown.totalAmount)
        assertEquals(100.0f, breakdown.percentage, 0.01f)
    }

    @Test
    fun testTrendPointsAggregationToday() = runTest(testDispatcher) {
        viewModel.setPeriod(StatisticsPeriod.TODAY)
        val now = Instant.now().toEpochMilli() // Use current time instead of start of day for simplicity, as it's TODAY
        transactionsFlow.value = listOf(
            Transaction("t1", TransactionType.INCOME, 1000L, "w1", null, null, null, null, "Note 1", now, now, now),
            Transaction("t2", TransactionType.EXPENSE, 2000L, "w1", null, null, null, null, "Note 2", now + 3600000, now, now)
        )

        val state = viewModel.uiState.first { !it.isLoading && it.trendPoints.isNotEmpty() }
        assertEquals(24, state.trendPoints.size)
    }

    @Test
    fun testTrendPointsAggregationWeek() = runTest(testDispatcher) {
        viewModel.setPeriod(StatisticsPeriod.THIS_WEEK)
        val now = Instant.now().toEpochMilli()
        transactionsFlow.value = listOf(
            Transaction("t1", TransactionType.SENT_MONEY, 3000L, "w1", "w2", null, null, null, "", now, now, now)
        )
        val state = viewModel.uiState.first { !it.isLoading && it.trendPoints.isNotEmpty() }
        assertEquals(7, state.trendPoints.size)
    }
}
