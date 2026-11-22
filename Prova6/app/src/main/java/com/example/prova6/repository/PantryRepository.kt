package com.example.prova6.repository

import com.example.prova6.data.PantryMock
import com.example.prova6.model.PantryItem
import com.example.prova6.model.StorageCategory

class PantryRepository {
    fun getStorages(): List<StorageCategory> = PantryMock.initialStorages()

    fun getItems(): List<PantryItem> = PantryMock.initialItems()
}