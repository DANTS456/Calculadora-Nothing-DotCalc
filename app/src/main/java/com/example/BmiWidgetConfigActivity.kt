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
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PreferencesManager
import com.example.data.local.UserPreferences
import com.example.ui.components.DotBadge
import com.example.ui.components.NothingSegmentedToggle
import com.example.ui.theme.DisplayGroteskFontFamily
import com.example.ui.theme.DotCalcTheme
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.nothing
import com.example.widget.BmiWidgetData
import com.example.widget.BmiWidgetProvider
import java.util.Locale

class BmiWidgetConfigActivity : ComponentActivity() {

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

        val initial = BmiWidgetProvider.loadData(this, appWidgetId)
        val prefsManager = PreferencesManager(this)

        setContent {
            val prefs by prefsManager.preferences.collectAsStateWithLifecycle(initialValue = UserPreferences())
            DotCalcTheme(themeMode = prefs.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BmiWidgetConfigScreen(
                        initial = initial,
                        onSave = { updated ->
                            BmiWidgetProvider.saveData(this@BmiWidgetConfigActivity, appWidgetId, updated)
                            BmiWidgetProvider.updateWidget(
                                context = this@BmiWidgetConfigActivity,
                                manager = AppWidgetManager.getInstance(this@BmiWidgetConfigActivity),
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

@Composable
private fun BmiWidgetConfigScreen(
    initial: BmiWidgetData,
    onSave: (BmiWidgetData) -> Unit,
    onCancel: () -> Unit
) {
    var isMetric by remember { mutableStateOf(initial.isMetric) }
    var weightKg by remember { mutableFloatStateOf(initial.weightKg) }
    var heightCm by remember { mutableFloatStateOf(initial.heightCm) }
    var weightLb by remember { mutableFloatStateOf(initial.weightLb) }
    var heightIn by remember { mutableFloatStateOf(initial.heightIn) }

    var weightText by remember(isMetric) {
        mutableStateOf(formatNum(if (isMetric) weightKg else weightLb))
    }
    var heightText by remember(isMetric) {
        mutableStateOf(formatNum(if (isMetric) heightCm else heightIn))
    }

    val previewData = BmiWidgetData(isMetric, weightKg, heightCm, weightLb, heightIn)
    val bmi = previewData.computeBmi()
    val category = previewData.categoryLabel(bmi)
    val statusColor = Color(previewData.statusColorInt(bmi))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DotBadge(text = "AJUSTES · IMC", dotColor = statusColor)
            IconButton(
                onClick = onCancel,
                modifier = Modifier.testTag("bmi_config_close")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Cerrar ajustes", tint = MaterialTheme.colorScheme.onSurface)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Peso y estatura",
                fontFamily = DisplayGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Configura tus medidas para actualizar el resultado de colores en el widget.",
                fontSize = 13.sp,
                color = MaterialTheme.nothing.mutedText
            )
        }

        NothingSegmentedToggle(
            options = listOf("Métrico (kg/cm)", "Imperial (lb/in)"),
            selectedIndex = if (isMetric) 0 else 1,
            onSelect = { idx -> isMetric = (idx == 0) },
            modifier = Modifier.testTag("bmi_config_unit_toggle")
        )

        // Live color-coded BMI preview card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.nothing.cardSurface)
                .border(BorderStroke(1.5.dp, statusColor.copy(alpha = 0.6f)), RoundedCornerShape(24.dp))
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "RESULTADO IMC",
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    color = MaterialTheme.nothing.mutedText
                )
                Text(
                    text = String.format(Locale.US, "%.1f", bmi),
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 44.sp,
                    color = statusColor
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DotBadge(text = category, dotColor = statusColor, textColor = statusColor)
                Text(
                    text = previewData.metricsSummary(),
                    fontFamily = MonoFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.nothing.mutedText
                )
            }
        }

        // Weight card
        val wUnit = if (isMetric) "kg" else "lb"
        val wRange = if (isMetric) 20f..220f else 44f..485f
        val wValue = if (isMetric) weightKg else weightLb
        BmiInputCard(
            label = "PESO ($wUnit)",
            text = weightText,
            unit = wUnit,
            sliderValue = wValue.coerceIn(wRange),
            range = wRange,
            accentColor = statusColor,
            testTag = "bmi_config_weight_input",
            onTextChange = { raw ->
                val clean = raw.filter { it.isDigit() || it == '.' }.take(6)
                if (clean.count { it == '.' } <= 1) {
                    weightText = clean
                    clean.toFloatOrNull()?.let { v ->
                        if (isMetric) weightKg = v.coerceIn(20f, 250f)
                        else weightLb = v.coerceIn(44f, 550f)
                    }
                }
            },
            onSliderChange = { v ->
                val rounded = v.toInt().toFloat()
                if (isMetric) weightKg = rounded else weightLb = rounded
                weightText = formatNum(rounded)
            }
        )

        // Height card
        val hUnit = if (isMetric) "cm" else "in"
        val hRange = if (isMetric) 100f..230f else 40f..90f
        val hValue = if (isMetric) heightCm else heightIn
        BmiInputCard(
            label = "ESTATURA ($hUnit)",
            text = heightText,
            unit = hUnit,
            sliderValue = hValue.coerceIn(hRange),
            range = hRange,
            accentColor = statusColor,
            testTag = "bmi_config_height_input",
            onTextChange = { raw ->
                val clean = raw.filter { it.isDigit() || it == '.' }.take(6)
                if (clean.count { it == '.' } <= 1) {
                    heightText = clean
                    clean.toFloatOrNull()?.let { v ->
                        if (isMetric) heightCm = v.coerceIn(100f, 240f)
                        else heightIn = v.coerceIn(40f, 95f)
                    }
                }
            },
            onSliderChange = { v ->
                val rounded = v.toInt().toFloat()
                if (isMetric) heightCm = rounded else heightIn = rounded
                heightText = formatNum(rounded)
            }
        )

        Spacer(Modifier.height(4.dp))

        Button(
            onClick = { onSave(previewData) },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.nothing.keyEquals,
                contentColor = MaterialTheme.nothing.keyEqualsText
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("bmi_config_save")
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

@Composable
private fun BmiInputCard(
    label: String,
    text: String,
    unit: String,
    sliderValue: Float,
    range: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    testTag: String,
    onTextChange: (String) -> Unit,
    onSliderChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.nothing.cardSurface)
            .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            color = MaterialTheme.nothing.mutedText
        )
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            singleLine = true,
            suffix = { Text(unit, fontFamily = MonoFontFamily, color = MaterialTheme.nothing.mutedText) },
            textStyle = TextStyle(
                fontFamily = DisplayGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurface
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = MaterialTheme.nothing.cardBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
        Slider(
            value = sliderValue,
            onValueChange = onSliderChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = MaterialTheme.nothing.cardBorder
            )
        )
    }
}

private fun formatNum(value: Float): String {
    return if (value % 1f == 0f) value.toInt().toString()
    else String.format(Locale.US, "%.1f", value)
}
