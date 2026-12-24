package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CalculationHistoryEntity
import com.example.ui.components.DotBadge
import com.example.ui.components.DotMatrixPatternOverlay
import com.example.ui.components.NothingKeyButton
import com.example.ui.theme.DisplayGroteskFontFamily
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.nothing
import com.example.viewmodel.CalcUiState

@Composable
fun CalculatorScreen(
    state: CalcUiState,
    recentHistory: List<CalculationHistoryEntity>,
    onAppendToken: (String) -> Unit,
    onSmartParen: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEvaluate: () -> Unit,
    onToggleScientific: () -> Unit,
    onToggleInverse: () -> Unit,
    onToggleDegree: () -> Unit,
    onOpenHistory: () -> Unit,
    onReuseHistory: (CalculationHistoryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // DISPLAY PANEL
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (state.isScientific) 0.92f else 1.25f)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.nothing.cardSurface)
                .border(BorderStroke(1.dp, MaterialTheme.nothing.cardBorder), RoundedCornerShape(28.dp))
        ) {
            DotMatrixPatternOverlay(
                modifier = Modifier.fillMaxSize(),
                dotSpacing = 20.dp,
                dotRadius = 1.dp,
                color = MaterialTheme.nothing.dotGrid.copy(alpha = 0.65f)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Status chips + History button in top-right corner inside the display box
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DotBadge(
                            text = if (state.isScientific) "SCI" else "STD",
                            dotColor = if (state.isScientific) MaterialTheme.nothing.signalRed else MaterialTheme.nothing.mutedText
                        )
                        if (state.isScientific) {
                            Surface(
                                onClick = onToggleDegree,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .testTag("toggle_deg_rad")
                            ) {
                                Text(
                                    text = if (state.isDegree) "DEG" else "RAD",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.nothing.signalRed,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End)
                    ) {
                        val lastItem = recentHistory.firstOrNull()
                        if (lastItem != null) {
                            Text(
                                text = "${lastItem.expression} = ${lastItem.result}",
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                color = MaterialTheme.nothing.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onReuseHistory(lastItem) }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }

                        Surface(
                            onClick = onOpenHistory,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, MaterialTheme.nothing.cardBorderStrong),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("calc_history_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = "Historial de operaciones",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(21.dp)
                                )
                                if (recentHistory.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 10.dp, end = 10.dp)
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.nothing.signalRed)
                                    )
                                }
                            }
                        }
                    }
                }

                // Main Expression + Live Result Readout
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    val exprScroll = rememberScrollState()
                    val displayExpr = state.expression.ifEmpty { "0" }
                    val exprSize = when {
                        displayExpr.length <= 9 -> if (state.isScientific) 46.sp else 54.sp
                        displayExpr.length <= 14 -> if (state.isScientific) 34.sp else 40.sp
                        else -> 28.sp
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(exprScroll, reverseScrolling = true),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = displayExpr,
                            fontFamily = DisplayGroteskFontFamily,
                            fontWeight = FontWeight.Light,
                            fontSize = exprSize,
                            lineHeight = exprSize * 1.08f,
                            color = if (state.expression.isEmpty()) {
                                MaterialTheme.nothing.mutedText.copy(alpha = 0.4f)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("calc_expression_display")
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    val subText = state.errorMessage ?: if (state.previewResult.isNotEmpty()) "= ${state.previewResult}" else " "
                    val subColor = if (state.errorMessage != null) MaterialTheme.nothing.signalRed else MaterialTheme.nothing.mutedText
                    Text(
                        text = subText,
                        fontFamily = if (state.errorMessage != null) MonoFontFamily else DotMatrixFontFamily,
                        fontSize = if (state.errorMessage != null) 14.sp else 24.sp,
                        letterSpacing = 0.5.sp,
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("calc_preview_display")
                    )
                }
            }
        }

        // Toolbar row: Scientific Mode toggle + Quick Backspace
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = onToggleScientific,
                shape = CircleShape,
                color = if (state.isScientific) MaterialTheme.colorScheme.onBackground else MaterialTheme.nothing.cardSurface,
                contentColor = if (state.isScientific) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, if (state.isScientific) MaterialTheme.colorScheme.onBackground else MaterialTheme.nothing.cardBorder),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("toggle_scientific_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (state.isScientific) MaterialTheme.nothing.signalRed else MaterialTheme.nothing.mutedText)
                    )
                    Text(
                        text = if (state.isScientific) "CIENTÍFICA ON" else "EXPANDIR CIENTÍFICA f(x)",
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = if (state.isScientific) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (state.isScientific) "Contraer científica" else "Expandir científica",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                onClick = onBackspace,
                shape = CircleShape,
                color = MaterialTheme.nothing.cardSurface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, MaterialTheme.nothing.cardBorder),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("calc_backspace_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Borrar último carácter",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Expandable Scientific Panel
        AnimatedVisibility(
            visible = state.isScientific,
            enter = expandVertically(
                animationSpec = androidx.compose.animation.core.tween(durationMillis = 190)
            ) + fadeIn(animationSpec = androidx.compose.animation.core.tween(durationMillis = 150)),
            exit = shrinkVertically(
                animationSpec = androidx.compose.animation.core.tween(durationMillis = 160)
            ) + fadeOut(animationSpec = androidx.compose.animation.core.tween(durationMillis = 120))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.nothing.cardSurface)
                    .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(22.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val inv = state.isInverse
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SciKey(
                        label = "2nd",
                        active = inv,
                        onClick = onToggleInverse,
                        modifier = Modifier.weight(1f)
                    )
                    SciKey(
                        label = if (inv) "asin" else "sin",
                        onClick = { onAppendToken(if (inv) "asin(" else "sin(") },
                        modifier = Modifier.weight(1f)
                    )
                    SciKey(
                        label = if (inv) "acos" else "cos",
                        onClick = { onAppendToken(if (inv) "acos(" else "cos(") },
                        modifier = Modifier.weight(1f)
                    )
                    SciKey(
                        label = if (inv) "atan" else "tan",
                        onClick = { onAppendToken(if (inv) "atan(" else "tan(") },
                        modifier = Modifier.weight(1f)
                    )
                    SciKey(
                        label = if (state.isDegree) "DEG" else "RAD",
                        active = !state.isDegree,
                        onClick = onToggleDegree,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SciKey(
                        label = if (inv) "eˣ" else "ln",
                        onClick = { onAppendToken(if (inv) "exp(" else "ln(") },
                        modifier = Modifier.weight(1f)
                    )
                    SciKey(
                        label = if (inv) "10ˣ" else "log",
                        onClick = { onAppendToken(if (inv) "10^" else "log(") },
                        modifier = Modifier.weight(1f)
                    )
                    SciKey(
                        label = if (inv) "∛" else "√",
                        onClick = { onAppendToken(if (inv) "∛(" else "√(") },
                        modifier = Modifier.weight(1f)
                    )
                    SciKey(
                        label = if (inv) "x³" else "x²",
                        onClick = { onAppendToken(if (inv) "^3" else "^2") },
                        modifier = Modifier.weight(1f)
                    )
                    SciKey(
                        label = "xʸ",
                        onClick = { onAppendToken("^") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SciKey(label = "π", onClick = { onAppendToken("π") }, modifier = Modifier.weight(1f))
                    SciKey(label = "e", onClick = { onAppendToken("e") }, modifier = Modifier.weight(1f))
                    SciKey(label = "(", onClick = { onAppendToken("(") }, modifier = Modifier.weight(1f))
                    SciKey(label = ")", onClick = { onAppendToken(")") }, modifier = Modifier.weight(1f))
                    SciKey(label = "x!", onClick = { onAppendToken("!") }, modifier = Modifier.weight(1f))
                }
            }
        }

        // MAIN TACTILE KEYPAD
        val keyGap = if (state.isScientific) 8.dp else 10.dp
        val keyHeightWeight = if (state.isScientific) 1.55f else 1.85f
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(keyHeightWeight),
            verticalArrangement = Arrangement.spacedBy(keyGap)
        ) {
            val rowModifier = Modifier
                .fillMaxWidth()
                .weight(1f)

            // Row 1: AC, ( ), %, ÷
            Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(keyGap)) {
                NothingKeyButton(
                    label = "AC",
                    onClick = onClear,
                    containerColor = MaterialTheme.nothing.signalRedSoft,
                    contentColor = MaterialTheme.nothing.signalRed,
                    borderColor = MaterialTheme.nothing.signalRed.copy(alpha = 0.45f),
                    useMono = true,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .testTag("key_ac")
                )
                NothingKeyButton(
                    label = "( )",
                    onClick = onSmartParen,
                    containerColor = MaterialTheme.nothing.keyFunction,
                    contentColor = MaterialTheme.nothing.keyFunctionText,
                    useMono = true,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .testTag("key_paren")
                )
                NothingKeyButton(
                    label = "%",
                    onClick = { onAppendToken("%") },
                    containerColor = MaterialTheme.nothing.keyFunction,
                    contentColor = MaterialTheme.nothing.keyFunctionText,
                    fontSize = 22.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .testTag("key_percent")
                )
                NothingKeyButton(
                    label = "÷",
                    onClick = { onAppendToken("÷") },
                    containerColor = MaterialTheme.nothing.keyOperator,
                    contentColor = MaterialTheme.nothing.keyOperatorText,
                    borderColor = null,
                    fontSize = 28.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .testTag("key_div")
                )
            }

            // Row 2: 7 8 9 ×
            Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(keyGap)) {
                DigitKey("7", { onAppendToken("7") }, Modifier.weight(1f).fillMaxSize().testTag("key_7"))
                DigitKey("8", { onAppendToken("8") }, Modifier.weight(1f).fillMaxSize().testTag("key_8"))
                DigitKey("9", { onAppendToken("9") }, Modifier.weight(1f).fillMaxSize().testTag("key_9"))
                NothingKeyButton(
                    label = "×",
                    onClick = { onAppendToken("×") },
                    containerColor = MaterialTheme.nothing.keyOperator,
                    contentColor = MaterialTheme.nothing.keyOperatorText,
                    borderColor = null,
                    fontSize = 28.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .testTag("key_mul")
                )
            }

            // Row 3: 4 5 6 -
            Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(keyGap)) {
                DigitKey("4", { onAppendToken("4") }, Modifier.weight(1f).fillMaxSize().testTag("key_4"))
                DigitKey("5", { onAppendToken("5") }, Modifier.weight(1f).fillMaxSize().testTag("key_5"))
                DigitKey("6", { onAppendToken("6") }, Modifier.weight(1f).fillMaxSize().testTag("key_6"))
                NothingKeyButton(
                    label = "−",
                    onClick = { onAppendToken("-") },
                    containerColor = MaterialTheme.nothing.keyOperator,
                    contentColor = MaterialTheme.nothing.keyOperatorText,
                    borderColor = null,
                    fontSize = 28.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .testTag("key_sub")
                )
            }

            // Row 4: 1 2 3 +
            Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(keyGap)) {
                DigitKey("1", { onAppendToken("1") }, Modifier.weight(1f).fillMaxSize().testTag("key_1"))
                DigitKey("2", { onAppendToken("2") }, Modifier.weight(1f).fillMaxSize().testTag("key_2"))
                DigitKey("3", { onAppendToken("3") }, Modifier.weight(1f).fillMaxSize().testTag("key_3"))
                NothingKeyButton(
                    label = "+",
                    onClick = { onAppendToken("+") },
                    containerColor = MaterialTheme.nothing.keyOperator,
                    contentColor = MaterialTheme.nothing.keyOperatorText,
                    borderColor = null,
                    fontSize = 28.sp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .testTag("key_add")
                )
            }

            // Row 5: 0 (wide pill), ., = (Signal Red)
            Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(keyGap)) {
                NothingKeyButton(
                    label = "0",
                    onClick = { onAppendToken("0") },
                    fontSize = 26.sp,
                    shape = RoundedCornerShape(36.dp),
                    modifier = Modifier
                        .weight(2.05f)
                        .fillMaxSize()
                        .testTag("key_0")
                )
                DigitKey(".", { onAppendToken(".") }, Modifier.weight(1f).fillMaxSize().testTag("key_dot"))
                NothingKeyButton(
                    label = "=",
                    onClick = onEvaluate,
                    containerColor = MaterialTheme.nothing.keyEquals,
                    contentColor = MaterialTheme.nothing.keyEqualsText,
                    borderColor = null,
                    fontSize = 30.sp,
                    isAccent = true,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .testTag("key_equals")
                )
            }
        }
    }
}

@Composable
private fun DigitKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NothingKeyButton(
        label = label,
        onClick = onClick,
        containerColor = MaterialTheme.nothing.keyNumber,
        contentColor = MaterialTheme.nothing.keyNumberText,
        fontSize = 26.sp,
        modifier = modifier
    )
}

@Composable
private fun SciKey(
    label: String,
    onClick: () -> Unit,
    active: Boolean = false,
    modifier: Modifier = Modifier
) {
    NothingKeyButton(
        label = label,
        onClick = onClick,
        containerColor = if (active) MaterialTheme.nothing.keyEquals else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (active) MaterialTheme.nothing.keyEqualsText else MaterialTheme.colorScheme.onSurface,
        borderColor = if (active) MaterialTheme.nothing.keyEquals else MaterialTheme.nothing.cardBorder,
        fontSize = 13.sp,
        useMono = true,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.height(48.dp)
    )
}
