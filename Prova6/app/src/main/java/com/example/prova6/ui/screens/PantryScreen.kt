@file:Suppress("SpellCheckingInspection")

package com.example.prova6.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prova6.data.AislesMock
import com.example.prova6.data.PantryMock
import com.example.prova6.model.PantryItem
import com.example.prova6.model.PantryStockStatus
import com.example.prova6.model.StorageCategory
import com.example.prova6.ui.theme.AlertRed
import com.example.prova6.ui.theme.CardBorderColor
import com.example.prova6.ui.theme.ForestGreen
import com.example.prova6.ui.theme.ListfyTheme
import com.example.prova6.ui.theme.TextPrimary
import com.example.prova6.ui.theme.TextSecondary
import kotlin.math.ceil

private val PantryGrayBackground = Color(0xFFECEAE4)
private val IndigoBlueBar = Color(0xFF4B49AC)
private val IndigoBlueActivePill = Color(0xFF39378C)
private val LightPurpleCard = Color(0xFFECE8FA)
private val LightPurpleBorder = Color(0xFFD3CCF2)
private val PureWhiteSurface = Color(0xFFFFFFFF)
private val AmberMediumColor = Color(0xFFD89B00)
private val BadgeChipSurface = Color(0xFFF3F1EC)

private val PantryDarkBg = Color(0xFF14131A)
private val PantryDarkSurface = Color(0xFF21202B)
private val PantryDarkPurpleCard = Color(0xFF282538)
private val PantryDarkPurpleBorder = Color(0xFF3F3A58)
private val PantryDarkChip = Color(0xFF2E2C3B)
private val PantryDarkTextPrimary = Color(0xFFF4F2FA)
private val PantryDarkTextSecondary = Color(0xFFB6B2C8)
private val PantryDarkBorder = Color(0xFF343242)

private data class PantryBottomTab(
    val label: String,
    val icon: ImageVector
)

private fun parsePantryUnitPrice(raw: String): Double {
    val cleaned = raw
        .replace("R$", "", ignoreCase = true)
        .trim()
        .replace(" ", "")
    if (cleaned.isEmpty()) return 0.0

    val normalized = if (cleaned.contains(",") && cleaned.contains(".")) {
        cleaned.replace(".", "").replace(",", ".")
    } else {
        cleaned.replace(",", ".")
    }
    return normalized.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantryRoute(
    items: List<PantryItem> = remember { PantryMock.initialItems() },
    storages: List<StorageCategory> = remember { PantryMock.initialStorages() },
    availableAisles: List<String> = remember { AislesMock.initialAisles().map { it.name } },
    isDarkMode: Boolean = false,
    onAddStorage: (StorageCategory) -> Unit = {},
    onAddPantryItem: (PantryItem) -> Unit = {},
    onUpdatePantryItemQuantity: (itemId: String, newQuantity: Int) -> Unit = { _, _ -> },
    onNavigateToTab: (Int) -> Unit = {}
) {
    var localItems by remember { mutableStateOf(items) }
    var localStorages by remember { mutableStateOf(storages) }
    var selectedStorageId by remember { mutableStateOf<String?>(null) }
    var selectedItemForDetail by remember { mutableStateOf<PantryItem?>(null) }

    var isAddMenuOpen by remember { mutableStateOf(false) }
    var isNewStorageDialogOpen by remember { mutableStateOf(false) }
    var isNewProductDialogOpen by remember { mutableStateOf(false) }

    val mergedItems = remember(items, localItems) {
        val byId = linkedMapOf<String, PantryItem>()
        items.forEach { byId[it.id] = it }
        localItems.forEach { local ->
            val external = byId[local.id]
            byId[local.id] = if (external != null) {
                local.copy(
                    currentQuantity = external.currentQuantity,
                    standardPurchaseQuantity = external.standardPurchaseQuantity,
                    estimatedUnitPrice = if (external.estimatedUnitPrice > 0.0) {
                        external.estimatedUnitPrice
                    } else {
                        local.estimatedUnitPrice
                    },
                    storageId = local.storageId,
                    storageName = local.storageName,
                    aisleName = local.aisleName
                )
            } else {
                local
            }
        }
        byId.values.toList()
    }

    val mergedStorages = remember(storages, localStorages) {
        val byId = linkedMapOf<String, StorageCategory>()
        storages.forEach { byId[it.id] = it }
        localStorages.forEach { byId[it.id] = it }
        byId.values.toList()
    }

    val filteredItems = remember(mergedItems, selectedStorageId) {
        if (selectedStorageId == null) {
            mergedItems
        } else {
            mergedItems.filter { it.storageId == selectedStorageId }
        }
    }

    val dialogSurface = if (isDarkMode) PantryDarkSurface else PureWhiteSurface
    val primaryText = if (isDarkMode) PantryDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) PantryDarkTextSecondary else TextSecondary
    val purpleBorder = if (isDarkMode) PantryDarkPurpleBorder else LightPurpleBorder

    PantryScreen(
        storages = mergedStorages,
        items = filteredItems,
        selectedStorageId = selectedStorageId,
        selectedTab = 1,
        isDarkMode = isDarkMode,
        onPlusClick = { isAddMenuOpen = true },
        onSelectStorage = { storageId ->
            selectedStorageId = if (selectedStorageId == storageId) null else storageId
        },
        onItemClick = { selectedItemForDetail = it },
        onSelectTab = onNavigateToTab
    )

    if (isAddMenuOpen) {
        AlertDialog(
            onDismissRequest = { isAddMenuOpen = false },
            containerColor = dialogSurface,
            title = {
                Text(
                    text = "Adicionar na despensa",
                    color = primaryText,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            isAddMenuOpen = false
                            isNewProductDialogOpen = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IndigoBlueBar,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Novo produto", fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = {
                            isAddMenuOpen = false
                            isNewStorageDialogOpen = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, purpleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Novo local de armazenamento",
                            color = if (isDarkMode) Color(0xFFB7B2FF) else IndigoBlueBar,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { isAddMenuOpen = false }) {
                    Text("Cancelar", color = secondaryText)
                }
            }
        )
    }

    if (isNewStorageDialogOpen) {
        NewStorageDialog(
            isDarkMode = isDarkMode,
            onDismiss = { isNewStorageDialogOpen = false },
            onSave = { name ->
                val clean = name.trim()
                if (clean.isNotEmpty()) {
                    val createdStorage = StorageCategory(
                        id = "storage_${System.currentTimeMillis()}",
                        name = clean
                    )
                    localStorages = localStorages + createdStorage
                    onAddStorage(createdStorage)
                }
                isNewStorageDialogOpen = false
            }
        )
    }

    if (isNewProductDialogOpen) {
        NewPantryProductDialog(
            storages = mergedStorages,
            availableAisles = availableAisles,
            isDarkMode = isDarkMode,
            onDismiss = { isNewProductDialogOpen = false },
            onSave = { newProduct ->
                localItems = localItems + newProduct
                onAddPantryItem(newProduct)
                onUpdatePantryItemQuantity(newProduct.id, newProduct.safeCurrentQuantity)
                isNewProductDialogOpen = false
            }
        )
    }

    selectedItemForDetail?.let { currentItem ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedItemForDetail = null },
            sheetState = sheetState,
            containerColor = dialogSurface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            PantryItemDetailSheet(
                item = currentItem,
                isDarkMode = isDarkMode,
                onDismiss = { selectedItemForDetail = null },
                onSaveQuantity = { updatedQty ->
                    val nonNegative = updatedQty.coerceAtLeast(0)
                    localItems = localItems.map {
                        if (it.id == currentItem.id) it.copy(currentQuantity = nonNegative) else it
                    }
                    onUpdatePantryItemQuantity(currentItem.id, nonNegative)
                    selectedItemForDetail = null
                }
            )
        }
    }
}

@Composable
fun PantryScreen(
    storages: List<StorageCategory>,
    items: List<PantryItem>,
    selectedStorageId: String?,
    selectedTab: Int,
    isDarkMode: Boolean = false,
    onPlusClick: () -> Unit,
    onSelectStorage: (String?) -> Unit,
    onItemClick: (PantryItem) -> Unit,
    onSelectTab: (Int) -> Unit
) {
    val screenBg = if (isDarkMode) PantryDarkBg else PantryGrayBackground
    val purpleCardBg = if (isDarkMode) PantryDarkPurpleCard else LightPurpleCard
    val purpleCardBorder = if (isDarkMode) PantryDarkPurpleBorder else LightPurpleBorder
    val badgeBg = if (isDarkMode) PantryDarkChip else BadgeChipSurface
    val primaryText = if (isDarkMode) PantryDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) PantryDarkTextSecondary else TextSecondary

    val bottomTabs = listOf(
        PantryBottomTab("Início", Icons.Rounded.Home),
        PantryBottomTab("Despensa", Icons.Rounded.Inventory2),
        PantryBottomTab("Lista", Icons.AutoMirrored.Rounded.FormatListBulleted),
        PantryBottomTab("Métricas", Icons.Rounded.QueryStats),
        PantryBottomTab("Carrinho", Icons.Rounded.ShoppingCart)
    )

    Scaffold(
        containerColor = screenBg,
        topBar = {
            Surface(
                color = IndigoBlueBar,
                shape = RectangleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Despensa",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = onPlusClick,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Adicionar",
                            tint = Color.White
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = IndigoBlueBar,
                tonalElevation = 0.dp
            ) {
                bottomTabs.forEachIndexed { index, tab ->
                    val isSelected = selectedTab == index
                    val contentColor = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f)
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { onSelectTab(index) },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = contentColor
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                color = contentColor,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = IndigoBlueActivePill
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(screenBg)
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        StorageFilterChip(
                            label = "Todos",
                            selected = selectedStorageId == null,
                            unselectedColor = purpleCardBg,
                            unselectedBorder = purpleCardBorder,
                            textColor = primaryText,
                            onClick = { onSelectStorage(null) }
                        )
                    }
                    items(storages, key = { it.id }) { storage ->
                        StorageFilterChip(
                            label = storage.name,
                            selected = selectedStorageId == storage.id,
                            unselectedColor = purpleCardBg,
                            unselectedBorder = purpleCardBorder,
                            textColor = primaryText,
                            onClick = { onSelectStorage(storage.id) }
                        )
                    }
                }
            }

            items(items, key = { it.id }) { item ->
                PantryItemCard(
                    item = item,
                    cardColor = purpleCardBg,
                    borderColor = purpleCardBorder,
                    badgeColor = badgeBg,
                    primaryText = primaryText,
                    secondaryText = secondaryText,
                    onClick = { onItemClick(item) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun StorageFilterChip(
    label: String,
    selected: Boolean,
    unselectedColor: Color = LightPurpleCard,
    unselectedBorder: Color = LightPurpleBorder,
    textColor: Color = TextPrimary,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) IndigoBlueBar else unselectedColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) IndigoBlueBar else unselectedBorder
        ),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun PantryItemCard(
    item: PantryItem,
    cardColor: Color,
    borderColor: Color,
    badgeColor: Color,
    primaryText: Color,
    secondaryText: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    color = primaryText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.storageName} · ${item.aisleName} · ${item.formattedQuantity()}",
                    color = secondaryText,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            StockStatusBadge(
                status = item.status,
                percentage = item.percentage,
                badgeColor = badgeColor,
                textColor = primaryText,
                secondaryTextColor = secondaryText
            )
        }
    }
}

@Composable
private fun StockStatusBadge(
    status: PantryStockStatus,
    percentage: Int,
    badgeColor: Color = BadgeChipSurface,
    textColor: Color = TextPrimary,
    secondaryTextColor: Color = TextSecondary
) {
    Surface(
        shape = CircleShape,
        color = badgeColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            when (status) {
                PantryStockStatus.OUT_OF_STOCK -> {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .border(2.dp, secondaryTextColor, CircleShape)
                    )
                }
                PantryStockStatus.LOW -> {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(AlertRed)
                    )
                }
                PantryStockStatus.MEDIUM -> {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(AmberMediumColor)
                    )
                }
                PantryStockStatus.FULL -> {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(ForestGreen)
                    )
                }
            }

            Text(
                text = "$percentage% · ${status.label}",
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PantryItemDetailSheet(
    item: PantryItem,
    isDarkMode: Boolean,
    onDismiss: () -> Unit,
    onSaveQuantity: (Int) -> Unit
) {
    val primaryText = if (isDarkMode) PantryDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) PantryDarkTextSecondary else TextSecondary
    val neutralBg = if (isDarkMode) PantryDarkChip else PantryGrayBackground
    val selectedBg = if (isDarkMode) PantryDarkPurpleCard else LightPurpleCard
    val borderColor = if (isDarkMode) PantryDarkBorder else CardBorderColor
    val selectedBorder = if (isDarkMode) Color(0xFF8C87FF) else IndigoBlueBar
    val accentText = if (isDarkMode) Color(0xFFB7B2FF) else IndigoBlueBar

    var selectedQty by remember(item.id) { mutableIntStateOf(item.safeCurrentQuantity) }

    val calculatedPercentage = ((selectedQty.toDouble() / item.safeStandard.toDouble()) * 100.0)
        .toInt()
        .coerceAtLeast(0)
    val calculatedStatus = PantryStockStatus.fromPercentage(calculatedPercentage)

    val targetQuantityForStatus: (PantryStockStatus) -> Int = { targetStatus ->
        when (targetStatus) {
            PantryStockStatus.FULL -> ceil(item.safeStandard * 0.80).toInt().coerceAtLeast(1)
            PantryStockStatus.MEDIUM -> {
                val candidate = ceil(item.safeStandard * 0.50).toInt().coerceAtLeast(1)
                if (PantryStockStatus.fromPercentage(((candidate.toDouble() / item.safeStandard) * 100).toInt()) == PantryStockStatus.MEDIUM) {
                    candidate
                } else {
                    (1..item.safeStandard).firstOrNull { qty ->
                        PantryStockStatus.fromPercentage(((qty.toDouble() / item.safeStandard) * 100).toInt()) == PantryStockStatus.MEDIUM
                    } ?: item.safeCurrentQuantity
                }
            }
            PantryStockStatus.LOW -> {
                val candidate = ((item.safeStandard * 0.25).toInt()).coerceAtLeast(1)
                if (PantryStockStatus.fromPercentage(((candidate.toDouble() / item.safeStandard) * 100).toInt()) == PantryStockStatus.LOW) {
                    candidate
                } else {
                    (1..item.safeStandard).firstOrNull { qty ->
                        PantryStockStatus.fromPercentage(((qty.toDouble() / item.safeStandard) * 100).toInt()) == PantryStockStatus.LOW
                    } ?: item.safeCurrentQuantity
                }
            }
            PantryStockStatus.OUT_OF_STOCK -> 0
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    color = primaryText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${item.storageName} · ${item.aisleName} · Padrão: ${item.safeStandard} ${item.unitSymbol}",
                    color = secondaryText,
                    fontSize = 13.sp
                )
            }
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = accentText, fontWeight = FontWeight.SemiBold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                PantryStockStatus.FULL,
                PantryStockStatus.MEDIUM,
                PantryStockStatus.LOW,
                PantryStockStatus.OUT_OF_STOCK
            ).forEach { statusOption ->
                val isSelected = calculatedStatus == statusOption
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) selectedBg else neutralBg,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) selectedBorder else borderColor
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            selectedQty = targetQuantityForStatus(statusOption)
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = statusOption.label,
                            color = if (isSelected) accentText else primaryText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Text(
            text = "Quantidade em despensa (padrão ${item.safeStandard} ${item.unitSymbol}; pode ultrapassar):",
            color = primaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = neutralBg,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .size(46.dp)
                    .clickable {
                        selectedQty = (selectedQty - 1).coerceAtLeast(0)
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Diminuir quantidade",
                        tint = primaryText
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$selectedQty ${item.unitSymbol}",
                    color = primaryText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$calculatedPercentage% · ${calculatedStatus.label}",
                    color = accentText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = neutralBg,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .size(46.dp)
                    .clickable {
                        selectedQty += 1
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Aumentar quantidade",
                        tint = primaryText
                    )
                }
            }
        }

        Button(
            onClick = { onSaveQuantity(selectedQty) },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = IndigoBlueBar,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = "Salvar ($calculatedPercentage% · ${calculatedStatus.label})",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun NewStorageDialog(
    isDarkMode: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    val surfaceColor = if (isDarkMode) PantryDarkSurface else PureWhiteSurface
    val fieldBg = if (isDarkMode) PantryDarkChip else PureWhiteSurface
    val primaryText = if (isDarkMode) PantryDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) PantryDarkTextSecondary else TextSecondary
    val borderColor = if (isDarkMode) PantryDarkBorder else CardBorderColor

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = surfaceColor,
        title = {
            Text("Novo local de armazenamento", color = primaryText, fontWeight = FontWeight.Bold)
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nome do local") },
                placeholder = { Text("Ex.: Dispensa superior", color = secondaryText) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = fieldBg,
                    unfocusedContainerColor = fieldBg,
                    focusedBorderColor = IndigoBlueBar,
                    unfocusedBorderColor = borderColor,
                    focusedTextColor = primaryText,
                    unfocusedTextColor = primaryText,
                    focusedLabelColor = primaryText,
                    unfocusedLabelColor = secondaryText
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(name) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = IndigoBlueBar,
                    contentColor = Color.White
                )
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = secondaryText)
            }
        }
    )
}

@Composable
private fun NewPantryProductDialog(
    storages: List<StorageCategory>,
    availableAisles: List<String>,
    isDarkMode: Boolean,
    onDismiss: () -> Unit,
    onSave: (PantryItem) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var aisleName by remember { mutableStateOf("") }
    var unitSymbol by remember { mutableStateOf("un") }
    var standardText by remember { mutableStateOf("4") }
    var currentText by remember { mutableStateOf("0") }
    var unitPriceText by remember { mutableStateOf("") }
    var selectedStorage by remember { mutableStateOf(storages.firstOrNull()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val surfaceColor = if (isDarkMode) PantryDarkSurface else PureWhiteSurface
    val fieldBg = if (isDarkMode) PantryDarkChip else PureWhiteSurface
    val chipUnselected = if (isDarkMode) PantryDarkPurpleCard else LightPurpleCard
    val chipBorder = if (isDarkMode) PantryDarkPurpleBorder else LightPurpleBorder
    val primaryText = if (isDarkMode) PantryDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) PantryDarkTextSecondary else TextSecondary
    val borderColor = if (isDarkMode) PantryDarkBorder else CardBorderColor

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = fieldBg,
        unfocusedContainerColor = fieldBg,
        focusedBorderColor = IndigoBlueBar,
        unfocusedBorderColor = borderColor,
        focusedTextColor = primaryText,
        unfocusedTextColor = primaryText,
        focusedLabelColor = primaryText,
        unfocusedLabelColor = secondaryText
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = surfaceColor,
        title = {
            Text("Novo produto", color = primaryText, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        validationError = null
                    },
                    label = { Text("Nome do produto *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Local de armazenamento",
                    color = secondaryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(storages, key = { it.id }) { st ->
                        StorageFilterChip(
                            label = st.name,
                            selected = selectedStorage?.id == st.id,
                            unselectedColor = chipUnselected,
                            unselectedBorder = chipBorder,
                            textColor = primaryText,
                            onClick = { selectedStorage = st }
                        )
                    }
                }

                OutlinedTextField(
                    value = aisleName,
                    onValueChange = {
                        aisleName = it
                        validationError = null
                    },
                    label = { Text("Corredor *") },
                    placeholder = { Text("Ex.: Grãos e massas", color = secondaryText) },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (availableAisles.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(availableAisles, key = { it }) { aisle ->
                            StorageFilterChip(
                                label = aisle,
                                selected = aisleName.trim().equals(aisle, ignoreCase = true),
                                unselectedColor = chipUnselected,
                                unselectedBorder = chipBorder,
                                textColor = primaryText,
                                onClick = {
                                    aisleName = aisle
                                    validationError = null
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = standardText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) standardText = it },
                        label = { Text("Qtd padrão") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = currentText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) currentText = it },
                        label = { Text("Em estoque") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = unitSymbol,
                        onValueChange = { unitSymbol = it },
                        label = { Text("Unidade (un, pct, kg, L...)") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unitPriceText,
                        onValueChange = { raw ->
                            if (raw.all { c -> c.isDigit() || c == ',' || c == '.' || c == 'R' || c == '$' || c == ' ' }) {
                                unitPriceText = raw
                                validationError = null
                            }
                        },
                        label = { Text("Valor (R$)") },
                        placeholder = { Text("0,00", color = secondaryText) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }

                validationError?.let { msg ->
                    Text(
                        text = msg,
                        color = if (isDarkMode) Color(0xFFFF8A80) else AlertRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim()
                    val cleanAisle = aisleName.trim()
                    when {
                        cleanName.isEmpty() -> {
                            validationError = "Informe o nome do produto."
                        }
                        cleanAisle.isEmpty() -> {
                            validationError = "Selecione ou digite o corredor do produto."
                        }
                        else -> {
                            val chosen = selectedStorage ?: storages.firstOrNull()
                            ?: StorageCategory("armario_seco", "Armário seco")
                            val std = (standardText.toIntOrNull() ?: 1).coerceAtLeast(1)
                            val cur = (currentText.toIntOrNull() ?: 0).coerceAtLeast(0)
                            val parsedPrice = parsePantryUnitPrice(unitPriceText)
                            onSave(
                                PantryItem(
                                    id = "pantry_${System.currentTimeMillis()}",
                                    name = cleanName,
                                    aisleName = cleanAisle,
                                    storageId = chosen.id,
                                    storageName = chosen.name,
                                    unitSymbol = unitSymbol.trim().ifBlank { "un" },
                                    currentQuantity = cur,
                                    standardPurchaseQuantity = std,
                                    estimatedUnitPrice = parsedPrice
                                )
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = IndigoBlueBar,
                    contentColor = Color.White
                )
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = secondaryText)
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun PantryScreenPreview() {
    ListfyTheme {
        PantryScreen(
            storages = PantryMock.initialStorages(),
            items = PantryMock.initialItems(),
            selectedStorageId = null,
            selectedTab = 1,
            onPlusClick = {},
            onSelectStorage = {},
            onItemClick = {},
            onSelectTab = {}
        )
    }
}