package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppDestination
import com.example.data.model.CalculatorTool
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.nothing

fun CalculatorTool.icon(): ImageVector = when (this) {
    CalculatorTool.DIVISAS -> Icons.Rounded.CurrencyExchange
    CalculatorTool.PROPINAS -> Icons.AutoMirrored.Rounded.ReceiptLong
    CalculatorTool.DESCUENTOS -> Icons.Rounded.LocalOffer
    CalculatorTool.MEDIAS -> Icons.Rounded.BarChart
    CalculatorTool.IMC -> Icons.Rounded.MonitorWeight
    CalculatorTool.UNIDADES -> Icons.Rounded.Straighten
}

@Composable
fun TopAppHeaderAndDock(
    currentDestination: AppDestination,
    dockSlot1: CalculatorTool?,
    dockSlot2: CalculatorTool?,
    themeMode: ThemeMode,
    onNavigate: (AppDestination) -> Unit,
    onOpenSlotCustomizer: (Int?) -> Unit,
    onOpenWidgets: () -> Unit,
    onCycleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    var overflowExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Brand & Overflow 3-dots header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.nothing.signalRed)
                )
                Text(
                    text = "DOTCALC",
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 20.sp,
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    text = "OS 5",
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.nothing.mutedText,
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(1.dp, MaterialTheme.nothing.cardBorder, CircleShape)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenWidgets,
                    modifier = Modifier.testTag("widgets_header_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = "Widgets de inicio",
                        tint = MaterialTheme.nothing.mutedText,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Box {
                    IconButton(
                        onClick = { overflowExpanded = true },
                        modifier = Modifier.testTag("overflow_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Más calculadoras",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = overflowExpanded,
                        onDismissRequest = { overflowExpanded = false },
                        modifier = Modifier
                            .width(248.dp)
                            .background(MaterialTheme.nothing.cardSurface)
                            .border(1.dp, MaterialTheme.nothing.cardBorderStrong, RoundedCornerShape(16.dp))
                    ) {
                        Text(
                            text = "CALCULADORAS",
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 11.sp,
                            letterSpacing = 1.5.sp,
                            color = MaterialTheme.nothing.mutedText,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )

                        CalculatorTool.entries.forEach { tool ->
                            val isSelected = currentDestination == tool.destination
                            DropdownMenuItem(
                                modifier = Modifier.testTag("menu_${tool.name.lowercase()}"),
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = tool.titleEs,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.nothing.signalRed else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (tool == CalculatorTool.DIVISAS) {
                                            Text(
                                                text = "LIVE",
                                                fontFamily = MonoFontFamily,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.nothing.liveGreen,
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.nothing.liveGreen.copy(alpha = 0.14f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = tool.icon(),
                                        contentDescription = tool.titleEs,
                                        tint = if (isSelected) MaterialTheme.nothing.signalRed else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                onClick = {
                                    overflowExpanded = false
                                    onNavigate(tool.destination)
                                }
                            )
                        }

                        HorizontalDivider(
                            color = MaterialTheme.nothing.cardBorder,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        DropdownMenuItem(
                            modifier = Modifier.testTag("menu_customize_dock"),
                            text = { Text("Personalizar barra (+2)") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.DashboardCustomize,
                                    contentDescription = "Personalizar barra",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            onClick = {
                                overflowExpanded = false
                                onOpenSlotCustomizer(null)
                            }
                        )

                        DropdownMenuItem(
                            modifier = Modifier.testTag("menu_widgets"),
                            text = { Text("Widgets de inicio") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Widgets,
                                    contentDescription = "Widgets de inicio",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            onClick = {
                                overflowExpanded = false
                                onOpenWidgets()
                            }
                        )

                        DropdownMenuItem(
                            modifier = Modifier.testTag("menu_theme"),
                            text = { Text("Tema: ${themeMode.labelEs}") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = "Cambiar tema",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            onClick = {
                                overflowExpanded = false
                                onCycleTheme()
                            }
                        )
                    }
                }
            }
        }

        // Integrated Quick Dock Bar: Calc | Customizable Slot 1 | Customizable Slot 2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.nothing.cardSurface)
                .border(BorderStroke(1.dp, MaterialTheme.nothing.cardBorder), RoundedCornerShape(24.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockPillItem(
                label = "Calc",
                icon = Icons.Rounded.Calculate,
                selected = currentDestination == AppDestination.CALCULATOR,
                onClick = { onNavigate(AppDestination.CALCULATOR) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("dock_calc")
            )

            // Extra Slot 1 (user customizable)
            DockSlotItem(
                slotIndex = 0,
                tool = dockSlot1,
                selected = dockSlot1 != null && currentDestination == dockSlot1.destination,
                onNavigate = { tool -> onNavigate(tool.destination) },
                onCustomize = { onOpenSlotCustomizer(0) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("dock_slot_1")
            )

            // Extra Slot 2 (user customizable)
            DockSlotItem(
                slotIndex = 1,
                tool = dockSlot2,
                selected = dockSlot2 != null && currentDestination == dockSlot2.destination,
                onNavigate = { tool -> onNavigate(tool.destination) },
                onCustomize = { onOpenSlotCustomizer(1) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("dock_slot_2")
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockPillItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    isEmptyPlaceholder: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        selected -> MaterialTheme.colorScheme.onBackground
        isEmptyPlaceholder -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        else -> Color.Transparent
    }
    val fgColor = when {
        selected -> MaterialTheme.colorScheme.background
        isEmptyPlaceholder -> MaterialTheme.nothing.mutedText
        else -> MaterialTheme.colorScheme.onSurface
    }
    val borderMod = if (isEmptyPlaceholder && !selected) {
        Modifier.border(1.dp, MaterialTheme.nothing.cardBorderStrong, CircleShape)
    } else Modifier

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .background(bgColor, CircleShape)
            .then(borderMod)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) MaterialTheme.nothing.signalRed else fgColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                fontFamily = MonoFontFamily,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DockSlotItem(
    slotIndex: Int,
    tool: CalculatorTool?,
    selected: Boolean,
    onNavigate: (CalculatorTool) -> Unit,
    onCustomize: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (tool == null) {
        DockPillItem(
            label = "Añadir",
            icon = Icons.Rounded.Add,
            selected = false,
            isEmptyPlaceholder = true,
            onClick = onCustomize,
            onLongClick = onCustomize,
            modifier = modifier
        )
    } else {
        DockPillItem(
            label = tool.shortTitle,
            icon = tool.icon(),
            selected = selected,
            onClick = { onNavigate(tool) },
            onLongClick = onCustomize,
            modifier = modifier
        )
    }
}
