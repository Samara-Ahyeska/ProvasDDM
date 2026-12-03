@file:JvmName("ListfyNavGraphKt")
@file:Suppress("SpellCheckingInspection")

package com.example.prova6.ui.navigation

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.prova6.auth.AuthRoute
import com.example.prova6.data.AislesMock
import com.example.prova6.data.PantryMock
import com.example.prova6.data.ShoppingListMock
import com.example.prova6.data.ThemePreferencesDataSource
import com.example.prova6.model.AisleGroup
import com.example.prova6.model.AisleProductTemplate
import com.example.prova6.model.MarketAisle
import com.example.prova6.model.MarketAisleCard
import com.example.prova6.model.NamedShoppingList
import com.example.prova6.model.PantryItem
import com.example.prova6.model.ShoppingListItem
import com.example.prova6.model.ShoppingListSummary
import com.example.prova6.model.ShoppingSection
import com.example.prova6.model.StorageCategory
import com.example.prova6.repository.AuthRepository
import com.example.prova6.repository.PantryRepository
import com.example.prova6.ui.screens.AislesRoute
import com.example.prova6.ui.screens.ManualItemBottomSheetContent
import com.example.prova6.ui.screens.MarketModeRoute
import com.example.prova6.ui.screens.MetricsRoute
import com.example.prova6.ui.screens.OverviewRoute
import com.example.prova6.ui.screens.PantryRoute
import com.example.prova6.ui.screens.ProfileRoute
import com.example.prova6.ui.screens.PurchasedMarketItem
import com.example.prova6.ui.screens.ShoppingListScreen
import com.example.prova6.ui.theme.CardSurface
import com.example.prova6.ui.theme.TextPrimary
import com.example.prova6.ui.theme.TextSecondary
import java.text.Normalizer
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

object ListfyRoutes {
    const val AUTH = "auth"
    const val OVERVIEW = "overview"
    const val PANTRY = "pantry"
    const val SHOPPING_LIST = "shopping_list"
    const val AISLES = "aisles"
    const val METRICS = "metrics"
    const val MARKET = "market"
    const val PROFILE = "profile"
}

private const val AISLES_PREFS_NAME = "listfy_aisles_persistence"
private const val KEY_AISLES_JSON = "aisles_json"
private const val KEY_AISLES_INITIALIZED = "aisles_initialized"
private const val KEY_AISLE_PRODUCTS_JSON = "aisle_products_json"

private val CreamBg = Color(0xFFF6F3EB)
private val DarkBg = Color(0xFF14131A)
private val DarkCardBg = Color(0xFF21202B)
private val DarkTextPri = Color(0xFFF4F2FA)
private val DarkTextSec = Color(0xFFB6B2C8)
private val NavBlueBar = Color(0xFF4B49AC)

private data class AisleProductEntry(
    val aisleKey: String,
    val template: AisleProductTemplate
)

private fun loadPersistedAisles(context: Context): List<MarketAisleCard> {
    val prefs = context.getSharedPreferences(AISLES_PREFS_NAME, Context.MODE_PRIVATE)
    val initialized = prefs.getBoolean(KEY_AISLES_INITIALIZED, false)
    val rawJson = prefs.getString(KEY_AISLES_JSON, null)
    if (!initialized || rawJson == null) {
        return AislesMock.initialAisles()
    }
    return runCatching {
        val array = JSONArray(rawJson)
        val result = mutableListOf<MarketAisleCard>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id").trim()
            val name = obj.optString("name").trim()
            if (id.isNotEmpty() && name.isNotEmpty()) {
                val desc = obj.optString("description", "Corredor personalizado.")
                val groupName = obj.optString("group", AisleGroup.FOOD_AND_DRINKS.name)
                val group = runCatching { AisleGroup.valueOf(groupName) }
                    .getOrDefault(AisleGroup.FOOD_AND_DRINKS)
                result.add(
                    MarketAisleCard(
                        id = id,
                        name = name,
                        description = desc,
                        group = group
                    )
                )
            }
        }
        result
    }.getOrDefault(AislesMock.initialAisles())
}

private fun savePersistedAisles(context: Context, aisles: List<MarketAisleCard>) {
    val array = JSONArray()
    aisles.forEach { card ->
        val obj = JSONObject()
            .put("id", card.id)
            .put("name", card.name)
            .put("description", card.description)
            .put("group", card.group.name)
        array.put(obj)
    }
    context.getSharedPreferences(AISLES_PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_AISLES_INITIALIZED, true)
        .putString(KEY_AISLES_JSON, array.toString())
        .apply()
}

private fun loadPersistedAisleProducts(context: Context): List<AisleProductEntry> {
    val prefs = context.getSharedPreferences(AISLES_PREFS_NAME, Context.MODE_PRIVATE)
    val rawJson = prefs.getString(KEY_AISLE_PRODUCTS_JSON, null) ?: return emptyList()
    return runCatching {
        val array = JSONArray(rawJson)
        val result = mutableListOf<AisleProductEntry>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val aisleKey = obj.optString("aisleKey").trim()
            val id = obj.optString("id").trim()
            val aisleId = obj.optString("aisleId").trim()
            val name = obj.optString("name").trim()
            val qty = obj.optString("defaultQuantityLabel", "1 un").ifBlank { "1 un" }
            val price = obj.optDouble("estimatedPrice", 0.0).coerceAtLeast(0.0)
            if (aisleKey.isNotEmpty() && id.isNotEmpty() && name.isNotEmpty()) {
                result.add(
                    AisleProductEntry(
                        aisleKey = aisleKey,
                        template = AisleProductTemplate(
                            id = id,
                            aisleId = aisleId,
                            name = name,
                            defaultQuantityLabel = qty,
                            estimatedPrice = price
                        )
                    )
                )
            }
        }
        result
    }.getOrDefault(emptyList())
}

private fun savePersistedAisleProducts(context: Context, entries: List<AisleProductEntry>) {
    val array = JSONArray()
    entries.forEach { entry ->
        val obj = JSONObject()
            .put("aisleKey", entry.aisleKey)
            .put("id", entry.template.id)
            .put("aisleId", entry.template.aisleId)
            .put("name", entry.template.name)
            .put("defaultQuantityLabel", entry.template.defaultQuantityLabel)
            .put("estimatedPrice", entry.template.estimatedPrice)
        array.put(obj)
    }
    context.getSharedPreferences(AISLES_PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_AISLE_PRODUCTS_JSON, array.toString())
        .apply()
}

private fun buildCustomAisleCard(aisleName: String): MarketAisleCard {
    val clean = aisleName.trim()
    return MarketAisleCard(
        id = "aisle_${System.currentTimeMillis()}_${clean.hashCode()}",
        name = clean,
        description = "Corredor personalizado.",
        group = AisleGroup.FOOD_AND_DRINKS
    )
}

private fun PantryItem.toAisleProductTemplate(aisleId: String): AisleProductTemplate {
    val qty = if (safeCurrentQuantity <= 0) {
        safeStandard
    } else {
        (safeStandard - safeCurrentQuantity).coerceAtLeast(1)
    }
    return AisleProductTemplate(
        id = "aisle_tpl_${id}",
        aisleId = aisleId,
        name = name.trim(),
        defaultQuantityLabel = "$qty $unitSymbol",
        estimatedPrice = estimatedUnitPrice
    )
}

private fun normalizeAisleKey(raw: String): String {
    val withoutCount = raw.substringBefore(" · ")
    val withoutAccents = Normalizer.normalize(withoutCount, Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    return withoutAccents
        .lowercase()
        .replace("&", " e ")
        .replace(Regex("[^a-z0-9 ]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()
}

private fun matchesAisleSection(sectionTitle: String, candidateAisle: String): Boolean {
    val secKey = normalizeAisleKey(sectionTitle)
    val itemKey = normalizeAisleKey(candidateAisle)
    if (secKey.isEmpty() || itemKey.isEmpty()) return false
    if (secKey == itemKey) return true
    if (itemKey.contains("limpeza") && secKey.contains("limpeza")) return true
    if ((itemKey.contains("frios") || itemKey.contains("laticinios")) &&
        (secKey.contains("frios") || secKey.contains("laticinios"))
    ) return true
    if (itemKey.contains("hortifruti") &&
        (secKey.contains("hortifruti") || secKey.contains("frutas") || secKey.contains("verduras"))
    ) return true
    if ((itemKey.contains("mercearia") || itemKey.contains("seca")) &&
        (secKey.contains("mercearia") || secKey.contains("seca"))
    ) return true
    return secKey.contains(itemKey) || itemKey.contains(secKey)
}

private fun upsertEntryInList(
    entries: List<AisleProductEntry>,
    aisleKey: String,
    template: AisleProductTemplate
): List<AisleProductEntry> {
    if (aisleKey.isBlank()) return entries
    val existingIndex = entries.indexOfFirst { entry ->
        entry.aisleKey == aisleKey &&
                (entry.template.id == template.id ||
                        entry.template.name.equals(template.name, ignoreCase = true))
    }
    return if (existingIndex >= 0) {
        entries.mapIndexed { idx, entry ->
            if (idx == existingIndex) {
                val mergedPrice = if (template.estimatedPrice > 0.0) {
                    template.estimatedPrice
                } else {
                    entry.template.estimatedPrice
                }
                entry.copy(
                    template = entry.template.copy(
                        aisleId = template.aisleId.ifBlank { entry.template.aisleId },
                        name = template.name,
                        defaultQuantityLabel = template.defaultQuantityLabel,
                        estimatedPrice = mergedPrice
                    )
                )
            } else {
                entry
            }
        }
    } else {
        entries + AisleProductEntry(aisleKey = aisleKey, template = template)
    }
}

private fun PantryItem.requiresShoppingRestock(): Boolean {
    return needsRestock || safeCurrentQuantity <= 0
}

private fun ShoppingListItem.withoutAutoOrigin(): ShoppingListItem {
    val trimmedOrigin = originLabel.trim()
    if (!trimmedOrigin.startsWith("Auto", ignoreCase = true)) {
        return this
    }
    val statusPart = trimmedOrigin
        .removePrefix("Auto")
        .trimStart(' ', '·', '-')
        .trim()
        .ifEmpty { "Baixo" }
    return copy(originLabel = "$statusPart · $quantityLabel")
}

private fun ShoppingSection.withSyncedCount(newItems: List<ShoppingListItem>): ShoppingSection {
    val realCount = newItems.size
    val baseTitle = title.substringBefore(" · ").trim().ifEmpty { "OUTROS" }
    return copy(
        title = "$baseTitle · $realCount",
        totalCount = realCount,
        items = newItems
    )
}

private fun ShoppingListSummary.withSyncedSections(rawSections: List<ShoppingSection>): ShoppingListSummary {
    val synced = rawSections.mapNotNull { sec ->
        if (sec.items.isEmpty()) null else sec.withSyncedCount(sec.items)
    }
    val allItems = synced.flatMap { it.items }
    return copy(
        totalItemsCount = allItems.size,
        estimatedTotal = allItems.sumOf { it.estimatedPrice },
        sections = synced
    )
}

private fun buildPantryShoppingListItem(item: PantryItem): ShoppingListItem {
    val qtyToBuy = if (item.safeCurrentQuantity <= 0) {
        item.safeStandard
    } else {
        (item.safeStandard - item.safeCurrentQuantity).coerceAtLeast(1)
    }
    val statusLabel = if (item.safeCurrentQuantity <= 0) {
        "Esgotado"
    } else {
        "Baixo"
    }
    val stockSummary = "${item.safeCurrentQuantity} / ${item.safeStandard} ${item.unitSymbol}"
    val cleanTag = "$statusLabel · $stockSummary"

    return ShoppingListItem(
        id = "pantry_${item.id}",
        name = item.name,
        originLabel = cleanTag,
        quantityLabel = "$qtyToBuy ${item.unitSymbol}",
        estimatedPrice = item.estimatedUnitPrice * qtyToBuy
    )
}

private fun upsertPantryItemInSummary(
    currentSummary: ShoppingListSummary,
    targetItem: PantryItem
): ShoppingListSummary {
    val syncedSummary = currentSummary.withSyncedSections(currentSummary.sections)
    val rawAisle = targetItem.aisleName.trim().ifEmpty { targetItem.storageName }.ifEmpty { "Despensa" }
    val listItem = buildPantryShoppingListItem(targetItem)

    val existingSectionIndex = syncedSummary.sections.indexOfFirst { sec ->
        sec.items.any {
            it.id == listItem.id || it.name.equals(targetItem.name, ignoreCase = true)
        }
    }

    if (existingSectionIndex >= 0) {
        val updatedSections = syncedSummary.sections.mapIndexed { idx, sec ->
            if (idx != existingSectionIndex) {
                sec.withSyncedCount(sec.items)
            } else {
                val updatedItems = sec.items.map { existing ->
                    if (existing.id == listItem.id || existing.name.equals(targetItem.name, ignoreCase = true)) {
                        existing.copy(
                            name = listItem.name,
                            originLabel = listItem.originLabel,
                            quantityLabel = listItem.quantityLabel,
                            estimatedPrice = listItem.estimatedPrice
                        )
                    } else {
                        existing
                    }
                }
                sec.withSyncedCount(updatedItems)
            }
        }
        return syncedSummary.withSyncedSections(updatedSections)
    }

    val targetSecIndex = syncedSummary.sections.indexOfFirst { sec ->
        matchesAisleSection(sec.title, rawAisle)
    }
    val nextSections = if (targetSecIndex >= 0) {
        syncedSummary.sections.mapIndexed { idx, sec ->
            if (idx == targetSecIndex) {
                sec.withSyncedCount(sec.items + listItem)
            } else {
                sec.withSyncedCount(sec.items)
            }
        }
    } else {
        syncedSummary.sections + ShoppingSection(
            id = "sec_${targetItem.id}",
            title = "${rawAisle.uppercase()} · 1",
            totalCount = 1,
            items = listOf(listItem)
        )
    }
    return syncedSummary.withSyncedSections(nextSections)
}

private fun removePantryItemFromSummary(
    currentSummary: ShoppingListSummary,
    targetItem: PantryItem
): ShoppingListSummary {
    val filteredSections = currentSummary.sections.mapNotNull { sec ->
        val remaining = sec.items.filterNot {
            it.id == "pantry_${targetItem.id}" || it.name.equals(targetItem.name, ignoreCase = true)
        }
        if (remaining.isEmpty()) null else sec.withSyncedCount(remaining)
    }
    return currentSummary.withSyncedSections(filteredSections)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListfyNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val coroutineScope = rememberCoroutineScope()
    val authRepository: AuthRepository = remember(appContext) {
        AuthRepository(appContext)
    }
    val pantryRepository: PantryRepository = remember(appContext) {
        PantryRepository(context = appContext)
    }
    val themePrefs: ThemePreferencesDataSource = remember(appContext) {
        ThemePreferencesDataSource(appContext)
    }

    var isDarkMode: Boolean by remember(themePrefs) {
        mutableStateOf(themePrefs.isDarkModeEnabled())
    }

    val toggleDarkMode: () -> Unit = {
        val nextValue = !isDarkMode
        isDarkMode = nextValue
        themePrefs.setDarkModeEnabled(nextValue)
    }

    val startDestination: String = remember(authRepository) {
        if (authRepository.isUserLoggedIn()) ListfyRoutes.OVERVIEW else ListfyRoutes.AUTH
    }

    var namedLists by remember {
        mutableStateOf(
            listOf(
                NamedShoppingList(
                    id = "list_principal",
                    nickname = "Lista principal",
                    summary = ShoppingListMock.initialSummary().let { initial ->
                        val sanitized = initial.copy(
                            sections = initial.sections.map { sec ->
                                sec.copy(items = sec.items.map { it.withoutAutoOrigin() })
                            }
                        )
                        var synced = sanitized.withSyncedSections(sanitized.sections)
                        PantryMock.initialItems().filter { it.requiresShoppingRestock() }.forEach { lowItem ->
                            synced = upsertPantryItemInSummary(synced, lowItem)
                        }
                        synced
                    }
                )
            )
        )
    }
    var activeListId by remember { mutableStateOf(namedLists.first().id) }
    var pantryStorages by remember { mutableStateOf(PantryMock.initialStorages()) }
    var pantryItems by remember { mutableStateOf(PantryMock.initialItems()) }
    var aislesList by remember(appContext) {
        mutableStateOf(loadPersistedAisles(appContext))
    }
    var aisleProductEntries by remember(appContext) {
        mutableStateOf(loadPersistedAisleProducts(appContext))
    }
    var isManualModalOpen by remember { mutableStateOf(false) }
    var pendingTabIndex by remember { mutableStateOf<Int?>(null) }

    val updateAislesAndPersist: (List<MarketAisleCard>) -> Unit = { nextAisles ->
        aislesList = nextAisles
        savePersistedAisles(appContext, nextAisles)
    }

    val updateAisleProductsAndPersist: (List<AisleProductEntry>) -> Unit = { nextEntries ->
        aisleProductEntries = nextEntries
        savePersistedAisleProducts(appContext, nextEntries)
    }

    val activeList: NamedShoppingList = remember(namedLists, activeListId) {
        namedLists.firstOrNull { list -> list.id == activeListId } ?: namedLists.first()
    }

    val updateActiveListSummary: ((ShoppingListSummary) -> ShoppingListSummary) -> Unit = { transform ->
        namedLists = namedLists.map { list: NamedShoppingList ->
            if (list.id == activeList.id) {
                val updated = transform(list.summary)
                list.copy(summary = updated.withSyncedSections(updated.sections))
            } else {
                list
            }
        }
    }

    val syncLowStockItemsToList: (List<PantryItem>) -> Unit = { itemsToSync ->
        val restockItems = itemsToSync.filter { it.requiresShoppingRestock() }
        if (restockItems.isNotEmpty()) {
            updateActiveListSummary { currentSummary ->
                var acc = currentSummary.withSyncedSections(currentSummary.sections)
                restockItems.forEach { item ->
                    acc = upsertPantryItemInSummary(acc, item)
                }
                acc
            }
        }
    }

    val registerPantryItemInAisle: (PantryItem) -> Unit = { item ->
        val targetAisle = item.aisleName.trim().ifEmpty { item.storageName }.trim()
        if (targetAisle.isNotEmpty()) {
            val matchedAisle = aislesList.firstOrNull {
                it.name.equals(targetAisle, ignoreCase = true) || matchesAisleSection(it.name, targetAisle)
            }
            val resolvedAisle = if (matchedAisle != null) {
                matchedAisle
            } else {
                val created = buildCustomAisleCard(targetAisle)
                updateAislesAndPersist(aislesList + created)
                created
            }
            val key = normalizeAisleKey(resolvedAisle.name)
            val tpl = item.toAisleProductTemplate(aisleId = resolvedAisle.id)
                .copy(aisleId = resolvedAisle.id)
            updateAisleProductsAndPersist(upsertEntryInList(aisleProductEntries, key, tpl))
        }
    }

    val syncPantryItemsIntoAisles: (List<PantryItem>) -> Unit = { itemsToSync ->
        itemsToSync.forEach { item ->
            registerPantryItemInAisle(item)
        }
    }

    LaunchedEffect(authRepository.isUserLoggedIn()) {
        if (authRepository.isUserLoggedIn()) {
            val remoteStorages = pantryRepository.loadStorages()
            val remoteItems = pantryRepository.loadItems()
            if (remoteStorages.isNotEmpty()) {
                pantryStorages = remoteStorages
            }
            if (remoteItems.isNotEmpty()) {
                pantryItems = remoteItems
                syncLowStockItemsToList(remoteItems)
                syncPantryItemsIntoAisles(remoteItems)
            } else {
                syncLowStockItemsToList(pantryItems)
                syncPantryItemsIntoAisles(pantryItems)
            }
        } else {
            syncLowStockItemsToList(pantryItems)
            syncPantryItemsIntoAisles(pantryItems)
        }
    }

    val persistStorages: (List<StorageCategory>) -> Unit = { updatedStorages ->
        coroutineScope.launch {
            pantryRepository.saveStorages(updatedStorages)
        }
    }

    val persistItems: (List<PantryItem>) -> Unit = { updatedItems ->
        coroutineScope.launch {
            pantryRepository.saveItems(updatedItems)
        }
    }

    val navigateToAuthAndClearStack: () -> Unit = {
        isManualModalOpen = false
        pendingTabIndex = null
        navController.navigate(ListfyRoutes.AUTH) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    val returnToListView: () -> Unit = {
        navController.navigate(ListfyRoutes.SHOPPING_LIST) {
            popUpTo(navController.graph.findStartDestination().id) {
                inclusive = false
                saveState = false
            }
            launchSingleTop = true
            restoreState = false
        }
    }

    val performTabNavigation: (Int) -> Unit = { index ->
        val targetRoute = when (index) {
            0 -> ListfyRoutes.OVERVIEW
            1 -> ListfyRoutes.PANTRY
            2 -> ListfyRoutes.SHOPPING_LIST
            3 -> ListfyRoutes.METRICS
            4 -> ListfyRoutes.MARKET
            else -> ListfyRoutes.OVERVIEW
        }

        navController.navigate(targetRoute) {
            popUpTo(navController.graph.findStartDestination().id) {
                inclusive = false
                saveState = false
            }
            launchSingleTop = true
            restoreState = false
        }
    }

    val navigateToBottomTab: (Int) -> Unit = { index ->
        if (isManualModalOpen) {
            pendingTabIndex = index
        } else {
            performTabNavigation(index)
        }
    }

    val createCustomAisle: (String) -> Unit = { aisleName ->
        val clean = aisleName.trim()
        if (clean.isNotEmpty() && aislesList.none { it.name.equals(clean, ignoreCase = true) }) {
            updateAislesAndPersist(aislesList + buildCustomAisleCard(clean))
        }
    }

    val editCustomAisle: (aisleId: String, newName: String, newDescription: String) -> Unit =
        { aisleId, newName, newDescription ->
            val cleanName = newName.trim()
            if (cleanName.isNotEmpty()) {
                val previousAisle = aislesList.firstOrNull { it.id == aisleId }
                updateAislesAndPersist(
                    aislesList.map { card ->
                        if (card.id == aisleId) {
                            card.copy(
                                name = cleanName,
                                description = newDescription.trim().ifEmpty { card.description }
                            )
                        } else {
                            card
                        }
                    }
                )
                if (previousAisle != null && !previousAisle.name.equals(cleanName, ignoreCase = true)) {
                    val oldKey = normalizeAisleKey(previousAisle.name)
                    val newKey = normalizeAisleKey(cleanName)
                    updateAisleProductsAndPersist(
                        aisleProductEntries.map { entry ->
                            if (entry.aisleKey == oldKey) {
                                entry.copy(
                                    aisleKey = newKey,
                                    template = entry.template.copy(aisleId = aisleId)
                                )
                            } else {
                                entry
                            }
                        }
                    )
                    val updatedPantry = pantryItems.map { item ->
                        if (item.aisleName.equals(previousAisle.name, ignoreCase = true)) {
                            item.copy(aisleName = cleanName)
                        } else {
                            item
                        }
                    }
                    pantryItems = updatedPantry
                    persistItems(updatedPantry)
                }
            }
        }

    val deleteCustomAisle: (aisleId: String) -> Unit = { aisleId ->
        val target = aislesList.firstOrNull { it.id == aisleId }
        if (target != null) {
            val targetKey = normalizeAisleKey(target.name)
            updateAisleProductsAndPersist(
                aisleProductEntries.filterNot { it.aisleKey == targetKey }
            )
        }
        updateAislesAndPersist(aislesList.filterNot { it.id == aisleId })
    }

    val editProductInAisle: (
        aisleId: String,
        productId: String,
        newName: String,
        newQuantityLabel: String,
        newEstimatedPrice: Double
    ) -> Unit = { aisleId, productId, newName, newQuantityLabel, newEstimatedPrice ->
        val cleanName = newName.trim()
        if (cleanName.isNotEmpty()) {
            val aisle = aislesList.firstOrNull { it.id == aisleId }
            val key = aisle?.let { normalizeAisleKey(it.name) }.orEmpty()
            if (key.isNotEmpty()) {
                val cleanQty = newQuantityLabel.trim().ifEmpty { "1 un" }
                val cleanPrice = newEstimatedPrice.coerceAtLeast(0.0)
                val exists = aisleProductEntries.any {
                    it.aisleKey == key && it.template.id == productId
                }
                val nextEntries = if (exists) {
                    aisleProductEntries.map { entry ->
                        if (entry.aisleKey == key && entry.template.id == productId) {
                            entry.copy(
                                template = entry.template.copy(
                                    aisleId = aisleId,
                                    name = cleanName,
                                    defaultQuantityLabel = cleanQty,
                                    estimatedPrice = cleanPrice
                                )
                            )
                        } else {
                            entry
                        }
                    }
                } else {
                    aisleProductEntries + AisleProductEntry(
                        aisleKey = key,
                        template = AisleProductTemplate(
                            id = productId,
                            aisleId = aisleId,
                            name = cleanName,
                            defaultQuantityLabel = cleanQty,
                            estimatedPrice = cleanPrice
                        )
                    )
                }
                updateAisleProductsAndPersist(nextEntries)
            }
        }
    }

    val deleteProductFromAisle: (aisleId: String, productId: String) -> Unit = { aisleId, productId ->
        val aisle = aislesList.firstOrNull { it.id == aisleId }
        val key = aisle?.let { normalizeAisleKey(it.name) }.orEmpty()
        if (key.isNotEmpty()) {
            updateAisleProductsAndPersist(
                aisleProductEntries.filterNot {
                    it.aisleKey == key && it.template.id == productId
                }
            )
        }
    }

    val ensureItemInActiveShoppingList: (PantryItem) -> Unit = { targetItem ->
        updateActiveListSummary { currentSummary ->
            upsertPantryItemInSummary(currentSummary, targetItem)
        }
    }

    val addPantryItemAndSync: (PantryItem) -> Unit = { newProduct ->
        val cleanAisle = newProduct.aisleName.trim().ifEmpty { newProduct.storageName }.trim()
        val normalizedProduct = newProduct.copy(
            aisleName = cleanAisle
        )
        registerPantryItemInAisle(normalizedProduct)

        val nextItems = if (pantryItems.none { it.id == normalizedProduct.id }) {
            pantryItems + normalizedProduct
        } else {
            pantryItems.map { if (it.id == normalizedProduct.id) normalizedProduct else it }
        }
        pantryItems = nextItems
        persistItems(nextItems)

        if (normalizedProduct.requiresShoppingRestock()) {
            ensureItemInActiveShoppingList(normalizedProduct)
        } else {
            updateActiveListSummary { currentSummary ->
                removePantryItemFromSummary(currentSummary, normalizedProduct)
            }
        }
    }

    val syncPantryItemWithShoppingList: (String, Int) -> Unit = { itemId, newQuantity ->
        val updatedItems = pantryItems.map { item ->
            if (item.id == itemId) {
                item.copy(currentQuantity = newQuantity.coerceAtLeast(0))
            } else {
                item
            }
        }
        pantryItems = updatedItems
        persistItems(updatedItems)

        val targetItem = updatedItems.firstOrNull { it.id == itemId }
        if (targetItem != null) {
            registerPantryItemInAisle(targetItem)
            if (targetItem.requiresShoppingRestock()) {
                ensureItemInActiveShoppingList(targetItem)
            } else {
                updateActiveListSummary { currentSummary ->
                    removePantryItemFromSummary(currentSummary, targetItem)
                }
            }
        }
    }

    val addManualItem: (
        name: String,
        aisle: MarketAisle,
        quantityLabel: String,
        estimatedPrice: Double
    ) -> Unit = { name, aisle, quantityLabel, estimatedPrice ->
        val cleanName = name.trim()
        if (cleanName.isNotEmpty()) {
            val newItem = ShoppingListItem(
                id = "manual_${System.currentTimeMillis()}",
                name = cleanName,
                originLabel = "Avulso",
                quantityLabel = quantityLabel,
                estimatedPrice = estimatedPrice
            )

            updateActiveListSummary { currentSummary ->
                val existingIndex = currentSummary.sections.indexOfFirst {
                    it.id == aisle.id || matchesAisleSection(it.title, aisle.sectionHeaderTitle(1))
                }
                val updatedSections = if (existingIndex >= 0) {
                    currentSummary.sections.mapIndexed { idx, section ->
                        if (idx == existingIndex) {
                            section.withSyncedCount(section.items + newItem)
                        } else {
                            section.withSyncedCount(section.items)
                        }
                    }
                } else {
                    currentSummary.sections + ShoppingSection(
                        id = aisle.id,
                        title = aisle.sectionHeaderTitle(1),
                        totalCount = 1,
                        items = listOf(newItem)
                    )
                }
                currentSummary.withSyncedSections(updatedSections)
            }
            isManualModalOpen = false
            returnToListView()
        }
    }

    val addProductFromAisle: (MarketAisleCard, AisleProductTemplate) -> Unit = { aisle, product ->
        val key = normalizeAisleKey(aisle.name)
        if (key.isNotEmpty()) {
            val normalizedTemplate = product.copy(aisleId = aisle.id)
            updateAisleProductsAndPersist(upsertEntryInList(aisleProductEntries, key, normalizedTemplate))
        }

        val newItem = ShoppingListItem(
            id = "aisle_item_${System.nanoTime()}",
            name = product.name,
            originLabel = "Corredor · ${aisle.name}",
            quantityLabel = product.defaultQuantityLabel,
            estimatedPrice = product.estimatedPrice
        )

        updateActiveListSummary { currentSummary ->
            val secTitleUpper = aisle.name.uppercase()
            val existingIndex = currentSummary.sections.indexOfFirst {
                it.id == aisle.id || matchesAisleSection(it.title, aisle.name)
            }
            val updatedSections = if (existingIndex >= 0) {
                currentSummary.sections.mapIndexed { idx, section ->
                    if (idx == existingIndex) {
                        section.withSyncedCount(section.items + newItem)
                    } else {
                        section.withSyncedCount(section.items)
                    }
                }
            } else {
                currentSummary.sections + ShoppingSection(
                    id = aisle.id,
                    title = "$secTitleUpper · 1",
                    totalCount = 1,
                    items = listOf(newItem)
                )
            }
            currentSummary.withSyncedSections(updatedSections)
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(ListfyRoutes.AUTH) {
            AuthRoute(
                repository = authRepository,
                isDarkMode = isDarkMode,
                onAuthenticated = {
                    navController.navigate(ListfyRoutes.OVERVIEW) {
                        popUpTo(ListfyRoutes.AUTH) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(ListfyRoutes.OVERVIEW) {
            OverviewRoute(
                externalShoppingCount = activeList.summary.totalItemsCount,
                externalEstimatedSpend = activeList.summary.estimatedTotal,
                pantryItems = pantryItems,
                shoppingSections = activeList.summary.sections,
                isDarkMode = isDarkMode,
                onToggleDarkMode = toggleDarkMode,
                onProfileClick = {
                    navController.navigate(ListfyRoutes.PROFILE) {
                        launchSingleTop = true
                    }
                },
                onNavigateToTab = navigateToBottomTab
            )
        }

        composable(ListfyRoutes.PROFILE) {
            ProfileRoute(
                repository = authRepository,
                isDarkMode = isDarkMode,
                onBack = { navController.popBackStack() },
                onSignedOut = navigateToAuthAndClearStack
            )
        }

        composable(ListfyRoutes.PANTRY) {
            PantryRoute(
                items = pantryItems,
                storages = pantryStorages,
                availableAisles = aislesList.map { it.name },
                isDarkMode = isDarkMode,
                onAddStorage = { createdStorage ->
                    if (pantryStorages.none {
                            it.id == createdStorage.id || it.name.equals(createdStorage.name, ignoreCase = true)
                        }
                    ) {
                        val nextStorages = pantryStorages + createdStorage
                        pantryStorages = nextStorages
                        persistStorages(nextStorages)
                    }
                },
                onAddPantryItem = addPantryItemAndSync,
                onUpdatePantryItemQuantity = syncPantryItemWithShoppingList,
                onNavigateToTab = navigateToBottomTab
            )
        }

        composable(ListfyRoutes.SHOPPING_LIST) {
            LaunchedEffect(pantryItems) {
                syncLowStockItemsToList(pantryItems)
            }
            ShoppingListScreen(
                allLists = namedLists,
                activeList = activeList,
                selectedTab = 2,
                extraAisles = aislesList,
                isDarkMode = isDarkMode,
                onSelectList = { selectedId ->
                    activeListId = selectedId
                    returnToListView()
                },
                onCreateList = { nickname ->
                    val newList = NamedShoppingList(
                        id = "list_${System.currentTimeMillis()}",
                        nickname = nickname,
                        summary = ShoppingListSummary(
                            totalItemsCount = 0,
                            estimatedTotal = 0.0,
                            sections = emptyList()
                        )
                    )
                    var syncedNewList = newList.summary
                    pantryItems.filter { it.requiresShoppingRestock() }.forEach { lowItem ->
                        syncedNewList = upsertPantryItemInSummary(syncedNewList, lowItem)
                    }
                    namedLists = namedLists + newList.copy(summary = syncedNewList)
                    activeListId = newList.id
                    returnToListView()
                },
                onRenameList = { listId, newNickname ->
                    namedLists = namedLists.map { list: NamedShoppingList ->
                        if (list.id == listId) list.copy(nickname = newNickname) else list
                    }
                    returnToListView()
                },
                onDeleteList = { listId ->
                    if (namedLists.size > 1) {
                        val remaining = namedLists.filterNot { list: NamedShoppingList -> list.id == listId }
                        namedLists = remaining
                        if (activeListId == listId) {
                            activeListId = remaining.first().id
                        }
                    }
                    returnToListView()
                },
                onDeleteProductFromList = { targetListId, itemId ->
                    val effectiveListId = if (namedLists.any { it.id == targetListId }) {
                        targetListId
                    } else {
                        activeList.id
                    }
                    namedLists = namedLists.map { list: NamedShoppingList ->
                        if (list.id != effectiveListId) {
                            list
                        } else {
                            val updatedSections = list.summary.sections.mapNotNull { section: ShoppingSection ->
                                val kept = section.items.filterNot { item: ShoppingListItem -> item.id == itemId }
                                if (kept.isEmpty()) null else section.withSyncedCount(kept)
                            }
                            list.copy(summary = list.summary.withSyncedSections(updatedSections))
                        }
                    }
                },
                onOpenManualModal = { isManualModalOpen = true },
                onOpenAisles = {
                    navController.navigate(ListfyRoutes.AISLES) {
                        launchSingleTop = true
                    }
                },
                onCreateNewAisle = createCustomAisle,
                onToggleItemChecked = { itemId ->
                    updateActiveListSummary { currentSummary ->
                        val updatedSections = currentSummary.sections.map { section ->
                            section.withSyncedCount(
                                section.items.map { item ->
                                    if (item.id == itemId) item.copy(isChecked = !item.isChecked) else item
                                }
                            )
                        }
                        currentSummary.withSyncedSections(updatedSections)
                    }
                },
                onSelectTab = navigateToBottomTab
            )
        }

        composable(ListfyRoutes.AISLES) {
            val registeredMap: Map<String, List<AisleProductTemplate>> = remember(aislesList, aisleProductEntries) {
                aislesList.associate { card ->
                    val key = normalizeAisleKey(card.name)
                    val itemsForAisle = aisleProductEntries
                        .filter { it.aisleKey == key }
                        .map { it.template.copy(aisleId = card.id) }
                    card.id to itemsForAisle
                }
            }
            AislesRoute(
                aisles = aislesList,
                registeredProductsByAisleId = registeredMap,
                isDarkMode = isDarkMode,
                onCreateAisle = createCustomAisle,
                onEditAisle = editCustomAisle,
                onDeleteAisle = deleteCustomAisle,
                onEditProductInAisle = editProductInAisle,
                onDeleteProductFromAisle = deleteProductFromAisle,
                onBack = { returnToListView() },
                onAddProductToShoppingList = { aisle, product ->
                    addProductFromAisle(aisle, product)
                },
                onNavigateToTab = navigateToBottomTab
            )
        }

        composable(ListfyRoutes.METRICS) {
            MetricsRoute(
                shoppingSections = activeList.summary.sections,
                isDarkMode = isDarkMode,
                onNavigateToTab = navigateToBottomTab
            )
        }

        composable(ListfyRoutes.MARKET) {
            MarketModeRoute(
                shoppingSections = activeList.summary.sections,
                isDarkMode = isDarkMode,
                onFinishPurchases = { purchasedItems: List<PurchasedMarketItem> ->
                    val checkedIds: Set<String> = purchasedItems
                        .map { bought: PurchasedMarketItem -> bought.id }
                        .toSet()

                    val nextPantryItems = pantryItems.map { pantryItem: PantryItem ->
                        val matchedPurchase: PurchasedMarketItem? = purchasedItems.firstOrNull { bought: PurchasedMarketItem ->
                            bought.id.endsWith("_${pantryItem.id}") ||
                                    bought.id == pantryItem.id ||
                                    bought.name.equals(pantryItem.name, ignoreCase = true)
                        }
                        if (matchedPurchase != null) {
                            val currentWithBought: Int = pantryItem.safeCurrentQuantity + matchedPurchase.quantity
                            val fullQuantity: Int = maxOf(currentWithBought, pantryItem.safeStandard)
                            pantryItem.copy(
                                currentQuantity = fullQuantity,
                                estimatedUnitPrice = if (matchedPurchase.unitPrice > 0.0) {
                                    matchedPurchase.unitPrice
                                } else {
                                    pantryItem.estimatedUnitPrice
                                }
                            )
                        } else {
                            pantryItem
                        }
                    }
                    pantryItems = nextPantryItems
                    persistItems(nextPantryItems)

                    updateActiveListSummary { currentSummary: ShoppingListSummary ->
                        val updatedSections: List<ShoppingSection> = currentSummary.sections.mapNotNull { sec: ShoppingSection ->
                            val remaining: List<ShoppingListItem> = sec.items.filterNot { item: ShoppingListItem ->
                                item.id in checkedIds
                            }
                            if (remaining.isEmpty()) null else sec.withSyncedCount(remaining)
                        }
                        currentSummary.withSyncedSections(updatedSections)
                    }
                },
                onNavigateToTab = navigateToBottomTab
            )
        }
    }

    if (isManualModalOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { isManualModalOpen = false },
            sheetState = sheetState,
            containerColor = if (isDarkMode) DarkCardBg else CardSurface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 6.dp)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (isDarkMode) Color(0xFF434057) else Color(0xFFD6D2C7))
                )
            }
        ) {
            ManualItemBottomSheetContent(
                extraAisles = aislesList,
                isDarkMode = isDarkMode,
                onCancel = { isManualModalOpen = false },
                onConfirm = { name, aisle, quantityLabel, price ->
                    addManualItem(name, aisle, quantityLabel, price)
                }
            )
        }
    }

    pendingTabIndex?.let { targetIndex ->
        AlertDialog(
            onDismissRequest = { pendingTabIndex = null },
            containerColor = if (isDarkMode) DarkBg else CreamBg,
            title = {
                Text(
                    text = "Cadastro em andamento",
                    color = if (isDarkMode) DarkTextPri else TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Você está cadastrando um item. Deseja descartar o cadastro e navegar agora?",
                    color = if (isDarkMode) DarkTextSec else TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingTabIndex = null
                        isManualModalOpen = false
                        performTabNavigation(targetIndex)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavBlueBar,
                        contentColor = Color.White
                    )
                ) {
                    Text("Continuar")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingTabIndex = null }) {
                    Text(
                        text = "Ficar no cadastro",
                        color = if (isDarkMode) DarkTextSec else TextSecondary
                    )
                }
            }
        )
    }
}