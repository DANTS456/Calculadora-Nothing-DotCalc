package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.MathEvaluator
import com.example.ui.components.DotBadge
import com.example.ui.components.NothingCard
import com.example.ui.components.NothingSectionHeader
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.nothing
import com.example.viewmodel.StatsUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AveragesScreen(
    state: StatsUiState,
    onInputChange: (String) -> Unit,
    onAddNumbers: () -> Unit,
    onRemoveAt: (Int) -> Unit,
    onClearAll: () -> Unit,
    onLoadPreset: (List<Double>) -> Unit,
    modifier: Modifier = Modifier
) {
    val result = state.result

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NothingSectionHeader(
            title = "Medias",
            subtitle = "Estadística descriptiva y distribución",
            trailing = {
                if (state.numbers.isNotEmpty()) {
                    IconButton(onClick = onClearAll) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Vaciar datos",
                            tint = MaterialTheme.nothing.signalRed
                        )
                    }
                }
            }
        )

        // Add number input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.inputText,
                onValueChange = onInputChange,
                placeholder = { Text("Ej: 15, 20, 22.5") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onAddNumbers() }),
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.nothing.signalRed,
                    unfocusedBorderColor = MaterialTheme.nothing.cardBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("stats_number_input")
            )
            Surface(
                onClick = onAddNumbers,
                shape = CircleShape,
                color = MaterialTheme.nothing.signalRed,
                contentColor = MaterialTheme.nothing.keyEqualsText,
                modifier = Modifier
                    .size(52.dp)
                    .testTag("stats_add_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, contentDescription = "Añadir números")
                }
            }
        }

        // Quick presets
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PresetChip("Notas", { onLoadPreset(listOf(8.5, 9.0, 7.5, 10.0, 9.0, 8.0)) }, Modifier.weight(1f))
            PresetChip("Ventas", { onLoadPreset(listOf(120.0, 180.0, 150.0, 240.0, 210.0)) }, Modifier.weight(1f))
            PresetChip("Simple", { onLoadPreset(listOf(10.0, 20.0, 30.0, 40.0)) }, Modifier.weight(1f))
        }

        // Active numbers chip flow
        if (state.numbers.isNotEmpty()) {
            NothingCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, contentPadding = 12.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "CONJUNTO (${state.numbers.size})",
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.nothing.mutedText
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.numbers.forEachIndexed { idx, value ->
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.dp, MaterialTheme.nothing.cardBorder, CircleShape)
                                    .clickable { onRemoveAt(idx) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = MathEvaluator.formatNumber(value),
                                    fontFamily = MonoFontFamily,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Quitar ${value}",
                                    tint = MaterialTheme.nothing.mutedText,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (result == null) {
            NothingCard(modifier = Modifier.fillMaxWidth(), contentPadding = 24.dp) {
                Text(
                    text = "Añade uno o varios números separados por coma o espacio para calcular medias y dispersión.",
                    color = MaterialTheme.nothing.mutedText
                )
            }
        } else {
            // Hero Mean Card + Distribution Dot Chart
            NothingCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                borderColor = MaterialTheme.nothing.cardBorderStrong,
                contentPadding = 18.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DotBadge(text = "MEDIA ARITMÉTICA (x̄)")
                        DotBadge(text = "n = ${result.count}", showDot = false)
                    }

                    Text(
                        text = MathEvaluator.formatNumber(result.mean),
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 44.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("stats_mean_result")
                    )

                    // Canvas Distribution Bar Chart with Mean Reference Line
                    val barColor = MaterialTheme.colorScheme.onSurface
                    val accentColor = MaterialTheme.nothing.signalRed
                    val trackColor = MaterialTheme.nothing.cardBorder
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                    ) {
                        val vals = state.numbers.takeLast(24)
                        if (vals.isEmpty()) return@Canvas
                        val maxVal = vals.maxOrNull()?.coerceAtLeast(1e-6) ?: 1.0
                        val minVal = vals.minOrNull()?.coerceAtMost(0.0) ?: 0.0
                        val span = (maxVal - minVal).coerceAtLeast(1e-6)
                        val count = vals.size
                        val slot = size.width / count
                        val barW = (slot * 0.62f).coerceAtLeast(4f)
                        vals.forEachIndexed { i, v ->
                            val norm = ((v - minVal) / span).toFloat().coerceIn(0.08f, 1f)
                            val h = norm * (size.height - 8f)
                            val x = i * slot + (slot - barW) / 2f
                            drawRoundRect(
                                color = if (v >= result.mean) barColor else trackColor,
                                topLeft = Offset(x, size.height - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                        val meanNorm = ((result.mean - minVal) / span).toFloat().coerceIn(0f, 1f)
                        val meanY = size.height - (meanNorm * (size.height - 8f))
                        drawLine(
                            color = accentColor,
                            start = Offset(0f, meanY),
                            end = Offset(size.width, meanY),
                            strokeWidth = 3f
                        )
                    }
                    Text(
                        text = "Línea roja = media · Barras blancas ≥ media",
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        color = MaterialTheme.nothing.mutedText
                    )
                }
            }

            // Bento Stats Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPairRow("MEDIANA", MathEvaluator.formatNumber(result.median), "MODA", result.modeLabel)
                StatPairRow(
                    "MEDIA GEOM.",
                    result.geometricMean?.let { MathEvaluator.formatNumber(it) } ?: "N/A",
                    "MEDIA ARM.",
                    result.harmonicMean?.let { MathEvaluator.formatNumber(it) } ?: "N/A"
                )
                StatPairRow("MÍNIMO", MathEvaluator.formatNumber(result.min), "MÁXIMO", MathEvaluator.formatNumber(result.max))
                StatPairRow("SUMA TOTAL", MathEvaluator.formatNumber(result.sum), "RANGO", MathEvaluator.formatNumber(result.range))
                StatPairRow(
                    "DESV. EST. (σ)",
                    MathEvaluator.formatNumber(result.stdDevPop),
                    "VARIANZA (σ²)",
                    MathEvaluator.formatNumber(result.variancePop)
                )
            }
        }
    }
}

@Composable
private fun PresetChip(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.nothing.cardSurface,
        border = BorderStroke(1.dp, MaterialTheme.nothing.cardBorder),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label.uppercase(),
                fontFamily = MonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun StatPairRow(l1: String, v1: String, l2: String, v2: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatBox(l1, v1, Modifier.weight(1f))
        StatBox(l2, v2, Modifier.weight(1f))
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    NothingCard(modifier = modifier, cornerRadius = 18.dp, contentPadding = 12.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                fontFamily = MonoFontFamily,
                fontSize = 9.sp,
                letterSpacing = 0.8.sp,
                color = MaterialTheme.nothing.mutedText
            )
            Text(
                text = value,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
