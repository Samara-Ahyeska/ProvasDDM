@file:Suppress("SpellCheckingInspection")

package com.example.prova6.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prova6.data.ShoppingListMock
import com.example.prova6.model.MarketAisle
import com.example.prova6.model.MarketAisleCard
import com.example.prova6.model.NamedShoppingList
import com.example.prova6.model.ShoppingListItem
import com.example.prova6.model.ShoppingSection
import com.example.prova6.ui.theme.AlertRed
import com.example.prova6.ui.theme.CardBorderColor
import com.example.prova6.ui.theme.DividerSoft
import com.example.prova6.ui.theme.ForestGreen
import com.example.prova6.ui.theme.ListfyTheme
import com.example.prova6.ui.theme.TextPrimary
import com.example.prova6.ui.theme.TextSecondary
import java.util.Locale

private val CreamScreenBackground = Color(0xFFF6F3EB)
private val CreamTwoShadesDarkerItem = Color(0xFFE5DEC9)
private val SectionBandColor = Color(0xFFEDE8D8)
private val LightOrangeCard = Color(0xFFFCE8D2)
private val LightOrangeBorder = Color(0xFFF2CFA9)
private val LightOrangeIconCircle = Color(0xFFF7D7B5)
private val PurplishBlueBar = Color(0xFF4B49AC)
private val PurplishBlueActivePill = Color(0xFF39378C)
private val AmberStatusColor = Color(0xFFD89B00)

private val DarkScreenBg = Color(0xFF14131A)
private val DarkItemBg = Color(0xFF21202B)
private val DarkSectionBandBg = Color(0xFF1B1A24)
private val DarkActionCardBg = Color(0xFF2B2838)
private val DarkActionBorder = Color(0xFF433E58)
private val DarkActionCircle = Color(0xFF3B364E)
private val DarkTextPrimary = Color(0xFFF4F2FA)
private val DarkTextSecondary = Color(0xFFB6B2C8)
private val DarkDivider = Color(0xFF343242)

private data class ShoppingBottomTab(
    val label: String,
    val icon: ImageVector
)

private enum class ListMenuSheetMode {
    MENU,
    DELETE_ITEMS
}

private data class ProductLevelOption(
    val label: String,
    val percentageLabel: String,
    val dotColor: Color?
)

private fun formatListItemPrice(price: Double): String {
    val locale = Locale.forLanguageTag("pt-BR")
    return "R$ " + String.format(locale, "%.2f", price)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    allLists: List<NamedShoppingList>,
    activeList: NamedShoppingList,
    selectedTab: Int,
    extraAisles: List<MarketAisleCard> = emptyList(),
    isDarkMode: Boolean = false,
    onSelectList: (String) -> Unit,
    onCreateList: (nickname: String) -> Unit,
    onRenameList: (listId: String, newNickname: String) -> Unit,
    onDeleteList: (listId: String) -> Unit,
    onDeleteProductFromList: (listId: String, itemId: String) -> Unit,
    onOpenManualModal: () -> Unit,
    onOpenAisles: () -> Unit,
    onCreateNewAisle: (aisleName: String) -> Unit = {},
    onToggleItemChecked: (String) -> Unit,
    onSelectTab: (Int) -> Unit
) {
    var sheetMode by remember { mutableStateOf<ListMenuSheetMode?>(null) }

    val screenBg = if (isDarkMode) DarkScreenBg else CreamScreenBackground
    val primaryText = if (isDarkMode) DarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) DarkTextSecondary else TextSecondary
    val sectionBandBg = if (isDarkMode) DarkSectionBandBg else SectionBandColor
    val uncheckedItemBg = if (isDarkMode) DarkItemBg else CreamTwoShadesDarkerItem
    val actionCardBg = if (isDarkMode) DarkActionCardBg else LightOrangeCard
    val actionCardBorder = if (isDarkMode) DarkActionBorder else LightOrangeBorder
    val actionCircleBg = if (isDarkMode) DarkActionCircle else LightOrangeIconCircle
    val dividerColor = if (isDarkMode) DarkDivider else DividerSoft

    val bottomTabs = listOf(
        ShoppingBottomTab("Início", Icons.Rounded.Home),
        ShoppingBottomTab("Despensa", Icons.Rounded.Inventory2),
        ShoppingBottomTab("Lista", Icons.AutoMirrored.Rounded.FormatListBulleted),
        ShoppingBottomTab("Métricas", Icons.Rounded.QueryStats),
        ShoppingBottomTab("Carrinho", Icons.Rounded.ShoppingCart)
    )

    val summary = activeList.summary

    Scaffold(
        containerColor = screenBg,
        topBar = {
            Surface(
                color = PurplishBlueBar,
                shape = RectangleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Lista de compras",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = PurplishBlueBar,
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
                            indicatorColor = PurplishBlueActivePill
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
            contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp)
        ) {
            item {
                Text(
                    text = "${summary.totalItemsCount} itens · estimativa ${summary.formattedEstimatedTotal()}",
                    color = primaryText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShoppingActionCard(
                        title = "Item avulso",
                        subtitle = "Peso, volume ou un.",
                        icon = Icons.Rounded.AddShoppingCart,
                        cardColor = actionCardBg,
                        borderColor = actionCardBorder,
                        circleColor = actionCircleBg,
                        titleColor = primaryText,
                        subtitleColor = secondaryText,
                        onClick = onOpenManualModal,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    ShoppingActionCard(
                        title = "Lista",
                        subtitle = "Excluir item ou corredores",
                        icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                        cardColor = actionCardBg,
                        borderColor = actionCardBorder,
                        circleColor = actionCircleBg,
                        titleColor = primaryText,
                        subtitleColor = secondaryText,
                        onClick = { sheetMode = ListMenuSheetMode.MENU },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (summary.sections.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Nenhum produto nesta lista ainda.\nUse Item avulso ou Lista para adicionar.",
                            color = secondaryText,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                summary.sections.forEach { section ->
                    item(key = "header_${activeList.id}_${section.id}") {
                        ShoppingSectionHeader(
                            section = section,
                            backgroundColor = sectionBandBg,
                            isDarkMode = isDarkMode
                        )
                    }

                    section.items.forEachIndexed { index, item ->
                        item(key = "item_${activeList.id}_${item.id}") {
                            ShoppingListItemRow(
                                item = item,
                                checkedBgColor = screenBg,
                                uncheckedBgColor = uncheckedItemBg,
                                primaryTextColor = primaryText,
                                secondaryTextColor = secondaryText,
                                onClick = { onToggleItemChecked(item.id) }
                            )
                            if (index < section.items.lastIndex) {
                                HorizontalDivider(
                                    color = dividerColor,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    sheetMode?.let { currentMode ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { sheetMode = null },
            sheetState = sheetState,
            containerColor = screenBg,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            when (currentMode) {
                ListMenuSheetMode.MENU -> {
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
                            Text(
                                text = "Lista",
                                color = primaryText,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { sheetMode = null }) {
                                Text(
                                    text = "Fechar",
                                    color = if (isDarkMode) Color(0xFFB7B2FF) else PurplishBlueBar,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        ListSheetOptionRow(
                            title = "Excluir item da lista",
                            subtitle = "Remover produtos desta lista de compras",
                            icon = Icons.Rounded.DeleteOutline,
                            cardColor = actionCardBg,
                            borderColor = actionCardBorder,
                            circleColor = actionCircleBg,
                            titleColor = primaryText,
                            subtitleColor = secondaryText,
                            onClick = { sheetMode = ListMenuSheetMode.DELETE_ITEMS }
                        )

                        ListSheetOptionRow(
                            title = "Visualizar corredores",
                            subtitle = "Abrir tela de corredores e escolher produtos",
                            icon = Icons.Rounded.Storefront,
                            cardColor = actionCardBg,
                            borderColor = actionCardBorder,
                            circleColor = actionCircleBg,
                            titleColor = primaryText,
                            subtitleColor = secondaryText,
                            onClick = {
                                sheetMode = null
                                onOpenAisles()
                            }
                        )
                    }
                }

                ListMenuSheetMode.DELETE_ITEMS -> {
                    val flatItems = activeList.summary.sections.flatMap { it.items }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Excluir item",
                                color = primaryText,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { sheetMode = ListMenuSheetMode.MENU }) {
                                Text(
                                    text = "Voltar",
                                    color = if (isDarkMode) Color(0xFFB7B2FF) else PurplishBlueBar,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (flatItems.isEmpty()) {
                            Text(
                                text = "Não há itens nesta lista para excluir.",
                                color = secondaryText,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            flatItems.forEach { product ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = uncheckedItemBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = product.name,
                                                color = primaryText,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${product.quantityLabel} · ${formatListItemPrice(product.estimatedPrice)}",
                                                color = secondaryText,
                                                fontSize = 12.sp
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                onDeleteProductFromList(activeList.id, product.id)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Excluir ${product.name}",
                                                tint = if (isDarkMode) Color(0xFFFF8A80) else AlertRed
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ListSheetOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    cardColor: Color,
    borderColor: Color,
    circleColor: Color,
    titleColor: Color,
    subtitleColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(circleColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = titleColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = titleColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = subtitleColor,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun ShoppingActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    cardColor: Color,
    borderColor: Color,
    circleColor: Color,
    titleColor: Color,
    subtitleColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(circleColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = titleColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    color = titleColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = subtitleColor,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ShoppingSectionHeader(
    section: ShoppingSection,
    backgroundColor: Color,
    isDarkMode: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = section.title,
            color = if (isDarkMode) Color(0xFF6AD49E) else ForestGreen,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ShoppingListItemRow(
    item: ShoppingListItem,
    checkedBgColor: Color,
    uncheckedBgColor: Color,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    onClick: () -> Unit
) {
    val rowBg = if (item.isChecked) checkedBgColor else uncheckedBgColor

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.name,
                color = if (item.isChecked) secondaryTextColor else primaryTextColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.originLabel,
                color = secondaryTextColor,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.quantityLabel,
                color = secondaryTextColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = formatListItemPrice(item.estimatedPrice),
                color = if (item.isChecked) secondaryTextColor else primaryTextColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManualItemBottomSheetContent(
    initialName: String = "",
    extraAisles: List<MarketAisleCard> = emptyList(),
    isDarkMode: Boolean = false,
    onCancel: () -> Unit,
    onConfirm: (name: String, aisle: MarketAisle, quantityLabel: String, estimatedPrice: Double) -> Unit
) {
    val sheetBg = if (isDarkMode) DarkScreenBg else CreamScreenBackground
    val fieldBg = if (isDarkMode) DarkItemBg else Color.White
    val primaryText = if (isDarkMode) DarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) DarkTextSecondary else TextSecondary
    val borderColor = if (isDarkMode) DarkDivider else CardBorderColor
    val selectedCardBg = if (isDarkMode) DarkActionCardBg else LightOrangeCard
    val accentLinkColor = if (isDarkMode) Color(0xFFB7B2FF) else PurplishBlueBar

    val homeSpaces: List<String> = remember {
        listOf("Geladeira", "Armário Seco", "Balcão", "Banheiro", "Lavanderia")
    }
    val marketAisles: List<String> = remember(extraAisles) {
        val base = listOf(
            "Hortifrúti / Feira",
            "Padaria & Matinais",
            "Frios & Laticínios",
            "Mercearia Seca",
            "Bebidas",
            "Higiene & Limpeza"
        )
        val customNames = extraAisles.map { it.name }.filterNot { custom ->
            base.any { it.equals(custom, ignoreCase = true) }
        }
        base + customNames
    }
    val levelOptions: List<ProductLevelOption> = remember {
        listOf(
            ProductLevelOption("Cheio", "100%", ForestGreen),
            ProductLevelOption("Médio", "50%", AmberStatusColor),
            ProductLevelOption("Baixo", "25%", AlertRed),
            ProductLevelOption("Esgotado", "0%", null)
        )
    }

    var name by remember(initialName) { mutableStateOf(initialName) }
    var selectedSpace by remember { mutableStateOf(homeSpaces.first()) }
    var selectedMarketAisleName by remember { mutableStateOf(marketAisles.first()) }
    var selectedLevelIndex by remember { mutableIntStateOf(0) }
    var standardQty by remember { mutableIntStateOf(2) }
    var priceText by remember { mutableStateOf("") }

    val parsedPrice: Double = priceText
        .replace("R$", "", ignoreCase = true)
        .replace(",", ".")
        .trim()
        .toDoubleOrNull()
        ?.coerceAtLeast(0.0) ?: 0.0

    val resolvedMarketAisle: MarketAisle = remember(selectedMarketAisleName) {
        val cleanUpper = selectedMarketAisleName.uppercase()
        MarketAisle.all.firstOrNull {
            it.label.equals(selectedMarketAisleName, ignoreCase = true)
        } ?: MarketAisle(
            id = selectedMarketAisleName.lowercase().replace(Regex("[^a-z0-9]+"), "_"),
            label = selectedMarketAisleName,
            sectionHeaderTitle = { count -> "$cleanUpper · $count" }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(sheetBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Novo produto",
                color = primaryText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onCancel) {
                Text(
                    text = "Cancelar",
                    color = accentLinkColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Text(
            text = "Nome",
            color = primaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = {
                Text(text = "Ex.: Iogurte natural", color = secondaryText, fontSize = 14.sp)
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = fieldBg,
                unfocusedContainerColor = fieldBg,
                focusedBorderColor = PurplishBlueBar,
                unfocusedBorderColor = borderColor,
                focusedTextColor = primaryText,
                unfocusedTextColor = primaryText,
                focusedLabelColor = primaryText,
                unfocusedLabelColor = secondaryText
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Ambiente (onde fica em casa)",
            color = primaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(homeSpaces) { space ->
                val isSelected = selectedSpace == space
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) PurplishBlueBar else fieldBg,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) PurplishBlueBar else borderColor
                    ),
                    modifier = Modifier.clickable { selectedSpace = space }
                ) {
                    Text(
                        text = space,
                        color = if (isSelected) Color.White else primaryText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Text(
            text = "Corredor do mercado",
            color = primaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            marketAisles.forEach { aisleLabel ->
                val isSelected = selectedMarketAisleName == aisleLabel
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) PurplishBlueBar else fieldBg,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) PurplishBlueBar else borderColor
                    ),
                    modifier = Modifier.clickable { selectedMarketAisleName = aisleLabel }
                ) {
                    Text(
                        text = aisleLabel,
                        color = if (isSelected) Color.White else primaryText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Text(
            text = "Nível atual",
            color = primaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            levelOptions.forEachIndexed { index, option ->
                val isSelected = selectedLevelIndex == index
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) selectedCardBg else fieldBg,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) PurplishBlueBar else borderColor
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedLevelIndex = index }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (option.dotColor != null) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(option.dotColor)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, secondaryText, CircleShape)
                            )
                        }
                        Text(
                            text = option.label,
                            color = primaryText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = option.percentageLabel,
                            color = secondaryText,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Qtd. padrão de compra",
                    color = primaryText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = fieldBg,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .size(36.dp)
                            .clickable {
                                if (standardQty > 1) standardQty -= 1
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Diminuir quantidade",
                                tint = primaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = "$standardQty un",
                        color = primaryText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        shape = CircleShape,
                        color = fieldBg,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { standardQty += 1 }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Aumentar quantidade",
                                tint = primaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Preço estimado (R$)",
                    color = primaryText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    placeholder = { Text("0,00", color = secondaryText, fontSize = 14.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = fieldBg,
                        unfocusedContainerColor = fieldBg,
                        focusedBorderColor = PurplishBlueBar,
                        unfocusedBorderColor = borderColor,
                        focusedTextColor = primaryText,
                        unfocusedTextColor = primaryText,
                        focusedLabelColor = primaryText,
                        unfocusedLabelColor = secondaryText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                val cleanName = name.trim()
                if (cleanName.isNotEmpty()) {
                    onConfirm(
                        cleanName,
                        resolvedMarketAisle,
                        "$standardQty un",
                        parsedPrice
                    )
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PurplishBlueBar,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = "Adicionar item",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ShoppingListScreenPreview() {
    ListfyTheme {
        val sampleList = NamedShoppingList(
            id = "list_1",
            nickname = "Principal",
            summary = ShoppingListMock.initialSummary()
        )
        ShoppingListScreen(
            allLists = listOf(sampleList),
            activeList = sampleList,
            selectedTab = 2,
            onSelectList = {},
            onCreateList = {},
            onRenameList = { _, _ -> },
            onDeleteList = {},
            onDeleteProductFromList = { _, _ -> },
            onOpenManualModal = {},
            onOpenAisles = {},
            onToggleItemChecked = {},
            onSelectTab = {}
        )
    }
}