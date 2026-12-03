package com.example.prova6.repository

import android.content.Context
import android.util.Log
import com.example.prova6.data.PantryMock
import com.example.prova6.model.PantryItem
import com.example.prova6.model.StorageCategory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class PantryRepository(
    private val context: Context? = null,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val prefs = context?.applicationContext?.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private fun currentUid(): String? = auth.currentUser?.uid

    private fun userDoc() = currentUid()?.let { uid ->
        firestore.collection("users").document(uid)
    }

    private fun storagesKey(uid: String?): String = "storages_${uid ?: "guest"}"
    private fun itemsKey(uid: String?): String = "items_${uid ?: "guest"}"

    fun getStorages(): List<StorageCategory> {
        val uid = currentUid()
        return readCachedStorages(uid)?.ifEmpty { null } ?: PantryMock.initialStorages()
    }

    fun getItems(): List<PantryItem> {
        val uid = currentUid()
        return readCachedItems(uid)?.ifEmpty { null } ?: PantryMock.initialItems()
    }

    suspend fun loadStorages(): List<StorageCategory> {
        val uid = currentUid()
        val cached = readCachedStorages(uid)?.ifEmpty { null }
        val doc = userDoc() ?: return cached ?: PantryMock.initialStorages()

        return try {
            val snapshot = doc.collection("pantry_storages").get().await()
            if (snapshot.isEmpty) {
                val base = cached ?: PantryMock.initialStorages()
                writeCachedStorages(uid, base)
                saveStorages(base)
                base
            } else {
                val remote = snapshot.documents.mapNotNull { d ->
                    val id = d.getString("id")?.trim().orEmpty().ifEmpty { d.id }
                    val name = d.getString("name")?.trim().orEmpty()
                    if (name.isNotEmpty()) StorageCategory(id = id, name = name) else null
                }
                val merged = mergeStorages(remote, cached.orEmpty()).ifEmpty {
                    PantryMock.initialStorages()
                }
                writeCachedStorages(uid, merged)
                merged
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao carregar locais no Firestore (uid=$uid)", e)
            cached ?: PantryMock.initialStorages()
        }
    }

    suspend fun saveStorages(storages: List<StorageCategory>) {
        val uid = currentUid()
        writeCachedStorages(uid, storages)
        val col = userDoc()?.collection("pantry_storages")
        if (col == null) {
            Log.w(TAG, "Sem usuário autenticado no FirebaseAuth; locais salvos apenas no cache local.")
            return
        }
        try {
            storages.forEach { storage ->
                col.document(storage.id).set(
                    mapOf(
                        "id" to storage.id,
                        "name" to storage.name
                    )
                ).await()
            }
            Log.d(TAG, "Locais salvos no Firestore (${storages.size}) para uid=$uid")
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao salvar locais no Firestore (uid=$uid)", e)
        }
    }

    suspend fun loadItems(): List<PantryItem> {
        val uid = currentUid()
        val cached = readCachedItems(uid)?.ifEmpty { null }
        val doc = userDoc() ?: return cached ?: PantryMock.initialItems()

        return try {
            val snapshot = doc.collection("pantry_items").get().await()
            if (snapshot.isEmpty) {
                val base = cached ?: PantryMock.initialItems()
                writeCachedItems(uid, base)
                saveItems(base)
                base
            } else {
                val remote = snapshot.documents.mapNotNull { d ->
                    val name = d.getString("name")?.trim().orEmpty()
                    if (name.isEmpty()) return@mapNotNull null
                    val storageName = d.getString("storageName")?.trim().orEmpty()
                    PantryItem(
                        id = d.getString("id")?.trim().orEmpty().ifEmpty { d.id },
                        name = name,
                        aisleName = d.getString("aisleName")?.trim().orEmpty().ifEmpty { storageName },
                        storageId = d.getString("storageId")?.trim().orEmpty(),
                        storageName = storageName,
                        unitSymbol = d.getString("unitSymbol")?.trim().orEmpty().ifEmpty { "un" },
                        standardPurchaseQuantity = (d.getLong("standardPurchaseQuantity") ?: 1L).toInt().coerceAtLeast(1),
                        currentQuantity = (d.getLong("currentQuantity") ?: 0L).toInt().coerceAtLeast(0),
                        estimatedUnitPrice = d.getDouble("estimatedUnitPrice") ?: 0.0
                    )
                }
                val merged = mergeItems(remote, cached.orEmpty()).ifEmpty {
                    PantryMock.initialItems()
                }
                writeCachedItems(uid, merged)
                merged
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao carregar itens no Firestore (uid=$uid)", e)
            cached ?: PantryMock.initialItems()
        }
    }

    suspend fun saveItems(items: List<PantryItem>) {
        val uid = currentUid()
        writeCachedItems(uid, items)
        val col = userDoc()?.collection("pantry_items")
        if (col == null) {
            Log.w(TAG, "Sem usuário autenticado no FirebaseAuth; itens salvos apenas no cache local.")
            return
        }
        try {
            items.forEach { item ->
                col.document(item.id).set(
                    mapOf(
                        "id" to item.id,
                        "name" to item.name,
                        "aisleName" to item.aisleName,
                        "storageId" to item.storageId,
                        "storageName" to item.storageName,
                        "unitSymbol" to item.unitSymbol,
                        "standardPurchaseQuantity" to item.safeStandard,
                        "currentQuantity" to item.safeCurrentQuantity,
                        "estimatedUnitPrice" to item.estimatedUnitPrice
                    )
                ).await()
            }
            Log.d(TAG, "Itens salvos no Firestore (${items.size}) para uid=$uid")
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao salvar itens no Firestore (uid=$uid)", e)
        }
    }

    private fun readCachedStorages(uid: String?): List<StorageCategory>? {
        val raw = prefs?.getString(storagesKey(uid), null) ?: return null
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val name = obj.optString("name").trim()
                    if (id.isNotEmpty() && name.isNotEmpty()) {
                        add(StorageCategory(id = id, name = name))
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao ler cache de locais", e)
            null
        }
    }

    private fun writeCachedStorages(uid: String?, storages: List<StorageCategory>) {
        val arr = JSONArray()
        storages.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("name", s.name)
                }
            )
        }
        prefs?.edit()?.putString(storagesKey(uid), arr.toString())?.apply()
    }

    private fun readCachedItems(uid: String?): List<PantryItem>? {
        val raw = prefs?.getString(itemsKey(uid), null) ?: return null
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val name = obj.optString("name").trim()
                    val storageId = obj.optString("storageId").trim()
                    val storageName = obj.optString("storageName").trim()
                    val aisleName = obj.optString("aisleName").trim()
                    if (id.isNotEmpty() && name.isNotEmpty()) {
                        add(
                            PantryItem(
                                id = id,
                                name = name,
                                aisleName = aisleName.ifEmpty { storageName },
                                storageId = storageId,
                                storageName = storageName,
                                unitSymbol = obj.optString("unitSymbol", "un").ifBlank { "un" },
                                standardPurchaseQuantity = obj.optInt("standardPurchaseQuantity", 1).coerceAtLeast(1),
                                currentQuantity = obj.optInt("currentQuantity", 0).coerceAtLeast(0),
                                estimatedUnitPrice = dOptDouble(obj)
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao ler cache de itens", e)
            null
        }
    }

    private fun dOptDouble(obj: JSONObject): Double = obj.optDouble("estimatedUnitPrice", 0.0)

    private fun writeCachedItems(uid: String?, items: List<PantryItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("aisleName", item.aisleName)
                    put("storageId", item.storageId)
                    put("storageName", item.storageName)
                    put("unitSymbol", item.unitSymbol)
                    put("standardPurchaseQuantity", item.safeStandard)
                    put("currentQuantity", item.safeCurrentQuantity)
                    put("estimatedUnitPrice", item.estimatedUnitPrice)
                }
            )
        }
        prefs?.edit()?.putString(itemsKey(uid), arr.toString())?.apply()
    }

    private fun mergeStorages(
        remote: List<StorageCategory>,
        local: List<StorageCategory>
    ): List<StorageCategory> {
        val map = linkedMapOf<String, StorageCategory>()
        remote.forEach { map[it.id] = it }
        local.forEach { if (!map.containsKey(it.id)) map[it.id] = it }
        return map.values.toList()
    }

    private fun mergeItems(
        remote: List<PantryItem>,
        local: List<PantryItem>
    ): List<PantryItem> {
        val map = linkedMapOf<String, PantryItem>()
        remote.forEach { map[it.id] = it }
        local.forEach { if (!map.containsKey(it.id)) map[it.id] = it }
        return map.values.toList()
    }

    private companion object {
        const val TAG = "PantryRepo"
        const val PREFS_NAME = "listfy_pantry_cache"
    }
}