package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.QuickToolActivity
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
        refreshAsync(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val sp = context.getSharedPreferences(CalculatorRepository.WIDGET_PREFS, Context.MODE_PRIVATE)

        when (intent.action) {
            ACTION_REFRESH -> refreshAsync(context)
            ACTION_SWAP -> {
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val base = getBaseCurrency(context, widgetId)
                    val targets = getTargetCurrencies(context, widgetId).toMutableList()
                    val idx = sp.getInt("curr_idx_$widgetId", 0).coerceIn(0, 2)
                    val activeTarget = targets[idx]
                    targets[idx] = base
                    sp.edit()
                        .putString("curr_base_$widgetId", activeTarget)
                        .putString("curr_list_$widgetId", targets.joinToString(","))
                        .putInt("curr_idx_$widgetId", idx)
                        .apply()
                    updateWidget(context, AppWidgetManager.getInstance(context), widgetId, direction = 0)
                }
            }
            ACTION_PREV -> {
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val idx = sp.getInt("curr_idx_$widgetId", 0).coerceIn(0, 2)
                    val prev = if (idx - 1 < 0) 2 else idx - 1
                    sp.edit().putInt("curr_idx_$widgetId", prev).apply()
                    updateWidget(context, AppWidgetManager.getInstance(context), widgetId, direction = -1)
                }
            }
            ACTION_NEXT -> {
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val idx = sp.getInt("curr_idx_$widgetId", 0).coerceIn(0, 2)
                    val next = (idx + 1) % 3
                    sp.edit().putInt("curr_idx_$widgetId", next).apply()
                    updateWidget(context, AppWidgetManager.getInstance(context), widgetId, direction = 1)
                }
            }
            ACTION_SELECT -> {
                if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val targetIdx = intent.getIntExtra(EXTRA_INDEX, 0).coerceIn(0, 2)
                    sp.edit().putInt("curr_idx_$widgetId", targetIdx).apply()
                    updateWidget(context, AppWidgetManager.getInstance(context), widgetId, direction = 0)
                }
            }
            AppWidgetManager.ACTION_APPWIDGET_UPDATE -> {
                updateAll(context)
            }
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val sp = context.getSharedPreferences(CalculatorRepository.WIDGET_PREFS, Context.MODE_PRIVATE)
        val ed = sp.edit()
        appWidgetIds.forEach {
            ed.remove("curr_base_$it")
            ed.remove("curr_list_$it")
            ed.remove("curr_idx_$it")
            ed.remove("curr_interval_sec_$it")
        }
        ed.apply()
    }

    private fun refreshAsync(context: Context) {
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
        const val ACTION_PREV = "com.aistudio.dotcalc.ACTION_CURRENCY_PREV"
        const val ACTION_NEXT = "com.aistudio.dotcalc.ACTION_CURRENCY_NEXT"
        const val ACTION_SELECT = "com.aistudio.dotcalc.ACTION_CURRENCY_SELECT"
        const val EXTRA_INDEX = "extra_currency_index"

        const val DEFAULT_INTERVAL_SEC = 6
        val intervalOptionsSec = listOf(4, 6, 10, 15, 30, 60)

        private const val DEFAULT_BASE = "USD"
        private val defaultTargets = listOf("MXN", "EUR", "GBP")

        private val flipperIds = intArrayOf(
            R.id.wcurr_flip_pair,
            R.id.wcurr_flip_rate,
            R.id.wcurr_flip_index,
            R.id.wcurr_flip_chips
        )

        private data class SlideIds(
            val pair: Int,
            val rate: Int,
            val chips: IntArray
        )

        private val slides = listOf(
            SlideIds(
                pair = R.id.wcurr_s0_pair,
                rate = R.id.wcurr_s0_rate,
                chips = intArrayOf(R.id.wcurr_s0_c0, R.id.wcurr_s0_c1, R.id.wcurr_s0_c2)
            ),
            SlideIds(
                pair = R.id.wcurr_s1_pair,
                rate = R.id.wcurr_s1_rate,
                chips = intArrayOf(R.id.wcurr_s1_c0, R.id.wcurr_s1_c1, R.id.wcurr_s1_c2)
            ),
            SlideIds(
                pair = R.id.wcurr_s2_pair,
                rate = R.id.wcurr_s2_rate,
                chips = intArrayOf(R.id.wcurr_s2_c0, R.id.wcurr_s2_c1, R.id.wcurr_s2_c2)
            )
        )

        fun getBaseCurrency(context: Context, widgetId: Int): String {
            val sp = context.getSharedPreferences(CalculatorRepository.WIDGET_PREFS, Context.MODE_PRIVATE)
            return sp.getString("curr_base_$widgetId", null)?.uppercase() ?: DEFAULT_BASE
        }

        fun getTargetCurrencies(context: Context, widgetId: Int): List<String> {
            val sp = context.getSharedPreferences(CalculatorRepository.WIDGET_PREFS, Context.MODE_PRIVATE)
            val saved = sp.getString("curr_list_$widgetId", null)
                ?.split(",")
                ?.map { it.trim().uppercase() }
                ?.filter { it.isNotEmpty() }
                ?.distinct()
                .orEmpty()
            val result = saved.toMutableList()
            defaultTargets.forEach { fallback ->
                if (result.size < 3 && fallback !in result) result.add(fallback)
            }
            return result.take(3)
        }

        fun getIntervalSeconds(context: Context, widgetId: Int): Int {
            val sp = context.getSharedPreferences(CalculatorRepository.WIDGET_PREFS, Context.MODE_PRIVATE)
            return sp.getInt("curr_interval_sec_$widgetId", DEFAULT_INTERVAL_SEC).coerceIn(3, 300)
        }

        fun saveCarouselConfig(
            context: Context,
            widgetId: Int,
            base: String,
            targets: List<String>,
            intervalSeconds: Int = DEFAULT_INTERVAL_SEC
        ) {
            val sp = context.getSharedPreferences(CalculatorRepository.WIDGET_PREFS, Context.MODE_PRIVATE)
            val cleanBase = base.uppercase()
            val cleanTargets = targets.map { it.uppercase() }.filter { it != cleanBase }.distinct().take(3)
            val finalTargets = cleanTargets.toMutableList()
            listOf("MXN", "EUR", "GBP", "USD", "JPY").forEach { code ->
                if (finalTargets.size < 3 && code != cleanBase && code !in finalTargets) {
                    finalTargets.add(code)
                }
            }
            sp.edit()
                .putString("curr_base_$widgetId", cleanBase)
                .putString("curr_list_$widgetId", finalTargets.take(3).joinToString(","))
                .putInt("curr_idx_$widgetId", 0)
                .putInt("curr_interval_sec_$widgetId", intervalSeconds.coerceIn(3, 300))
                .apply()
        }

        fun updateAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, CurrencyWidgetProvider::class.java))
            ids.forEach { updateWidget(context, mgr, it, direction = 0) }
        }

        fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int,
            direction: Int = 0
        ) {
            val sp = context.getSharedPreferences(CalculatorRepository.WIDGET_PREFS, Context.MODE_PRIVATE)
            val from = getBaseCurrency(context, widgetId)
            val targets = getTargetCurrencies(context, widgetId)
            val activeIdx = sp.getInt("curr_idx_$widgetId", 0).coerceIn(0, targets.lastIndex)
            val intervalSec = getIntervalSeconds(context, widgetId)
            val updatedAt = sp.getLong("rates_updated_at", 0L)
            val fromRate = if (from == "USD") 1.0 else sp.getFloat("rate_$from", 0f).toDouble()
            val timeSuffix = if (updatedAt > 0L) {
                val fmt = SimpleDateFormat("HH:mm", Locale.forLanguageTag("es-ES"))
                " · AUTO ${intervalSec}s · ${fmt.format(Date(updatedAt))}"
            } else {
                " · AUTO ${intervalSec}s · SIN CACHÉ"
            }

            val views = RemoteViews(context.packageName, R.layout.widget_currency)
            views.setTextViewText(R.id.widget_curr_time_suffix, timeSuffix)

            fun broadcastPi(req: Int, action: String, extraIdx: Int? = null): PendingIntent {
                val i = Intent(context, CurrencyWidgetProvider::class.java).apply {
                    this.action = action
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    if (extraIdx != null) putExtra(EXTRA_INDEX, extraIdx)
                }
                return PendingIntent.getBroadcast(
                    context,
                    widgetId * 60 + req,
                    i,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            }

            // STATIC controls bound once outside the ViewFlippers
            views.setOnClickPendingIntent(R.id.widget_curr_refresh, broadcastPi(1, ACTION_REFRESH))
            views.setOnClickPendingIntent(R.id.widget_curr_swap, broadcastPi(2, ACTION_SWAP))
            views.setOnClickPendingIntent(R.id.wcurr_prev, broadcastPi(3, ACTION_PREV))
            views.setOnClickPendingIntent(R.id.wcurr_next, broadcastPi(4, ACTION_NEXT))

            val openIntent = Intent(context, QuickToolActivity::class.java).apply {
                putExtra("extra_destination", "divisas")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            views.setOnClickPendingIntent(
                R.id.widget_curr_main_tap,
                PendingIntent.getActivity(
                    context,
                    widgetId * 60 + 50,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            // Sync all 4 ViewFlippers to the exact same interval and position
            val intervalMs = intervalSec * 1000
            flipperIds.forEach { fid ->
                views.setInt(fid, "setFlipInterval", intervalMs)
            }

            slides.forEachIndexed { slideIdx, ids ->
                val to = targets[slideIdx]
                val toRate = if (to == "USD") 1.0 else sp.getFloat("rate_$to", 0f).toDouble()
                val rateValue = if (fromRate > 0.0 && toRate > 0.0) toRate / fromRate else null

                views.setTextViewText(ids.pair, "$from → $to")
                views.setTextViewText(
                    ids.rate,
                    if (rateValue != null) {
                        "1 $from = ${MathEvaluator.formatPlainCurrency(rateValue, if (rateValue < 0.1) 5 else 2)} $to"
                    } else {
                        "Toca ↻ para cargar"
                    }
                )
                ids.chips.forEachIndexed { chipIdx, chipViewId ->
                    views.setTextViewText(chipViewId, targets[chipIdx])
                    views.setOnClickPendingIntent(
                        chipViewId,
                        broadcastPi(20 + slideIdx * 4 + chipIdx, ACTION_SELECT, chipIdx)
                    )
                }
            }

            flipperIds.forEach { fid ->
                when (direction) {
                    1 -> views.showNext(fid)
                    -1 -> views.showPrevious(fid)
                    else -> views.setDisplayedChild(fid, activeIdx)
                }
            }

            manager.updateAppWidget(widgetId, views)
        }
    }
}
