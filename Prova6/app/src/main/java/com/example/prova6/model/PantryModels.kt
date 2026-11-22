package com.example.prova6.model

import java.util.Locale

enum class PantryStockStatus(val label: String) {
    OUT_OF_STOCK("Esgotado"),
    LOW("Baixo"),
    MEDIUM("Médio"),
    FULL("Cheio");

    companion object {
        fun fromPercentage(percentage: Int): PantryStockStatus = when {
            percentage <= 0 -> OUT_OF_STOCK
            percentage <= 25 -> LOW
            percentage < 80 -> MEDIUM
            else -> FULL
        }
    }
}

data class StorageCategory(
    val id: String,
    val name: String
)

data class PantryItem(
    val id: String,
    val name: String,
    val aisleName: String,
    val storageId: String,
    val storageName: String,
    val unitSymbol: String,
    val standardPurchaseQuantity: Int,
    val currentQuantity: Int,
    val estimatedUnitPrice: Double
) {
    val safeStandard: Int
        get() = standardPurchaseQuantity.coerceAtLeast(1)

    val safeCurrentQuantity: Int
        get() = currentQuantity.coerceAtLeast(0)

    val percentage: Int
        get() = ((safeCurrentQuantity.toDouble() / safeStandard.toDouble()) * 100.0)
            .toInt()
            .coerceAtLeast(0)

    val status: PantryStockStatus
        get() = PantryStockStatus.fromPercentage(percentage)

    val needsRestock: Boolean
        get() = status == PantryStockStatus.LOW || status == PantryStockStatus.OUT_OF_STOCK

    fun formattedQuantity(): String = "$safeCurrentQuantity / $safeStandard $unitSymbol"

    fun formattedPrice(): String {
        val locale = Locale.forLanguageTag("pt-BR")
        return "R$ " + String.format(locale, "%.2f", estimatedUnitPrice)
    }
}