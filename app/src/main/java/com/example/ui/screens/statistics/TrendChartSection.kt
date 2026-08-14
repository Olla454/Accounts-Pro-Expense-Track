package com.example.ui.screens.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.example.domain.DisplayCurrencyManager
import com.example.presentation.statistics.StatisticsPeriod
import com.example.presentation.statistics.TrendPoint
import com.example.ui.components.FintechCard
import com.example.ui.theme.FintechTheme
import kotlin.math.roundToInt

@Composable
fun TrendChartSection(
    trendPoints: List<TrendPoint>,
    period: StatisticsPeriod,
    displayCurrency: String,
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
            val sentColor = FintechTheme.colors.sent
            val addedColor = FintechTheme.colors.added
            val posColor = FintechTheme.colors.positive
            val negColor = FintechTheme.colors.negative

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = posColor, label = "Income")
                Spacer(modifier = Modifier.width(FintechTheme.spacing.xs))
                LegendItem(color = negColor, label = "Spent")
                Spacer(modifier = Modifier.width(FintechTheme.spacing.xs))
                LegendItem(color = sentColor, label = "Sent")
                Spacer(modifier = Modifier.width(FintechTheme.spacing.xs))
                LegendItem(color = addedColor, label = "Added")
            }

            Spacer(modifier = Modifier.height(FintechTheme.spacing.md))

            // Chart Canvas
            val scrollState = rememberScrollState()
            val isScrollable = period == StatisticsPeriod.THIS_MONTH
            val chartWidthModifier = if (isScrollable) {
                Modifier.width((trendPoints.size * 32).dp)
            } else {
                Modifier.fillMaxWidth()
            }

            val maxValue = trendPoints.maxOfOrNull {
                maxOf(it.income, it.expense, it.sent, it.balanceAdded)
            } ?: 0L

            val axisScale = remember(maxValue) { calculateYAxisScale(maxValue) }
            val maxScale = if (axisScale.max > 0) axisScale.max.toFloat() else 1f
            val currencySymbol = DisplayCurrencyManager.getCurrencySymbol(displayCurrency)

            var selectedPointIndex by remember { mutableStateOf<Int?>(null) }
            var tapOffset by remember { mutableStateOf(Offset.Zero) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                // Y-axis labels
                Column(
                    modifier = Modifier
                        .width(48.dp)
                        .padding(bottom = 28.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    axisScale.ticks.reversed().forEach { tickValue ->
                        Text(
                            text = formatAxisValue(tickValue),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(if (isScrollable) Modifier.horizontalScroll(scrollState) else Modifier)
                ) {
                    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    val highlightColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)

                    Canvas(
                        modifier = chartWidthModifier
                            .fillMaxHeight()
                            .padding(bottom = 28.dp) // Space for X-axis labels
                            .pointerInput(trendPoints) {
                                detectTapGestures(
                                    onTap = { offset ->
                                        val canvasWidth = size.width
                                        val itemCount = trendPoints.size
                                        val slotWidth = canvasWidth.toFloat() / itemCount
                                        val index = (offset.x / slotWidth).toInt().coerceIn(0, itemCount - 1)
                                        
                                        val pt = trendPoints[index]
                                        if (pt.income > 0 || pt.expense > 0 || pt.sent > 0 || pt.balanceAdded > 0) {
                                            if (selectedPointIndex == index) {
                                                selectedPointIndex = null // toggle off
                                            } else {
                                                selectedPointIndex = index
                                                tapOffset = offset
                                            }
                                        } else {
                                            selectedPointIndex = null
                                        }
                                    }
                                )
                            }
                    ) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height

                        // Draw Grid lines (Y-axis)
                        val numTicks = axisScale.ticks.size
                        for (i in 0 until numTicks) {
                            val y = canvasHeight - (canvasHeight / (numTicks - 1)) * i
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
                        val barWidth = (slotWidth * 0.18f).coerceIn(2.dp.toPx(), 8.dp.toPx())
                        val groupGap = 1.dp.toPx()

                        trendPoints.forEachIndexed { index, point ->
                            val centerX = slotWidth * index + slotWidth / 2f
                            val isSelected = selectedPointIndex == index
                            val alpha = if (selectedPointIndex == null || isSelected) 1f else 0.3f

                            // Income Bar
                            if (point.income > 0L) {
                                val incomeHeight = (point.income.toFloat() / maxScale) * canvasHeight
                                val x = centerX - barWidth * 2f - groupGap * 1.5f
                                val y = canvasHeight - incomeHeight
                                drawRoundRect(
                                    color = posColor.copy(alpha = alpha),
                                    topLeft = Offset(x, y),
                                    size = Size(barWidth, incomeHeight),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }

                            // Expense Bar
                            if (point.expense > 0L) {
                                val expenseHeight = (point.expense.toFloat() / maxScale) * canvasHeight
                                val x = centerX - barWidth * 1f - groupGap * 0.5f
                                val y = canvasHeight - expenseHeight
                                drawRoundRect(
                                    color = negColor.copy(alpha = alpha),
                                    topLeft = Offset(x, y),
                                    size = Size(barWidth, expenseHeight),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }

                            // Sent Bar
                            if (point.sent > 0L) {
                                val sentHeight = (point.sent.toFloat() / maxScale) * canvasHeight
                                val x = centerX + groupGap * 0.5f
                                val y = canvasHeight - sentHeight
                                drawRoundRect(
                                    color = sentColor.copy(alpha = alpha),
                                    topLeft = Offset(x, y),
                                    size = Size(barWidth, sentHeight),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }

                            // Balance Added Bar
                            if (point.balanceAdded > 0L) {
                                val addedHeight = (point.balanceAdded.toFloat() / maxScale) * canvasHeight
                                val x = centerX + barWidth * 1f + groupGap * 1.5f
                                val y = canvasHeight - addedHeight
                                drawRoundRect(
                                    color = addedColor.copy(alpha = alpha),
                                    topLeft = Offset(x, y),
                                    size = Size(barWidth, addedHeight),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }
                            
                            // Highlight background if selected
                            if (isSelected) {
                                drawRect(
                                    color = highlightColor,
                                    topLeft = Offset(slotWidth * index, 0f),
                                    size = Size(slotWidth, canvasHeight)
                                )
                            }
                        }
                    }

                    // Render X Axis Labels
                    Row(
                        modifier = chartWidthModifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart)
                            .height(28.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        trendPoints.forEachIndexed { index, point ->
                            val showLabel = when (period) {
                                StatisticsPeriod.TODAY -> point.label.isNotEmpty()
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
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    
                    // Render Tooltip
                    selectedPointIndex?.let { index ->
                        val point = trendPoints[index]
                        ChartTooltip(
                            point = point,
                            currencySymbol = currencySymbol,
                            posColor = posColor,
                            negColor = negColor,
                            sentColor = sentColor,
                            addedColor = addedColor,
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChartTooltip(
    point: TrendPoint,
    currencySymbol: String,
    posColor: Color,
    negColor: Color,
    sentColor: Color,
    addedColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .padding(8.dp)
            .widthIn(min = 120.dp, max = 200.dp),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = point.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            if (point.income > 0) {
                TooltipRow("Income", point.income, currencySymbol, posColor, "+")
            }
            if (point.expense > 0) {
                TooltipRow("Spent", point.expense, currencySymbol, negColor, "-")
            }
            if (point.sent > 0) {
                TooltipRow("Sent", point.sent, currencySymbol, sentColor, "-")
            }
            if (point.balanceAdded > 0) {
                TooltipRow("Added", point.balanceAdded, currencySymbol, addedColor, "+")
            }
        }
    }
}

@Composable
fun TooltipRow(
    label: String,
    amount: Long,
    currencySymbol: String,
    color: Color,
    sign: String
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        val absAmount = Math.abs(amount)
        val majorPart = absAmount / 100
        val minorPart = absAmount % 100
        val formattedMajor = com.example.domain.MoneyFormatter.formatThousands(majorPart.toString())
        val minorString = minorPart.toString().padStart(2, '0')
        val formattedNumber = "$formattedMajor.$minorString"
        Text(
            text = "$sign$currencySymbol$formattedNumber",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

private fun formatAxisValue(value: Long): String {
    if (value == 0L) return "0"
    val doubleVal = value / 100.0
    return if (doubleVal >= 1000) {
        String.format("%.1fk", doubleVal / 1000)
    } else {
        String.format("%.0f", doubleVal)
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
