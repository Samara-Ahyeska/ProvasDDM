@file:JvmName("ListfyNavGraphKt")
@file:Suppress("SpellCheckingInspection")

package com.example.prova6.ui.navigation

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.prova6.repository.AuthRepository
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

private val CreamBg = Color(0xFFF6F3EB)
private val DarkBg = Color(0xFF14131A)
private val DarkCardBg = Color(0xFF21202B)
private val DarkTextPri = Color(0xFFF4F2FA)
private val DarkTextSec = Color(0xFFB6B2C8)
private val NavBlueBar = Color(0xFF4B49AC)

private fun buildCustomAisleCard(aisleName: String): MarketAisleCard {
    val clean = aisleName.trim()
    return MarketAisleCard(
        id = "aisle_${System.currentTimeMillis()}",
        name = clean,
        description = "Corredor personalizado.",
        group = AisleGroup.FOOD_AND_DRINKS
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListfyNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val authRepository: AuthRepository = remember(context) {
        AuthRepository(context.applicationContext)
    }
    val themePrefs: ThemePreferencesDataSource = remember(context) {
        ThemePreferencesDataSource(context.applicationContext)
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
                    summary = ShoppingListMock.initialSummary()
                )
            )
        )
    }
    var activeListId by remember { mutableStateOf(namedLists.first().id) }
    var pantryItems by remember { mutableStateOf(PantryMock.initialItems()) }
    var aislesList by remember { mutableStateOf(AislesMock.initialAisles()) }
    var isManualModalOpen by remember { mutableStateOf(false) }
    var pendingTabIndex by remember { mutableStateOf<Int?>(null) }

    val activeList: NamedShoppingList = remember(namedLists, activeListId) {
        namedLists.firstOrNull { list -> list.id == activeListId } ?: namedLists.first()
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

    val updateActiveListSummary: ((ShoppingListSummary) -> ShoppingListSummary) -> Unit = { transform ->
        namedLists = namedLists.map { list: NamedShoppingList ->
            if (list.id == activeList.id) {
                list.copy(summary = transform(list.summary))
            } else {
                list
            }
        }
    }

    val createCustomAisle: (String) -> Unit = { aisleName ->
        val clean = aisleName.trim()
        if (clean.isNotEmpty() && aislesList.none { it.name.equals(clean, ignoreCase = true) }) {
            aislesList = aislesList + buildCustomAisleCard(clean)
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

        val targetItem = updatedItems.firstOrNull { it.id == itemId }
        if (targetItem != null) {
            val autoOrigin = "Despensa · ${targetItem.storageName}"
            updateActiveListSummary { currentSummary ->
                if (targetItem.needsRestock) {
                    val alreadyInList = currentSummary.sections.any { sec ->
                        sec.items.any { it.name.equals(targetItem.name, ignoreCase = true) }
                    }
                    if (!alreadyInList) {
                        val newListItem = ShoppingListItem(
                            id = "pantry_${targetItem.id}",
                            name = targetItem.name,
                            originLabel = autoOrigin,
                            quantityLabel = targetItem.formattedQuantity(),
                            estimatedPrice = targetItem.estimatedUnitPrice
                        )
                        val secIndex = currentSummary.sections.indexOfFirst {
                            it.title.startsWith(targetItem.aisleName.uppercase())
                        }
                        val nextSections = if (secIndex >= 0) {
                            currentSummary.sections.mapIndexed { idx, sec ->
                                if (idx == secIndex) {
                                    val nextCount = sec.totalCount + 1
                                    sec.copy(
                                        title = "${targetItem.aisleName.uppercase()} · $nextCount",
                                        totalCount = nextCount,
                                        items = sec.items + newListItem
                                    )
                                } else sec
                            }
                        } else {
                            currentSummary.sections + ShoppingSection(
                                id = "sec_${targetItem.id}",
                                title = "${targetItem.aisleName.uppercase()} · 1",
                                totalCount = 1,
                                items = listOf(newListItem)
                            )
                        }
                        val allItems = nextSections.flatMap { it.items }
                        currentSummary.copy(
                            totalItemsCount = allItems.size,
                            estimatedTotal = allItems.sumOf { it.estimatedPrice },
                            sections = nextSections
                        )
                    } else {
                        currentSummary
                    }
                } else {
                    val removedCount = currentSummary.sections
                        .flatMap { it.items }
                        .count { it.name.equals(targetItem.name, ignoreCase = true) }

                    if (removedCount > 0) {
                        val filteredSections = currentSummary.sections.mapNotNull { sec ->
                            val remaining = sec.items.filterNot {
                                it.name.equals(targetItem.name, ignoreCase = true)
                            }
                            if (remaining.isEmpty()) null
                            else sec.copy(
                                title = "${sec.title.substringBefore(" · ")} · ${remaining.size}",
                                totalCount = remaining.size,
                                items = remaining
                            )
                        }
                        val allRemaining = filteredSections.flatMap { it.items }
                        currentSummary.copy(
                            totalItemsCount = allRemaining.size,
                            estimatedTotal = allRemaining.sumOf { it.estimatedPrice },
                            sections = filteredSections
                        )
                    } else {
                        currentSummary
                    }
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
                val existingIndex = currentSummary.sections.indexOfFirst { it.id == aisle.id }
                val updatedSections = if (existingIndex >= 0) {
                    currentSummary.sections.mapIndexed { idx, section ->
                        if (idx == existingIndex) {
                            val nextCount = section.totalCount + 1
                            section.copy(
                                title = aisle.sectionHeaderTitle(nextCount),
                                totalCount = nextCount,
                                items = section.items + newItem
                            )
                        } else section
                    }
                } else {
                    currentSummary.sections + ShoppingSection(
                        id = aisle.id,
                        title = aisle.sectionHeaderTitle(1),
                        totalCount = 1,
                        items = listOf(newItem)
                    )
                }

                val allItems = updatedSections.flatMap { it.items }
                currentSummary.copy(
                    totalItemsCount = allItems.size,
                    estimatedTotal = allItems.sumOf { it.estimatedPrice },
                    sections = updatedSections
                )
            }
            isManualModalOpen = false
            returnToListView()
        }
    }

    val addProductFromAisle: (MarketAisleCard, AisleProductTemplate) -> Unit = { aisle, product ->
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
                it.id == aisle.id || it.title.startsWith("$secTitleUpper ·")
            }
            val updatedSections = if (existingIndex >= 0) {
                currentSummary.sections.mapIndexed { idx, section ->
                    if (idx == existingIndex) {
                        val nextCount = section.totalCount + 1
                        section.copy(
                            title = "$secTitleUpper · $nextCount",
                            totalCount = nextCount,
                            items = section.items + newItem
                        )
                    } else section
                }
            } else {
                currentSummary.sections + ShoppingSection(
                    id = aisle.id,
                    title = "$secTitleUpper · 1",
                    totalCount = 1,
                    items = listOf(newItem)
                )
            }

            val allItems = updatedSections.flatMap { it.items }
            currentSummary.copy(
                totalItemsCount = allItems.size,
                estimatedTotal = allItems.sumOf { it.estimatedPrice },
                sections = updatedSections
            )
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
                isDarkMode = isDarkMode,
                onUpdatePantryItemQuantity = syncPantryItemWithShoppingList,
                onNavigateToTab = navigateToBottomTab
            )
        }

        composable(ListfyRoutes.SHOPPING_LIST) {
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
                    namedLists = namedLists + newList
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
                                if (kept.isEmpty()) {
                                    null
                                } else {
                                    section.copy(
                                        title = "${section.title.substringBefore(" · ")} · ${kept.size}",
                                        totalCount = kept.size,
                                        items = kept
                                    )
                                }
                            }
                            val allRemainingItems = updatedSections.flatMap { it.items }
                            list.copy(
                                summary = list.summary.copy(
                                    totalItemsCount = allRemainingItems.size,
                                    estimatedTotal = allRemainingItems.sumOf { it.estimatedPrice },
                                    sections = updatedSections
                                )
                            )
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
                            section.copy(
                                items = section.items.map { item ->
                                    if (item.id == itemId) item.copy(isChecked = !item.isChecked) else item
                                }
                            )
                        }
                        currentSummary.copy(sections = updatedSections)
                    }
                },
                onSelectTab = navigateToBottomTab
            )
        }

        composable(ListfyRoutes.AISLES) {
            AislesRoute(
                aisles = aislesList,
                isDarkMode = isDarkMode,
                onCreateAisle = createCustomAisle,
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

                    pantryItems = pantryItems.map { pantryItem: PantryItem ->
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

                    updateActiveListSummary { currentSummary: ShoppingListSummary ->
                        val updatedSections: List<ShoppingSection> = currentSummary.sections.mapNotNull { sec: ShoppingSection ->
                            val remaining: List<ShoppingListItem> = sec.items.filterNot { item: ShoppingListItem ->
                                item.id in checkedIds
                            }
                            if (remaining.isEmpty()) {
                                null
                            } else {
                                sec.copy(
                                    title = "${sec.title.substringBefore(" · ")} · ${remaining.size}",
                                    totalCount = remaining.size,
                                    items = remaining
                                )
                            }
                        }
                        val allRemaining: List<ShoppingListItem> = updatedSections.flatMap { sec: ShoppingSection ->
                            sec.items
                        }
                        currentSummary.copy(
                            totalItemsCount = allRemaining.size,
                            estimatedTotal = allRemaining.sumOf { item: ShoppingListItem -> item.estimatedPrice },
                            sections = updatedSections
                        )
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