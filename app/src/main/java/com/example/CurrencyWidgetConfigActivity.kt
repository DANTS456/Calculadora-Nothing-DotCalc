package com.example

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PreferencesManager
import com.example.data.local.UserPreferences
import com.example.engine.CurrencyCatalog
import com.example.ui.components.DotBadge
import com.example.ui.theme.DisplayGroteskFontFamily
import com.example.ui.theme.DotCalcTheme
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.nothing
import com.example.widget.CurrencyWidgetProvider

class CurrencyWidgetConfigActivity : ComponentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        enableEdgeToEdge()

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val initialBase = CurrencyWidgetProvider.getBaseCurrency(this, appWidgetId)
        val initialTargets = CurrencyWidgetProvider.getTargetCurrencies(this, appWidgetId)
        val initialIntervalSec = CurrencyWidgetProvider.getIntervalSeconds(this, appWidgetId)
        val prefsManager = PreferencesManager(this)

        setContent {
            val prefs by prefsManager.preferences.collectAsStateWithLifecycle(initialValue = UserPreferences())
            DotCalcTheme(themeMode = prefs.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CurrencyWidgetConfigScreen(
                        initialBase = initialBase,
                        initialTargets = initialTargets,
                        initialIntervalSec = initialIntervalSec,
                        onSave = { base, targets, intervalSec ->
                            CurrencyWidgetProvider.saveCarouselConfig(
                                context = this@CurrencyWidgetConfigActivity,
                                widgetId = appWidgetId,
                                base = base,
                                targets = targets,
                                intervalSeconds = intervalSec
                            )
                            CurrencyWidgetProvider.updateWidget(
                                context = this@CurrencyWidgetConfigActivity,
                                manager = AppWidgetManager.getInstance(this@CurrencyWidgetConfigActivity),
                                widgetId = appWidgetId
                            )
                            val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                            setResult(RESULT_OK, result)
                            finish()
                        },
                        onCancel = { finish() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CurrencyWidgetConfigScreen(
    initialBase: String,
    initialTargets: List<String>,
    initialIntervalSec: Int,
    onSave: (String, List<String>, Int) -> Unit,
    onCancel: () -> Unit
) {
    var baseCode by remember { mutableStateOf(initialBase) }
    val selectedTargets = remember {
        mutableStateListOf<String>().apply { addAll(initialTargets.filter { it != initialBase }.take(3)) }
    }
    var intervalSec by remember { mutableStateOf(initialIntervalSec) }
    var selectingBase by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }

    val filtered = remember(search) {
        val q = search.trim()
        if (q.isEmpty()) CurrencyCatalog.all
        else CurrencyCatalog.all.filter {
            it.code.contains(q, ignoreCase = true) || it.nameEs.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DotBadge(text = "AJUSTES · DIVISAS", dotColor = MaterialTheme.nothing.signalRed)
            IconButton(
                onClick = onCancel,
                modifier = Modifier.testTag("currency_config_close")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Cerrar ajustes", tint = MaterialTheme.colorScheme.onSurface)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Carrusel de divisas",
                fontFamily = DisplayGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Elige 1 moneda base y exactamente 3 divisas para el carrusel del widget.",
                fontSize = 13.sp,
                color = MaterialTheme.nothing.mutedText
            )
        }

        // Live selection summary card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.nothing.cardSurface)
                .border(1.dp, MaterialTheme.nothing.cardBorderStrong, RoundedCornerShape(22.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BASE: $baseCode",
                    fontFamily = MonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    onClick = { selectingBase = !selectingBase },
                    shape = CircleShape,
                    color = if (selectingBase) MaterialTheme.nothing.keyEquals else MaterialTheme.nothing.keyFunction,
                    contentColor = if (selectingBase) MaterialTheme.nothing.keyEqualsText else MaterialTheme.nothing.keyFunctionText,
                    modifier = Modifier.height(48.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (selectingBase) "ELIGIENDO BASE" else "CAMBIAR BASE",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(3) { slot ->
                    val code = selectedTargets.getOrNull(slot)
                    val meta = code?.let { CurrencyCatalog.get(it) }
                    Surface(
                        onClick = {
                            selectingBase = false
                            if (code != null && selectedTargets.size > 1) {
                                selectedTargets.remove(code)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (code != null) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (code != null) MaterialTheme.nothing.signalRed.copy(alpha = 0.7f) else MaterialTheme.nothing.cardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (meta != null) "${meta.flag} ${meta.code}" else "SLOT ${slot + 1}",
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (code != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.nothing.mutedText
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AUTO:",
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.nothing.mutedText
                )
                CurrencyWidgetProvider.intervalOptionsSec.forEach { sec ->
                    val active = intervalSec == sec
                    Surface(
                        onClick = { intervalSec = sec },
                        shape = CircleShape,
                        color = if (active) MaterialTheme.nothing.keyEquals else MaterialTheme.colorScheme.background,
                        contentColor = if (active) MaterialTheme.nothing.keyEqualsText else MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(
                            1.dp,
                            if (active) MaterialTheme.nothing.keyEquals else MaterialTheme.nothing.cardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${sec}s",
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            singleLine = true,
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Buscar divisa (MXN, EUR, JPY…)", fontFamily = MonoFontFamily, fontSize = 12.sp) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.nothing.signalRed,
                unfocusedBorderColor = MaterialTheme.nothing.cardBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filtered.forEach { meta ->
                    val isBase = meta.code == baseCode
                    val isSelected = meta.code in selectedTargets
                    val active = if (selectingBase) isBase else isSelected

                    Surface(
                        onClick = {
                            if (selectingBase) {
                                baseCode = meta.code
                                selectedTargets.remove(meta.code)
                                selectingBase = false
                            } else if (!isBase) {
                                if (isSelected) {
                                    selectedTargets.remove(meta.code)
                                } else {
                                    if (selectedTargets.size >= 3) {
                                        selectedTargets.removeAt(0)
                                    }
                                    selectedTargets.add(meta.code)
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            active -> MaterialTheme.nothing.keyEquals
                            isBase -> MaterialTheme.nothing.keyFunction
                            else -> MaterialTheme.nothing.cardSurface
                        },
                        contentColor = when {
                            active -> MaterialTheme.nothing.keyEqualsText
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (active) MaterialTheme.nothing.keyEquals else MaterialTheme.nothing.cardBorder
                        ),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(meta.flag, fontSize = 14.sp)
                            Text(
                                text = meta.code,
                                fontFamily = MonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = { onSave(baseCode, selectedTargets.toList(), intervalSec) },
            enabled = selectedTargets.size == 3,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.nothing.keyEquals,
                contentColor = MaterialTheme.nothing.keyEqualsText
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("currency_config_save")
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (selectedTargets.size == 3) "GUARDAR CARRUSEL" else "SELECCIONA ${3 - selectedTargets.size} MÁS",
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}
