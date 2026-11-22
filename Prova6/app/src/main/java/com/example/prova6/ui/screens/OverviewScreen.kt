@file:Suppress("SpellCheckingInspection")

package com.example.prova6.ui.screens

import android.content.res.Configuration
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prova6.model.NextPurchaseSchedule
import com.example.prova6.model.OverviewUiState
import com.example.prova6.model.PantryItem
import com.example.prova6.model.PantryStockStatus
import com.example.prova6.model.RestockProduct
import com.example.prova6.model.ShoppingSection
import com.example.prova6.model.StockStatus
import com.example.prova6.repository.AuthRepository
import com.example.prova6.repository.OverviewRepository
import com.example.prova6.ui.theme.AlertRed
import com.example.prova6.ui.theme.CardBorderColor
import com.example.prova6.ui.theme.DividerSoft
import com.example.prova6.ui.theme.ForestGreen
import com.example.prova6.ui.theme.TextPrimary
import com.example.prova6.ui.theme.TextSecondary
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CreamBackground = Color(0xFFF6F3EB)
private val GrayCardSurface = Color(0xFFECEAE4)
private val GrayBadgeSurface = Color(0xFFE0DDD5)
private val PureWhiteCard = Color(0xFFFFFFFF)
private val NavbarBlue = Color(0xFF4B49AC)
private val NavbarBlueActivePill = Color(0xFF39378C)
private val SoftTint = Color(0xFFE7F2EC)

private val DarkBackground = Color(0xFF14131A)
private val DarkCardSurface = Color(0xFF21202B)
private val DarkBadgeSurface = Color(0xFF2E2C3B)
private val DarkTextPrimary = Color(0xFFF4F2FA)
private val DarkTextSecondary = Color(0xFFB6B2C8)
private val DarkDivider = Color(0xFF343242)

private data class OverviewBottomTab(
    val label: String,
    val icon: ImageVector
)

private fun PantryItem.toRestockProduct(): RestockProduct {
    return RestockProduct(
        id = id,
        name = name,
        aisleName = aisleName,
        location = "$storageName · ${formattedQuantity()}",
        currentQuantity = safeCurrentQuantity,
        standardPurchaseQuantity = safeStandard,
        unitSymbol = unitSymbol,
        estimatedUnitPrice = estimatedUnitPrice
    )
}

private fun extractNicknameOnly(rawNickname: String): String {
    return rawNickname
        .trim()
        .substringBefore(",")
        .trim()
}

private fun buildNicknameGreeting(rawGreeting: String, rawNickname: String): String {
    val cleanGreeting = rawGreeting.trim().removeSuffix("!").trim()
    val periodPrefix = cleanGreeting.substringBefore(",").trim().ifEmpty { cleanGreeting }
    val nicknameOnly = extractNicknameOnly(rawNickname)

    return if (nicknameOnly.isNotEmpty()) {
        "$periodPrefix, $nicknameOnly!"
    } else {
        "$periodPrefix!"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverviewRoute(
    repository: OverviewRepository = remember { OverviewRepository() },
    externalShoppingCount: Int? = null,
    externalEstimatedSpend: Double? = null,
    pantryItems: List<PantryItem>? = null,
    shoppingSections: List<ShoppingSection>? = null,
    isDarkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onNavigateToTab: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val authRepository = remember(context) { AuthRepository(context.applicationContext) }

    var uiState by remember(repository) { mutableStateOf(repository.getOverviewState()) }
    var isDatePickerOpen by remember { mutableStateOf(false) }
    var selectedProductForDetail by remember { mutableStateOf<RestockProduct?>(null) }

    val savedNickname: String = remember(authRepository, isDatePickerOpen, selectedProductForDetail) {
        extractNicknameOnly(authRepository.getSavedNickname())
    }

    val effectiveShoppingCount = externalShoppingCount ?: uiState.shoppingListCount
    val effectiveSpend = externalEstimatedSpend ?: uiState.nextPurchase.estimatedTotalSpend
    val manualItems = uiState.manualItemsCount.coerceAtMost(effectiveShoppingCount)
    val autoItems = (effectiveShoppingCount - manualItems).coerceAtLeast(0)

    val derivedRestockProducts: List<RestockProduct> = remember(pantryItems, shoppingSections, uiState.restockProducts) {
        if (pantryItems != null) {
            val activeListNames = shoppingSections
                ?.flatMap { it.items }
                ?.map { it.name.trim().lowercase() }
                ?.toSet()
                .orEmpty()

            pantryItems
                .filter { item ->
                    val isRestockable = item.status == PantryStockStatus.OUT_OF_STOCK ||
                            item.status == PantryStockStatus.LOW ||
                            item.percentage <= 0
                    val stillInActiveList = item.name.trim().lowercase() in activeListNames && item.safeCurrentQuantity <= 0
                    isRestockable || stillInActiveList
                }
                .map { it.toRestockProduct() }
        } else {
            uiState.restockProducts.filter { it.needsRestock }
        }
    }

    val syncedState = remember(uiState, effectiveShoppingCount, effectiveSpend, autoItems, manualItems, derivedRestockProducts) {
        uiState.copy(
            shoppingListCount = effectiveShoppingCount,
            automaticItemsCount = autoItems,
            manualItemsCount = manualItems,
            criticalLowCount = derivedRestockProducts.count { it.status == StockStatus.LOW },
            outOfStockCount = derivedRestockProducts.count { it.status == StockStatus.OUT_OF_STOCK },
            restockProducts = derivedRestockProducts,
            nextPurchase = uiState.nextPurchase.copy(
                shoppingListItemsCount = effectiveShoppingCount,
                automaticItemsCount = autoItems,
                manualItemsCount = manualItems,
                estimatedTotalSpend = effectiveSpend
            )
        )
    }

    OverviewScreen(
        state = syncedState,
        visibleRestockItems = derivedRestockProducts,
        selectedTab = 0,
        userNickname = savedNickname,
        isDarkMode = isDarkMode,
        onProfileClick = onProfileClick,
        onToggleDarkMode = onToggleDarkMode,
        onOpenDatePicker = { isDatePickerOpen = true },
        onProductClick = { selectedProductForDetail = it },
        onSelectTab = onNavigateToTab
    )

    if (isDatePickerOpen) {
        HybridDatePickerDialog(
            initialDateMillis = syncedState.nextPurchase.scheduledDateMillis,
            onDismiss = { isDatePickerOpen = false },
            onConfirm = { selectedMillis ->
                uiState = uiState.copy(
                    nextPurchase = uiState.nextPurchase.copy(
                        scheduledDateMillis = selectedMillis
                    )
                )
                isDatePickerOpen = false
            }
        )
    }

    selectedProductForDetail?.let { product ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedProductForDetail = null },
            sheetState = sheetState,
            containerColor = if (isDarkMode) DarkCardSurface else PureWhiteCard,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            RestockProductDetailSheet(
                product = product,
                isDarkMode = isDarkMode,
                onClose = { selectedProductForDetail = null }
            )
        }
    }
}

@Composable
fun OverviewScreen(
    state: OverviewUiState,
    visibleRestockItems: List<RestockProduct>,
    selectedTab: Int,
    userNickname: String = "",
    isDarkMode: Boolean = false,
    onProfileClick: () -> Unit,
    onToggleDarkMode: () -> Unit = {},
    onOpenDatePicker: () -> Unit,
    onProductClick: (RestockProduct) -> Unit,
    onSelectTab: (Int) -> Unit
) {
    val bottomTabs = listOf(
        OverviewBottomTab("Início", Icons.Rounded.Home),
        OverviewBottomTab("Despesa", Icons.Rounded.Inventory2),
        OverviewBottomTab("Lista", Icons.AutoMirrored.Rounded.FormatListBulleted),
        OverviewBottomTab("Métricas", Icons.Rounded.QueryStats),
        OverviewBottomTab("Mod. Mercado", Icons.Rounded.ShoppingCart)
    )

    val screenBg = if (isDarkMode) DarkBackground else CreamBackground
    val cardBg = if (isDarkMode) DarkCardSurface else GrayCardSurface
    val elevatedCardBg = if (isDarkMode) DarkCardSurface else PureWhiteCard
    val badgeBg = if (isDarkMode) DarkBadgeSurface else GrayBadgeSurface
    val primaryText = if (isDarkMode) DarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) DarkTextSecondary else TextSecondary
    val borderColor = if (isDarkMode) DarkDivider else CardBorderColor
    val dividerColor = if (isDarkMode) DarkDivider else DividerSoft

    val greetingText = remember(state, userNickname) {
        buildNicknameGreeting(
            rawGreeting = state.timeGreeting(),
            rawNickname = userNickname
        )
    }

    Scaffold(
        containerColor = screenBg,
        topBar = {
            Surface(
                color = NavbarBlue,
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
                        text = "Visão geral",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HeaderCircleAction(
                            icon = Icons.Rounded.Person,
                            contentDescription = "Perfil",
                            onClick = onProfileClick
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        HeaderCircleAction(
                            icon = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (isDarkMode) "Modo claro" else "Modo escuro",
                            onClick = onToggleDarkMode
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = NavbarBlue,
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
                            indicatorColor = NavbarBlueActivePill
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = greetingText,
                    color = primaryText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMetricCard(
                        value = state.shoppingListCount.toString(),
                        label = "Na lista",
                        accentColor = ForestGreen,
                        cardColor = cardBg,
                        labelColor = secondaryText,
                        borderColor = borderColor,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        value = state.criticalLowCount.toString(),
                        label = "Baixo",
                        accentColor = AlertRed,
                        cardColor = cardBg,
                        labelColor = secondaryText,
                        borderColor = borderColor,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        value = state.outOfStockCount.toString(),
                        label = "Esgotados",
                        accentColor = secondaryText,
                        cardColor = cardBg,
                        labelColor = secondaryText,
                        borderColor = borderColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                NextPurchaseCard(
                    schedule = state.nextPurchase,
                    cardColor = elevatedCardBg,
                    primaryText = primaryText,
                    secondaryText = secondaryText,
                    borderColor = borderColor,
                    dateChipBg = if (isDarkMode) DarkBadgeSurface else CreamBackground,
                    onOpenDatePicker = onOpenDatePicker,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                RestockSectionCard(
                    items = visibleRestockItems,
                    cardColor = cardBg,
                    badgeColor = badgeBg,
                    primaryText = primaryText,
                    secondaryText = secondaryText,
                    borderColor = borderColor,
                    dividerColor = dividerColor,
                    onProductClick = onProductClick,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun HeaderCircleAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.18f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SummaryMetricCard(
    value: String,
    label: String,
    accentColor: Color,
    cardColor: Color,
    labelColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = accentColor,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = labelColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun NextPurchaseCard(
    schedule: NextPurchaseSchedule,
    cardColor: Color,
    primaryText: Color,
    secondaryText: Color,
    borderColor: Color,
    dateChipBg: Color,
    onOpenDatePicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheduledDateText = schedule.formattedScheduledDate()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Próxima compra (estimativa)",
                    color = secondaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftTint,
                    modifier = Modifier.clickable(onClick = onOpenDatePicker)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Selecionar data no calendário",
                            tint = ForestGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (scheduledDateText == null) "Calendário" else "Alterar data",
                            color = ForestGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = schedule.formattedSpend(),
                color = primaryText,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${schedule.shoppingListItemsCount} itens na lista · ${schedule.automaticItemsCount} automáticos, ${schedule.manualItemsCount} avulsos",
                color = secondaryText,
                fontSize = 13.sp
            )

            if (scheduledDateText != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = dateChipBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Dia previsto: $scheduledDateText",
                        color = primaryText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HybridDatePickerDialog(
    initialDateMillis: Long?,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current
    val ptLocale = remember { Locale.forLanguageTag("pt-BR") }

    val localizedContext = remember(baseContext, baseConfig, ptLocale) {
        val config = Configuration(baseConfig).apply {
            setLocale(ptLocale)
        }
        baseContext.createConfigurationContext(config)
    }

    val initialLocalDate = remember(initialDateMillis) {
        if (initialDateMillis != null) {
            Instant.ofEpochMilli(initialDateMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
        } else {
            LocalDate.now()
        }
    }

    val initialUtcMillis = remember(initialLocalDate) {
        initialLocalDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)
    var rawDigits by remember {
        mutableStateOf(initialLocalDate.format(DateTimeFormatter.ofPattern("ddMMyyyy")))
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(datePickerState.selectedDateMillis) {
        datePickerState.selectedDateMillis?.let { utcMillis ->
            val pickedDate = Instant.ofEpochMilli(utcMillis)
                .atZone(ZoneOffset.UTC)
                .toLocalDate()
            val formattedDigits = pickedDate.format(DateTimeFormatter.ofPattern("ddMMyyyy"))
            if (formattedDigits != rawDigits) {
                rawDigits = formattedDigits
                errorMessage = null
            }
        }
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration
    ) {
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                Button(
                    onClick = {
                        val parsedDate = parseDigitsToLocalDate(rawDigits)
                        if (parsedDate == null) {
                            errorMessage = "Digite uma data válida no formato DD/MM/AAAA (ex.: 12/12/2026)."
                            return@Button
                        }
                        val localMillis = parsedDate
                            .atStartOfDay(ZoneId.systemDefault())
                            .toInstant()
                            .toEpochMilli()
                        onConfirm(localMillis)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavbarBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text("Confirmar", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = rawDigits,
                        onValueChange = { input ->
                            val digitsOnly = input.filter { it.isDigit() }.take(8)
                            rawDigits = digitsOnly
                            errorMessage = null

                            if (digitsOnly.length == 8) {
                                parseDigitsToLocalDate(digitsOnly)?.let { validDate ->
                                    datePickerState.selectedDateMillis = validDate
                                        .atStartOfDay(ZoneOffset.UTC)
                                        .toInstant()
                                        .toEpochMilli()
                                }
                            }
                        },
                        label = { Text("Digitar data (DD/MM/AAAA)") },
                        placeholder = { Text("12/12/2026") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.EditCalendar,
                                contentDescription = null,
                                tint = NavbarBlue
                            )
                        },
                        visualTransformation = DateSlashVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NavbarBlue,
                            unfocusedBorderColor = CardBorderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = AlertRed,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                DatePicker(
                    state = datePickerState,
                    showModeToggle = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun parseDigitsToLocalDate(digits: String): LocalDate? {
    if (digits.length != 8) return null
    val day = digits.substring(0, 2).toIntOrNull() ?: return null
    val month = digits.substring(2, 4).toIntOrNull() ?: return null
    val year = digits.substring(4, 8).toIntOrNull() ?: return null

    if (year !in 2024..2100 || month !in 1..12) return null
    val maxDay = YearMonth.of(year, month).lengthOfMonth()
    if (day !in 1..maxDay) return null

    return LocalDate.of(year, month, day)
}

private class DateSlashVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = text.text.take(8)
        val out = buildString {
            for (i in trimmed.indices) {
                append(trimmed[i])
                if ((i == 1 || i == 3) && i != trimmed.lastIndex) {
                    append('/')
                }
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, trimmed.length)
                return when {
                    clamped <= 2 -> clamped
                    clamped <= 4 -> clamped + 1
                    else -> clamped + 2
                }.coerceAtMost(out.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, out.length)
                return when {
                    clamped <= 2 -> clamped
                    clamped <= 5 -> clamped - 1
                    else -> clamped - 2
                }.coerceIn(0, trimmed.length)
            }
        }

        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}

@Composable
private fun RestockSectionCard(
    items: List<RestockProduct>,
    cardColor: Color,
    badgeColor: Color,
    primaryText: Color,
    secondaryText: Color,
    borderColor: Color,
    dividerColor: Color,
    onProductClick: (RestockProduct) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 14.dp)) {
            Text(
                text = "Precisam de reposição",
                color = secondaryText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (items.isEmpty()) {
                Text(
                    text = "Nenhum produto esgotado ou em falta no momento.",
                    color = secondaryText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            } else {
                items.forEachIndexed { index, product ->
                    RestockProductRow(
                        product = product,
                        badgeColor = badgeColor,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        onClick = { onProductClick(product) }
                    )
                    if (index < items.lastIndex) {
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

@Composable
private fun RestockProductRow(
    product: RestockProduct,
    badgeColor: Color,
    primaryText: Color,
    secondaryText: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = product.name,
                color = primaryText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = product.location,
                color = secondaryText,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Surface(
            shape = CircleShape,
            color = badgeColor
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (product.status == StockStatus.OUT_OF_STOCK) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .border(2.dp, secondaryText, CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(AlertRed)
                    )
                }
                Text(
                    text = product.status.label,
                    color = primaryText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun RestockProductDetailSheet(
    product: RestockProduct,
    isDarkMode: Boolean,
    onClose: () -> Unit
) {
    val cardColor = if (isDarkMode) DarkBadgeSurface else GrayCardSurface
    val primaryText = if (isDarkMode) DarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) DarkTextSecondary else TextSecondary
    val dividerColor = if (isDarkMode) DarkDivider else DividerSoft

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = product.name,
                color = primaryText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onClose) {
                Text(
                    text = "Fechar",
                    color = ForestGreen,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = cardColor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Corredor",
                        color = secondaryText,
                        fontSize = 13.sp
                    )
                    Text(
                        text = product.aisleName,
                        color = primaryText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                HorizontalDivider(color = dividerColor, thickness = 1.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Local na despensa",
                        color = secondaryText,
                        fontSize = 13.sp
                    )
                    Text(
                        text = product.location,
                        color = primaryText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SoftTint,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Status atual",
                    color = secondaryText,
                    fontSize = 13.sp
                )
                Text(
                    text = "${product.status.label} (${product.currentQuantity}/${product.standardPurchaseQuantity} ${product.unitSymbol})",
                    color = ForestGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Button(
            onClick = onClose,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NavbarBlue,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = "Entendido",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}