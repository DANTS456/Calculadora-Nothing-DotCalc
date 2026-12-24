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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PreferencesManager
import com.example.data.local.UserPreferences
import com.example.engine.MathEvaluator
import com.example.ui.components.DotBadge
import com.example.ui.theme.DisplayGroteskFontFamily
import com.example.ui.theme.DotCalcTheme
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.nothing
import com.example.widget.MiniTipWidgetProvider

class MiniTipWidgetConfigActivity : ComponentActivity() {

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

        val initialBill = MiniTipWidgetProvider.loadBill(this, appWidgetId)
        val initialPct = MiniTipWidgetProvider.loadPercent(this, appWidgetId)
        val prefsManager = PreferencesManager(this)

        setContent {
            val prefs by prefsManager.preferences.collectAsStateWithLifecycle(initialValue = UserPreferences())
            DotCalcTheme(themeMode = prefs.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MiniTipWidgetConfigScreen(
                        initialBill = initialBill,
                        initialPct = initialPct,
                        onSave = { bill, pct ->
                            MiniTipWidgetProvider.saveTipConfig(this@MiniTipWidgetConfigActivity, appWidgetId, bill, pct)
                            MiniTipWidgetProvider.updateWidget(
                                context = this@MiniTipWidgetConfigActivity,
                                manager = AppWidgetManager.getInstance(this@MiniTipWidgetConfigActivity),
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
private fun MiniTipWidgetConfigScreen(
    initialBill: Double,
    initialPct: Int,
    onSave: (Double, Int) -> Unit,
    onCancel: () -> Unit
) {
    var billText by remember {
        mutableStateOf(
            if (initialBill % 1.0 == 0.0) initialBill.toInt().toString()
            else initialBill.toString()
        )
    }
    var pctText by remember { mutableStateOf(initialPct.toString()) }

    val bill = billText.toDoubleOrNull() ?: 0.0
    val pct = (pctText.toIntOrNull() ?: 0).coerceIn(0, 100)
    val tip = bill * (pct / 100.0)
    val total = bill + tip

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DotBadge(text = "AJUSTES · PROPINA", dotColor = MaterialTheme.nothing.signalRed)
            IconButton(
                onClick = onCancel,
                modifier = Modifier.testTag("tip_config_close")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Cerrar ajustes", tint = MaterialTheme.colorScheme.onSurface)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Editar propina",
                fontFamily = DisplayGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Escribe el importe exacto de la cuenta y elige el porcentaje (incluye 5%).",
                fontSize = 13.sp,
                color = MaterialTheme.nothing.mutedText
            )
        }

        // Live preview card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.nothing.cardSurface)
                .border(1.dp, MaterialTheme.nothing.cardBorderStrong, RoundedCornerShape(24.dp))
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("TOTAL CON PROPINA", fontFamily = MonoFontFamily, fontSize = 10.sp, color = MaterialTheme.nothing.mutedText)
                Text(
                    text = "$${MathEvaluator.formatPlainCurrency(total)}",
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 36.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DotBadge(text = "$pct%", dotColor = MaterialTheme.nothing.signalRed)
                Text(
                    text = "+$${MathEvaluator.formatPlainCurrency(tip)}",
                    fontFamily = MonoFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.nothing.signalRed
                )
            }
        }

        OutlinedTextField(
            value = billText,
            onValueChange = { raw ->
                val clean = raw.filter { it.isDigit() || it == '.' }.take(10)
                if (clean.count { it == '.' } <= 1) billText = clean
            },
            singleLine = true,
            label = { Text("Importe de la cuenta", fontFamily = MonoFontFamily, fontSize = 11.sp) },
            prefix = { Text("$ ", fontFamily = MonoFontFamily, fontSize = 20.sp) },
            textStyle = TextStyle(
                fontFamily = DisplayGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 26.sp,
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
                .testTag("tip_config_bill_input")
        )

        OutlinedTextField(
            value = pctText,
            onValueChange = { raw ->
                val clean = raw.filter { it.isDigit() }.take(3)
                if (clean.isEmpty() || (clean.toIntOrNull() ?: 0) <= 100) pctText = clean
            },
            singleLine = true,
            label = { Text("Porcentaje personalizado", fontFamily = MonoFontFamily, fontSize = 11.sp) },
            suffix = { Text("%", fontFamily = MonoFontFamily, color = MaterialTheme.nothing.signalRed) },
            textStyle = TextStyle(
                fontFamily = DisplayGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                color = MaterialTheme.nothing.signalRed
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.nothing.signalRed,
                unfocusedBorderColor = MaterialTheme.nothing.cardBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tip_config_pct_input")
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniTipWidgetProvider.tipPresets.forEach { preset ->
                val active = pct == preset
                Surface(
                    onClick = { pctText = preset.toString() },
                    shape = CircleShape,
                    color = if (active) MaterialTheme.nothing.keyEquals else MaterialTheme.nothing.cardSurface,
                    contentColor = if (active) MaterialTheme.nothing.keyEqualsText else MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(
                        1.dp,
                        if (active) MaterialTheme.nothing.keyEquals else MaterialTheme.nothing.cardBorder
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$preset%",
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onSave(bill, pct) },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.nothing.keyEquals,
                contentColor = MaterialTheme.nothing.keyEqualsText
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("tip_config_save")
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = "GUARDAR EN WIDGET",
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}
