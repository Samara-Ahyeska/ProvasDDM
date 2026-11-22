

package com.example.prova6.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prova6.model.MeasurementCategory
import com.example.prova6.model.MeasurementUnit
import com.example.prova6.ui.theme.CardBorderColor
import com.example.prova6.ui.theme.CardSurface
import com.example.prova6.ui.theme.ForestGreen
import com.example.prova6.ui.theme.ScreenBackground
import com.example.prova6.ui.theme.TextPrimary
import com.example.prova6.ui.theme.TextSecondary

private val SelectedPillTint = Color(0xFFE7F2EC)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeasurementRuleSelector(
    selectedCategory: MeasurementCategory,
    selectedUnit: MeasurementUnit,
    amount: Double,
    onSelectCategory: (MeasurementCategory) -> Unit,
    onSelectUnit: (MeasurementUnit) -> Unit,
    onAmountChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val minAllowed: Double = if (selectedUnit.allowDecimal) selectedUnit.step else 1.0
    val availableUnits: List<MeasurementUnit> = selectedCategory.units()

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Tipo de medida",
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MeasurementCategory.entries.forEach { category: MeasurementCategory ->
                val isSelected = category == selectedCategory
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) SelectedPillTint else CardSurface,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) ForestGreen else CardBorderColor
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectCategory(category) }
                ) {
                    Text(
                        text = category.label,
                        color = if (isSelected) ForestGreen else TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableUnits.forEach { unit: MeasurementUnit ->
                val isSelected = unit.symbol == selectedUnit.symbol
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) ForestGreen else ScreenBackground,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) ForestGreen else CardBorderColor
                    ),
                    modifier = Modifier.clickable { onSelectUnit(unit) }
                ) {
                    Text(
                        text = "${unit.fullName} (${unit.symbol})",
                        color = if (isSelected) Color.White else TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = selectedUnit.hint,
            color = TextSecondary,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Quantidade (${selectedUnit.symbol})",
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MeasureStepperButton(
                icon = Icons.Rounded.Remove,
                contentDescription = "Diminuir",
                onClick = {
                    onAmountChange((amount - selectedUnit.step).coerceAtLeast(minAllowed))
                }
            )

            Text(
                text = selectedUnit.formatQuantityLabel(amount),
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            MeasureStepperButton(
                icon = Icons.Rounded.Add,
                contentDescription = "Aumentar",
                onClick = {
                    onAmountChange(amount + selectedUnit.step)
                }
            )
        }
    }
}

@Composable
private fun MeasureStepperButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, CardBorderColor),
        modifier = Modifier
            .size(44.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}