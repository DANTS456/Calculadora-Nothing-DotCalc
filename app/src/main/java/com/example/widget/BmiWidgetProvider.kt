package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.example.BmiWidgetConfigActivity
import com.example.R
import java.util.Locale
import kotlin.math.pow

data class BmiWidgetData(
    val isMetric: Boolean = true,
    val weightKg: Float = 70f,
    val heightCm: Float = 172f,
    val weightLb: Float = 154f,
    val heightIn: Float = 68f
) {
    fun computeBmi(): Double {
        return if (isMetric) {
            val m = (heightCm / 100.0).coerceAtLeast(0.5)
            weightKg / m.pow(2)
        } else {
            val inches = heightIn.toDouble().coerceAtLeast(20.0)
            (weightLb / inches.pow(2)) * 703.0
        }
    }

    fun categoryLabel(bmi: Double): String = when {
        bmi < 18.5 -> "BAJO PESO"
        bmi < 25.0 -> "NORMAL"
        bmi < 30.0 -> "SOBREPESO"
        else -> "OBESIDAD"
    }

    fun statusColorInt(bmi: Double): Int = when {
        bmi < 18.5 -> Color.parseColor("#3A86FF")
        bmi < 25.0 -> Color.parseColor("#2EC27E")
        bmi < 30.0 -> Color.parseColor("#E5A50A")
        else -> Color.parseColor("#D71921")
    }

    fun metricsSummary(): String = if (isMetric) {
        "${formatCompact(weightKg)} kg · ${formatCompact(heightCm)} cm"
    } else {
        "${formatCompact(weightLb)} lb · ${formatCompact(heightIn)} in"
    }

    private fun formatCompact(v: Float): String {
        return if (v % 1f == 0f) v.toInt().toString()
        else String.format(Locale.US, "%.1f", v)
    }
}

class BmiWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ed = prefs.edit()
        appWidgetIds.forEach {
            ed.remove("bmi_metric_$it")
            ed.remove("bmi_kg_$it")
            ed.remove("bmi_cm_$it")
            ed.remove("bmi_lb_$it")
            ed.remove("bmi_in_$it")
        }
        ed.apply()
    }

    companion object {
        private const val PREFS_NAME = "dotcalc_bmi_widget"

        fun loadData(context: Context, widgetId: Int): BmiWidgetData {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return BmiWidgetData(
                isMetric = prefs.getBoolean("bmi_metric_$widgetId", true),
                weightKg = prefs.getFloat("bmi_kg_$widgetId", 70f).coerceIn(20f, 250f),
                heightCm = prefs.getFloat("bmi_cm_$widgetId", 172f).coerceIn(100f, 240f),
                weightLb = prefs.getFloat("bmi_lb_$widgetId", 154f).coerceIn(44f, 550f),
                heightIn = prefs.getFloat("bmi_in_$widgetId", 68f).coerceIn(40f, 95f)
            )
        }

        fun saveData(context: Context, widgetId: Int, data: BmiWidgetData) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putBoolean("bmi_metric_$widgetId", data.isMetric)
                .putFloat("bmi_kg_$widgetId", data.weightKg.coerceIn(20f, 250f))
                .putFloat("bmi_cm_$widgetId", data.heightCm.coerceIn(100f, 240f))
                .putFloat("bmi_lb_$widgetId", data.weightLb.coerceIn(44f, 550f))
                .putFloat("bmi_in_$widgetId", data.heightIn.coerceIn(40f, 95f))
                .apply()
        }

        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val data = loadData(context, widgetId)
            val bmi = data.computeBmi()
            val statusColor = data.statusColorInt(bmi)
            val label = data.categoryLabel(bmi)

            val views = RemoteViews(context.packageName, R.layout.widget_bmi)
            views.setTextViewText(R.id.wbmi_score, String.format(Locale.US, "%.1f", bmi))
            views.setTextColor(R.id.wbmi_score, statusColor)
            views.setTextViewText(R.id.wbmi_status, "● $label")
            views.setTextColor(R.id.wbmi_status, statusColor)
            views.setTextViewText(R.id.wbmi_metrics, data.metricsSummary())

            val configIntent = Intent(context, BmiWidgetConfigActivity::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                widgetId * 25 + 1,
                configIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_bmi_root, pi)
            views.setOnClickPendingIntent(R.id.wbmi_edit, pi)
            views.setOnClickPendingIntent(R.id.wbmi_main, pi)

            manager.updateAppWidget(widgetId, views)
        }
    }
}
