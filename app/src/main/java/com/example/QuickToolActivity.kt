package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PreferencesManager
import com.example.data.local.UserPreferences
import com.example.data.repository.CalculatorRepository
import com.example.data.repository.RateRefreshResult
import com.example.engine.CurrencyCatalog
import com.example.engine.MathEvaluator
import com.example.engine.MeasureUnit
import com.example.engine.StatsEngine
import com.example.engine.UnitCategory
import com.example.engine.UnitConverterEngine
import com.example.engine.UnitSystem
import com.example.ui.components.DotBadge
import com.example.ui.components.NothingKeyButton
import com.example.ui.theme.DisplayGroteskFontFamily
import com.example.ui.theme.DotCalcTheme
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.nothing
import kotlinx.coroutines.launch
import kotlin.math.pow

/**
 * Floating translucent popup Activity opened by the "Despliegue Rápido" home screen widget.
 * Displays a simplified, ultra-fast mini version of the selected tool without opening the full app.
 */
class QuickToolActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val route = intent?.getStringExtra("extra_destination") ?: "calc"
        val isSci = intent?.getBooleanExtra("extra_scientific", false) ?: false

        val prefsManager = PreferencesManager(this)
        setContent {
            val prefs by prefsManager.preferences.collectAsStateWithLifecycle(initialValue = UserPreferences())
            DotCalcTheme(themeMode = prefs.themeMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { finish() }
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FloatingToolCard(
                        initialRoute = route,
                        isScientific = isSci,
                        onClose = { finish() },
                        onOpenFull = { targetRoute, sci ->
                            val full = Intent(this@QuickToolActivity, MainActivity::class.java).apply {
                                putExtra("extra_destination", targetRoute)
                                putExtra("extra_scientific", sci)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            }
                            startActivity(full)
                            finish()
                        },
                        modifier = Modifier
                            .widthIn(max = 420.dp)
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { /* consume clicks inside card */ }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        recreate()
    }
}

@Composable
private fun FloatingToolCard(
    initialRoute: String,
    isScientific: Boolean,
    onClose: () -> Unit,
    onOpenFull: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val label = when {
        initialRoute == "calc" && isScientific -> "CIENTÍFICA f(x)"
        initialRoute == "calc" -> "CALC RÁPIDA"
        initialRoute == "divisas" -> "DIVISAS RÁPIDO"
        initialRoute == "unidades" -> "MEDIDAS SI / ENG"
        initialRoute == "propinas" -> "PROPINAS RÁPIDO"
        initialRoute == "descuentos" -> "DESCUENTOS"
        initialRoute == "medias" -> "MEDIAS RÁPIDO"
        initialRoute == "imc" -> "IMC RÁPIDO"
        else -> "DOTCALC"
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .background(MaterialTheme.nothing.cardSurface)
            .border(BorderStroke(1.dp, MaterialTheme.nothing.cardBorderStrong), RoundedCornerShape(30.dp))
            .padding(18.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DotBadge(text = label, dotColor = MaterialTheme.nothing.signalRed)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onOpenFull(initialRoute, isScientific) }) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInFull,
                        contentDescription = "Abrir app completa",
                        tint = MaterialTheme.nothing.mutedText,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar ventana flotante",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        // Dynamic Simplified Tool Content
        AnimatedContent(
            targetState = initialRoute,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "floating_tool"
        ) { route ->
            when (route) {
                "divisas" -> MiniCurrencyPopup()
                "unidades" -> MiniUnitsPopup()
                "propinas" -> MiniTipPopup()
                "descuentos" -> MiniDiscountPopup()
                "medias" -> MiniStatsPopup()
                "imc" -> MiniBmiPopup()
                else -> MiniCalcPopup(isScientific = isScientific)
            }
        }
    }
}

@Composable
private fun MiniCurrencyPopup() {
    val context = LocalContext.current
    val repo = remember(context) { CalculatorRepository(context) }
    val scope = rememberCoroutineScope()

    var amountText by remember { mutableStateOf("100") }
    var fromCode by remember { mutableStateOf("USD") }
    var toCode by remember { mutableStateOf("MXN") }
    var rates by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }
    var loading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val cached = repo.getCachedRatesMap()
        if (cached.isNotEmpty()) rates = cached
        loading = true
        when (val res = repo.refreshLiveRates()) {
            is RateRefreshResult.Success -> rates = res.rates
            is RateRefreshResult.Failure -> Unit
        }
        loading = false
    }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val result = remember(amount, fromCode, toCode, rates) {
        if (rates.isEmpty()) null
        else {
            val rf = if (fromCode == "USD") 1.0 else rates[fromCode]
            val rt = if (toCode == "USD") 1.0 else rates[toCode]
            if (rf != null && rt != null && rf > 0.0) (amount / rf) * rt else null
        }
    }

    val pairChoices = listOf("USD", "EUR", "MXN", "GBP", "JPY", "BRL", "COP", "ARS")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = amountText,
                onValueChange = { raw ->
                    val c = raw.filter { it.isDigit() || it == '.' }.take(12)
                    if (c.count { it == '.' } <= 1) amountText = c
                },
                singleLine = true,
                label = { Text(fromCode, fontFamily = MonoFontFamily) },
                textStyle = TextStyle(fontFamily = DisplayGroteskFontFamily, fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurface),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.nothing.signalRed, unfocusedBorderColor = MaterialTheme.nothing.cardBorder),
                modifier = Modifier.weight(1f)
            )
            Surface(
                onClick = {
                    val tmp = fromCode; fromCode = toCode; toCode = tmp
                },
                shape = CircleShape,
                color = MaterialTheme.nothing.signalRed,
                contentColor = MaterialTheme.nothing.keyEqualsText,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Invertir divisas")
                }
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            pairChoices.forEach { code ->
                val active = code == toCode
                Surface(
                    onClick = { toCode = code },
                    shape = CircleShape,
                    color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (active) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.height(40.dp)
                ) {
                    Box(Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                        Text("${CurrencyCatalog.get(code).flag} $code", fontFamily = MonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (result != null) {
                            "${CurrencyCatalog.get(toCode).symbol} ${MathEvaluator.formatPlainCurrency(result, if (result < 1) 4 else 2)} $toCode"
                        } else if (loading) "Actualizando..." else "Sin conexión",
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 28.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (rates.isNotEmpty()) "$fromCode → $toCode" else "Toca actualizar",
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        color = MaterialTheme.nothing.mutedText
                    )
                }
                IconButton(
                    onClick = {
                        scope.launch {
                            loading = true
                            val res = repo.refreshLiveRates()
                            if (res is RateRefreshResult.Success) rates = res.rates
                            loading = false
                        }
                    }
                ) {
                    if (loading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.nothing.signalRed)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Actualizar")
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniUnitsPopup() {
    val allCategories = remember { UnitCategory.entries }
    var category by remember { mutableStateOf(UnitCategory.LENGTH) }
    var fromUnitId by remember { mutableStateOf(UnitConverterEngine.defaultPair(UnitCategory.LENGTH).first.id) }
    var toUnitId by remember { mutableStateOf(UnitConverterEngine.defaultPair(UnitCategory.LENGTH).second.id) }
    var inputText by remember { mutableStateOf("1") }
    // null = closed, "FROM" = picking source unit, "TO" = picking target unit
    var pickerTarget by remember { mutableStateOf<String?>(null) }

    val from = remember(fromUnitId) { UnitConverterEngine.findById(fromUnitId) }
    val to = remember(toUnitId) { UnitConverterEngine.findById(toUnitId) }
    val value = inputText.toDoubleOrNull() ?: 0.0
    val converted = UnitConverterEngine.convert(value, from, to)

    val siUnits = remember(category) { UnitConverterEngine.unitsFor(category, UnitSystem.SI) }
    val imperialUnits = remember(category) { UnitConverterEngine.unitsFor(category, UnitSystem.IMPERIAL) }

    fun selectCategory(cat: UnitCategory) {
        category = cat
        val (defFrom, defTo) = UnitConverterEngine.defaultPair(cat)
        fromUnitId = defFrom.id
        toUnitId = defTo.id
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // All 8 categories strip
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            allCategories.forEach { cat ->
                val active = cat == category
                Surface(
                    onClick = { selectCategory(cat) },
                    shape = CircleShape,
                    color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (active) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (active) {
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
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Dedicated unit selector buttons (FROM / SWAP / TO)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MiniUnitSelectorButton(
                prefix = "DE",
                unit = from,
                expanded = pickerTarget == "FROM",
                onClick = { pickerTarget = if (pickerTarget == "FROM") null else "FROM" },
                modifier = Modifier.weight(1f)
            )
            Surface(
                onClick = {
                    val tmp = fromUnitId
                    fromUnitId = toUnitId
                    toUnitId = tmp
                },
                shape = CircleShape,
                color = MaterialTheme.nothing.signalRed,
                contentColor = MaterialTheme.nothing.keyEqualsText,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Invertir unidades")
                }
            }
            MiniUnitSelectorButton(
                prefix = "A",
                unit = to,
                expanded = pickerTarget == "TO",
                onClick = { pickerTarget = if (pickerTarget == "TO") null else "TO" },
                modifier = Modifier.weight(1f)
            )
        }

        // Full inline sectioned unit picker with ALL SI & Imperial options
        if (pickerTarget != null) {
            val isFrom = pickerTarget == "FROM"
            val activeId = if (isFrom) fromUnitId else toUnitId
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .border(1.dp, MaterialTheme.nothing.signalRed.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isFrom) "UNIDAD DE ORIGEN · ${category.labelEs.uppercase()}" else "UNIDAD DE DESTINO · ${category.labelEs.uppercase()}",
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.nothing.signalRed
                    )
                    IconButton(onClick = { pickerTarget = null }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar selector",
                            tint = MaterialTheme.nothing.mutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                MiniUnitSectionHeader(text = UnitSystem.SI.labelEs)
                siUnits.forEach { unit ->
                    MiniUnitOptionRow(
                        unit = unit,
                        selected = unit.id == activeId,
                        onSelect = {
                            if (isFrom) fromUnitId = unit.id else toUnitId = unit.id
                            pickerTarget = null
                        }
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                MiniUnitSectionHeader(text = UnitSystem.IMPERIAL.labelEs)
                imperialUnits.forEach { unit ->
                    MiniUnitOptionRow(
                        unit = unit,
                        selected = unit.id == activeId,
                        onSelect = {
                            if (isFrom) fromUnitId = unit.id else toUnitId = unit.id
                            pickerTarget = null
                        }
                    )
                }
            }
        }

        // Value input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (category == UnitCategory.TEMPERATURE) {
                Surface(
                    onClick = {
                        inputText = if (inputText.startsWith("-")) inputText.removePrefix("-") else "-$inputText"
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("±", fontFamily = MonoFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            OutlinedTextField(
                value = inputText,
                onValueChange = { raw ->
                    val c = raw.filterIndexed { i, ch -> ch.isDigit() || ch == '.' || (ch == '-' && i == 0) }.take(12)
                    if (c.count { it == '.' } <= 1) inputText = c
                },
                singleLine = true,
                label = { Text("${from.nameEs} (${from.system.badge})", fontFamily = MonoFontFamily, fontSize = 11.sp) },
                suffix = { Text(from.symbol, fontFamily = MonoFontFamily) },
                textStyle = TextStyle(fontFamily = DisplayGroteskFontFamily, fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurface),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.nothing.signalRed,
                    unfocusedBorderColor = MaterialTheme.nothing.cardBorder
                ),
                modifier = Modifier.weight(1f)
            )
        }

        // Result card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${UnitConverterEngine.formatValue(converted)} ${to.symbol}",
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${from.system.badge} (${from.nameEs}) → ${to.system.badge} (${to.nameEs})",
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    color = MaterialTheme.nothing.mutedText
                )
            }
        }
    }
}

@Composable
private fun MiniUnitSelectorButton(
    prefix: String,
    unit: MeasureUnit,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (expanded) MaterialTheme.nothing.signalRedSoft else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (expanded) MaterialTheme.nothing.signalRed else MaterialTheme.nothing.cardBorder
        ),
        modifier = modifier.height(52.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$prefix · ${unit.system.badge}",
                    fontFamily = MonoFontFamily,
                    fontSize = 9.sp,
                    color = MaterialTheme.nothing.mutedText,
                    maxLines = 1
                )
                Text(
                    text = unit.symbol,
                    fontFamily = DisplayGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (expanded) MaterialTheme.nothing.signalRed else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Seleccionar unidad",
                tint = if (expanded) MaterialTheme.nothing.signalRed else MaterialTheme.nothing.mutedText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun MiniUnitSectionHeader(text: String) {
    Text(
        text = text.uppercase(),
        fontFamily = MonoFontFamily,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = MaterialTheme.nothing.mutedText,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun MiniUnitOptionRow(
    unit: MeasureUnit,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.nothing.signalRedSoft else MaterialTheme.nothing.cardSurface,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.nothing.signalRed else MaterialTheme.nothing.cardBorder.copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = unit.symbol,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (selected) MaterialTheme.nothing.signalRed else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = unit.nameEs,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Seleccionada",
                    tint = MaterialTheme.nothing.signalRed,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniTipPopup() {
    var billText by remember { mutableStateOf("500") }
    var pct by remember { mutableIntStateOf(15) }
    var people by remember { mutableIntStateOf(2) }
    val bill = billText.toDoubleOrNull() ?: 0.0
    val tip = bill * (pct / 100.0)
    val total = bill + tip
    val each = total / people.coerceAtLeast(1)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = billText,
            onValueChange = { raw -> billText = raw.filter { it.isDigit() || it == '.' }.take(10) },
            singleLine = true,
            prefix = { Text("$ ", fontFamily = MonoFontFamily) },
            textStyle = TextStyle(fontFamily = DisplayGroteskFontFamily, fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurface),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.nothing.signalRed, unfocusedBorderColor = MaterialTheme.nothing.cardBorder),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(5, 10, 15, 18, 20).forEach { p ->
                val active = pct == p
                Surface(
                    onClick = { pct = p },
                    shape = CircleShape,
                    color = if (active) MaterialTheme.nothing.signalRed else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (active) MaterialTheme.nothing.keyEqualsText else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("$p%", fontFamily = MonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Personas: $people", fontFamily = MonoFontFamily, fontSize = 12.sp, color = MaterialTheme.nothing.mutedText)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = { people = (people - 1).coerceAtLeast(1) },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(40.dp)
                ) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Remove, contentDescription = "Menos") } }
                Surface(
                    onClick = { people = (people + 1).coerceAtMost(20) },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.background,
                    modifier = Modifier.size(40.dp)
                ) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Add, contentDescription = "Más") } }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Column {
                    Text("POR PERSONA", fontFamily = MonoFontFamily, fontSize = 9.sp, color = MaterialTheme.nothing.mutedText)
                    Text("$${MathEvaluator.formatPlainCurrency(each)}", fontFamily = DotMatrixFontFamily, fontSize = 30.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                Text("Tot $${MathEvaluator.formatPlainCurrency(total)}", fontFamily = MonoFontFamily, fontSize = 12.sp, color = MaterialTheme.nothing.signalRed)
            }
        }
    }
}

@Composable
private fun MiniDiscountPopup() {
    var priceText by remember { mutableStateOf("1000") }
    var discountText by remember { mutableStateOf("20") }
    val price = priceText.toDoubleOrNull() ?: 0.0
    val pct = (discountText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
    val saved = price * (pct / 100.0)
    val finalPrice = price - saved

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = priceText,
                onValueChange = { raw ->
                    val clean = raw.filter { it.isDigit() || it == '.' }.take(10)
                    if (clean.count { it == '.' } <= 1) priceText = clean
                },
                singleLine = true,
                label = { Text("Precio", fontFamily = MonoFontFamily, fontSize = 11.sp) },
                prefix = { Text("$ ", fontFamily = MonoFontFamily) },
                textStyle = TextStyle(fontFamily = DisplayGroteskFontFamily, fontSize = 22.sp, color = MaterialTheme.colorScheme.onSurface),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.nothing.signalRed,
                    unfocusedBorderColor = MaterialTheme.nothing.cardBorder
                ),
                modifier = Modifier.weight(1.35f)
            )
            OutlinedTextField(
                value = discountText,
                onValueChange = { raw ->
                    val clean = raw.filter { it.isDigit() || it == '.' }.take(6)
                    if (clean.count { it == '.' } <= 1) {
                        val parsed = clean.toDoubleOrNull()
                        if (clean.isEmpty() || parsed == null || parsed <= 100.0) {
                            discountText = clean
                        }
                    }
                },
                singleLine = true,
                label = { Text("Descuento", fontFamily = MonoFontFamily, fontSize = 11.sp) },
                suffix = { Text("%", fontFamily = MonoFontFamily, color = MaterialTheme.nothing.signalRed) },
                textStyle = TextStyle(fontFamily = DisplayGroteskFontFamily, fontSize = 22.sp, color = MaterialTheme.nothing.signalRed),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.nothing.signalRed,
                    unfocusedBorderColor = MaterialTheme.nothing.cardBorder
                ),
                modifier = Modifier.weight(1f)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Column {
                    Text("PRECIO FINAL", fontFamily = MonoFontFamily, fontSize = 9.sp, color = MaterialTheme.nothing.mutedText)
                    Text("$${MathEvaluator.formatPlainCurrency(finalPrice)}", fontFamily = DotMatrixFontFamily, fontSize = 30.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                Text("Ahorro $${MathEvaluator.formatPlainCurrency(saved)}", fontFamily = MonoFontFamily, fontSize = 11.sp, color = MaterialTheme.nothing.signalRed)
            }
        }
    }
}

@Composable
private fun MiniStatsPopup() {
    var input by remember { mutableStateOf("10, 15, 20, 20, 35") }
    val stats = remember(input) { StatsEngine.compute(StatsEngine.parseBulkNumbers(input)) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            singleLine = true,
            placeholder = { Text("Ej: 10, 15, 20, 30") },
            textStyle = TextStyle(fontFamily = MonoFontFamily, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.nothing.signalRed, unfocusedBorderColor = MaterialTheme.nothing.cardBorder),
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            if (stats == null) {
                Text("Ingresa números separados por coma", fontFamily = MonoFontFamily, fontSize = 12.sp, color = MaterialTheme.nothing.mutedText)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("MEDIA: ${MathEvaluator.formatNumber(stats.mean)}", fontFamily = DotMatrixFontFamily, fontSize = 26.sp, color = MaterialTheme.colorScheme.onSurface)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Mediana: ${MathEvaluator.formatNumber(stats.median)}", fontFamily = MonoFontFamily, fontSize = 11.sp, color = MaterialTheme.nothing.mutedText)
                        Text("Moda: ${stats.modeLabel}", fontFamily = MonoFontFamily, fontSize = 11.sp, color = MaterialTheme.nothing.signalRed)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Mín/Máx: ${MathEvaluator.formatNumber(stats.min)}–${MathEvaluator.formatNumber(stats.max)}", fontFamily = MonoFontFamily, fontSize = 11.sp, color = MaterialTheme.nothing.mutedText)
                        Text("n = ${stats.count}", fontFamily = MonoFontFamily, fontSize = 11.sp, color = MaterialTheme.nothing.mutedText)
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniBmiPopup() {
    var kg by remember { mutableFloatStateOf(70f) }
    var cm by remember { mutableFloatStateOf(172f) }
    val bmi = kg / (cm / 100f).pow(2)
    val label = when {
        bmi < 18.5f -> "Bajo peso"
        bmi < 25f -> "Normal"
        bmi < 30f -> "Sobrepeso"
        else -> "Obesidad"
    }
    val dotColor = when {
        bmi < 18.5f -> MaterialTheme.nothing.blue
        bmi < 25f -> MaterialTheme.nothing.liveGreen
        bmi < 30f -> MaterialTheme.nothing.amber
        else -> MaterialTheme.nothing.signalRed
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(MathEvaluator.formatPlainCurrency(bmi.toDouble(), 1), fontFamily = DotMatrixFontFamily, fontSize = 36.sp, color = MaterialTheme.colorScheme.onSurface)
                DotBadge(text = label, dotColor = dotColor, textColor = dotColor)
            }
        }
        Text("PESO: ${kg.toInt()} kg", fontFamily = MonoFontFamily, fontSize = 11.sp, color = MaterialTheme.nothing.mutedText)
        Slider(value = kg, onValueChange = { kg = it.toInt().toFloat() }, valueRange = 30f..180f, colors = SliderDefaults.colors(thumbColor = MaterialTheme.nothing.signalRed, activeTrackColor = MaterialTheme.nothing.signalRed))
        Text("ESTATURA: ${cm.toInt()} cm", fontFamily = MonoFontFamily, fontSize = 11.sp, color = MaterialTheme.nothing.mutedText)
        Slider(value = cm, onValueChange = { cm = it.toInt().toFloat() }, valueRange = 120f..220f, colors = SliderDefaults.colors(thumbColor = MaterialTheme.nothing.signalRed, activeTrackColor = MaterialTheme.nothing.signalRed))
    }
}

@Composable
private fun MiniCalcPopup(isScientific: Boolean) {
    var expr by remember { mutableStateOf("") }
    val preview = remember(expr) { MathEvaluator.evaluatePreview(expr, isDegree = true) ?: "" }

    fun press(tok: String) {
        when (tok) {
            "AC" -> expr = ""
            "BACK" -> if (expr.isNotEmpty()) expr = expr.dropLast(1)
            "=" -> {
                val res = MathEvaluator.evaluate(expr, isDegree = true)
                if (res is MathEvaluator.EvalResult.Success) expr = res.formatted.replace(",", "")
            }
            else -> expr += tok
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.background)
                .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                Text(expr.ifEmpty { "0" }, fontFamily = DisplayGroteskFontFamily, fontSize = 30.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, textAlign = TextAlign.End)
                Text(if (preview.isNotEmpty() && preview != expr) "= $preview" else " ", fontFamily = MonoFontFamily, fontSize = 12.sp, color = MaterialTheme.nothing.mutedText, maxLines = 1)
            }
        }

        if (isScientific) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("sin(", "cos(", "tan(", "√(", "^").forEach { k ->
                    NothingKeyButton(
                        label = k.removeSuffix("("),
                        onClick = { press(k) },
                        useMono = true,
                        fontSize = 12.sp,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(42.dp)
                    )
                }
            }
        }

        val rows = listOf(
            listOf("AC", "BACK", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { k ->
                    val isOp = k in listOf("÷", "×", "-", "+")
                    val isEq = k == "="
                    val isClear = k == "AC"
                    val weight = if (k == "0") 2.05f else 1f
                    if (k == "BACK") {
                        Surface(
                            onClick = { press("BACK") },
                            shape = CircleShape,
                            color = MaterialTheme.nothing.keyFunction,
                            modifier = Modifier.weight(weight).height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Borrar", modifier = Modifier.size(18.dp))
                            }
                        }
                    } else {
                        NothingKeyButton(
                            label = if (k == "-") "−" else k,
                            onClick = { press(k) },
                            containerColor = when {
                                isEq -> MaterialTheme.nothing.signalRed
                                isClear -> MaterialTheme.nothing.signalRedSoft
                                isOp -> MaterialTheme.nothing.keyOperator
                                k == "%" -> MaterialTheme.nothing.keyFunction
                                else -> MaterialTheme.nothing.keyNumber
                            },
                            contentColor = when {
                                isEq -> MaterialTheme.nothing.keyEqualsText
                                isClear -> MaterialTheme.nothing.signalRed
                                isOp -> MaterialTheme.nothing.keyOperatorText
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            fontSize = if (k == "AC") 14.sp else 20.sp,
                            isAccent = isEq,
                            modifier = Modifier.weight(weight).height(48.dp)
                        )
                    }
                }
            }
        }
    }
}
