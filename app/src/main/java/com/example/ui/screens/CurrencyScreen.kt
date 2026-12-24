package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.engine.CurrencyCatalog
import com.example.engine.MathEvaluator
import com.example.ui.components.DotBadge
import com.example.ui.components.NothingCard
import com.example.ui.components.NothingSectionHeader
import com.example.ui.theme.DisplayGroteskFontFamily
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.nothing
import com.example.viewmodel.CurrencyUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyScreen(
    state: CurrencyUiState,
    convert: (Double, String, String, Map<String, Double>) -> Double?,
    onAmountChange: (String) -> Unit,
    onSelectFrom: (String) -> Unit,
    onSelectTo: (String) -> Unit,
    onSwap: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pickerTarget by remember { mutableStateOf<String?>(null) } // "FROM" or "TO"
    var swapRotationStep by remember { mutableIntStateOf(0) }
    val swapRotation by animateFloatAsState(
        targetValue = swapRotationStep * 180f,
        animationSpec = tween(260),
        label = "swap_spin"
    )

    val fromMeta = remember(state.fromCode) { CurrencyCatalog.get(state.fromCode) }
    val toMeta = remember(state.toCode) { CurrencyCatalog.get(state.toCode) }
    val amount = state.amountInput.toDoubleOrNull() ?: 0.0
    val converted = convert(amount, state.fromCode, state.toCode, state.ratesFromUsd)
    val unitRate = convert(1.0, state.fromCode, state.toCode, state.ratesFromUsd)

    val lastTimeText = remember(state.lastUpdated) {
        if (state.lastUpdated <= 0L) "Sin sincronizar"
        else {
            val fmt = SimpleDateFormat("dd MMM HH:mm", Locale.forLanguageTag("es-ES"))
            fmt.format(Date(state.lastUpdated))
        }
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
            title = "Divisas",
            subtitle = "Actualización automática en vivo",
            trailing = {
                IconButton(
                    onClick = onRefresh,
                    enabled = !state.isLoading,
                    modifier = Modifier.testTag("currency_refresh_button")
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.nothing.signalRed
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Actualizar tasas ahora",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        )

        // Status Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DotBadge(
                text = when {
                    state.isLoading -> "ACTUALIZANDO..."
                    state.isLiveSource -> "EN VIVO · $lastTimeText"
                    state.ratesFromUsd.isNotEmpty() -> "CACHÉ · $lastTimeText"
                    else -> "SIN CONEXIÓN"
                },
                dotColor = when {
                    state.isLoading -> MaterialTheme.nothing.amber
                    state.isLiveSource -> MaterialTheme.nothing.liveGreen
                    state.ratesFromUsd.isNotEmpty() -> MaterialTheme.nothing.amber
                    else -> MaterialTheme.nothing.signalRed
                }
            )
            if (unitRate != null) {
                Text(
                    text = "1 ${state.fromCode} = ${MathEvaluator.formatPlainCurrency(unitRate, if (unitRate < 0.1) 5 else 4)} ${state.toCode}",
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.nothing.mutedText,
                    maxLines = 1
                )
            }
        }

        if (state.errorMessage != null) {
            NothingCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = MaterialTheme.nothing.signalRed.copy(alpha = 0.5f),
                containerColor = MaterialTheme.nothing.signalRedSoft,
                contentPadding = 12.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = state.errorMessage,
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = onRefresh,
                        shape = CircleShape,
                        color = MaterialTheme.nothing.signalRed,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = "REINTENTAR",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.nothing.keyEqualsText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // FROM CARD + SWAP + TO CARD
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // FROM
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
                            Text(
                                text = "CONVIERTES",
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp,
                                color = MaterialTheme.nothing.mutedText
                            )
                            CurrencySelectorPill(
                                flag = fromMeta.flag,
                                code = fromMeta.code,
                                onClick = { pickerTarget = "FROM" },
                                modifier = Modifier.testTag("currency_from_picker")
                            )
                        }

                        OutlinedTextField(
                            value = state.amountInput,
                            onValueChange = onAmountChange,
                            singleLine = true,
                            placeholder = { Text("0.00", color = MaterialTheme.nothing.mutedText.copy(alpha = 0.4f)) },
                            prefix = {
                                Text(
                                    text = "${fromMeta.symbol} ",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 22.sp,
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
                                .fillMaxWidth()
                                .testTag("currency_amount_input")
                        )

                        Text(
                            text = fromMeta.nameEs,
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.nothing.mutedText
                        )
                    }
                }

                // TO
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
                            Text(
                                text = "RECIBES",
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp,
                                color = MaterialTheme.nothing.mutedText
                            )
                            CurrencySelectorPill(
                                flag = toMeta.flag,
                                code = toMeta.code,
                                onClick = { pickerTarget = "TO" },
                                modifier = Modifier.testTag("currency_to_picker")
                            )
                        }

                        val resultStr = if (converted != null) {
                            "${toMeta.symbol} ${MathEvaluator.formatPlainCurrency(converted, if (converted < 1 && converted > 0) 4 else 2)}"
                        } else {
                            "—"
                        }

                        Text(
                            text = resultStr,
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 34.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("currency_result_text")
                        )

                        Text(
                            text = toMeta.nameEs,
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.nothing.mutedText
                        )
                    }
                }
            }

            // Floating tactile Swap button right between cards
            Surface(
                onClick = {
                    swapRotationStep++
                    onSwap()
                },
                shape = CircleShape,
                color = MaterialTheme.nothing.signalRed,
                contentColor = MaterialTheme.nothing.keyEqualsText,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
                    .testTag("currency_swap_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Intercambiar monedas",
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(swapRotation)
                    )
                }
            }
        }

        // Quick preset amounts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("10", "50", "100", "500", "1000").forEach { preset ->
                val isCurrent = state.amountInput == preset
                Surface(
                    onClick = { onAmountChange(preset) },
                    shape = CircleShape,
                    color = if (isCurrent) MaterialTheme.colorScheme.onBackground else MaterialTheme.nothing.cardSurface,
                    contentColor = if (isCurrent) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, if (isCurrent) MaterialTheme.colorScheme.onBackground else MaterialTheme.nothing.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = preset,
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Multi-currency quick board
        if (state.ratesFromUsd.isNotEmpty()) {
            Text(
                text = "TABLERO RÁPIDO · BASE ${state.fromCode}",
                fontFamily = DotMatrixFontFamily,
                fontSize = 13.sp,
                letterSpacing = 1.2.sp,
                color = MaterialTheme.nothing.mutedText,
                modifier = Modifier.padding(top = 6.dp)
            )

            val boardCodes = CurrencyCatalog.quickBoardCodes.filter { it != state.fromCode }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                boardCodes.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { code ->
                            val meta = CurrencyCatalog.get(code)
                            val valConv = convert(amount, state.fromCode, code, state.ratesFromUsd)
                            NothingCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSelectTo(code) },
                                cornerRadius = 18.dp,
                                borderColor = if (code == state.toCode) MaterialTheme.nothing.signalRed else MaterialTheme.nothing.cardBorder,
                                contentPadding = 12.dp
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(meta.flag, fontSize = 14.sp)
                                        Text(
                                            text = code,
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = if (valConv != null) {
                                            "${meta.symbol}${MathEvaluator.formatPlainCurrency(valConv, if (valConv < 1) 3 else 2)}"
                                        } else "—",
                                        fontFamily = MonoFontFamily,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.nothing.mutedText,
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

    if (pickerTarget != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var searchQuery by remember { mutableStateOf("") }
        val filteredList = remember(searchQuery) {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) CurrencyCatalog.all
            else CurrencyCatalog.all.filter {
                it.code.lowercase().contains(q) || it.nameEs.lowercase().contains(q)
            }
        }

        ModalBottomSheet(
            onDismissRequest = { pickerTarget = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.nothing.cardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (pickerTarget == "FROM") "MONEDA ORIGEN" else "MONEDA DESTINO",
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 18.sp,
                    letterSpacing = 1.4.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar USD, EUR, Peso...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.nothing.signalRed,
                        unfocusedBorderColor = MaterialTheme.nothing.cardBorder
                    )
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredList, key = { it.code }) { meta ->
                        val activeCode = if (pickerTarget == "FROM") state.fromCode else state.toCode
                        val isSelected = meta.code == activeCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) MaterialTheme.nothing.signalRedSoft
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) MaterialTheme.nothing.signalRed else MaterialTheme.nothing.cardBorder,
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    if (pickerTarget == "FROM") onSelectFrom(meta.code)
                                    else onSelectTo(meta.code)
                                    pickerTarget = null
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(meta.flag, fontSize = 20.sp)
                                Column {
                                    Text(
                                        text = meta.code,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = meta.nameEs,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.nothing.mutedText
                                    )
                                }
                            }
                            Text(
                                text = meta.symbol,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) MaterialTheme.nothing.signalRed else MaterialTheme.nothing.mutedText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrencySelectorPill(
    flag: String,
    code: String,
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
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(flag, fontSize = 16.sp)
            Text(
                text = code,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Elegir divisa",
                tint = MaterialTheme.nothing.mutedText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
