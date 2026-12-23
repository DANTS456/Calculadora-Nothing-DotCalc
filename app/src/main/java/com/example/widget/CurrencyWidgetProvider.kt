package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.repository.CalculatorRepository
import com.example.engine.MathEvaluator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CurrencyWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
        // Attempt background refresh if stale
        refreshAsync(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH -> {
                refreshAsync(context, forceFeedback = true)
            }
            ACTION_SWAP -> {
                val sp = context.getSharedPreferences(CalculatorRepository.WIDGET_PREFS, Context.MODE_PRIVATE)
                val from = sp.getString("pair_from", "USD") ?: "USD"
                val to = sp.getString("pair_to", "MXN") ?: "MXN"
                sp.edit().putString("pair_from", to).putString("pair_to", from).apply()
                updateAll(context)
            }
            AppWidgetManager.ACTION_APPWIDGET_UPDATE -> {
                updateAll(context)
            }
        }
    }

    private fun refreshAsync(context: Context, forceFeedback: Boolean = false) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = CalculatorRepository(context)
                repo.refreshLiveRates()
                updateAll(context)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.aistudio.dotcalc.ACTION_CURRENCY_REFRESH"
        const val ACTION_SWAP = "com.aistudio.dotcalc.ACTION_CURRENCY_SWAP"

        fun updateAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, CurrencyWidgetProvider::class.java))
            ids.forEach { updateWidget(context, mgr, it) }
        }

        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val sp = context.getSharedPreferences(CalculatorRepository.WIDGET_PREFS, Context.MODE_PRIVATE)
            val from = sp.getString("pair_from", "USD") ?: "USD"
            val to = sp.getString("pair_to", "MXN") ?: "MXN"
            val updatedAt = sp.getLong("rates_updated_at", 0L)

            val fromRate = if (from == "USD") 1.0 else sp.getFloat("rate_$from", 0f).toDouble()
            val toRate = if (to == "USD") 1.0 else sp.getFloat("rate_$to", 0f).toDouble()
            val rateValue = if (fromRate > 0.0 && toRate > 0.0) toRate / fromRate else null

            val views = RemoteViews(context.packageName, R.layout.widget_currency)
            views.setTextViewText(R.id.widget_curr_pair, "$from → $to")
            views.setTextViewText(
                R.id.widget_curr_rate,
                if (rateValue != null) {
                    "1 $from = ${MathEvaluator.formatPlainCurrency(rateValue, if (rateValue < 0.1) 5 else 2)} $to"
                } else {
                    "Toca ↻ para cargar"
                }
            )
            val status = if (updatedAt > 0L) {
                val fmt = SimpleDateFormat("HH:mm", Locale.forLanguageTag("es-ES"))
                "EN VIVO · ACTUALIZADO ${fmt.format(Date(updatedAt))}"
            } else {
                "DIVISAS EN VIVO · SIN CACHÉ"
            }
            views.setTextViewText(R.id.widget_curr_time, status)

            val refreshIntent = Intent(context, CurrencyWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            views.setOnClickPendingIntent(
                R.id.widget_curr_refresh,
                PendingIntent.getBroadcast(
                    context,
                    widgetId * 20 + 1,
                    refreshIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            val swapIntent = Intent(context, CurrencyWidgetProvider::class.java).apply {
                action = ACTION_SWAP
            }
            views.setOnClickPendingIntent(
                R.id.widget_curr_swap,
                PendingIntent.getBroadcast(
                    context,
                    widgetId * 20 + 2,
                    swapIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            val routes = listOf(
                Triple(R.id.widget_curr_main_tap, "divisas", false),
                Triple(R.id.wquick_calc, "calc", false),
                Triple(R.id.wquick_sci, "calc", true),
                Triple(R.id.wquick_div, "divisas", false),
                Triple(R.id.wquick_imc, "imc", false)
            )
            routes.forEachIndexed { i, (viewId, route, sci) ->
                val open = Intent(context, MainActivity::class.java).apply {
                    putExtra("extra_destination", route)
                    putExtra("extra_scientific", sci)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                views.setOnClickPendingIntent(
                    viewId,
                    PendingIntent.getActivity(
                        context,
                        widgetId * 20 + 10 + i,
                        open,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
            }

            manager.updateAppWidget(widgetId, views)
        }
    }
}
