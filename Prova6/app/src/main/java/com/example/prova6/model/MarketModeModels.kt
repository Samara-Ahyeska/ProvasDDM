@file:Suppress("SpellCheckingInspection")

package com.example.prova6.model

data class MarketSessionItem(
    val id: String,
    val name: String,
    val quantity: Int,
    val unitPrice: Double,
    val previousPrice: Double?,
    val isChecked: Boolean
) {
    val subtotal: Double
        get() = if (isChecked) quantity * unitPrice else 0.0

    val variationPercent: Double?
        get() {
            val prev = previousPrice ?: return null
            if (prev <= 0.0001 || unitPrice <= 0.0) return null
            return ((unitPrice - prev) / prev) * 100.0
        }
}

data class MarketAisleSession(
    val id: String,
    val shortLabel: String,
    val items: List<MarketSessionItem>
) {
    val checkedCount: Int
        get() = items.count { it.isChecked }

    val totalCount: Int
        get() = items.size
}

data class MarketSessionSummary(
    val aisleSessions: List<MarketAisleSession>,
    val selectedAisleId: String,
    val cartTotalAmount: Double,
    val checkedCountTotal: Int,
    val totalItemsCount: Int
)