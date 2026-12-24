package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.MeasureUnit
import com.example.engine.UnitCategory
import com.example.engine.UnitConverterEngine
import com.example.engine.UnitSystem
import com.example.ui.components.DotBadge
import com.example.ui.components.NothingCard
import com.example.ui.components.NothingSectionHeader
import com.example.ui.theme.DisplayGroteskFontFamily
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.nothing
import com.example.viewmodel.UnitConverterUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen(
    state: UnitConverterUiState,
    onSelectCategory: (UnitCategory) -> Unit,
    onValueChange: (String) -> Unit,
    onSelectFrom: (MeasureUnit) -> Unit,
    onSelectTo: (MeasureUnit) -> Unit,
    onSwap: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pickerTarget by remember { mutableStateOf<String?>(null) } // "FROM" or "TO"
    var swapStep by remember { mutableIntStateOf(0) }
    val swapRotation by animateFloatAsState(
        targetValue = swapStep * 180f,
        animationSpec = tween(260),
        label = "unit_swap_spin"
    )

    val fromUnit = remember(state.fromUnitId) { UnitConverterEngine.findById(state.fromUnitId) }
    val toUnit = remember(state.toUnitId) { UnitConverterEngine.findById(state.toUnitId) }
    val numericValue = state.inputValue.toDoubleOrNull() ?: 0.0
    val converted = UnitConverterEngine.convert(numericValue, fromUnit, toUnit)
    val unitFactor = UnitConverterEngine.convert(1.0, fromUnit, toUnit)

    val siUnits = remember(state.category) {
        UnitConverterEngine.unitsFor(state.category, UnitSystem.SI)
    }
    val imperialUnits = remember(state.category) {
        UnitConverterEngine.unitsFor(state.category, UnitSystem.IMPERIAL)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NothingSectionHeader(
            title = "Medidas",
            subtitle = "Sistema Internacional (SI) e Inglés"
        )

        // Horizontally scrollable category pill strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UnitCategory.entries.forEach { cat ->
                val selected = cat == state.category
                Surface(
                    onClick = { onSelectCategory(cat) },
                    shape = CircleShape,
                    color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.nothing.cardSurface,
                    contentColor = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.nothing.cardBorder
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("unit_cat_${cat.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.nothing.signalRed)
                            )
                        }
                        Text(
                            text = cat.labelEs.uppercase(),
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            letterSpacing = 0.8.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Equivalence summary badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DotBadge(
                text = "${fromUnit.system.badge} → ${toUnit.system.badge}",
                dotColor = MaterialTheme.nothing.signalRed
            )
            Text(
                text = "1 ${fromUnit.symbol} = ${UnitConverterEngine.formatValue(unitFactor)} ${toUnit.symbol}",
                fontFamily = MonoFontFamily,
                fontSize = 11.sp,
                color = MaterialTheme.nothing.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // FROM / SWAP / TO Converter Cards
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // FROM Card
                NothingCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = 16.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "ORIGEN",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp,
                                    color = MaterialTheme.nothing.mutedText
                                )
                                SystemTag(fromUnit.system)
                            }
                            UnitSelectorPill(
                                symbol = fromUnit.symbol,
                                onClick = { pickerTarget = "FROM" },
                                modifier = Modifier.testTag("unit_from_picker")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (state.category == UnitCategory.TEMPERATURE) {
                                Surface(
                                    onClick = {
                                        val toggled = if (state.inputValue.startsWith("-")) {
                                            state.inputValue.removePrefix("-")
                                        } else {
                                            "-${state.inputValue}"
                                        }
                                        onValueChange(toggled)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.nothing.cardBorderStrong),
                                    modifier = Modifier
                                        .height(56.dp)
                                        .width(48.dp)
                                        .testTag("unit_temp_sign_toggle")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "±",
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = state.inputValue,
                                onValueChange = onValueChange,
                                singleLine = true,
                                placeholder = {
                                    Text("0", color = MaterialTheme.nothing.mutedText.copy(alpha = 0.4f))
                                },
                                suffix = {
                                    Text(
                                        text = fromUnit.symbol,
                                        fontFamily = MonoFontFamily,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.nothing.mutedText
                                    )
                                },
                                textStyle = TextStyle(
                                    fontFamily = DisplayGroteskFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 32.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.nothing.signalRed,
                                    unfocusedBorderColor = MaterialTheme.nothing.cardBorder,
                                    cursorColor = MaterialTheme.nothing.signalRed
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("unit_value_input")
                            )
                        }

                        Text(
                            text = fromUnit.nameEs,
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.nothing.mutedText
                        )
                    }
                }

                // TO Card
                NothingCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    borderColor = MaterialTheme.nothing.cardBorderStrong,
                    contentPadding = 16.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "DESTINO",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp,
                                    color = MaterialTheme.nothing.mutedText
                                )
                                SystemTag(toUnit.system)
                            }
                            UnitSelectorPill(
                                symbol = toUnit.symbol,
                                onClick = { pickerTarget = "TO" },
                                modifier = Modifier.testTag("unit_to_picker")
                            )
                        }

                        Text(
                            text = "${UnitConverterEngine.formatValue(converted)} ${toUnit.symbol}",
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 34.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("unit_result_text")
                        )

                        Text(
                            text = toUnit.nameEs,
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.nothing.mutedText
                        )
                    }
                }
            }

            // Floating Swap Button
            Surface(
                onClick = {
                    swapStep++
                    onSwap()
                },
                shape = CircleShape,
                color = MaterialTheme.nothing.signalRed,
                contentColor = MaterialTheme.nothing.keyEqualsText,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
                    .testTag("unit_swap_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Intercambiar unidades",
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(swapRotation)
                    )
                }
            }
        }

        // Sectioned Equivalences: SI Section
        SystemEquivalenceSection(
            system = UnitSystem.SI,
            units = siUnits,
            baseValue = numericValue,
            fromUnit = fromUnit,
            selectedToId = toUnit.id,
            onPickTarget = onSelectTo
        )

        // Sectioned Equivalences: Imperial Section
        SystemEquivalenceSection(
            system = UnitSystem.IMPERIAL,
            units = imperialUnits,
            baseValue = numericValue,
            fromUnit = fromUnit,
            selectedToId = toUnit.id,
            onPickTarget = onSelectTo
        )
    }

    if (pickerTarget != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val activeId = if (pickerTarget == "FROM") fromUnit.id else toUnit.id

        ModalBottomSheet(
            onDismissRequest = { pickerTarget = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.nothing.cardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (pickerTarget == "FROM") "ORIGEN · ${state.category.labelEs.uppercase()}"
                    else "DESTINO · ${state.category.labelEs.uppercase()}",
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 18.sp,
                    letterSpacing = 1.4.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        SectionHeaderLabel(UnitSystem.SI)
                    }
                    items(siUnits, key = { it.id }) { unit ->
                        UnitPickerRow(
                            unit = unit,
                            selected = unit.id == activeId,
                            onClick = {
                                if (pickerTarget == "FROM") onSelectFrom(unit)
                                else onSelectTo(unit)
                                pickerTarget = null
                            }
                        )
                    }
                    item {
                        Spacer(Modifier.height(6.dp))
                        SectionHeaderLabel(UnitSystem.IMPERIAL)
                    }
                    items(imperialUnits, key = { it.id }) { unit ->
                        UnitPickerRow(
                            unit = unit,
                            selected = unit.id == activeId,
                            onClick = {
                                if (pickerTarget == "FROM") onSelectFrom(unit)
                                else onSelectTo(unit)
                                pickerTarget = null
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SystemEquivalenceSection(
    system: UnitSystem,
    units: List<MeasureUnit>,
    baseValue: Double,
    fromUnit: MeasureUnit,
    selectedToId: String,
    onPickTarget: (MeasureUnit) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeaderLabel(system)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            units.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { unit ->
                        val converted = UnitConverterEngine.convert(baseValue, fromUnit, unit)
                        val isTarget = unit.id == selectedToId
                        NothingCard(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onPickTarget(unit) },
                            cornerRadius = 18.dp,
                            borderColor = if (isTarget) MaterialTheme.nothing.signalRed else MaterialTheme.nothing.cardBorder,
                            contentPadding = 12.dp
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = unit.symbol,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isTarget) MaterialTheme.nothing.signalRed else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = unit.nameEs,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.nothing.mutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(start = 4.dp)
                                    )
                                }
                                Text(
                                    text = UnitConverterEngine.formatValue(converted),
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SectionHeaderLabel(system: UnitSystem) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(
                    if (system == UnitSystem.SI) MaterialTheme.nothing.liveGreen
                    else MaterialTheme.nothing.amber
                )
        )
        Text(
            text = system.labelEs.uppercase(),
            fontFamily = DotMatrixFontFamily,
            fontSize = 13.sp,
            letterSpacing = 1.2.sp,
            color = MaterialTheme.nothing.mutedText
        )
    }
}

@Composable
private fun SystemTag(system: UnitSystem) {
    val accent = if (system == UnitSystem.SI) MaterialTheme.nothing.liveGreen else MaterialTheme.nothing.amber
    Text(
        text = system.badge,
        fontFamily = MonoFontFamily,
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        color = accent,
        modifier = Modifier
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.14f))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    )
}

@Composable
private fun UnitSelectorPill(
    symbol: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.nothing.cardBorderStrong),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = symbol,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Elegir unidad",
                tint = MaterialTheme.nothing.mutedText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun UnitPickerRow(
    unit: MeasureUnit,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) MaterialTheme.nothing.signalRedSoft
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            )
            .border(
                1.dp,
                if (selected) MaterialTheme.nothing.signalRed else MaterialTheme.nothing.cardBorder,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = unit.symbol,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (selected) MaterialTheme.nothing.signalRed else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.width(52.dp)
            )
            Text(
                text = unit.nameEs,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        SystemTag(unit.system)
    }
}
