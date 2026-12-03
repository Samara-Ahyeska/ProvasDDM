@file:Suppress("SpellCheckingInspection")

package com.example.prova6.ui.screens

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.prova6.data.ShoppingListMock
import com.example.prova6.model.ShoppingListItem
import com.example.prova6.model.ShoppingSection
import com.example.prova6.ui.theme.TextPrimary
import com.example.prova6.ui.theme.TextSecondary
import java.util.Locale

private val MarketCreamBg = Color(0xFFF6F3EB)
private val MarketForestGreen = Color(0xFF1F6A48)
private val MarketChipBorder = Color(0xFFE3DEC9)
private val MarketControlBorder = Color(0xFFD5D0C3)
private val MarketDisabledSurface = Color(0xFFF1EFEA)
private val MarketDisabledText = Color(0xFFB5B2A8)
private val MarketDividerColor = Color(0xFFE7E3D7)
private val MarketNavBarBlue = Color(0xFF4B49AC)
private val MarketNavActivePill = Color(0xFF39378C)

private val MarketDarkBg = Color(0xFF14131A)
private val MarketDarkSurface = Color(0xFF21202B)
private val MarketDarkDisabledSurface = Color(0xFF1A1922)
private val MarketDarkDisabledText = Color(0xFF67647A)
private val MarketDarkChipBorder = Color(0xFF343242)
private val MarketDarkControlBorder = Color(0xFF48455C)
private val MarketDarkDivider = Color(0xFF2C2A38)
private val MarketDarkTextPrimary = Color(0xFFF4F2FA)
private val MarketDarkTextSecondary = Color(0xFFB6B2C8)

private const val MARKET_PREFS_NAME = "listfy_market_session_prefs"
private const val KEY_MARKET_ENTRIES = "saved_market_entries"
private const val KEY_MARKET_AISLE = "saved_selected_aisle_id"
private const val ALL_AISLES_ID = "__all_aisles__"

private data class MarketBottomTab(
    val label: String,
    val icon: ImageVector
)

data class PurchasedMarketItem(
    val id: String,
    val name: String,
    val quantity: Int,
    val unitPrice: Double
)

data class MarketSessionItem(
    val id: String,
    val name: String,
    val quantity: Int,
    val unitPrice: Double,
    val previousPrice: Double?,
    val isChecked: Boolean
) {
    val variationPercent: Double?
        get() {
            val prev: Double = previousPrice ?: return null
            if (prev <= 0.0001 || unitPrice <= 0.0) return null
            return ((unitPrice - prev) / prev) * 100.0
        }
}

data class MarketAisleGroup(
    val id: String,
    val shortLabel: String,
    val items: List<MarketSessionItem>
) {
    val checkedCount: Int
        get() = items.count { it.isChecked }

    val totalCount: Int
        get() = items.size
}

private fun formatMarketCurrency(value: Double): String {
    val locale = Locale.forLanguageTag("pt-BR")
    return "R$ " + String.format(locale, "%.2f", value)
}

private fun formatMarketInputPrice(value: Double): String {
    val locale = Locale.forLanguageTag("pt-BR")
    return String.format(locale, "%.2f", value)
}

private fun parseMarketPriceInput(raw: String): Double? {
    val cleaned = raw
        .replace("R$", "", ignoreCase = true)
        .replace(" ", "")
        .replace(",", ".")
        .trim()
    if (cleaned.isEmpty()) return 0.0
    return cleaned.toDoubleOrNull()?.coerceAtLeast(0.0)
}

private fun formatVariationLabel(pct: Double, prevPrice: Double): String {
    val locale = Locale.forLanguageTag("pt-BR")
    val sign = if (pct >= 0.0) "+" else ""
    val formattedPct = String.format(locale, "%.1f", pct).replace(".", ",")
    val formattedPrev = String.format(locale, "%.2f", prevPrice).replace(".", ",")
    return "$sign$formattedPct% vs última (R$ $formattedPrev)"
}

private fun shortAisleLabel(section: ShoppingSection): String {
    val rawTitle = section.title.substringBefore(" · ").substringBefore(" - ").trim()
    val ptBr = Locale.forLanguageTag("pt-BR")
    return when {
        rawTitle.contains("HORTIFR", ignoreCase = true) -> "Hortifrúti"
        rawTitle.contains("PADARIA", ignoreCase = true) -> "Padaria"
        rawTitle.contains("FRIOS", ignoreCase = true) -> "Frios"
        rawTitle.contains("MERCEARIA", ignoreCase = true) -> "Mercearia"
        rawTitle.contains("BEBIDAS", ignoreCase = true) -> "Bebidas"
        rawTitle.contains("HIGIENE", ignoreCase = true) -> "Higiene"
        rawTitle.isBlank() -> "Corredor"
        else -> rawTitle.lowercase(ptBr).replaceFirstChar { ch: Char -> ch.titlecase(ptBr) }
    }
}

private fun parseQuantityFromLabel(label: String): Int {
    val match = Regex("\\d+").find(label)
    return match?.value?.toIntOrNull()?.coerceAtLeast(1) ?: 1
}

private fun serializeMarketMap(map: Map<String, MarketSessionItem>): String {
    return map.entries.joinToString("||") { entry: Map.Entry<String, MarketSessionItem> ->
        val item: MarketSessionItem = entry.value
        val cleanName = item.name.replace("|", " ").replace(";", " ")
        val prevStr = item.previousPrice?.toString() ?: ""
        "${entry.key}|$cleanName|${item.quantity}|${item.unitPrice}|$prevStr|${item.isChecked}"
    }
}

private fun deserializeMarketMap(raw: String?): Map<String, MarketSessionItem> {
    if (raw.isNullOrBlank()) return emptyMap()
    val result = linkedMapOf<String, MarketSessionItem>()
    raw.split("||").forEach { chunk: String ->
        val parts = chunk.split("|")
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

@Composable
fun MarketModeRoute(
    shoppingSections: List<ShoppingSection> = remember { ShoppingListMock.initialSummary().sections },
    isDarkMode: Boolean = false,
    onFinishPurchases: (List<PurchasedMarketItem>) -> Unit = {},
    onNavigateToTab: (Int) -> Unit = {}
) {
    val context: Context = LocalContext.current
    val lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current
    val prefs: SharedPreferences = remember(context) {
        context.getSharedPreferences(MARKET_PREFS_NAME, Context.MODE_PRIVATE)
    }

    val aisleGroups: List<MarketAisleGroup> = remember(shoppingSections) {
        shoppingSections.map { section: ShoppingSection ->
            MarketAisleGroup(
                id = section.id,
                shortLabel = shortAisleLabel(section),
                items = section.items.map { item: ShoppingListItem ->
                    MarketSessionItem(
                        id = item.id,
                        name = item.name,
                        quantity = parseQuantityFromLabel(item.quantityLabel),
                        unitPrice = item.estimatedPrice.coerceAtLeast(0.0),
                        previousPrice = null,
                        isChecked = item.isChecked
                    )
                }
            )
        }
    }

    val persistedItems: SnapshotStateMap<String, MarketSessionItem> = remember {
        val map: SnapshotStateMap<String, MarketSessionItem> = mutableStateMapOf()
        map.putAll(deserializeMarketMap(prefs.getString(KEY_MARKET_ENTRIES, null)))
        map
    }

    var selectedAisleId: String by remember {
        mutableStateOf(prefs.getString(KEY_MARKET_AISLE, ALL_AISLES_ID).orEmpty())
    }

    LaunchedEffect(aisleGroups) {
        aisleGroups.forEach { group: MarketAisleGroup ->
            group.items.forEach { item: MarketSessionItem ->
                if (!persistedItems.containsKey(item.id)) {
                    persistedItems[item.id] = item
                }
            }
        }
        prefs.edit {
            putString(KEY_MARKET_ENTRIES, serializeMarketMap(persistedItems))
        }
    }

    fun persistSessionState(aisleId: String = selectedAisleId) {
        prefs.edit {
            putString(KEY_MARKET_ENTRIES, serializeMarketMap(persistedItems))
            putString(KEY_MARKET_AISLE, aisleId)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _: LifecycleOwner, event: Lifecycle.Event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                persistSessionState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val resolvedGroups: List<MarketAisleGroup> = remember(aisleGroups, persistedItems.toMap()) {
        aisleGroups.map { group: MarketAisleGroup ->
            group.copy(
                items = group.items.map { baseItem: MarketSessionItem ->
                    persistedItems[baseItem.id] ?: baseItem
                }
            )
        }
    }

    val allResolvedItems: List<MarketSessionItem> = remember(resolvedGroups) {
        resolvedGroups.flatMap { it.items }
    }

    val checkedCountTotal: Int = allResolvedItems.count { it.isChecked }
    val totalItemsCount: Int = allResolvedItems.size
    val cartTotalAmount: Double = allResolvedItems
        .filter { it.isChecked }
        .sumOf { it.quantity * it.unitPrice }

    val displayAisleGroups: List<MarketAisleGroup> = remember(resolvedGroups, allResolvedItems) {
        if (resolvedGroups.isEmpty()) {
            emptyList()
        } else {
            listOf(
                MarketAisleGroup(
                    id = ALL_AISLES_ID,
                    shortLabel = "Todos",
                    items = allResolvedItems
                )
            ) + resolvedGroups
        }
    }

    val activeAisleId: String = remember(displayAisleGroups, selectedAisleId) {
        when {
            selectedAisleId == ALL_AISLES_ID && displayAisleGroups.isNotEmpty() -> ALL_AISLES_ID
            displayAisleGroups.any { it.id == selectedAisleId } -> selectedAisleId
            displayAisleGroups.isNotEmpty() -> ALL_AISLES_ID
            else -> ""
        }
    }

    val currentGroup: MarketAisleGroup? = remember(displayAisleGroups, activeAisleId) {
        displayAisleGroups.firstOrNull { it.id == activeAisleId }
    }

    MarketModeScreen(
        aisleGroups = displayAisleGroups,
        selectedAisleId = activeAisleId,
        currentItems = currentGroup?.items.orEmpty(),
        cartTotalAmount = cartTotalAmount,
        checkedCountTotal = checkedCountTotal,
        totalItemsCount = totalItemsCount,
        isDarkMode = isDarkMode,
        onSelectAisle = { aisleId: String ->
            selectedAisleId = aisleId
            persistSessionState(aisleId)
        },
        onToggleItemChecked = { item: MarketSessionItem ->
            val nextChecked = !item.isChecked
            persistedItems[item.id] = item.copy(isChecked = nextChecked)
            persistSessionState()
        },
        onChangeItemQuantity = { item: MarketSessionItem, delta: Int ->
            val nextQty = (item.quantity + delta).coerceAtLeast(1)
            persistedItems[item.id] = item.copy(quantity = nextQty)
            persistSessionState()
        },
        onChangeItemUnitPrice = { item: MarketSessionItem, rawPrice: String ->
            val parsed: Double = parseMarketPriceInput(rawPrice) ?: return@MarketModeScreen
            persistedItems[item.id] = item.copy(unitPrice = parsed)
            persistSessionState()
        },
        onFinishPurchases = {
            val purchasedItems: List<PurchasedMarketItem> = persistedItems.values
                .filter { entry: MarketSessionItem -> entry.isChecked }
                .map { entry: MarketSessionItem ->
                    PurchasedMarketItem(
                        id = entry.id,
                        name = entry.name,
                        quantity = entry.quantity,
                        unitPrice = entry.unitPrice
                    )
                }
            persistedItems.clear()
            selectedAisleId = ALL_AISLES_ID
            prefs.edit {
                remove(KEY_MARKET_ENTRIES)
                remove(KEY_MARKET_AISLE)
            }
            onFinishPurchases(purchasedItems)
        },
        onSelectTab = { index: Int ->
            persistSessionState()
            onNavigateToTab(index)
        }
    )
}

@Composable
fun MarketModeScreen(
    aisleGroups: List<MarketAisleGroup>,
    selectedAisleId: String,
    currentItems: List<MarketSessionItem>,
    cartTotalAmount: Double,
    checkedCountTotal: Int,
    totalItemsCount: Int,
    isDarkMode: Boolean = false,
    onSelectAisle: (String) -> Unit,
    onToggleItemChecked: (MarketSessionItem) -> Unit,
    onChangeItemQuantity: (MarketSessionItem, Int) -> Unit,
    onChangeItemUnitPrice: (MarketSessionItem, String) -> Unit,
    onFinishPurchases: () -> Unit,
    onSelectTab: (Int) -> Unit
) {
    val screenBg = if (isDarkMode) MarketDarkBg else MarketCreamBg
    val chipUnselectedBg = if (isDarkMode) MarketDarkSurface else Color.White
    val chipBorderColor = if (isDarkMode) MarketDarkChipBorder else MarketChipBorder
    val dividerColor = if (isDarkMode) MarketDarkDivider else MarketDividerColor
    val primaryText = if (isDarkMode) MarketDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) MarketDarkTextSecondary else TextSecondary

    val bottomTabs: List<MarketBottomTab> = listOf(
        MarketBottomTab("Início", Icons.Rounded.Home),
        MarketBottomTab("Despensa", Icons.Rounded.Inventory2),
        MarketBottomTab("Lista", Icons.AutoMirrored.Rounded.FormatListBulleted),
        MarketBottomTab("Métricas", Icons.Rounded.QueryStats),
        MarketBottomTab("Carrinho", Icons.Rounded.ShoppingCart)
    )

    Scaffold(
        containerColor = screenBg,
        bottomBar = {
            NavigationBar(
                containerColor = MarketNavBarBlue,
                tonalElevation = 0.dp
            ) {
                bottomTabs.forEachIndexed { index: Int, tab: MarketBottomTab ->
                    val isSelected = index == 4
                    val tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f)
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { onSelectTab(index) },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = tint
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                color = tint,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MarketNavActivePill
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(screenBg)
                .padding(innerPadding)
        ) {
            Surface(
                color = MarketForestGreen,
                shape = RectangleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Modo Supermercado",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = formatMarketCurrency(cartTotalAmount),
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "carrinho · $checkedCountTotal de $totalItemsCount itens",
                            color = Color.White.copy(alpha = 0.90f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                aisleGroups.forEach { group: MarketAisleGroup ->
                    val isSelected = group.id == selectedAisleId

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (isSelected) MarketForestGreen else chipUnselectedBg,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) MarketForestGreen else chipBorderColor
                        ),
                        modifier = Modifier.clickable { onSelectAisle(group.id) }
                    ) {
                        Text(
                            text = "${group.shortLabel} ${group.checkedCount}/${group.totalCount}",
                            color = if (isSelected) Color.White else primaryText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
            ) {
                items(
                    items = currentItems,
                    key = { item: MarketSessionItem -> item.id }
                ) { item: MarketSessionItem ->
                    val isLast = item.id == currentItems.lastOrNull()?.id
                    MarketAisleProductRow(
                        item = item,
                        isDarkMode = isDarkMode,
                        onToggleChecked = { onToggleItemChecked(item) },
                        onDecrement = { onChangeItemQuantity(item, -1) },
                        onIncrement = { onChangeItemQuantity(item, 1) },
                        onPriceChanged = { raw: String -> onChangeItemUnitPrice(item, raw) }
                    )
                    if (!isLast) {
                        HorizontalDivider(color = dividerColor, thickness = 1.dp)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(screenBg)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = onFinishPurchases,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MarketForestGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "Encerrar compras",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Itens marcados voltam para Cheio na despensa.",
                    color = secondaryText,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun MarketAisleProductRow(
    item: MarketSessionItem,
    isDarkMode: Boolean = false,
    onToggleChecked: () -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onPriceChanged: (String) -> Unit
) {
    val activeSurface = if (isDarkMode) MarketDarkSurface else Color.White
    val disabledSurface = if (isDarkMode) MarketDarkDisabledSurface else MarketDisabledSurface
    val disabledText = if (isDarkMode) MarketDarkDisabledText else MarketDisabledText
    val chipBorder = if (isDarkMode) MarketDarkChipBorder else MarketChipBorder
    val controlBorder = if (isDarkMode) MarketDarkControlBorder else MarketControlBorder
    val primaryText = if (isDarkMode) MarketDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) MarketDarkTextSecondary else TextSecondary
    val uncheckedBoxBorder = if (isDarkMode) Color(0xFF7B7794) else Color(0xFF9C9A90)

    var isFocused by remember(item.id) { mutableStateOf(false) }
    var priceText: String by remember(item.id, item.unitPrice, item.isChecked) {
        mutableStateOf(
            if (item.isChecked || item.unitPrice > 0.0) {
                formatMarketInputPrice(item.unitPrice)
            } else {
                "0,00"
            }
        )
    }

    val borderColor = when {
        !item.isChecked -> chipBorder
        isFocused -> MarketForestGreen
        else -> controlBorder
    }

    val containerColor = if (item.isChecked) activeSurface else disabledSurface
    val textColor = if (item.isChecked) primaryText else disabledText

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleChecked),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (item.isChecked) MarketForestGreen else activeSurface,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (item.isChecked) MarketForestGreen else uncheckedBoxBorder
                ),
                modifier = Modifier.size(22.dp)
            ) {
                if (item.isChecked) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Marcado",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Text(
                text = item.name,
                color = primaryText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 34.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (item.isChecked) activeSurface else disabledSurface,
                border = BorderStroke(
                    1.dp,
                    if (item.isChecked) controlBorder else chipBorder
                ),
                modifier = Modifier
                    .size(34.dp)
                    .clickable(enabled = item.isChecked, onClick = onDecrement)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Diminuir quantidade",
                        tint = if (item.isChecked) primaryText else disabledText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = item.quantity.toString(),
                color = if (item.isChecked) primaryText else disabledText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(24.dp)
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (item.isChecked) activeSurface else disabledSurface,
                border = BorderStroke(
                    1.dp,
                    if (item.isChecked) controlBorder else chipBorder
                ),
                modifier = Modifier
                    .size(34.dp)
                    .clickable(enabled = item.isChecked, onClick = onIncrement)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Aumentar quantidade",
                        tint = if (item.isChecked) primaryText else disabledText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .width(124.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(containerColor)
                    .border(
                        width = if (isFocused) 1.5.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "R$",
                    color = textColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                )

                BasicTextField(
                    value = priceText,
                    onValueChange = { updated: String ->
                        val filtered = updated.filter { ch: Char ->
                            ch.isDigit() || ch == ',' || ch == '.'
                        }
                        priceText = filtered
                        onPriceChanged(filtered)
                    },
                    enabled = item.isChecked,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = textColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(MarketForestGreen),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { focusState ->
                            isFocused = focusState.isFocused
                            if (!focusState.isFocused && item.isChecked) {
                                val parsed = parseMarketPriceInput(priceText) ?: item.unitPrice
                                priceText = formatMarketInputPrice(parsed)
                                onPriceChanged(priceText)
                            }
                        }
                )
            }
        }

        Box(modifier = Modifier.padding(start = 34.dp)) {
            if (!item.isChecked) {
                Text(
                    text = "Marque como comprado para editar",
                    color = disabledText,
                    fontSize = 12.sp
                )
            } else {
                val subtotalText = formatMarketCurrency(item.quantity * item.unitPrice)
                val pct: Double? = item.variationPercent
                val prev: Double? = item.previousPrice
                val detailsText = if (pct != null && prev != null) {
                    "Subtotal $subtotalText · ${formatVariationLabel(pct, prev)}"
                } else {
                    "Subtotal $subtotalText"
                }
                Text(
                    text = detailsText,
                    color = secondaryText,
                    fontSize = 12.sp
                )
            }
        }
    }
}