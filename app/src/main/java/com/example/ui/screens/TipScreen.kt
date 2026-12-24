package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.MathEvaluator
import com.example.ui.components.DotBadge
import com.example.ui.components.DotMatrixPatternOverlay
import com.example.ui.components.NothingCard
import com.example.ui.components.NothingSectionHeader
import com.example.ui.theme.DisplayGroteskFontFamily
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.nothing
import com.example.viewmodel.TipUiState
import kotlin.math.ceil

@Composable
fun TipScreen(
    state: TipUiState,
    onBillChange: (String) -> Unit,
    onTipPercentChange: (Float) -> Unit,
    onPeopleChange: (Int) -> Unit,
    onToggleRoundUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bill = state.billInput.toDoubleOrNull() ?: 0.0
    val rawTip = bill * (state.tipPercent / 100.0)
    val rawTotal = bill + rawTip
    val total = if (state.roundUp) ceil(rawTotal) else rawTotal
    val tip = total - bill
    val perPerson = if (state.peopleCount > 0) total / state.peopleCount else total
    val tipPerPerson = if (state.peopleCount > 0) tip / state.peopleCount else tip

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NothingSectionHeader(
            title = "Propinas",
            subtitle = "Calcula el total y divide la cuenta"
        )

        // Hero Result Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.nothing.cardSurface)
                .border(BorderStroke(1.dp, MaterialTheme.nothing.cardBorderStrong), RoundedCornerShape(28.dp))
        ) {
            DotMatrixPatternOverlay(
                modifier = Modifier.matchParentSize(),
                color = MaterialTheme.nothing.dotGrid.copy(alpha = 0.55f)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DotBadge(text = "POR PERSONA")
                    DotBadge(
                        text = "${state.tipPercent.toInt()}% PROPINA",
                        showDot = false
                    )
                }

                Text(
                    text = "$${MathEvaluator.formatPlainCurrency(perPerson)}",
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 48.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("tip_per_person_result")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricCol("PROPINA TOTAL", "$${MathEvaluator.formatPlainCurrency(tip)}", MaterialTheme.nothing.signalRed)
                    MetricCol("PROP. C/U", "$${MathEvaluator.formatPlainCurrency(tipPerPerson)}", MaterialTheme.colorScheme.onSurface)
                    MetricCol("CUENTA FINAL", "$${MathEvaluator.formatPlainCurrency(total)}", MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // Bill Input Card
        NothingCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "IMPORTE DE LA CUENTA",
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.nothing.mutedText
                )
                OutlinedTextField(
                    value = state.billInput,
                    onValueChange = onBillChange,
                    singleLine = true,
                    prefix = { Text("$ ", fontFamily = MonoFontFamily, fontSize = 22.sp, color = MaterialTheme.nothing.mutedText) },
                    textStyle = TextStyle(
                        fontFamily = DisplayGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 28.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.nothing.signalRed,
                        unfocusedBorderColor = MaterialTheme.nothing.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tip_bill_input")
                )
            }
        }

        // Tip % Presets + Slider
        NothingCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PORCENTAJE",
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.nothing.mutedText
                    )
                    Text(
                        text = "${state.tipPercent.toInt()}%",
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 22.sp,
                        color = MaterialTheme.nothing.signalRed
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(5, 10, 12, 15, 18, 20).forEach { pct ->
                        val selected = state.tipPercent.toInt() == pct
                        Surface(
                            onClick = { onTipPercentChange(pct.toFloat()) },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.nothing.cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$pct%",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Slider(
                    value = state.tipPercent,
                    onValueChange = { onTipPercentChange(it.toInt().toFloat()) },
                    valueRange = 0f..35f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.nothing.signalRed,
                        activeTrackColor = MaterialTheme.nothing.signalRed,
                        inactiveTrackColor = MaterialTheme.nothing.cardBorder
                    )
                )
            }
        }

        // Split people stepper + Round Up toggle
        NothingCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "DIVIDIR ENTRE",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.nothing.mutedText
                        )
                        Text(
                            text = "${state.peopleCount} ${if (state.peopleCount == 1) "persona" else "personas"}",
                            fontFamily = DisplayGroteskFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { onPeopleChange(state.peopleCount - 1) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.nothing.cardBorder),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Menos personas")
                            }
                        }
                        Text(
                            text = "${state.peopleCount}",
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            onClick = { onPeopleChange(state.peopleCount + 1) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.onBackground,
                            contentColor = MaterialTheme.colorScheme.background,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Add, contentDescription = "Más personas")
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "REDONDEAR TOTAL",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.nothing.mutedText
                        )
                        Text(
                            text = "Ajustar al entero superior",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Switch(
                        checked = state.roundUp,
                        onCheckedChange = { onToggleRoundUp() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.nothing.keyEqualsText,
                            checkedTrackColor = MaterialTheme.nothing.signalRed
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCol(label: String, value: String, valueColor: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontFamily = MonoFontFamily,
            fontSize = 9.sp,
            letterSpacing = 0.7.sp,
            color = MaterialTheme.nothing.mutedText
        )
        Text(
            text = value,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = valueColor
        )
    }
}
