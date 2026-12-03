@file:Suppress("SpellCheckingInspection")

package com.example.prova6.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prova6.data.MetricsMock
import com.example.prova6.data.ShoppingListMock
import com.example.prova6.model.PriceHistoryPoint
import com.example.prova6.model.ProductMonthlyDurationMetric
import com.example.prova6.model.ProductPriceMetric
import com.example.prova6.model.ShoppingSection
import com.example.prova6.ui.theme.ListfyTheme
import com.example.prova6.ui.theme.TextPrimary
import com.example.prova6.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.abs

private val CreamBackground = Color(0xFFF6F3EB)
private val PurplishBlueBar = Color(0xFF4B49AC)
private val PurplishBlueActivePill = Color(0xFF39378C)

private val DeepBlueChart = Color(0xFF1D4ED8)
private val RoyalBlueChart = Color(0xFF2563EB)
private val SkyBlueChart = Color(0xFF3B82F6)
private val SoftBlueTint = Color(0xFFEAF0FF)
private val SoftBlueBorder = Color(0xFFC7D7FE)
private val AlertRedIncrease = Color(0xFFB3261E)

private val MetricsDarkBg = Color(0xFF14131A)
private val MetricsDarkSurface = Color(0xFF21202B)
private val MetricsDarkBlueTint = Color(0xFF27314F)
private val MetricsDarkBlueBorder = Color(0xFF3A4975)
private val MetricsDarkSkyLine = Color(0xFF60A5FA)
private val MetricsDarkRoyalLine = Color(0xFF93C5FD)
private val MetricsDarkTextPrimary = Color(0xFFF4F2FA)
private val MetricsDarkTextSecondary = Color(0xFFB6B2C8)
private val MetricsDarkRed = Color(0xFFFF8A80)

private data class MetricsBottomTab(
    val label: String,
    val icon: ImageVector
)

private enum class MetricsDetailSheet {
    PRICE_VARIATIONS,
    MONTHLY_DURATION
}

data class MonthlyPricePoint(
    val monthLabel: String,
    val price: Double
)

data class LastMonthPurchaseFrequency(
    val productName: String,
    val purchaseCount: Int
)

private fun formatMetricPriceBr(value: Double): String {
    val locale = Locale.forLanguageTag("pt-BR")
    return "R$ " + String.format(locale, "%.2f", value)
}

private fun buildHistoryPoint(monthLabel: String, amount: Double): PriceHistoryPoint {
    val ctor = PriceHistoryPoint::class.java.constructors.maxByOrNull { it.parameterTypes.size }
    if (ctor != null) {
        val args = ctor.parameterTypes.map { paramType ->
            when {
                paramType == String::class.java -> monthLabel
                paramType == Double::class.javaPrimitiveType || paramType == java.lang.Double::class.java -> amount
                paramType == Float::class.javaPrimitiveType || paramType == java.lang.Float::class.java -> amount.toFloat()
                paramType == Int::class.javaPrimitiveType || paramType == java.lang.Integer::class.java -> amount.toInt()
                else -> null
            }
        }.toTypedArray()
        val created = runCatching { ctor.newInstance(*args) as? PriceHistoryPoint }.getOrNull()
        if (created != null) return created
    }
    return PriceHistoryPoint(monthLabel, amount)
}

private fun priceValueOf(point: PriceHistoryPoint): Double {
    return runCatching {
        val prop = point::class.java.methods.firstOrNull { method ->
            method.parameterCount == 0 &&
                    (method.name.contains("price", ignoreCase = true) ||
                            method.name.contains("value", ignoreCase = true) ||
                            method.name.contains("amount", ignoreCase = true)) &&
                    (method.returnType == Double::class.javaPrimitiveType ||
                            method.returnType == java.lang.Double::class.java ||
                            method.returnType == Float::class.javaPrimitiveType)
        }
        when (val res = prop?.invoke(point)) {
            is Double -> res
            is Float -> res.toDouble()
            else -> 0.0
        }
    }.getOrDefault(0.0)
}

private fun monthLabelOf(point: PriceHistoryPoint): String {
    return runCatching {
        val prop = point::class.java.methods.firstOrNull { method ->
            method.parameterCount == 0 &&
                    method.returnType == String::class.java &&
                    method.name != "toString"
        }
        (prop?.invoke(point) as? String).orEmpty().ifBlank { "Mês" }
    }.getOrDefault("Mês")
}

private fun metricIncreasePercent(metric: ProductPriceMetric): Double {
    val history = metric.history
    if (history.size < 2) return 0.0
    val prev = priceValueOf(history[history.lastIndex - 1])
    val curr = priceValueOf(history.last())
    if (prev <= 0.0001) return 0.0
    return ((curr - prev) / prev) * 100.0
}

private fun formatMetricPercent(pct: Double): String {
    val locale = Locale.forLanguageTag("pt-BR")
    val sign = if (pct >= 0.0) "+" else ""
    return "$sign${String.format(locale, "%.1f", pct)}%"
}

private fun formatMetricDelta(metric: ProductPriceMetric): String {
    val history = metric.history
    if (history.size < 2) return formatMetricPriceBr(0.0)
    val prev = priceValueOf(history[history.lastIndex - 1])
    val curr = priceValueOf(history.last())
    val diff = curr - prev
    val sign = if (diff >= 0.0) "+" else "-"
    return "$sign${formatMetricPriceBr(abs(diff))}"
}

private fun formatMetricBounds(metric: ProductPriceMetric): String {
    val history = metric.history
    if (history.isEmpty()) return "Sem histórico"
    val first = history.first()
    val last = history.last()
    return "${monthLabelOf(first)} ${formatMetricPriceBr(priceValueOf(first))} → ${monthLabelOf(last)} ${formatMetricPriceBr(priceValueOf(last))}"
}

@Composable
fun MetricsRoute(
    shoppingSections: List<ShoppingSection> = remember { ShoppingListMock.initialSummary().sections },
    priceMetrics: List<ProductPriceMetric> = remember { MetricsMock.initialPriceMetrics() },
    isDarkMode: Boolean = false,
    onNavigateToTab: (Int) -> Unit = {}
) {
    val flattenedShoppingItems = remember(shoppingSections) {
        shoppingSections.flatMap { it.items }
    }

    val dynamicPriceMetrics = remember(flattenedShoppingItems, priceMetrics) {
        if (flattenedShoppingItems.isEmpty()) {
            priceMetrics
        } else {
            val matchedFromList = flattenedShoppingItems.mapNotNull { listItem ->
                val baseMetric = priceMetrics.firstOrNull {
                    it.productName.equals(listItem.name, ignoreCase = true)
                }
                if (baseMetric != null) {
                    if (listItem.estimatedPrice > 0.0 && baseMetric.history.isNotEmpty()) {
                        val updatedHistory = baseMetric.history.mapIndexed { idx, pt ->
                            if (idx == baseMetric.history.lastIndex) {
                                buildHistoryPoint(monthLabelOf(pt), listItem.estimatedPrice)
                            } else {
                                pt
                            }
                        }
                        baseMetric.copy(history = updatedHistory)
                    } else {
                        baseMetric
                    }
                } else if (listItem.estimatedPrice > 0.0) {
                    val prevPrice = listItem.estimatedPrice * 0.85
                    val midPrice = listItem.estimatedPrice * 0.92
                    ProductPriceMetric(
                        id = "dyn_${listItem.id}",
                        productName = listItem.name,
                        history = listOf(
                            buildHistoryPoint("Set", prevPrice),
                            buildHistoryPoint("Out", midPrice),
                            buildHistoryPoint("Nov", listItem.estimatedPrice)
                        )
                    )
                } else {
                    null
                }
            }
            if (matchedFromList.isNotEmpty()) matchedFromList else priceMetrics
        }
    }

    val topIncreaseProduct = remember(dynamicPriceMetrics) {
        dynamicPriceMetrics.maxByOrNull { metricIncreasePercent(it) }
    }

    val monthlyPriceSeries: List<MonthlyPricePoint> = remember(topIncreaseProduct) {
        topIncreaseProduct?.history?.map { pt ->
            MonthlyPricePoint(
                monthLabel = monthLabelOf(pt).lowercase(),
                price = priceValueOf(pt)
            )
        }.orEmpty()
    }

    val lastMonthFrequencies: List<LastMonthPurchaseFrequency> = remember(flattenedShoppingItems) {
        if (flattenedShoppingItems.isEmpty()) {
            emptyList()
        } else {
            flattenedShoppingItems
                .groupBy { it.name.trim() }
                .filterKeys { it.isNotEmpty() }
                .entries
                .map { entry ->
                    val unitCount = entry.value.sumOf { item ->
                        Regex("\\d+").find(item.quantityLabel)?.value?.toIntOrNull() ?: 1
                    }
                    val monthlyFrequency = (entry.value.size + unitCount).coerceIn(1, 12)
                    LastMonthPurchaseFrequency(
                        productName = entry.key,
                        purchaseCount = monthlyFrequency
                    )
                }
                .sortedByDescending { it.purchaseCount }
                .take(4)
        }
    }

    val durationMetrics = remember(shoppingSections) {
        MetricsMock.buildDurationMetricsFromSections(shoppingSections)
    }

    MetricsScreen(
        topIncreaseProduct = topIncreaseProduct,
        monthlyPriceSeries = monthlyPriceSeries,
        allPriceMetrics = dynamicPriceMetrics,
        lastMonthFrequencies = lastMonthFrequencies,
        durationMetrics = durationMetrics,
        selectedTab = 3,
        isDarkMode = isDarkMode,
        onSelectTab = onNavigateToTab
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetricsScreen(
    topIncreaseProduct: ProductPriceMetric?,
    monthlyPriceSeries: List<MonthlyPricePoint>,
    allPriceMetrics: List<ProductPriceMetric>,
    lastMonthFrequencies: List<LastMonthPurchaseFrequency>,
    durationMetrics: List<ProductMonthlyDurationMetric>,
    selectedTab: Int,
    isDarkMode: Boolean = false,
    onSelectTab: (Int) -> Unit
) {
    var activeSheet by remember { mutableStateOf<MetricsDetailSheet?>(null) }

    val screenBg = if (isDarkMode) MetricsDarkBg else CreamBackground

    val bottomTabs = listOf(
        MetricsBottomTab("Início", Icons.Rounded.Home),
        MetricsBottomTab("Despensa", Icons.Rounded.Inventory2),
        MetricsBottomTab("Lista", Icons.AutoMirrored.Rounded.FormatListBulleted),
        MetricsBottomTab("Métricas", Icons.Rounded.QueryStats),
        MetricsBottomTab("Carrinho", Icons.Rounded.ShoppingCart)
    )

    Scaffold(
        containerColor = screenBg,
        topBar = {
            Surface(
                color = PurplishBlueBar,
                shape = RectangleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Métricas",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                TopPriceIncreaseChartCard(
                    product = topIncreaseProduct,
                    points = monthlyPriceSeries,
                    isDarkMode = isDarkMode,
                    onClick = { activeSheet = MetricsDetailSheet.PRICE_VARIATIONS }
                )
            }

            item {
                LastMonthPurchaseFrequencyCard(
                    frequencies = lastMonthFrequencies,
                    isDarkMode = isDarkMode
                )
            }

            item {
                MonthlyDurationSummaryCard(
                    durationMetrics = durationMetrics,
                    isDarkMode = isDarkMode,
                    onClick = { activeSheet = MetricsDetailSheet.MONTHLY_DURATION }
                )
            }
        }
    }

    activeSheet?.let { sheet ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeSheet = null },
            sheetState = sheetState,
            containerColor = screenBg,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            when (sheet) {
                MetricsDetailSheet.PRICE_VARIATIONS -> {
                    PriceVariationsListSheet(
                        metrics = allPriceMetrics,
                        isDarkMode = isDarkMode,
                        onDismiss = { activeSheet = null }
                    )
                }

                MetricsDetailSheet.MONTHLY_DURATION -> {
                    MonthlyDurationListSheet(
                        metrics = durationMetrics,
                        isDarkMode = isDarkMode,
                        onDismiss = { activeSheet = null }
                    )
                }
            }
        }
    }
}

@Composable
private fun TopPriceIncreaseChartCard(
    product: ProductPriceMetric?,
    points: List<MonthlyPricePoint>,
    isDarkMode: Boolean,
    onClick: () -> Unit
) {
    val cardBg = if (isDarkMode) MetricsDarkSurface else Color.White
    val cardBorder = if (isDarkMode) MetricsDarkBlueBorder else SoftBlueBorder
    val primaryText = if (isDarkMode) MetricsDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) MetricsDarkTextSecondary else TextSecondary
    val lineColor = if (isDarkMode) MetricsDarkSkyLine else DeepBlueChart
    val chevronColor = if (isDarkMode) MetricsDarkRoyalLine else RoyalBlueChart
    val redColor = if (isDarkMode) MetricsDarkRed else AlertRedIncrease

    val increasePct = remember(product) {
        product?.let { metricIncreasePercent(it) } ?: 0.0
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (product != null) {
                        "${product.productName} · preço unitário"
                    } else {
                        "Maior aumento no mês"
                    },
                    color = primaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = redColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (product != null) {
                            "${formatMetricPercent(increasePct)} no mês"
                        } else {
                            "+0,0%"
                        },
                        color = redColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (points.isEmpty()) {
                Text(
                    text = "Adicione itens na lista de compras para acompanhar o maior aumento.",
                    color = secondaryText,
                    fontSize = 13.sp
                )
            } else {
                val minPrice = points.minOf { it.price }
                val maxPrice = points.maxOf { it.price }
                val span = (maxPrice - minPrice).takeIf { it > 0.0001 } ?: 1.0

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    val count = points.size
                    val stepX = if (count > 1) size.width / (count - 1) else 0f

                    val offsets = points.mapIndexed { index, point ->
                        val normalizedY = ((point.price - minPrice) / span).toFloat().coerceIn(0f, 1f)
                        val x = if (count > 1) index * stepX else size.width / 2f
                        val y = size.height - (normalizedY * size.height)
                        Offset(x, y)
                    }

                    for (i in 0 until offsets.size - 1) {
                        drawLine(
                            color = lineColor,
                            start = offsets[i],
                            end = offsets[i + 1],
                            strokeWidth = 2.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    offsets.forEach { center ->
                        drawCircle(
                            color = lineColor,
                            radius = 4.2.dp.toPx(),
                            center = center
                        )
                        drawCircle(
                            color = cardBg,
                            radius = 1.6.dp.toPx(),
                            center = center,
                            style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round)
                        )
                    }
                }

                val firstPoint = points.first()
                val lastPoint = points.last()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${firstPoint.monthLabel} ${formatMetricPriceBr(firstPoint.price)}",
                        color = secondaryText,
                        fontSize = 12.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${lastPoint.monthLabel} ${formatMetricPriceBr(lastPoint.price)}",
                            color = secondaryText,
                            fontSize = 12.sp
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Ver todas as variações",
                            tint = chevronColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LastMonthPurchaseFrequencyCard(
    frequencies: List<LastMonthPurchaseFrequency>,
    isDarkMode: Boolean
) {
    val cardBg = if (isDarkMode) MetricsDarkSurface else Color.White
    val cardBorder = if (isDarkMode) MetricsDarkBlueBorder else SoftBlueBorder
    val trackBg = if (isDarkMode) MetricsDarkBlueTint else SoftBlueTint
    val primaryText = if (isDarkMode) MetricsDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) MetricsDarkTextSecondary else TextSecondary

    val maxCount = remember(frequencies) {
        (frequencies.maxOfOrNull { it.purchaseCount } ?: 1).coerceAtLeast(1)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Frequência de compra · último mês",
                color = primaryText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            if (frequencies.isEmpty()) {
                Text(
                    text = "Nenhum item registrado no último mês.",
                    color = secondaryText,
                    fontSize = 13.sp
                )
            } else {
                frequencies.forEachIndexed { idx, item ->
                    val fraction = (item.purchaseCount.toFloat() / maxCount.toFloat())
                        .coerceIn(0.14f, 1f)
                    val barColor = if (isDarkMode) {
                        when (idx % 3) {
                            0 -> MetricsDarkSkyLine
                            1 -> MetricsDarkRoyalLine
                            else -> SkyBlueChart
                        }
                    } else {
                        when (idx % 3) {
                            0 -> DeepBlueChart
                            1 -> RoyalBlueChart
                            else -> SkyBlueChart
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = item.productName,
                            color = primaryText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.width(106.dp)
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(trackBg)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(barColor)
                            )
                        }

                        Text(
                            text = "${item.purchaseCount}x",
                            color = primaryText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyDurationSummaryCard(
    durationMetrics: List<ProductMonthlyDurationMetric>,
    isDarkMode: Boolean,
    onClick: () -> Unit
) {
    val cardBg = if (isDarkMode) MetricsDarkSurface else Color.White
    val borderAccent = if (isDarkMode) MetricsDarkSkyLine else SkyBlueChart
    val trackBg = if (isDarkMode) MetricsDarkBlueTint else SoftBlueTint
    val primaryText = if (isDarkMode) MetricsDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) MetricsDarkTextSecondary else TextSecondary
    val accentBlue = if (isDarkMode) MetricsDarkSkyLine else DeepBlueChart

    val previewItems = remember(durationMetrics) { durationMetrics.take(4) }
    val maxDays = remember(durationMetrics) {
        (durationMetrics.maxOfOrNull { it.averageDurationDays } ?: 30).coerceAtLeast(1)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(1.5.dp, borderAccent),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(trackBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = accentBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Duração média no mês",
                            color = primaryText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Baseado em esgotamento e próxima lista",
                            color = secondaryText,
                            fontSize = 12.sp
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Ver todos os produtos",
                    tint = accentBlue
                )
            }

            if (previewItems.isEmpty()) {
                Text(
                    text = "Nenhum produto na lista de compras para calcular.",
                    color = secondaryText,
                    fontSize = 13.sp
                )
            } else {
                previewItems.forEachIndexed { idx, item ->
                    val fraction = (item.averageDurationDays.toFloat() / maxDays.toFloat())
                        .coerceIn(0.12f, 1f)
                    val barColor = if (isDarkMode) {
                        when (idx % 3) {
                            0 -> MetricsDarkSkyLine
                            1 -> MetricsDarkRoyalLine
                            else -> SkyBlueChart
                        }
                    } else {
                        when (idx % 3) {
                            0 -> DeepBlueChart
                            1 -> RoyalBlueChart
                            else -> SkyBlueChart
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = item.productName,
                            color = primaryText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.width(106.dp)
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(trackBg)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(barColor)
                            )
                        }

                        Text(
                            text = "${item.averageDurationDays}d",
                            color = accentBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceVariationsListSheet(
    metrics: List<ProductPriceMetric>,
    isDarkMode: Boolean,
    onDismiss: () -> Unit
) {
    val cardBg = if (isDarkMode) MetricsDarkSurface else Color.White
    val cardBorder = if (isDarkMode) MetricsDarkBlueBorder else SoftBlueBorder
    val primaryText = if (isDarkMode) MetricsDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) MetricsDarkTextSecondary else TextSecondary
    val accentLink = if (isDarkMode) MetricsDarkSkyLine else DeepBlueChart
    val redColor = if (isDarkMode) MetricsDarkRed else AlertRedIncrease

    Column(
        modifier = Modifier
            .fillMaxWidth()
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
                text = "Variação de preço dos produtos",
                color = primaryText,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = accentLink, fontWeight = FontWeight.SemiBold)
            }
        }

        if (metrics.isEmpty()) {
            Text(
                text = "Sem variações registradas ainda.",
                color = secondaryText,
                fontSize = 14.sp
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(metrics, key = { it.id }) { metric ->
                    val pct = metricIncreasePercent(metric)
                    val isIncrease = pct > 0.0
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cardBg,
                        border = BorderStroke(1.dp, cardBorder),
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
                                    text = metric.productName,
                                    color = primaryText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = formatMetricBounds(metric),
                                    color = secondaryText,
                                    fontSize = 12.sp
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatMetricPercent(pct),
                                    color = if (isIncrease) redColor else accentLink,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = formatMetricDelta(metric),
                                    color = secondaryText,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyDurationListSheet(
    metrics: List<ProductMonthlyDurationMetric>,
    isDarkMode: Boolean,
    onDismiss: () -> Unit
) {
    val cardBg = if (isDarkMode) MetricsDarkSurface else Color.White
    val cardBorder = if (isDarkMode) MetricsDarkBlueBorder else SoftBlueBorder
    val primaryText = if (isDarkMode) MetricsDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) MetricsDarkTextSecondary else TextSecondary
    val accentLink = if (isDarkMode) MetricsDarkSkyLine else DeepBlueChart

    Column(
        modifier = Modifier
            .fillMaxWidth()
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
                text = "Duração média por produto",
                color = primaryText,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = accentLink, fontWeight = FontWeight.SemiBold)
            }
        }

        if (metrics.isEmpty()) {
            Text(
                text = "Nenhum produto registrado ainda.",
                color = secondaryText,
                fontSize = 14.sp
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(metrics, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cardBg,
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.productName,
                                color = primaryText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${item.averageDurationDays} dias",
                                color = accentLink,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MetricsScreenPreview() {
    ListfyTheme {
        MetricsRoute()
    }
}