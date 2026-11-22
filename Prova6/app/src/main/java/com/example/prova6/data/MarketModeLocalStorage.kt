@file:Suppress("SpellCheckingInspection")

package com.example.prova6.data

import android.content.Context
import com.example.prova6.model.MarketSessionItem
import java.util.Locale

class MarketModeLocalStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadItems(): MutableMap<String, MarketSessionItem> {
        val raw = prefs.getString(KEY_ITEMS, null).orEmpty()
        if (raw.isBlank()) return linkedMapOf()

        val result = linkedMapOf<String, MarketSessionItem>()
        raw.split("||").forEach { entry: String ->
            val parts = entry.split("|")
            if (parts.size >= 6) {
                val id = parts[0]
                val name = parts[1]
                val qty = parts[2].toIntOrNull()?.coerceAtLeast(1) ?: 1
                val price = parts[3].toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                val prev = parts[4].toDoubleOrNull()
                val checked = parts[5].toBooleanStrictOrNull() ?: false
                result[id] = MarketSessionItem(
                    id = id,
                    name = name,
                    quantity = qty,
                    unitPrice = price,
                    previousPrice = prev,
                    isChecked = checked
                )
            }
        }
        return result
    }

    fun saveItems(itemsById: Map<String, MarketSessionItem>) {
        val serialized = itemsById.entries.joinToString("||") { (id: String, item: MarketSessionItem) ->
            val cleanName = item.name.replace("|", " ").replace(";", " ")
            val prevStr = item.previousPrice?.toString() ?: ""
            "$id|$cleanName|${item.quantity}|${item.unitPrice}|$prevStr|${item.isChecked}"
        }
        prefs.edit().putString(KEY_ITEMS, serialized).apply()
    }

    fun loadSelectedAisleId(): String? {
        return prefs.getString(KEY_SELECTED_AISLE, null)?.takeIf { it.isNotBlank() }
    }

    fun saveSelectedAisleId(aisleId: String) {
        prefs.edit().putString(KEY_SELECTED_AISLE, aisleId).apply()
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_ITEMS)
            .remove(KEY_SELECTED_AISLE)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "listfy_market_session_prefs"
        private const val KEY_ITEMS = "saved_market_entries"
        private const val KEY_SELECTED_AISLE = "saved_selected_aisle_id"

        fun shortAisleLabel(rawTitle: String): String {
            val clean = rawTitle.substringBefore(" · ").substringBefore(" - ").trim()
            val ptBr = Locale.forLanguageTag("pt-BR")
            return when {
                clean.contains("HORTIFR", ignoreCase = true) -> "Hortifrúti"
                clean.contains("PADARIA", ignoreCase = true) -> "Padaria"
                clean.contains("FRIOS", ignoreCase = true) -> "Frios"
                clean.contains("MERCEARIA", ignoreCase = true) -> "Mercearia"
                clean.contains("BEBIDAS", ignoreCase = true) -> "Bebidas"
                clean.contains("HIGIENE", ignoreCase = true) -> "Higiene"
                clean.isBlank() -> "Corredor"
                else -> clean.lowercase(ptBr).replaceFirstChar { it.titlecase(ptBr) }
            }
        }

        fun defaultPreviousPrice(name: String, currentPrice: Double): Double? {
            return when {
                name.contains("tomate", ignoreCase = true) -> 6.90
                name.contains("banana", ignoreCase = true) -> 6.20
                name.contains("leite", ignoreCase = true) -> 5.00
                name.contains("arroz", ignoreCase = true) -> 27.90
                currentPrice > 0.0 -> currentPrice * 0.94
                else -> null
            }
        }
    }
}