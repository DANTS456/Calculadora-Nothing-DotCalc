package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.MathEvaluator
import com.example.ui.components.DotBadge
import com.example.ui.components.DotMatrixPatternOverlay
import com.example.ui.components.NothingCard
import com.example.ui.components.NothingSectionHeader
import com.example.ui.components.NothingSegmentedToggle
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.nothing
import com.example.viewmodel.BmiUiState

@Composable
fun BmiScreen(
    state: BmiUiState,
    computeBmi: (BmiUiState) -> Triple<Double, String, Pair<Double, Double>>,
    onSetMetric: (Boolean) -> Unit,
    onWeightKgChange: (Float) -> Unit,
    onHeightCmChange: (Float) -> Unit,
    onWeightLbChange: (Float) -> Unit,
    onHeightInChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val (bmi, categoryLabel, healthyRange) = computeBmi(state)
    val gaugeNormalized = ((bmi - 14.0) / 28.0).toFloat().coerceIn(0.02f, 0.98f)
    val animatedMarker by animateFloatAsState(
        targetValue = gaugeNormalized,
        animationSpec = spring(),
        label = "bmi_marker"
    )

    val statusColor = when {
        bmi < 18.5 -> MaterialTheme.nothing.blue
        bmi < 25.0 -> MaterialTheme.nothing.liveGreen
        bmi < 30.0 -> MaterialTheme.nothing.amber
        else -> MaterialTheme.nothing.signalRed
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
            title = "IMC",
            subtitle = "Índice de masa corporal y rango ideal"
        )

        NothingSegmentedToggle(
            options = listOf("Métrico (kg/cm)", "Imperial (lb/in)"),
            selectedIndex = if (state.isMetric) 0 else 1,
            onSelect = { onSetMetric(it == 0) },
            modifier = Modifier.testTag("bmi_unit_toggle")
        )

        // Hero BMI Readout Card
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
                    DotBadge(text = "RESULTADO IMC", dotColor = statusColor)
                    DotBadge(text = categoryLabel, dotColor = statusColor, textColor = statusColor)
                }

                Text(
                    text = MathEvaluator.formatPlainCurrency(bmi, 1),
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 56.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("bmi_score_text")
                )

                // Segmented Classification Bar (Canvas)
                val cBlue = MaterialTheme.nothing.blue
                val cGreen = MaterialTheme.nothing.liveGreen
                val cAmber = MaterialTheme.nothing.amber
                val cRed = MaterialTheme.nothing.signalRed
                val cInk = MaterialTheme.colorScheme.onSurface

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                ) {
                    val barY = size.height * 0.42f
                    val barH = 12.dp.toPx()
                    val gap = 4.dp.toPx()
                    val w1 = size.width * ((18.5f - 14f) / 28f)
                    val w2 = size.width * ((25f - 18.5f) / 28f)
                    val w3 = size.width * ((30f - 25f) / 28f)
                    val w4 = size.width - (w1 + w2 + w3)

                    drawRoundRect(cBlue, Offset(0f, barY), Size((w1 - gap).coerceAtLeast(2f), barH), CornerRadius(8f, 8f))
                    drawRoundRect(cGreen, Offset(w1, barY), Size((w2 - gap).coerceAtLeast(2f), barH), CornerRadius(8f, 8f))
                    drawRoundRect(cAmber, Offset(w1 + w2, barY), Size((w3 - gap).coerceAtLeast(2f), barH), CornerRadius(8f, 8f))
                    drawRoundRect(cRed, Offset(w1 + w2 + w3, barY), Size(w4.coerceAtLeast(2f), barH), CornerRadius(8f, 8f))

                    val markerX = animatedMarker * size.width
                    drawCircle(
                        color = Color.Black,
                        radius = 10.dp.toPx(),
                        center = Offset(markerX, barY + barH / 2f)
                    )
                    drawCircle(
                        color = cInk,
                        radius = 7.dp.toPx(),
                        center = Offset(markerX, barY + barH / 2f)
                    )
                    drawCircle(
                        color = cRed,
                        radius = 3.dp.toPx(),
                        center = Offset(markerX, barY + barH / 2f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("<18.5", fontFamily = MonoFontFamily, fontSize = 10.sp, color = MaterialTheme.nothing.mutedText)
                    Text("18.5–24.9", fontFamily = MonoFontFamily, fontSize = 10.sp, color = MaterialTheme.nothing.mutedText)
                    Text("25–29.9", fontFamily = MonoFontFamily, fontSize = 10.sp, color = MaterialTheme.nothing.mutedText)
                    Text("30+", fontFamily = MonoFontFamily, fontSize = 10.sp, color = MaterialTheme.nothing.mutedText)
                }

                val unit = if (state.isMetric) "kg" else "lb"
                Text(
                    text = "Rango saludable estimado: ${MathEvaluator.formatPlainCurrency(healthyRange.first, 1)} – ${MathEvaluator.formatPlainCurrency(healthyRange.second, 1)} $unit",
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.nothing.mutedText
                )
            }
        }

        // Weight Slider Card
        if (state.isMetric) {
            MeasureCard(
                label = "PESO",
                valueText = "${state.weightKg.toInt()} kg",
                value = state.weightKg,
                range = 25f..220f,
                onValueChange = { onWeightKgChange(it.toInt().toFloat()) },
                onStep = { delta -> onWeightKgChange(state.weightKg + delta) }
            )
            MeasureCard(
                label = "ESTATURA",
                valueText = "${state.heightCm.toInt()} cm",
                value = state.heightCm,
                range = 110f..225f,
                onValueChange = { onHeightCmChange(it.toInt().toFloat()) },
                onStep = { delta -> onHeightCmChange(state.heightCm + delta) }
            )
        } else {
            MeasureCard(
                label = "PESO",
                valueText = "${state.weightLb.toInt()} lb",
                value = state.weightLb,
                range = 55f..480f,
                onValueChange = { onWeightLbChange(it.toInt().toFloat()) },
                onStep = { delta -> onWeightLbChange(state.weightLb + delta) }
            )
            MeasureCard(
                label = "ESTATURA",
                valueText = "${state.heightIn.toInt()} in",
                value = state.heightIn,
                range = 44f..88f,
                onValueChange = { onHeightInChange(it.toInt().toFloat()) },
                onStep = { delta -> onHeightInChange(state.heightIn + delta) }
            )
        }

        // Reference table
        NothingCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, contentPadding = 14.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CLASIFICACIÓN OMS",
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 12.sp,
                    letterSpacing = 1.2.sp,
                    color = MaterialTheme.nothing.mutedText
                )
                BmiRefRow("Bajo peso", "< 18.5", bmi < 18.5, MaterialTheme.nothing.blue)
                BmiRefRow("Normal", "18.5 – 24.9", bmi in 18.5..<25.0, MaterialTheme.nothing.liveGreen)
                BmiRefRow("Sobrepeso", "25.0 – 29.9", bmi in 25.0..<30.0, MaterialTheme.nothing.amber)
                BmiRefRow("Obesidad I", "30.0 – 34.9", bmi in 30.0..<35.0, MaterialTheme.nothing.signalRed)
                BmiRefRow("Obesidad II / III", "≥ 35.0", bmi >= 35.0, MaterialTheme.nothing.signalRed)
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun MeasureCard(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onStep: (Float) -> Unit
) {
    NothingCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = label,
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.nothing.mutedText
                    )
                    Text(
                        text = valueText,
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 28.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { onStep(-1f) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.nothing.cardBorder),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Disminuir $label")
                        }
                    }
                    Surface(
                        onClick = { onStep(1f) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Add, contentDescription = "Aumentar $label")
                        }
                    }
                }
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = range,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.nothing.signalRed,
                    activeTrackColor = MaterialTheme.nothing.signalRed,
                    inactiveTrackColor = MaterialTheme.nothing.cardBorder
                )
            )
        }
    }
}

@Composable
private fun BmiRefRow(label: String, rangeText: String, active: Boolean, dotColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (active) dotColor else MaterialTheme.nothing.cardBorderStrong)
            )
            Text(
                text = label,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                fontSize = 13.sp,
                color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.nothing.mutedText
            )
        }
        Text(
            text = rangeText,
            fontFamily = MonoFontFamily,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            color = if (active) dotColor else MaterialTheme.nothing.mutedText
        )
    }
}
