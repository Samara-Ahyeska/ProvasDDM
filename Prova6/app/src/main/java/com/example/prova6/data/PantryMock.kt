package com.example.prova6.data

import com.example.prova6.model.PantryItem
import com.example.prova6.model.StorageCategory

object PantryMock {

    fun initialStorages(): List<StorageCategory> = listOf(
        StorageCategory(id = "geladeira", name = "Geladeira"),
        StorageCategory(id = "armario_seco", name = "Armário seco"),
        StorageCategory(id = "balcao", name = "Balcão"),
        StorageCategory(id = "lavanderia", name = "Lavanderia")
    )

    fun initialItems(): List<PantryItem> = listOf(
        PantryItem(
            id = "leite",
            name = "Leite integral",
            aisleName = "Frios e laticínios",
            storageId = "geladeira",
            storageName = "Geladeira",
            unitSymbol = "un",
            standardPurchaseQuantity = 4,
            currentQuantity = 0, // 0% -> Esgotado
            estimatedUnitPrice = 5.29
        ),
        PantryItem(
            id = "arroz",
            name = "Arroz 5 kg",
            aisleName = "Mercearia (seca e líquida)",
            storageId = "armario_seco",
            storageName = "Armário seco",
            unitSymbol = "pct",
            standardPurchaseQuantity = 4,
            currentQuantity = 1, // 25% -> Baixo
            estimatedUnitPrice = 29.90
        ),
        PantryItem(
            id = "cafe",
            name = "Café torrado",
            aisleName = "Mercearia (seca e líquida)",
            storageId = "armario_seco",
            storageName = "Armário seco",
            unitSymbol = "pct",
            standardPurchaseQuantity = 2,
            currentQuantity = 1, // 50% -> Médio
            estimatedUnitPrice = 18.50
        ),
        PantryItem(
            id = "frutas",
            name = "Bananas",
            aisleName = "Hortifrúti",
            storageId = "balcao",
            storageName = "Balcão",
            unitSymbol = "un",
            standardPurchaseQuantity = 5,
            currentQuantity = 4, // 80% -> Cheio
            estimatedUnitPrice = 6.40
        ),
        PantryItem(
            id = "detergente",
            name = "Detergente líquido",
            aisleName = "Limpeza",
            storageId = "lavanderia",
            storageName = "Lavanderia",
            unitSymbol = "un",
            standardPurchaseQuantity = 4,
            currentQuantity = 1, // 25% -> Baixo
            estimatedUnitPrice = 2.89
        )
    )
}