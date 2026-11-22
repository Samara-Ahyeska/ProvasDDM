@file:Suppress("SpellCheckingInspection")

package com.example.prova6.model

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

data class PriceHistoryPoint(
    val periodLabel: String,
    val unitPrice: Double
)

data class ProductPriceMetric(
    val id: String,
    val productName: String,
    val history: List<PriceHistoryPoint>
) {
    val previousPrice: Double
        get() = history.dropLast(1).lastOrNull()?.unitPrice ?: (history.firstOrNull()?.unitPrice ?: 0.0)

    val latestPrice: Double
        get() = history.lastOrNull()?.unitPrice ?: 0.0

    val priceDelta: Double
        get() = latestPrice - previousPrice

    val percentageIncreaseFromLast: Double
        get() = if (previousPrice > 0.0) {
            ((latestPrice - previousPrice) / previousPrice) * 100.0
        } else {
            0.0
        }

    fun formattedLatestPrice(): String = formatCurrencyBr(latestPrice)

    fun formattedPreviousPrice(): String = formatCurrencyBr(previousPrice)

    fun formattedDelta(): String {
        val sign = if (priceDelta >= 0.0) "+" else "-"
        return "$sign${formatCurrencyBr(abs(priceDelta))}"
    }

    fun formattedPercentChange(): String {
        val rounded = (percentageIncreaseFromLast * 10.0).roundToInt() / 10.0
        val sign = if (rounded > 0.0) "+" else ""
        val locale = Locale.forLanguageTag("pt-BR")
        return "$sign${String.format(locale, "%.1f", rounded)}%"
    }
}

data class RestockCycleEvent(
    val dayOfMonth: Int,
    val monthLabel: String
)

data class ProductMonthlyDurationMetric(
    val id: String,
    val productName: String,
    val sourceOrigin: String,
    val depletionAndRestockDays: List<RestockCycleEvent>
) {
    val averageDurationDays: Int
        get() = calculateAverageMonthlyDurationDays(depletionAndRestockDays)

    fun formattedDurationSummary(): String {
        val days = averageDurationDays
        val suffix = if (days == 1) "dia" else "dias"
        return "Dura ~$days $suffix no mês"
    }

    fun formattedCycleDates(): String {
        if (depletionAndRestockDays.isEmpty()) return "Sem registro de reposição"
        return depletionAndRestockDays.joinToString(" · ") { "dia ${it.dayOfMonth}" }
    }
}

fun calculateAverageMonthlyDurationDays(events: List<RestockCycleEvent>): Int {
    if (events.isEmpty()) return 30
    if (events.size == 1) {
        return events.first().dayOfMonth.coerceIn(1, 30)
    }

    val sortedDays = events.map { it.dayOfMonth.coerceIn(1, 30) }.sorted()
    val intervals = sortedDays.zipWithNext { earlier, later -> (later - earlier).coerceAtLeast(1) }
    val avgInterval = if (intervals.isNotEmpty()) {
        intervals.average()
    } else {
        30.0 / sortedDays.size.toDouble()
    }
    return avgInterval.roundToInt().coerceIn(1, 30)
}

private fun formatCurrencyBr(value: Double): String {
    val locale = Locale.forLanguageTag("pt-BR")
    return "R$ " + String.format(locale, "%.2f", value)
}