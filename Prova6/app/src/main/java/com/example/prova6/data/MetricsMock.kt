@file:Suppress("SpellCheckingInspection")

package com.example.prova6.data

import com.example.prova6.model.PriceHistoryPoint
import com.example.prova6.model.ProductMonthlyDurationMetric
import com.example.prova6.model.ProductPriceMetric
import com.example.prova6.model.RestockCycleEvent
import com.example.prova6.model.ShoppingListItem
import com.example.prova6.model.ShoppingSection

object MetricsMock {

    fun initialPriceMetrics(): List<ProductPriceMetric> = listOf(
        ProductPriceMetric(
            id = "pm_cafe",
            productName = "Café torrado",
            history = listOf(
                PriceHistoryPoint("Ago", 16.50),
                PriceHistoryPoint("Set", 17.20),
                PriceHistoryPoint("Out", 18.00),
                PriceHistoryPoint("Nov", 22.50)
            )
        ),
        ProductPriceMetric(
            id = "pm_arroz",
            productName = "Arroz 5 kg",
            history = listOf(
                PriceHistoryPoint("Ago", 24.90),
                PriceHistoryPoint("Set", 26.50),
                PriceHistoryPoint("Out", 27.80),
                PriceHistoryPoint("Nov", 29.90)
            )
        ),
        ProductPriceMetric(
            id = "pm_tomate",
            productName = "Tomate",
            history = listOf(
                PriceHistoryPoint("Ago", 6.20),
                PriceHistoryPoint("Set", 6.80),
                PriceHistoryPoint("Out", 6.90),
                PriceHistoryPoint("Nov", 7.49)
            )
        ),
        ProductPriceMetric(
            id = "pm_pao",
            productName = "Pão de forma",
            history = listOf(
                PriceHistoryPoint("Ago", 7.80),
                PriceHistoryPoint("Set", 8.00),
                PriceHistoryPoint("Out", 8.20),
                PriceHistoryPoint("Nov", 8.50)
            )
        ),
        ProductPriceMetric(
            id = "pm_banana",
            productName = "Banana",
            history = listOf(
                PriceHistoryPoint("Ago", 5.20),
                PriceHistoryPoint("Set", 5.50),
                PriceHistoryPoint("Out", 6.10),
                PriceHistoryPoint("Nov", 5.90)
            )
        )
    )

    fun buildDurationMetricsFromSections(sections: List<ShoppingSection>): List<ProductMonthlyDurationMetric> {
        val defaultCyclesByName = mapOf(
            "tomate" to listOf(
                RestockCycleEvent(5, "Nov"),
                RestockCycleEvent(12, "Nov"),
                RestockCycleEvent(19, "Nov")
            ),
            "banana" to listOf(
                RestockCycleEvent(4, "Nov"),
                RestockCycleEvent(11, "Nov"),
                RestockCycleEvent(18, "Nov")
            ),
            "pão de forma" to listOf(
                RestockCycleEvent(3, "Nov"),
                RestockCycleEvent(10, "Nov"),
                RestockCycleEvent(17, "Nov")
            ),
            "arroz 5 kg" to listOf(
                RestockCycleEvent(1, "Nov"),
                RestockCycleEvent(20, "Nov")
            ),
            "macarrão" to listOf(
                RestockCycleEvent(2, "Nov"),
                RestockCycleEvent(16, "Nov")
            )
        )

        val allItems: List<ShoppingListItem> = sections.flatMap { it.items }
        return allItems.mapIndexed { index, item ->
            val key = item.name.trim().lowercase()
            val events = defaultCyclesByName[key] ?: run {
                val baseDay = ((index * 5) + 4).coerceIn(1, 25)
                listOf(
                    RestockCycleEvent(baseDay, "Nov"),
                    RestockCycleEvent((baseDay + 10).coerceAtMost(28), "Nov")
                )
            }
            ProductMonthlyDurationMetric(
                id = item.id,
                productName = item.name,
                sourceOrigin = item.originLabel,
                depletionAndRestockDays = events
            )
        }
    }
}