package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.engine.MathEvaluator

class MiniTipWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val bill = prefs.getInt("bill_$widgetId", 500)
        val pctIdx = prefs.getInt("pct_$widgetId", 2).coerceIn(0, tipPresets.lastIndex)

        when (intent.action) {
            ACTION_STEP -> {
                val delta = intent.getIntExtra(EXTRA_DELTA, 50)
                val next = (bill + delta).coerceIn(50, 50_000)
                prefs.edit().putInt("bill_$widgetId", next).apply()
            }
            ACTION_PCT -> {
                val nextIdx = (pctIdx + 1) % tipPresets.size
                prefs.edit().putInt("pct_$widgetId", nextIdx).apply()
            }
            else -> return
        }
        updateWidget(context, AppWidgetManager.getInstance(context), widgetId)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ed = prefs.edit()
        appWidgetIds.forEach { ed.remove("bill_$it").remove("pct_$it") }
        ed.apply()
    }

    companion object {
        const val ACTION_STEP = "com.aistudio.dotcalc.ACTION_TIP_STEP"
        const val ACTION_PCT = "com.aistudio.dotcalc.ACTION_TIP_PCT"
        const val EXTRA_DELTA = "extra_delta"
        private const val PREFS_NAME = "dotcalc_tip_widget"
        private val tipPresets = listOf(10, 12, 15, 18, 20)

        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val bill = prefs.getInt("bill_$widgetId", 500)
            val pctIdx = prefs.getInt("pct_$widgetId", 2).coerceIn(0, tipPresets.lastIndex)
            val pct = tipPresets[pctIdx]
            val tipAmount = bill * (pct / 100.0)
            val total = bill + tipAmount

            val views = RemoteViews(context.packageName, R.layout.widget_mini_tip)
            views.setTextViewText(R.id.wtip_pct, "$pct%")
            views.setTextViewText(R.id.wtip_bill, "Cuenta $$bill")
            views.setTextViewText(R.id.wtip_total, "$${MathEvaluator.formatNumber(total)}")
            views.setTextViewText(R.id.wtip_delta, "+$${MathEvaluator.formatNumber(tipAmount)} propina")

            fun pi(req: Int, action: String, delta: Int? = null): PendingIntent {
                val i = Intent(context, MiniTipWidgetProvider::class.java).apply {
                    this.action = action
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    if (delta != null) putExtra(EXTRA_DELTA, delta)
                }
                return PendingIntent.getBroadcast(
                    context,
                    widgetId * 20 + req,
                    i,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            }

            views.setOnClickPendingIntent(R.id.wtip_pct, pi(1, ACTION_PCT))
            views.setOnClickPendingIntent(R.id.wtip_minus, pi(2, ACTION_STEP, -50))
            views.setOnClickPendingIntent(R.id.wtip_plus, pi(3, ACTION_STEP, 50))

            val openIntent = Intent(context, MainActivity::class.java).apply {
                putExtra("extra_destination", "propinas")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            views.setOnClickPendingIntent(
                R.id.wtip_open,
                PendingIntent.getActivity(
                    context,
                    widgetId * 20 + 10,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            manager.updateAppWidget(widgetId, views)
        }
    }
}
