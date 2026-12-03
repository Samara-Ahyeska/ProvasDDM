@file:Suppress("SpellCheckingInspection")

package com.example.prova6.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prova6.data.AislesMock
import com.example.prova6.model.AisleProductTemplate
import com.example.prova6.model.MarketAisleCard
import com.example.prova6.ui.theme.AlertRed
import com.example.prova6.ui.theme.CardBorderColor
import com.example.prova6.ui.theme.DividerSoft
import com.example.prova6.ui.theme.ForestGreen
import com.example.prova6.ui.theme.ListfyTheme
import com.example.prova6.ui.theme.TextPrimary
import com.example.prova6.ui.theme.TextSecondary
import java.util.Locale

private val CreamBackground = Color(0xFFF6F3EB)
private val VeryLightGreenCard = Color(0xFFE4F2E8)
private val VeryLightGreenBorder = Color(0xFFBFE0C9)
private val VeryLightGreenBadge = Color(0xFFD0EAD8)
private val PurplishBlueBar = Color(0xFF4B49AC)
private val PurplishBlueActivePill = Color(0xFF39378C)

private val AislesDarkBg = Color(0xFF14131A)
private val AislesDarkSurface = Color(0xFF21202B)
private val AislesDarkGreenCard = Color(0xFF1A2921)
private val AislesDarkGreenBorder = Color(0xFF2D4A3B)
private val AislesDarkGreenBadge = Color(0xFF243B30)
private val AislesDarkTextPrimary = Color(0xFFF4F2FA)
private val AislesDarkTextSecondary = Color(0xFFB6B2C8)
private val AislesDarkBorder = Color(0xFF343242)

private data class AislesBottomTab(
    val label: String,
    val icon: ImageVector
)

private fun formatAislePrice(price: Double): String {
    val locale = Locale.forLanguageTag("pt-BR")
    return "R$ " + String.format(locale, "%.2f", price)
}

private fun parseAislePrice(raw: String): Double {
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

private fun defaultTemplatesForAisle(aisle: MarketAisleCard): List<AisleProductTemplate> {
    val lowered = aisle.name.lowercase()
    return when {
        "hortifr" in lowered || "feira" in lowered -> listOf(
            AisleProductTemplate(
                id = "tpl_tomate_${aisle.id}",
                aisleId = aisle.id,
                name = "Tomate",
                defaultQuantityLabel = "1 kg",
                estimatedPrice = 7.49
            ),
            AisleProductTemplate(
                id = "tpl_banana_${aisle.id}",
                aisleId = aisle.id,
                name = "Banana",
                defaultQuantityLabel = "1 dz",
                estimatedPrice = 5.90
            ),
            AisleProductTemplate(
                id = "tpl_batata_${aisle.id}",
                aisleId = aisle.id,
                name = "Batata inglesa",
                defaultQuantityLabel = "1 kg",
                estimatedPrice = 6.20
            )
        )
        "padaria" in lowered || "matin" in lowered -> listOf(
            AisleProductTemplate(
                id = "tpl_pao_${aisle.id}",
                aisleId = aisle.id,
                name = "Pão de forma",
                defaultQuantityLabel = "1 un",
                estimatedPrice = 8.50
            ),
            AisleProductTemplate(
                id = "tpl_cafe_${aisle.id}",
                aisleId = aisle.id,
                name = "Café torrado",
                defaultQuantityLabel = "500 g",
                estimatedPrice = 22.50
            )
        )
        "frio" in lowered || "latic" in lowered -> listOf(
            AisleProductTemplate(
                id = "tpl_leite_${aisle.id}",
                aisleId = aisle.id,
                name = "Leite integral",
                defaultQuantityLabel = "1 L",
                estimatedPrice = 5.29
            ),
            AisleProductTemplate(
                id = "tpl_queijo_${aisle.id}",
                aisleId = aisle.id,
                name = "Queijo muçarela",
                defaultQuantityLabel = "300 g",
                estimatedPrice = 14.90
            )
        )
        "mercearia" in lowered -> listOf(
            AisleProductTemplate(
                id = "tpl_arroz_${aisle.id}",
                aisleId = aisle.id,
                name = "Arroz 5 kg",
                defaultQuantityLabel = "1 pct",
                estimatedPrice = 29.90
            ),
            AisleProductTemplate(
                id = "tpl_macarrao_${aisle.id}",
                aisleId = aisle.id,
                name = "Macarrão",
                defaultQuantityLabel = "500 g",
                estimatedPrice = 4.50
            )
        )
        else -> listOf(
            AisleProductTemplate(
                id = "tpl_item1_${aisle.id}",
                aisleId = aisle.id,
                name = "${aisle.name} · Item 1",
                defaultQuantityLabel = "1 un",
                estimatedPrice = 9.90
            ),
            AisleProductTemplate(
                id = "tpl_item2_${aisle.id}",
                aisleId = aisle.id,
                name = "${aisle.name} · Item 2",
                defaultQuantityLabel = "1 un",
                estimatedPrice = 12.50
            )
        )
    }
}

private fun buildCombinedAisleProducts(
    aisle: MarketAisleCard,
    registeredProducts: List<AisleProductTemplate>,
    hiddenIds: Set<String>,
    editedList: List<AisleProductTemplate>
): List<AisleProductTemplate> {
    val combined = linkedMapOf<String, AisleProductTemplate>()

    defaultTemplatesForAisle(aisle).forEach { tpl ->
        val resolved = editedList.firstOrNull { it.id == tpl.id } ?: tpl
        if (resolved.id !in hiddenIds) {
            combined[resolved.name.trim().lowercase()] = resolved
        }
    }

    registeredProducts.forEach { prod ->
        val resolved = editedList.firstOrNull { it.id == prod.id } ?: prod
        if (resolved.id !in hiddenIds) {
            val key = resolved.name.trim().lowercase()
            if (key.isNotEmpty()) {
                combined[key] = resolved
            }
        }
    }

    return combined.values.toList()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AislesRoute(
    aisles: List<MarketAisleCard> = remember { AislesMock.initialAisles() },
    registeredProductsByAisleId: Map<String, List<AisleProductTemplate>> = remember { emptyMap() },
    isDarkMode: Boolean = false,
    onCreateAisle: (String) -> Unit = {},
    onEditAisle: (aisleId: String, newName: String, newDescription: String) -> Unit = { _, _, _ -> },
    onDeleteAisle: (aisleId: String) -> Unit = {},
    onEditProductInAisle: (
        aisleId: String,
        productId: String,
        newName: String,
        newQuantityLabel: String,
        newEstimatedPrice: Double
    ) -> Unit = { _, _, _, _, _ -> },
    onDeleteProductFromAisle: (aisleId: String, productId: String) -> Unit = { _, _ -> },
    onBack: () -> Unit = {},
    onAddProductToShoppingList: (MarketAisleCard, AisleProductTemplate) -> Unit = { _, _ -> },
    onNavigateToTab: (Int) -> Unit = {}
) {
    var selectedAisleId by remember { mutableStateOf<String?>(null) }
    var isCreateDialogOpen by remember { mutableStateOf(false) }
    var aisleToEdit by remember { mutableStateOf<MarketAisleCard?>(null) }
    var aisleToDelete by remember { mutableStateOf<MarketAisleCard?>(null) }
    var productToEdit by remember { mutableStateOf<Pair<MarketAisleCard, AisleProductTemplate>?>(null) }
    var hiddenTemplateIds by remember { mutableStateOf(emptySet<String>()) }
    var editedTemplates by remember { mutableStateOf(emptyList<AisleProductTemplate>()) }
    var localAddedByAisleId by remember { mutableStateOf(emptyList<AisleProductTemplate>()) }
    var lastAddedMessage by remember { mutableStateOf<String?>(null) }

    val selectedAisle: MarketAisleCard? = remember(aisles, selectedAisleId) {
        aisles.firstOrNull { card -> card.id == selectedAisleId }
    }

    val sheetBg = if (isDarkMode) AislesDarkBg else CreamBackground
    val fieldBg = if (isDarkMode) AislesDarkSurface else Color.White
    val greenCardBg = if (isDarkMode) AislesDarkGreenCard else VeryLightGreenCard
    val greenCardBorder = if (isDarkMode) AislesDarkGreenBorder else VeryLightGreenBorder
    val primaryText = if (isDarkMode) AislesDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) AislesDarkTextSecondary else TextSecondary
    val borderColor = if (isDarkMode) AislesDarkBorder else CardBorderColor
    val dividerColor = if (isDarkMode) AislesDarkBorder else DividerSoft
    val accentLink = if (isDarkMode) Color(0xFFB7B2FF) else PurplishBlueBar
    val greenAccent = if (isDarkMode) Color(0xFF6AD49E) else ForestGreen
    val deleteTint = if (isDarkMode) Color(0xFFFF8A80) else AlertRed

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = fieldBg,
        unfocusedContainerColor = fieldBg,
        focusedBorderColor = PurplishBlueBar,
        unfocusedBorderColor = borderColor,
        focusedTextColor = primaryText,
        unfocusedTextColor = primaryText,
        focusedLabelColor = primaryText,
        unfocusedLabelColor = secondaryText
    )

    AislesScreen(
        aisles = aisles,
        selectedTab = 2,
        isDarkMode = isDarkMode,
        onBack = onBack,
        onOpenCreateAisle = { isCreateDialogOpen = true },
        onSelectAisle = { aisle ->
            lastAddedMessage = null
            selectedAisleId = aisle.id
        },
        onEditAisle = { aisle -> aisleToEdit = aisle },
        onDeleteAisle = { aisle -> aisleToDelete = aisle },
        onSelectTab = onNavigateToTab
    )

    if (isCreateDialogOpen) {
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { isCreateDialogOpen = false },
            containerColor = fieldBg,
            title = {
                Text("Novo corredor", color = primaryText, fontWeight = FontWeight.Bold)
            },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Nome do corredor") },
                    placeholder = { Text("Ex.: Congelados", color = secondaryText) },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = newName.trim()
                        if (clean.isNotEmpty()) {
                            onCreateAisle(clean)
                            isCreateDialogOpen = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplishBlueBar,
                        contentColor = Color.White
                    )
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { isCreateDialogOpen = false }) {
                    Text("Cancelar", color = secondaryText)
                }
            }
        )
    }

    aisleToEdit?.let { targetAisle ->
        var editName by remember(targetAisle.id) { mutableStateOf(targetAisle.name) }
        var editDesc by remember(targetAisle.id) { mutableStateOf(targetAisle.description) }
        AlertDialog(
            onDismissRequest = { aisleToEdit = null },
            containerColor = fieldBg,
            title = {
                Text("Editar corredor", color = primaryText, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Nome do corredor") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editDesc,
                        onValueChange = { editDesc = it },
                        label = { Text("Descrição") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = editName.trim()
                        if (clean.isNotEmpty()) {
                            onEditAisle(targetAisle.id, clean, editDesc.trim())
                            aisleToEdit = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplishBlueBar,
                        contentColor = Color.White
                    )
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { aisleToEdit = null }) {
                    Text("Cancelar", color = secondaryText)
                }
            }
        )
    }

    aisleToDelete?.let { targetAisle ->
        AlertDialog(
            onDismissRequest = { aisleToDelete = null },
            containerColor = fieldBg,
            title = {
                Text("Excluir corredor", color = primaryText, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Deseja excluir o corredor \"${targetAisle.name}\"?",
                    color = secondaryText,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAisle(targetAisle.id)
                        if (selectedAisleId == targetAisle.id) {
                            selectedAisleId = null
                        }
                        aisleToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlertRed,
                        contentColor = Color.White
                    )
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { aisleToDelete = null }) {
                    Text("Cancelar", color = secondaryText)
                }
            }
        )
    }

    productToEdit?.let { pair ->
        val parentAisle: MarketAisleCard = pair.first
        val targetProduct: AisleProductTemplate = pair.second
        var prodName by remember(targetProduct.id) { mutableStateOf(targetProduct.name) }
        var prodQty by remember(targetProduct.id) { mutableStateOf(targetProduct.defaultQuantityLabel) }
        var prodPriceText by remember(targetProduct.id) {
            mutableStateOf(
                if (targetProduct.estimatedPrice > 0.0) {
                    String.format(Locale.forLanguageTag("pt-BR"), "%.2f", targetProduct.estimatedPrice)
                } else {
                    ""
                }
            )
        }

        AlertDialog(
            onDismissRequest = { productToEdit = null },
            containerColor = fieldBg,
            title = {
                Text("Editar produto do corredor", color = primaryText, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = prodName,
                        onValueChange = { prodName = it },
                        label = { Text("Nome do produto") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = prodQty,
                        onValueChange = { prodQty = it },
                        label = { Text("Quantidade padrão") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = prodPriceText,
                        onValueChange = { prodPriceText = it },
                        label = { Text("Valor estimado (R$)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanName = prodName.trim()
                        if (cleanName.isNotEmpty()) {
                            val cleanQty = prodQty.trim().ifEmpty { targetProduct.defaultQuantityLabel }
                            val cleanPrice = parseAislePrice(prodPriceText)
                            val updatedTpl = targetProduct.copy(
                                name = cleanName,
                                defaultQuantityLabel = cleanQty,
                                estimatedPrice = cleanPrice
                            )
                            editedTemplates = editedTemplates.filterNot { it.id == targetProduct.id } + updatedTpl
                            localAddedByAisleId = localAddedByAisleId.map {
                                if (it.id == targetProduct.id) updatedTpl else it
                            }
                            onEditProductInAisle(
                                parentAisle.id,
                                targetProduct.id,
                                cleanName,
                                cleanQty,
                                cleanPrice
                            )
                            productToEdit = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplishBlueBar,
                        contentColor = Color.White
                    )
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { productToEdit = null }) {
                    Text("Cancelar", color = secondaryText)
                }
            }
        )
    }

    selectedAisle?.let { currentAisle ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val registeredForAisle = remember(registeredProductsByAisleId, localAddedByAisleId, currentAisle.id) {
            val fromParent = registeredProductsByAisleId[currentAisle.id].orEmpty()
            val fromLocal = localAddedByAisleId.filter { it.aisleId == currentAisle.id }
            fromParent + fromLocal
        }
        val templates: List<AisleProductTemplate> = remember(
            currentAisle.id,
            currentAisle.name,
            registeredForAisle,
            hiddenTemplateIds,
            editedTemplates
        ) {
            buildCombinedAisleProducts(
                aisle = currentAisle,
                registeredProducts = registeredForAisle,
                hiddenIds = hiddenTemplateIds,
                editedList = editedTemplates
            )
        }
        var customItemName by remember(currentAisle.id) { mutableStateOf("") }
        var customItemQty by remember(currentAisle.id) { mutableStateOf("1 un") }
        var customItemPriceText by remember(currentAisle.id) { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { selectedAisleId = null },
            sheetState = sheetState,
            containerColor = sheetBg,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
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
                        text = currentAisle.name,
                        color = primaryText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { selectedAisleId = null }) {
                        Text("Fechar", color = accentLink, fontWeight = FontWeight.SemiBold)
                    }
                }

                lastAddedMessage?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = greenCardBg,
                        border = BorderStroke(1.dp, greenCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            color = greenAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Text(
                    text = "Adicionar item neste corredor",
                    color = primaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = customItemName,
                    onValueChange = { customItemName = it },
                    label = { Text("Nome do item") },
                    placeholder = { Text("Ex.: Pão francês", color = secondaryText) },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = customItemQty,
                        onValueChange = { customItemQty = it },
                        label = { Text("Quantidade") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = customItemPriceText,
                        onValueChange = { customItemPriceText = it },
                        label = { Text("Preço (R$)") },
                        placeholder = { Text("0,00", color = secondaryText) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = {
                        val cleanName = customItemName.trim()
                        if (cleanName.isNotEmpty()) {
                            val parsedPrice = parseAislePrice(customItemPriceText)
                            val qty = customItemQty.trim().ifEmpty { "1 un" }
                            val createdTemplate = AisleProductTemplate(
                                id = "aisle_custom_${System.currentTimeMillis()}",
                                aisleId = currentAisle.id,
                                name = cleanName,
                                defaultQuantityLabel = qty,
                                estimatedPrice = parsedPrice
                            )
                            localAddedByAisleId = localAddedByAisleId
                                .filterNot { it.name.equals(cleanName, ignoreCase = true) && it.aisleId == currentAisle.id } +
                                    createdTemplate
                            onAddProductToShoppingList(currentAisle, createdTemplate)
                            lastAddedMessage = "\"$cleanName\" adicionado em ${currentAisle.name}"
                            customItemName = ""
                            customItemPriceText = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplishBlueBar,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Adicionar item ao corredor", fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(color = dividerColor)
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Produtos do corredor",
                    color = primaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                templates.forEach { product: AisleProductTemplate ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = greenCardBg,
                        border = BorderStroke(1.dp, greenCardBorder),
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
                                    text = "${product.defaultQuantityLabel} · ${formatAislePrice(product.estimatedPrice)}",
                                    color = secondaryText,
                                    fontSize = 12.sp
                                )
                            }

                            IconButton(
                                onClick = { productToEdit = currentAisle to product },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Editar produto",
                                    tint = primaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    hiddenTemplateIds = hiddenTemplateIds + product.id
                                    localAddedByAisleId = localAddedByAisleId.filterNot { it.id == product.id }
                                    onDeleteProductFromAisle(currentAisle.id, product.id)
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Excluir produto",
                                    tint = deleteTint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Button(
                                onClick = {
                                    onAddProductToShoppingList(currentAisle, product)
                                    lastAddedMessage = "\"${product.name}\" adicionado em ${currentAisle.name}"
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ForestGreen,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Adicionar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AislesScreen(
    aisles: List<MarketAisleCard>,
    selectedTab: Int,
    isDarkMode: Boolean = false,
    onBack: () -> Unit,
    onOpenCreateAisle: () -> Unit,
    onSelectAisle: (MarketAisleCard) -> Unit,
    onEditAisle: (MarketAisleCard) -> Unit = {},
    onDeleteAisle: (MarketAisleCard) -> Unit = {},
    onSelectTab: (Int) -> Unit
) {
    val screenBg = if (isDarkMode) AislesDarkBg else CreamBackground
    val greenCardBg = if (isDarkMode) AislesDarkGreenCard else VeryLightGreenCard
    val greenCardBorder = if (isDarkMode) AislesDarkGreenBorder else VeryLightGreenBorder
    val greenBadgeBg = if (isDarkMode) AislesDarkGreenBadge else VeryLightGreenBadge
    val primaryText = if (isDarkMode) AislesDarkTextPrimary else TextPrimary
    val secondaryText = if (isDarkMode) AislesDarkTextSecondary else TextSecondary
    val greenAccent = if (isDarkMode) Color(0xFF6AD49E) else ForestGreen
    val deleteTint = if (isDarkMode) Color(0xFFFF8A80) else AlertRed

    val bottomTabs = listOf(
        AislesBottomTab("Início", Icons.Rounded.Home),
        AislesBottomTab("Despensa", Icons.Rounded.Inventory2),
        AislesBottomTab("Lista", Icons.AutoMirrored.Rounded.FormatListBulleted),
        AislesBottomTab("Métricas", Icons.Rounded.QueryStats),
        AislesBottomTab("Carrinho", Icons.Rounded.ShoppingCart)
    )

    Scaffold(
        containerColor = screenBg,
        topBar = {
            Surface(
                color = PurplishBlueBar,
                shape = RectangleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Voltar",
                                tint = Color.White
                            )
                        }
                        Text(
                            text = "Corredores",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = onOpenCreateAisle) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Novo corredor",
                            tint = Color.White
                        )
                    }
                }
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(aisles, key = { it.id }) { aisle ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = greenCardBg,
                    border = BorderStroke(1.dp, greenCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectAisle(aisle) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(greenBadgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = aisle.name,
                                tint = greenAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = aisle.name,
                                color = primaryText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = aisle.description,
                                color = secondaryText,
                                fontSize = 13.sp
                            )
                        }

                        IconButton(
                            onClick = { onEditAisle(aisle) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Editar corredor",
                                tint = primaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { onDeleteAisle(aisle) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Excluir corredor",
                                tint = deleteTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AislesScreenPreview() {
    ListfyTheme {
        AislesRoute()
    }
}