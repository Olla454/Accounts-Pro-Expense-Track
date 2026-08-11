package com.example.ui.screens.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.MyApplication
import com.example.domain.DisplayCurrencyManager
import com.example.presentation.statistics.CategoryBreakdownItem
import com.example.presentation.statistics.StatisticsPeriod
import com.example.presentation.statistics.StatisticsUiState
import com.example.presentation.statistics.StatisticsViewModel
import com.example.presentation.statistics.StatisticsViewModelFactory
import com.example.presentation.statistics.TrendPoint
import com.example.ui.components.AmountStyle
import com.example.ui.components.FintechCard
import com.example.ui.components.MoneyAmount
import com.example.ui.theme.FintechTheme

@Composable
fun StatisticsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as MyApplication).container
    val viewModel: StatisticsViewModel = viewModel(
        factory = StatisticsViewModelFactory(
            appContainer.transactionRepository,
            appContainer.financialRepository,
            appContainer.categoryRepository
        )
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    StatisticsContent(
        uiState = uiState,
        onPeriodSelected = { viewModel.setPeriod(it) },
        onRetryClick = { viewModel.retry() },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsContent(
    uiState: StatisticsUiState,
    onPeriodSelected: (StatisticsPeriod) -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currencySymbol = DisplayCurrencyManager.getCurrencySymbol(uiState.displayCurrency)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Analytics",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Total Assets: ",
                                style = MaterialTheme.typography.bodySmall,
                                color = FintechTheme.colors.textSecondary
                            )
                            MoneyAmount(
                                amount = uiState.totalAssets,
                                style = AmountStyle.NEUTRAL,
                                textStyle = MaterialTheme.typography.bodySmall,
                                currencySymbol = currencySymbol
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Scaffold
        }

        if (uiState.error != null) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(FintechTheme.spacing.lg)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(FintechTheme.spacing.md))
                    Text(
                        text = uiState.error ?: "Unknown error",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(FintechTheme.spacing.md))
                    Button(onClick = onRetryClick) {
                        Text("Retry")
                    }
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = FintechTheme.spacing.xl)
        ) {
            // Segmented Period Selector
            item {
                PeriodSelector(
                    selectedPeriod = uiState.period,
                    onPeriodSelected = onPeriodSelected,
                    modifier = Modifier.padding(horizontal = FintechTheme.spacing.md, vertical = FintechTheme.spacing.xs)
                )
            }

            // Summary Card
            item {
                SummarySection(uiState = uiState, currencySymbol = currencySymbol)
            }

            // Trend Chart
            item {
                TrendChartSection(trendPoints = uiState.trendPoints, period = uiState.period)
            }

            // Expense Breakdown
            item {
                CategoryBreakdownSection(
                    title = "Expense Breakdown",
                    breakdown = uiState.expenseCategoryBreakdown,
                    currencySymbol = currencySymbol,
                    emptyText = "No expenses recorded in this period"
                )
            }

            // Income Breakdown
            item {
                CategoryBreakdownSection(
                    title = "Income Breakdown",
                    breakdown = uiState.incomeCategoryBreakdown,
                    currencySymbol = currencySymbol,
                    emptyText = "No incomes recorded in this period"
                )
            }
        }
    }
}

@Composable
fun PeriodSelector(
    selectedPeriod: StatisticsPeriod,
    onPeriodSelected: (StatisticsPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(FintechTheme.colors.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StatisticsPeriod.entries.forEach { period ->
            val isSelected = period == selectedPeriod
            val label = when (period) {
                StatisticsPeriod.TODAY -> "Today"
                StatisticsPeriod.THIS_WEEK -> "Week"
                StatisticsPeriod.THIS_MONTH -> "Month"
                StatisticsPeriod.THIS_YEAR -> "Year"
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .clickable { onPeriodSelected(period) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else FintechTheme.colors.textSecondary
                )
            }
        }
    }
}

@Composable
fun SummarySection(
    uiState: StatisticsUiState,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    FintechCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = FintechTheme.spacing.md, vertical = FintechTheme.spacing.xs)
    ) {
        Column(
            modifier = Modifier.padding(FintechTheme.spacing.md)
        ) {
            Text(
                text = "Net Movement",
                style = MaterialTheme.typography.bodySmall,
                color = FintechTheme.colors.textSecondary
            )
            Spacer(modifier = Modifier.height(FintechTheme.spacing.xxs))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                val style = when {
                    uiState.netMovement > 0 -> AmountStyle.POSITIVE
                    uiState.netMovement < 0 -> AmountStyle.NEGATIVE
                    else -> AmountStyle.NEUTRAL
                }
                MoneyAmount(
                    amount = uiState.netMovement,
                    style = style,
                    textStyle = MaterialTheme.typography.headlineMedium,
                    currencySymbol = currencySymbol
                )
            }

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))
            HorizontalDivider(color = MaterialTheme.colorScheme.background.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // Summary Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total Income",
                        style = MaterialTheme.typography.bodySmall,
                        color = FintechTheme.colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(FintechTheme.spacing.xxs))
                    MoneyAmount(
                        amount = uiState.totalIncome,
                        style = AmountStyle.POSITIVE,
                        textStyle = MaterialTheme.typography.titleMedium,
                        currencySymbol = currencySymbol
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total Expense",
                        style = MaterialTheme.typography.bodySmall,
                        color = FintechTheme.colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(FintechTheme.spacing.xxs))
                    MoneyAmount(
                        amount = uiState.totalExpense,
                        style = AmountStyle.NEGATIVE,
                        textStyle = MaterialTheme.typography.titleMedium,
                        currencySymbol = currencySymbol
                    )
                }
            }

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total Sent",
                        style = MaterialTheme.typography.bodySmall,
                        color = FintechTheme.colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(FintechTheme.spacing.xxs))
                    MoneyAmount(
                        amount = uiState.totalSent,
                        style = AmountStyle.NEUTRAL,
                        textStyle = MaterialTheme.typography.titleMedium,
                        currencySymbol = currencySymbol
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Balance Added",
                        style = MaterialTheme.typography.bodySmall,
                        color = FintechTheme.colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(FintechTheme.spacing.xxs))
                    MoneyAmount(
                        amount = uiState.balanceAdded,
                        style = AmountStyle.SAVINGS,
                        textStyle = MaterialTheme.typography.titleMedium,
                        currencySymbol = currencySymbol
                    )
                }
            }
        }
    }
}

@Composable
fun TrendChartSection(
    trendPoints: List<TrendPoint>,
    period: StatisticsPeriod,
    modifier: Modifier = Modifier
) {
    Text(
        text = "Trend Analytics",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = FintechTheme.colors.textPrimary,
        modifier = Modifier.padding(horizontal = FintechTheme.spacing.md, vertical = FintechTheme.spacing.xs)
    )

    FintechCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = FintechTheme.spacing.md, vertical = FintechTheme.spacing.xs)
    ) {
        Column(
            modifier = Modifier.padding(FintechTheme.spacing.md)
        ) {
            // Chart Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = FintechTheme.colors.positive, label = "Income")
                Spacer(modifier = Modifier.width(FintechTheme.spacing.sm))
                LegendItem(color = FintechTheme.colors.negative, label = "Expense")
                Spacer(modifier = Modifier.width(FintechTheme.spacing.sm))
                LegendItem(color = FintechTheme.colors.textMuted, label = "Sent")
            }

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // Chart Canvas
            val scrollState = rememberScrollState()
            val isScrollable = period == StatisticsPeriod.THIS_MONTH
            val chartWidthModifier = if (isScrollable) {
                Modifier.width((trendPoints.size * 28).dp)
            } else {
                Modifier.fillMaxWidth()
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (isScrollable) Modifier.horizontalScroll(scrollState) else Modifier)
                ) {
                    val posColor = FintechTheme.colors.positive
                    val negColor = FintechTheme.colors.negative
                    val sentColor = FintechTheme.colors.textMuted
                    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

                    Canvas(
                        modifier = chartWidthModifier
                            .fillMaxHeight()
                            .padding(bottom = 24.dp) // Space for X-axis labels
                    ) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height

                        // Find max value for scaling
                        val maxValue = trendPoints.maxOfOrNull { 
                            maxOf(it.income, it.expense, it.sent) 
                        } ?: 0L
                        val maxScale = if (maxValue > 0) maxValue.toFloat() else 1f

                        // Draw Grid lines (Y-axis)
                        val gridLines = 4
                        for (i in 0 until gridLines) {
                            val y = (canvasHeight / (gridLines - 1)) * i
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(canvasWidth, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Draw Columns
                        val itemCount = trendPoints.size
                        val slotWidth = canvasWidth / itemCount
                        val barWidth = (slotWidth * 0.2f).coerceIn(2.dp.toPx(), 8.dp.toPx())
                        val groupGap = 2.dp.toPx()

                        trendPoints.forEachIndexed { index, point ->
                            val centerX = slotWidth * index + slotWidth / 2f
                            
                            // Income Bar
                            if (point.income > 0L) {
                                val incomeHeight = (point.income.toFloat() / maxScale) * canvasHeight
                                val x = centerX - barWidth * 1.5f - groupGap
                                val y = canvasHeight - incomeHeight
                                drawRoundRect(
                                    color = posColor,
                                    topLeft = Offset(x, y),
                                    size = Size(barWidth, incomeHeight),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }

                            // Expense Bar
                            if (point.expense > 0L) {
                                val expenseHeight = (point.expense.toFloat() / maxScale) * canvasHeight
                                val x = centerX - barWidth * 0.5f
                                val y = canvasHeight - expenseHeight
                                drawRoundRect(
                                    color = negColor,
                                    topLeft = Offset(x, y),
                                    size = Size(barWidth, expenseHeight),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }

                            // Sent Bar
                            if (point.sent > 0L) {
                                val sentHeight = (point.sent.toFloat() / maxScale) * canvasHeight
                                val x = centerX + barWidth * 0.5f + groupGap
                                val y = canvasHeight - sentHeight
                                drawRoundRect(
                                    color = sentColor,
                                    topLeft = Offset(x, y),
                                    size = Size(barWidth, sentHeight),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }
                        }
                    }

                    // Render X Axis Labels directly using Compose elements overlay
                    Row(
                        modifier = chartWidthModifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart)
                            .height(24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        trendPoints.forEachIndexed { index, point ->
                            val showLabel = when (period) {
                                StatisticsPeriod.THIS_MONTH -> index % 5 == 0 || index == trendPoints.lastIndex
                                else -> true
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                if (showLabel) {
                                    Text(
                                        text = point.label,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                        color = FintechTheme.colors.textSecondary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = FintechTheme.colors.textSecondary
        )
    }
}

@Composable
fun CategoryBreakdownSection(
    title: String,
    breakdown: List<CategoryBreakdownItem>,
    currencySymbol: String,
    emptyText: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = FintechTheme.colors.textPrimary,
        modifier = Modifier.padding(horizontal = FintechTheme.spacing.md, vertical = FintechTheme.spacing.xs)
    )

    FintechCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = FintechTheme.spacing.md, vertical = FintechTheme.spacing.xs)
    ) {
        if (breakdown.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(FintechTheme.spacing.lg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FintechTheme.colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier.padding(FintechTheme.spacing.md)
            ) {
                breakdown.forEachIndexed { index, item ->
                    CategoryBreakdownRow(item = item, currencySymbol = currencySymbol)
                    if (index < breakdown.lastIndex) {
                        Spacer(modifier = Modifier.height(FintechTheme.spacing.md))
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryBreakdownRow(
    item: CategoryBreakdownItem,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                val parsedColor = try {
                    Color(android.graphics.Color.parseColor(item.color))
                } catch (e: Exception) {
                    MaterialTheme.colorScheme.primary
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(parsedColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (item.name.isNotEmpty()) item.name.take(1).uppercase() else "U",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = parsedColor
                    )
                }

                Spacer(modifier = Modifier.width(FintechTheme.spacing.sm))

                Column {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = String.format("%.1f%%", item.percentage),
                        style = MaterialTheme.typography.bodySmall,
                        color = FintechTheme.colors.textSecondary
                    )
                }
            }

            MoneyAmount(
                amount = item.totalAmount,
                style = AmountStyle.NEUTRAL,
                textStyle = MaterialTheme.typography.bodyLarge,
                currencySymbol = currencySymbol
            )
        }

        Spacer(modifier = Modifier.height(FintechTheme.spacing.xs))

        val parsedColor = try {
            Color(android.graphics.Color.parseColor(item.color))
        } catch (e: Exception) {
            MaterialTheme.colorScheme.primary
        }

        LinearProgressIndicator(
            progress = { item.percentage / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = parsedColor,
            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
        )
    }
}
