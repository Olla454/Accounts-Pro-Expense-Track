package com.example.presentation.statistics

enum class StatisticsPeriod {
    TODAY,
    THIS_WEEK,
    THIS_MONTH,
    THIS_YEAR
}

data class CategoryBreakdownItem(
    val categoryId: String?,
    val name: String,
    val totalAmount: Long,
    val percentage: Float, // 0.0f to 100.0f
    val icon: String,
    val color: String
)

data class TrendPoint(
    val label: String,
    val income: Long,
    val expense: Long,
    val sent: Long,
    val balanceAdded: Long = 0L
)

data class StatisticsUiState(
    val isLoading: Boolean = false,
    val period: StatisticsPeriod = StatisticsPeriod.THIS_MONTH,
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val totalSent: Long = 0L,
    val totalLost: Long = 0L,
    val balanceAdded: Long = 0L,
    val netMovement: Long = 0L,
    val totalBalance: Long = 0L,
    val totalSpent: Long = 0L,
    val remainingBalance: Long = 0L,
    val totalAssets: Long = 0L,
    val expenseCategoryBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val incomeCategoryBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val trendPoints: List<TrendPoint> = emptyList(),
    val displayCurrency: String = "BDT",
    val exchangeRate: Double = 1.0,
    val error: String? = null
)
