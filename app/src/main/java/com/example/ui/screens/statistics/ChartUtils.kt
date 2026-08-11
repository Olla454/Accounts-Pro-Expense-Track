package com.example.ui.screens.statistics

import kotlin.math.ceil
import kotlin.math.log10
import kotlin.math.pow

data class ChartAxisScale(
    val min: Long,
    val max: Long,
    val tickInterval: Long,
    val ticks: List<Long>
)

fun calculateYAxisScale(maxValue: Long, maxTicks: Int = 5): ChartAxisScale {
    if (maxValue <= 0) {
        return ChartAxisScale(0, 500, 100, listOf(0, 100, 200, 300, 400, 500))
    }

    val exactInterval = maxValue.toDouble() / maxTicks
    val magnitude = 10.0.pow(kotlin.math.floor(log10(exactInterval))).toLong()
    val residual = exactInterval / magnitude

    val tickInterval = when {
        residual > 5 -> 10 * magnitude
        residual > 2 -> 5 * magnitude
        residual > 1 -> 2 * magnitude
        else -> magnitude
    }

    val calculatedMax = ceil(maxValue.toDouble() / tickInterval).toLong() * tickInterval

    val ticks = mutableListOf<Long>()
    var currentTick = 0L
    while (currentTick <= calculatedMax) {
        ticks.add(currentTick)
        currentTick += tickInterval
    }

    return ChartAxisScale(0, calculatedMax, tickInterval, ticks)
}
