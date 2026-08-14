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

private data class FiveTotals(
    val income: Long,
    val expense: Long,
    val sent: Long,
    val lost: Long,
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
            DisplayCurrencyManager.currentCurrency
        ) { totalAssets, categories, currentCurrency ->
            Triple(totalAssets, categories, currentCurrency)
        }

        val totalsFlow = combine(
            financialRepository.observeIncomeTotal(start, end + 1),
            financialRepository.observeExpenseTotal(start, end + 1),
            financialRepository.observeSentTotal(start, end + 1),
            financialRepository.observeLostTotal(start, end + 1),
            financialRepository.observeBalanceAdditionTotal(start, end + 1)
        ) { income, expense, sent, lost, addition ->
            FiveTotals(income, expense, sent, lost, addition)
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
            val currentCurrency = global.third
            val displayCurrency = currentCurrency.code
            val rate = currentCurrency.rateToBdt
            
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
                totalLost = (totals.lost.toDouble() * rate).toLong(),
                balanceAdded = (totals.addition.toDouble() * rate).toLong(),
                netMovement = (((totals.addition - totals.expense - totals.sent - totals.lost).toDouble()) * rate).toLong(),
                totalBalance = (((totals.addition + totals.income).toDouble()) * rate).toLong(),
                totalSpent = (totals.expense.toDouble() * rate).toLong(),
                remainingBalance = (totalAssets.toDouble() * rate).toLong(),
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
            it.type == TransactionType.SENT_MONEY ||
            it.type == TransactionType.BALANCE_ADDITION
        }

        return when (period) {
            StatisticsPeriod.TODAY -> {
                // Today: 24 hourly buckets
                List(24) { hour ->
                    val label = when (hour) {
                        0 -> "12 AM"
                        4 -> "4 AM"
                        8 -> "8 AM"
                        12 -> "12 PM"
                        16 -> "4 PM"
                        20 -> "8 PM"
                        else -> "" // empty label for unsampled
                    }
                    var inc = 0L
                    var exp = 0L
                    var snt = 0L
                    var add = 0L
                    
                    filteredTxs.forEach { tx ->
                        val zdt = Instant.ofEpochMilli(tx.timestamp).atZone(zoneId)
                        if (zdt.hour == hour) {
                            when (tx.type) {
                                TransactionType.INCOME -> inc += tx.amount
                                TransactionType.EXPENSE -> exp += tx.amount
                                TransactionType.SENT_MONEY -> snt += tx.amount
                                TransactionType.BALANCE_ADDITION -> add += tx.amount
                                else -> {}
                            }
                        }
                    }
                    TrendPoint(
                        label = label,
                        income = (inc.toDouble() * rate).toLong(),
                        expense = (exp.toDouble() * rate).toLong(),
                        sent = (snt.toDouble() * rate).toLong(),
                        balanceAdded = (add.toDouble() * rate).toLong()
                    )
                }
            }
            StatisticsPeriod.THIS_WEEK -> {
                // Mon to Sun (1 to 7)
                val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                List(7) { index ->
                    val dayOfWeekVal = index + 1
                    var inc = 0L
                    var exp = 0L
                    var snt = 0L
                    var add = 0L
                    
                    filteredTxs.forEach { tx ->
                        val zdt = Instant.ofEpochMilli(tx.timestamp).atZone(zoneId)
                        if (zdt.dayOfWeek.value == dayOfWeekVal) {
                            when (tx.type) {
                                TransactionType.INCOME -> inc += tx.amount
                                TransactionType.EXPENSE -> exp += tx.amount
                                TransactionType.SENT_MONEY -> snt += tx.amount
                                TransactionType.BALANCE_ADDITION -> add += tx.amount
                                else -> {}
                            }
                        }
                    }
                    TrendPoint(
                        label = labels[index],
                        income = (inc.toDouble() * rate).toLong(),
                        expense = (exp.toDouble() * rate).toLong(),
                        sent = (snt.toDouble() * rate).toLong(),
                        balanceAdded = (add.toDouble() * rate).toLong()
                    )
                }
            }
            StatisticsPeriod.THIS_MONTH -> {
                // Group by day of the month.
                val nowZdt = Instant.ofEpochMilli(start).atZone(zoneId)
                val maxDay = nowZdt.toLocalDate().lengthOfMonth()
                
                List(maxDay) { index ->
                    val dayVal = index + 1
                    var inc = 0L
                    var exp = 0L
                    var snt = 0L
                    var add = 0L
                    
                    filteredTxs.forEach { tx ->
                        val zdt = Instant.ofEpochMilli(tx.timestamp).atZone(zoneId)
                        if (zdt.dayOfMonth == dayVal) {
                            when (tx.type) {
                                TransactionType.INCOME -> inc += tx.amount
                                TransactionType.EXPENSE -> exp += tx.amount
                                TransactionType.SENT_MONEY -> snt += tx.amount
                                TransactionType.BALANCE_ADDITION -> add += tx.amount
                                else -> {}
                            }
                        }
                    }
                    TrendPoint(
                        label = dayVal.toString(),
                        income = (inc.toDouble() * rate).toLong(),
                        expense = (exp.toDouble() * rate).toLong(),
                        sent = (snt.toDouble() * rate).toLong(),
                        balanceAdded = (add.toDouble() * rate).toLong()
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
                    var add = 0L
                    
                    filteredTxs.forEach { tx ->
                        val zdt = Instant.ofEpochMilli(tx.timestamp).atZone(zoneId)
                        if (zdt.monthValue == monthVal) {
                            when (tx.type) {
                                TransactionType.INCOME -> inc += tx.amount
                                TransactionType.EXPENSE -> exp += tx.amount
                                TransactionType.SENT_MONEY -> snt += tx.amount
                                TransactionType.BALANCE_ADDITION -> add += tx.amount
                                else -> {}
                            }
                        }
                    }
                    TrendPoint(
                        label = labels[index],
                        income = (inc.toDouble() * rate).toLong(),
                        expense = (exp.toDouble() * rate).toLong(),
                        sent = (snt.toDouble() * rate).toLong(),
                        balanceAdded = (add.toDouble() * rate).toLong()
                    )
                }
            }
        }
    }
}
