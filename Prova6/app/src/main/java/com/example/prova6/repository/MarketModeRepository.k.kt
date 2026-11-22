@file:Suppress("SpellCheckingInspection")

package com.example.prova6.repository

import com.example.prova6.data.MarketModeLocalStorage
import com.example.prova6.model.MarketAisleSession
import com.example.prova6.model.MarketSessionItem
import com.example.prova6.model.MarketSessionSummary
import com.example.prova6.model.ShoppingSection

class MarketModeRepository(
    private val localStorage: MarketModeLocalStorage
) {

    fun loadInitialMap(sections: List<ShoppingSection>): MutableMap<String, MarketSessionItem> {
        val saved = localStorage.loadItems()
        var addedNew = false

        sections.forEach { section: ShoppingSection ->
            section.items.forEach { item ->
                if (!saved.containsKey(item.id)) {
                    val qty = Regex("\\d+").find(item.quantityLabel)?.value?.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    val price = item.estimatedPrice.coerceAtLeast(0.0)
                    saved[item.id] = MarketSessionItem(
                        id = item.id,
                        name = item.name,
                        quantity = qty,
                        unitPrice = price,
                        previousPrice = MarketModeLocalStorage.defaultPreviousPrice(item.name, price),
                        isChecked = item.isChecked
                    )
                    addedNew = true
                }
            }
        }

        if (addedNew) {
            localStorage.saveItems(saved)
        }
        return saved
    }

    fun buildSummary(
        sections: List<ShoppingSection>,
        persistedMap: Map<String, MarketSessionItem>,
        preferredAisleId: String?
    ): MarketSessionSummary {
        val aisles: List<MarketAisleSession> = sections.map { section: ShoppingSection ->
            val mappedItems: List<MarketSessionItem> = section.items.map { item ->
                val defaultQty = Regex("\\d+").find(item.quantityLabel)?.value?.toIntOrNull()?.coerceAtLeast(1) ?: 1
                val defaultPrice = item.estimatedPrice.coerceAtLeast(0.0)
                val fallback = MarketSessionItem(
                    id = item.id,
                    name = item.name,
                    quantity = defaultQty,
                    unitPrice = defaultPrice,
                    previousPrice = MarketModeLocalStorage.defaultPreviousPrice(item.name, defaultPrice),
                    isChecked = item.isChecked
                )
                persistedMap[item.id] ?: fallback
            }
            MarketAisleSession(
                id = section.id,
                shortLabel = MarketModeLocalStorage.shortAisleLabel(section.title),
                items = mappedItems
            )
        }

        val activeAisleId = aisles.firstOrNull { it.id == preferredAisleId }?.id
            ?: aisles.firstOrNull()?.id.orEmpty()

        val allItems = aisles.flatMap { it.items }
        val checkedTotal = allItems.count { it.isChecked }
        val cartTotal = allItems.filter { it.isChecked }.sumOf { it.quantity * it.unitPrice }

        return MarketSessionSummary(
            aisleSessions = aisles,
            selectedAisleId = activeAisleId,
            cartTotalAmount = cartTotal,
            checkedCountTotal = checkedTotal,
            totalItemsCount = allItems.size
        )
    }

    fun persistSession(itemsById: Map<String, MarketSessionItem>, selectedAisleId: String) {
        localStorage.saveItems(itemsById)
        localStorage.saveSelectedAisleId(selectedAisleId)
    }

    fun finishSessionAndGetCheckedIds(itemsById: Map<String, MarketSessionItem>): List<String> {
        val checkedIds = itemsById.values
            .filter { item: MarketSessionItem -> item.isChecked }
            .map { item: MarketSessionItem -> item.id }
        localStorage.clearSession()
        return checkedIds
    }
}