package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.engine.UnitCategory
import com.example.engine.UnitConverterEngine

class UnitConverterWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val catIdx = prefs.getInt("cat_$widgetId", 0).coerceIn(0, supportedCategories.lastIndex)
        val inverted = prefs.getBoolean("inv_$widgetId", false)
        val value = prefs.getFloat("val_$widgetId", 1f)

        when (intent.action) {
            ACTION_NEXT_CAT -> {
                val next = (catIdx + 1) % supportedCategories.size
                prefs.edit().putInt("cat_$widgetId", next).putBoolean("inv_$widgetId", false).putFloat("val_$widgetId", 1f).apply()
            }
            ACTION_SWAP -> {
                prefs.edit().putBoolean("inv_$widgetId", !inverted).apply()
            }
            ACTION_DELTA -> {
                val delta = intent.getFloatExtra(EXTRA_DELTA, 1f)
                val cat = supportedCategories[catIdx]
                val nextVal = if (cat == UnitCategory.TEMPERATURE) {
                    value + delta
                } else {
                    (value + delta).coerceAtLeast(0f)
                }
                prefs.edit().putFloat("val_$widgetId", nextVal).apply()
            }
            ACTION_RESET -> {
                prefs.edit().putFloat("val_$widgetId", 1f).apply()
            }
            else -> return
        }
        updateWidget(context, AppWidgetManager.getInstance(context), widgetId)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ed = prefs.edit()
        appWidgetIds.forEach { ed.remove("cat_$it").remove("inv_$it").remove("val_$it") }
        ed.apply()
    }

    companion object {
        const val ACTION_NEXT_CAT = "com.aistudio.dotcalc.ACTION_UNIT_NEXT_CAT"
        const val ACTION_SWAP = "com.aistudio.dotcalc.ACTION_UNIT_SWAP"
        const val ACTION_DELTA = "com.aistudio.dotcalc.ACTION_UNIT_DELTA"
        const val ACTION_RESET = "com.aistudio.dotcalc.ACTION_UNIT_RESET"
        const val EXTRA_DELTA = "extra_delta"
        private const val PREFS_NAME = "dotcalc_unit_widget"

        private val supportedCategories = listOf(
            UnitCategory.LENGTH,
            UnitCategory.MASS,
            UnitCategory.TEMPERATURE,
            UnitCategory.VOLUME,
            UnitCategory.SPEED
        )

        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val catIdx = prefs.getInt("cat_$widgetId", 0).coerceIn(0, supportedCategories.lastIndex)
            val inverted = prefs.getBoolean("inv_$widgetId", false)
            val value = prefs.getFloat("val_$widgetId", 1f).toDouble()
            val category = supportedCategories[catIdx]
            val (defaultFrom, defaultTo) = UnitConverterEngine.defaultPair(category)
            val from = if (inverted) defaultTo else defaultFrom
            val to = if (inverted) defaultFrom else defaultTo
            val converted = UnitConverterEngine.convert(value, from, to)

            val views = RemoteViews(context.packageName, R.layout.widget_units)
            views.setTextViewText(R.id.wunit_category, "${category.labelEs.uppercase()} ↻")
            views.setTextViewText(
                R.id.wunit_swap,
                if (inverted) "ENG ⇄ SI" else "SI ⇄ ENG"
            )
            views.setTextViewText(
                R.id.wunit_result,
                "${UnitConverterEngine.formatValue(value)} ${from.symbol} = ${UnitConverterEngine.formatValue(converted)} ${to.symbol}"
            )
            views.setTextViewText(
                R.id.wunit_sub,
                "${from.nameEs} → ${to.nameEs}"
            )

            fun broadcastPi(req: Int, action: String, delta: Float? = null): PendingIntent {
                val i = Intent(context, UnitConverterWidgetProvider::class.java).apply {
                    this.action = action
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    if (delta != null) putExtra(EXTRA_DELTA, delta)
                }
                return PendingIntent.getBroadcast(
                    context,
                    widgetId * 30 + req,
                    i,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            }

            views.setOnClickPendingIntent(R.id.wunit_category, broadcastPi(1, ACTION_NEXT_CAT))
            views.setOnClickPendingIntent(R.id.wunit_swap, broadcastPi(2, ACTION_SWAP))
            views.setOnClickPendingIntent(R.id.wunit_minus, broadcastPi(3, ACTION_DELTA, -1f))
            views.setOnClickPendingIntent(R.id.wunit_plus1, broadcastPi(4, ACTION_DELTA, 1f))
            views.setOnClickPendingIntent(R.id.wunit_plus10, broadcastPi(5, ACTION_DELTA, 10f))
            views.setOnClickPendingIntent(R.id.wunit_reset, broadcastPi(6, ACTION_RESET))

            val openIntent = Intent(context, MainActivity::class.java).apply {
                putExtra("extra_destination", "unidades")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            views.setOnClickPendingIntent(
                R.id.wunit_open_tap,
                PendingIntent.getActivity(
                    context,
                    widgetId * 30 + 20,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            manager.updateAppWidget(widgetId, views)
        }
    }
}
