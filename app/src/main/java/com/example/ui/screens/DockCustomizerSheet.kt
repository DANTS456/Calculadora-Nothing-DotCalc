package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CalculatorTool
import com.example.ui.components.NothingSegmentedToggle
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.nothing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DockCustomizerSheet(
    initialSlot: Int?,
    slot1: CalculatorTool?,
    slot2: CalculatorTool?,
    onSetSlot: (Int, CalculatorTool?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeSlot by remember(initialSlot) { mutableIntStateOf(initialSlot ?: 0) }
    val currentTool = if (activeSlot == 0) slot1 else slot2

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.nothing.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "BARRA RÁPIDA (+2)",
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 20.sp,
                    letterSpacing = 1.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Elige las dos herramientas extra que aparecen junto a Calc. Mantén pulsado un espacio en la barra para cambiarlo rápido.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.nothing.mutedText
                )
            }

            NothingSegmentedToggle(
                options = listOf(
                    "Espacio 1 · ${slot1?.shortTitle ?: "Vacío"}",
                    "Espacio 2 · ${slot2?.shortTitle ?: "Vacío"}"
                ),
                selectedIndex = activeSlot,
                onSelect = { activeSlot = it }
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CalculatorTool.entries.forEach { tool ->
                    val isAssignedHere = currentTool == tool
                    val otherSlot = if (activeSlot == 0) slot2 else slot1
                    val isInOther = otherSlot == tool
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (isAssignedHere) MaterialTheme.nothing.signalRedSoft
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                            .border(
                                BorderStroke(
                                    1.dp,
                                    if (isAssignedHere) MaterialTheme.nothing.signalRed else MaterialTheme.nothing.cardBorder
                                ),
                                RoundedCornerShape(18.dp)
                            )
                            .clickable {
                                onSetSlot(activeSlot, tool)
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("customizer_pick_${tool.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isAssignedHere) MaterialTheme.nothing.signalRed else MaterialTheme.nothing.keyFunction),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tool.icon(),
                                    contentDescription = tool.titleEs,
                                    tint = if (isAssignedHere) MaterialTheme.nothing.keyEqualsText else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = tool.titleEs,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isInOther) "Actualmente en el otro espacio" else tool.descriptionEs,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.nothing.mutedText
                                )
                            }
                        }
                        if (isAssignedHere) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Asignado",
                                tint = MaterialTheme.nothing.signalRed
                            )
                        }
                    }
                }

                // Clear slot option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(18.dp))
                        .clickable { onSetSlot(activeSlot, null) }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("customizer_clear_slot"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = "Dejar vacío",
                        tint = MaterialTheme.nothing.mutedText
                    )
                    Text(
                        text = "Dejar espacio vacío (mostrar \"+ Añadir\")",
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.nothing.mutedText
                    )
                }
            }
        }
    }
}
