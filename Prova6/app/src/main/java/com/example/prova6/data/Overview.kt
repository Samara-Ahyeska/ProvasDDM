package com.example.prova6.data

import com.example.prova6.model.NextPurchaseSchedule
import com.example.prova6.model.OverviewUiState
import com.example.prova6.model.RestockProduct
import com.example.prova6.model.StockStatus

object OverviewMock {

    fun initialProducts(): List<RestockProduct> = listOf(
        RestockProduct(
            id = "leite",
            name = "Leite integral",
            aisleName = "Frios e laticínios",
            location = "Geladeira",
            unitSymbol = "un",
            standardPurchaseQuantity = 6,
            currentQuantity = 0,
            estimatedUnitPrice = 5.29
        ),
        RestockProduct(
            id = "papel_higienico",
            name = "Papel higiênico",
            aisleName = "Higiene e perfumaria",
            location = "Banheiro",
            unitSymbol = "pct",
            standardPurchaseQuantity = 4,
            currentQuantity = 0,
            estimatedUnitPrice = 24.90
        ),
        RestockProduct(
            id = "arroz",
            name = "Arroz 5 kg",
            aisleName = "Mercearia (seca e líquida)",
            location = "Armário Seco",
            unitSymbol = "pct",
            standardPurchaseQuantity = 4,
            currentQuantity = 1,
            estimatedUnitPrice = 29.90
        ),
        RestockProduct(
            id = "detergente",
            name = "Detergente",
            aisleName = "Limpeza",
            location = "Lavanderia",
            unitSymbol = "un",
            standardPurchaseQuantity = 4,
            currentQuantity = 1,
            estimatedUnitPrice = 2.89
        ),
        RestockProduct(
            id = "cafe",
            name = "Café torrado",
            aisleName = "Mercearia (seca e líquida)",
            location = "Armário Seco",
            unitSymbol = "pct",
            standardPurchaseQuantity = 2,
            currentQuantity = 2,
            estimatedUnitPrice = 18.50
        )
    )

    fun initialState(): OverviewUiState {
        val products = initialProducts()
        val criticalLow = products.count { it.status == StockStatus.LOW }
        val outOfStock = products.count { it.status == StockStatus.OUT_OF_STOCK }
        val shoppingCount = 17
        val autoCount = 13
        val manualCount = 4
        val estimatedSpend = 386.40

        return OverviewUiState(
            nickname = "Samara",
            shoppingListCount = shoppingCount,
            automaticItemsCount = autoCount,
            manualItemsCount = manualCount,
            criticalLowCount = criticalLow,
            outOfStockCount = outOfStock,
            nextPurchase = NextPurchaseSchedule(
                scheduledDateMillis = null,
                shoppingListItemsCount = shoppingCount,
                automaticItemsCount = autoCount,
                manualItemsCount = manualCount,
                estimatedTotalSpend = estimatedSpend
            ),
            restockProducts = products
        )
    }
}