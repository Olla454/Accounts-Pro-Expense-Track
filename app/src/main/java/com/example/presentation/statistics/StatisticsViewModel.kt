package com.example.presentation.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.DateTimeUtils
import com.example.domain.DisplayCurrencyManager
import com.example.domain.model.Category
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.domain.repository.CategoryExpense
import com.example.domain.repository.CategoryRepository
import com.example.domain.repository.FinancialRepository
import com.example.domain.repository.TransactionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

private data class FourTotals(
    val income: Long,
    val expense: Long,
    val sent: Long,
    val addition: Long
)

private data class ThreeDetails(
    val expenseByCat: List<CategoryExpense>,
    val incomeByCat: List<CategoryExpense>,
    val transactions: List<Transaction>
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatisticsViewModel(
    private val transactionRepository: TransactionRepository,
    private val financialRepository: FinancialRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _period = MutableStateFlow(StatisticsPeriod.THIS_MONTH)
    val period: StateFlow<StatisticsPeriod> = _period.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)

    fun setPeriod(period: StatisticsPeriod) {
        _period.value = period
    }

    fun retry() {
        _error.value = null
    }

    val uiState: StateFlow<StatisticsUiState> = combine(
        _period,
        _error
    ) { period, errorMsg ->
        period to errorMsg
    }.flatMapLatest { (period, errorMsg) ->
        val now = DateTimeUtils.now()
        val start: Long
        val end: Long
        when (period) {
            StatisticsPeriod.TODAY -> {
                start = DateTimeUtils.startOfDay(now).toEpochMilli()
                end = DateTimeUtils.endOfDay(now).toEpochMilli()
            }
            StatisticsPeriod.THIS_WEEK -> {
                start = DateTimeUtils.startOfWeek(now).toEpochMilli()
                end = DateTimeUtils.endOfWeek(now).toEpochMilli()
            }
            StatisticsPeriod.THIS_MONTH -> {
                start = DateTimeUtils.startOfMonth(now).toEpochMilli()
                end = DateTimeUtils.endOfMonth(now).toEpochMilli()
            }
            StatisticsPeriod.THIS_YEAR -> {
                start = DateTimeUtils.startOfYear(now).toEpochMilli()
                end = DateTimeUtils.endOfYear(now).toEpochMilli()
            }
        }

        val globalFlow = combine(
            financialRepository.observeTotalAssets(),
            categoryRepository.observeAllCategories(),
            DisplayCurrencyManager.displayCurrency
        ) { totalAssets, categories, displayCurrency ->
            Triple(totalAssets, categories, displayCurrency)
        }

        val totalsFlow = combine(
            financialRepository.observeIncomeTotal(start, end + 1),
            financialRepository.observeExpenseTotal(start, end + 1),
            financialRepository.observeSentTotal(start, end + 1),
            financialRepository.observeBalanceAdditionTotal(start, end + 1)
        ) { income, expense, sent, addition ->
            FourTotals(income, expense, sent, addition)
        }

        val detailsFlow = combine(
            financialRepository.observeExpenseByCategory(start, end + 1),
            financialRepository.observeIncomeByCategory(start, end + 1),
            transactionRepository.observeTransactionsByDateRange(start, end + 1)
        ) { expenseByCat, incomeByCat, transactions ->
            ThreeDetails(expenseByCat, incomeByCat, transactions)
        }

        combine(
            globalFlow,
            totalsFlow,
            detailsFlow
        ) { global, totals, details ->
            val totalAssets = global.first
            val categories = global.second
            val displayCurrency = global.third

            val rate = DisplayCurrencyManager.getExchangeRate(displayCurrency)
            
            // Map categories for easier lookup
            val categoryMap = categories.associateBy { it.id }

            // Map and calculate Expense Category Breakdown
            val expenseBreakdown = details.expenseByCat.map { item ->
                val category = categoryMap[item.categoryId]
                val name = category?.name ?: "Uncategorized"
                val icon = category?.iconName ?: ""
                val color = category?.colorHex ?: "#7F8C8D"
                val percentage = if (totals.expense > 0L) {
                    (item.totalAmount.toFloat() / totals.expense.toFloat()) * 100f
                } else {
                    0f
                }
                CategoryBreakdownItem(
                    categoryId = item.categoryId ?: "",
                    name = name,
                    totalAmount = (item.totalAmount.toDouble() * rate).toLong(),
                    percentage = percentage,
                    icon = icon,
                    color = color
                )
            }.sortedByDescending { it.totalAmount }

            // Map and calculate Income Category Breakdown
            val incomeBreakdown = details.incomeByCat.map { item ->
                val category = categoryMap[item.categoryId]
                val name = category?.name ?: "Uncategorized"
                val icon = category?.iconName ?: ""
                val color = category?.colorHex ?: "#7F8C8D"
                val percentage = if (totals.income > 0L) {
                    (item.totalAmount.toFloat() / totals.income.toFloat()) * 100f
                } else {
                    0f
                }
                CategoryBreakdownItem(
                    categoryId = item.categoryId ?: "",
                    name = name,
                    totalAmount = (item.totalAmount.toDouble() * rate).toLong(),
                    percentage = percentage,
                    icon = icon,
                    color = color
                )
            }.sortedByDescending { it.totalAmount }

            // Calculate Trend points
            val trendPoints = calculateTrendPoints(period, start, end, details.transactions, rate)

            StatisticsUiState(
                isLoading = false,
                period = period,
                totalIncome = (totals.income.toDouble() * rate).toLong(),
                totalExpense = (totals.expense.toDouble() * rate).toLong(),
                totalSent = (totals.sent.toDouble() * rate).toLong(),
                balanceAdded = (totals.addition.toDouble() * rate).toLong(),
                netMovement = (((totals.income - totals.expense - totals.sent).toDouble()) * rate).toLong(),
                totalAssets = (totalAssets.toDouble() * rate).toLong(),
                expenseCategoryBreakdown = expenseBreakdown,
                incomeCategoryBreakdown = incomeBreakdown,
                trendPoints = trendPoints,
                displayCurrency = displayCurrency,
                exchangeRate = rate,
                error = errorMsg
            )
        }
    }.catch { e ->
        _error.value = e.message ?: "An unknown error occurred"
        emit(StatisticsUiState(isLoading = false, error = e.message ?: "An unknown error occurred"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatisticsUiState(isLoading = true)
    )

    private fun calculateTrendPoints(
        period: StatisticsPeriod,
        start: Long,
        end: Long,
        transactions: List<Transaction>,
        rate: Double
    ): List<TrendPoint> {
        val zoneId = ZoneId.systemDefault()
        
        // Filter out transfers and savings transfers as per requirements
        val filteredTxs = transactions.filter {
            it.type == TransactionType.EXPENSE ||
            it.type == TransactionType.INCOME ||
            it.type == TransactionType.SENT_MONEY
        }

        return when (period) {
            StatisticsPeriod.TODAY -> {
                // Today: 6 intervals of 4 hours
                val blocks = List(6) { index ->
                    val blockStartHour = index * 4
                    val blockEndHour = blockStartHour + 3
                    val label = when (index) {
                        0 -> "12-4 AM"
                        1 -> "4-8 AM"
                        2 -> "8-12 PM"
                        3 -> "12-4 PM"
                        4 -> "4-8 PM"
                        5 -> "8-12 AM"
                        else -> ""
                    }
                    var inc = 0L
                    var exp = 0L
                    var snt = 0L
                    
                    filteredTxs.forEach { tx ->
                        val zdt = Instant.ofEpochMilli(tx.timestamp).atZone(zoneId)
                        if (zdt.hour in blockStartHour..blockEndHour) {
                            when (tx.type) {
                                TransactionType.INCOME -> inc += tx.amount
                                TransactionType.EXPENSE -> exp += tx.amount
                                TransactionType.SENT_MONEY -> snt += tx.amount
                                else -> {}
                            }
                        }
                    }
                    TrendPoint(
                        label = label,
                        income = (inc.toDouble() * rate).toLong(),
                        expense = (exp.toDouble() * rate).toLong(),
                        sent = (snt.toDouble() * rate).toLong()
                    )
                }
                blocks
            }
            StatisticsPeriod.THIS_WEEK -> {
                // Mon to Sun (1 to 7)
                val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                List(7) { index ->
                    val dayOfWeekVal = index + 1
                    var inc = 0L
                    var exp = 0L
                    var snt = 0L
                    
                    filteredTxs.forEach { tx ->
                        val zdt = Instant.ofEpochMilli(tx.timestamp).atZone(zoneId)
                        if (zdt.dayOfWeek.value == dayOfWeekVal) {
                            when (tx.type) {
                                TransactionType.INCOME -> inc += tx.amount
                                TransactionType.EXPENSE -> exp += tx.amount
                                TransactionType.SENT_MONEY -> snt += tx.amount
                                else -> {}
                            }
                        }
                    }
                    TrendPoint(
                        label = labels[index],
                        income = (inc.toDouble() * rate).toLong(),
                        expense = (exp.toDouble() * rate).toLong(),
                        sent = (snt.toDouble() * rate).toLong()
                    )
                }
            }
            StatisticsPeriod.THIS_MONTH -> {
                // Group by day of the month.
                // Let's find max day in the current month to be exact
                val nowZdt = Instant.ofEpochMilli(start).atZone(zoneId)
                val maxDay = nowZdt.toLocalDate().lengthOfMonth()
                
                List(maxDay) { index ->
                    val dayVal = index + 1
                    var inc = 0L
                    var exp = 0L
                    var snt = 0L
                    
                    filteredTxs.forEach { tx ->
                        val zdt = Instant.ofEpochMilli(tx.timestamp).atZone(zoneId)
                        if (zdt.dayOfMonth == dayVal) {
                            when (tx.type) {
                                TransactionType.INCOME -> inc += tx.amount
                                TransactionType.EXPENSE -> exp += tx.amount
                                TransactionType.SENT_MONEY -> snt += tx.amount
                                else -> {}
                            }
                        }
                    }
                    TrendPoint(
                        label = dayVal.toString(),
                        income = (inc.toDouble() * rate).toLong(),
                        expense = (exp.toDouble() * rate).toLong(),
                        sent = (snt.toDouble() * rate).toLong()
                    )
                }
            }
            StatisticsPeriod.THIS_YEAR -> {
                val labels = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                List(12) { index ->
                    val monthVal = index + 1
                    var inc = 0L
                    var exp = 0L
                    var snt = 0L
                    
                    filteredTxs.forEach { tx ->
                        val zdt = Instant.ofEpochMilli(tx.timestamp).atZone(zoneId)
                        if (zdt.monthValue == monthVal) {
                            when (tx.type) {
                                TransactionType.INCOME -> inc += tx.amount
                                TransactionType.EXPENSE -> exp += tx.amount
                                TransactionType.SENT_MONEY -> snt += tx.amount
                                else -> {}
                            }
                        }
                    }
                    TrendPoint(
                        label = labels[index],
                        income = (inc.toDouble() * rate).toLong(),
                        expense = (exp.toDouble() * rate).toLong(),
                        sent = (snt.toDouble() * rate).toLong()
                    )
                }
            }
        }
    }
}
