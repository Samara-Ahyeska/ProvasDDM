package com.example.prova6.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class StockStatus(val label: String) {
    OUT_OF_STOCK("Esgotado"),
    LOW("Baixo"),
    MEDIUM("Médio"),
    FULL("Cheio");

    companion object {
        fun fromPercentage(percentage: Int): StockStatus = when {
            percentage <= 0 -> OUT_OF_STOCK
            percentage <= 25 -> LOW
            percentage <= 60 -> MEDIUM
            else -> FULL
        }
    }
}

data class RestockProduct(
    val id: String,
    val name: String,
    val aisleName: String,
    val location: String,
    val unitSymbol: String,
    val standardPurchaseQuantity: Int,
    val currentQuantity: Int,
    val estimatedUnitPrice: Double
) {
    val safeStandard: Int
        get() = standardPurchaseQuantity.coerceAtLeast(1)

    val clampedQuantity: Int
        get() = currentQuantity.coerceIn(0, safeStandard)

    val percentage: Int
        get() = ((clampedQuantity.toDouble() / safeStandard.toDouble()) * 100.0)
            .toInt()
            .coerceIn(0, 100)

    val status: StockStatus
        get() = StockStatus.fromPercentage(percentage)

    val needsRestock: Boolean
        get() = percentage <= 25

    fun formattedQuantity(): String = "$clampedQuantity / $safeStandard $unitSymbol"
}

data class NextPurchaseSchedule(
    val scheduledDateMillis: Long?,
    val shoppingListItemsCount: Int,
    val automaticItemsCount: Int,
    val manualItemsCount: Int,
    val estimatedTotalSpend: Double
) {
    fun formattedScheduledDate(): String? {
        val millis = scheduledDateMillis ?: return null
        val locale = Locale.forLanguageTag("pt-BR")
        val date: LocalDate = Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", locale))
    }

    fun formattedSpend(): String {
        val locale = Locale.forLanguageTag("pt-BR")
        return "R$ " + String.format(locale, "%.2f", estimatedTotalSpend)
    }
}

data class OverviewUiState(
    val nickname: String,
    val shoppingListCount: Int,
    val automaticItemsCount: Int,
    val manualItemsCount: Int,
    val criticalLowCount: Int,
    val outOfStockCount: Int,
    val nextPurchase: NextPurchaseSchedule,
    val restockProducts: List<RestockProduct>
) {
    fun timeGreeting(now: LocalTime = LocalTime.now()): String {
        val (emoji, greeting) = when (now.hour) {
            in 5..11 -> "🌤️" to "Bom dia"
            in 12..17 -> "☀️" to "Boa tarde"
            else -> "🌘" to "Boa noite"
        }
        val cleanNickname = nickname.trim()
        return if (cleanNickname.isNotEmpty()) {
            "$emoji $greeting, $cleanNickname"
        } else {
            "$emoji $greeting"
        }
    }
}