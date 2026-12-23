package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.viewmodel.DiscountUiState

@Composable
fun DiscountScreen(
    state: DiscountUiState,
    onPriceChange: (String) -> Unit,
    onDiscountChange: (String) -> Unit,
    onExtraDiscountChange: (String) -> Unit,
    onTaxChange: (String) -> Unit,
    onToggleExtra: () -> Unit,
    modifier: Modifier = Modifier
) {
    val price = state.priceInput.toDoubleOrNull() ?: 0.0
    val afterFirst = price * (1.0 - state.discountPercent / 100.0)
    val afterSecond = afterFirst * (1.0 - state.extraDiscountPercent / 100.0)
    val saved = price - afterSecond
    val effectiveDiscountPct = if (price > 0) (saved / price) * 100.0 else 0.0
    val taxAmount = afterSecond * (state.taxPercent / 100.0)
    val finalPrice = afterSecond + taxAmount

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NothingSectionHeader(
            title = "Descuentos",
            subtitle = "Calcula ahorro real, doble rebaja e IVA"
        )

        // Hero Savings Card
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
                    DotBadge(text = "PRECIO FINAL")
                    DotBadge(
                        text = "-${MathEvaluator.formatPlainCurrency(effectiveDiscountPct, 1)}%",
                        dotColor = MaterialTheme.nothing.liveGreen
                    )
                }

                Text(
                    text = "$${MathEvaluator.formatPlainCurrency(finalPrice)}",
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 46.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("discount_final_result")
                )

                // Visual segmented savings bar
                val payRatio = (1f - (effectiveDiscountPct / 100.0).toFloat()).coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.nothing.signalRedSoft)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(payRatio)
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "AHORRAS: $${MathEvaluator.formatPlainCurrency(saved)}",
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.nothing.signalRed
                        )
                        if (state.taxPercent > 0.0) {
                            Text(
                                text = "IVA: +$${MathEvaluator.formatPlainCurrency(taxAmount)}",
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.nothing.mutedText
                            )
                        }
                    }
                }
            }
        }

        // Price Input
        NothingCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PRECIO ORIGINAL",
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.nothing.mutedText
                )
                OutlinedTextField(
                    value = state.priceInput,
                    onValueChange = onPriceChange,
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
                        .testTag("discount_price_input")
                )
            }
        }

        // Editable primary discount input
        NothingCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "DESCUENTO PRINCIPAL (%)",
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.nothing.mutedText
                )
                OutlinedTextField(
                    value = state.discountPercentInput,
                    onValueChange = onDiscountChange,
                    singleLine = true,
                    placeholder = { Text("0", fontFamily = DisplayGroteskFontFamily, fontSize = 26.sp, color = MaterialTheme.nothing.mutedText.copy(alpha = 0.5f)) },
                    suffix = { Text("%", fontFamily = DotMatrixFontFamily, fontSize = 24.sp, color = MaterialTheme.nothing.signalRed) },
                    textStyle = TextStyle(
                        fontFamily = DisplayGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 28.sp,
                        color = MaterialTheme.nothing.signalRed
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.nothing.signalRed,
                        unfocusedBorderColor = MaterialTheme.nothing.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discount_percent_input")
                )
            }
        }

        // Expandable 2nd discount + Tax
        Surface(
            onClick = onToggleExtra,
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.nothing.cardSurface,
            border = BorderStroke(1.dp, MaterialTheme.nothing.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2º DESCUENTO ACUMULADO E IVA",
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = if (state.showExtraOptions) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = "Expandir opciones extra",
                    tint = MaterialTheme.nothing.mutedText
                )
            }
        }

        AnimatedVisibility(visible = state.showExtraOptions) {
            NothingCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "2º DESCUENTO (%)",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            color = MaterialTheme.nothing.mutedText
                        )
                        OutlinedTextField(
                            value = state.extraDiscountPercentInput,
                            onValueChange = onExtraDiscountChange,
                            singleLine = true,
                            placeholder = { Text("0", fontFamily = MonoFontFamily) },
                            suffix = { Text("%", fontFamily = MonoFontFamily, color = MaterialTheme.nothing.signalRed) },
                            textStyle = TextStyle(
                                fontFamily = DisplayGroteskFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 22.sp,
                                color = MaterialTheme.nothing.signalRed
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.nothing.signalRed,
                                unfocusedBorderColor = MaterialTheme.nothing.cardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("discount_extra_input")
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "IVA / IMPUESTO (%)",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            color = MaterialTheme.nothing.mutedText
                        )
                        OutlinedTextField(
                            value = state.taxPercentInput,
                            onValueChange = onTaxChange,
                            singleLine = true,
                            placeholder = { Text("0", fontFamily = MonoFontFamily) },
                            suffix = { Text("%", fontFamily = MonoFontFamily, color = MaterialTheme.nothing.mutedText) },
                            textStyle = TextStyle(
                                fontFamily = DisplayGroteskFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedBorderColor = MaterialTheme.nothing.cardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("discount_tax_input")
                        )
                    }
                }
            }
        }
    }
}
