package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.example.QuickToolActivity
import com.example.R

data class QuickWidgetOption(
    val route: String,
    val title: String,
    val isAccent: Boolean = false
)

class QuickLaunchWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val count = defaultOptions.size
        val current = prefs.getInt("idx_$widgetId", 0).coerceIn(0, count - 1)

        when (intent.action) {
            ACTION_NEXT -> {
                val next = (current + 1) % count
                prefs.edit().putInt("idx_$widgetId", next).apply()
                updateWidget(context, AppWidgetManager.getInstance(context), widgetId, direction = 1)
            }
            ACTION_PREV -> {
                val prev = if (current - 1 < 0) count - 1 else current - 1
                prefs.edit().putInt("idx_$widgetId", prev).apply()
                updateWidget(context, AppWidgetManager.getInstance(context), widgetId, direction = -1)
            }
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ed = prefs.edit()
        appWidgetIds.forEach {
            ed.remove("idx_$it")
            ed.remove("order_$it")
        }
        ed.apply()
    }

    companion object {
        const val ACTION_NEXT = "com.aistudio.dotcalc.ACTION_QUICK_NEXT"
        const val ACTION_PREV = "com.aistudio.dotcalc.ACTION_QUICK_PREV"
        const val PREFS_NAME = "dotcalc_quick_widget"

        val defaultOptions: List<QuickWidgetOption> = listOf(
            QuickWidgetOption("calc", "CALCULADORA"),
            QuickWidgetOption("divisas", "DIVISAS EN VIVO"),
            QuickWidgetOption("unidades", "MEDIDAS SI / ENG", isAccent = true),
            QuickWidgetOption("propinas", "PROPINAS"),
            QuickWidgetOption("descuentos", "DESCUENTOS"),
            QuickWidgetOption("medias", "MEDIAS / STATS"),
            QuickWidgetOption("imc", "IMC / SALUD")
        )

        private val slideViewIds = intArrayOf(
            R.id.wslide_0,
            R.id.wslide_1,
            R.id.wslide_2,
            R.id.wslide_3,
            R.id.wslide_4,
            R.id.wslide_5,
            R.id.wslide_6
        )

        private val slideTitleIds = intArrayOf(
            R.id.wslide_title_0,
            R.id.wslide_title_1,
            R.id.wslide_title_2,
            R.id.wslide_title_3,
            R.id.wslide_title_4,
            R.id.wslide_title_5,
            R.id.wslide_title_6
        )

        fun getOrderedOptions(context: Context, widgetId: Int): List<QuickWidgetOption> {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedOrder = prefs.getString("order_$widgetId", null)
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?: return defaultOptions

            val byRoute = defaultOptions.associateBy { it.route }
            val ordered = mutableListOf<QuickWidgetOption>()
            savedOrder.forEach { route ->
                val opt = byRoute[route]
                if (opt != null && opt !in ordered) ordered.add(opt)
            }
            // Append any missing defaults to stay resilient across updates
            defaultOptions.forEach { opt ->
                if (opt !in ordered) ordered.add(opt)
            }
            return ordered
        }

        fun saveOrderedOptions(context: Context, widgetId: Int, options: List<QuickWidgetOption>) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val serialized = options.joinToString(",") { it.route }
            prefs.edit()
                .putString("order_$widgetId", serialized)
                .putInt("idx_$widgetId", 0)
                .apply()
        }

        fun resetOrder(context: Context, widgetId: Int) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .remove("order_$widgetId")
                .putInt("idx_$widgetId", 0)
                .apply()
        }

        fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int,
            direction: Int = 0
        ) {
            val options = getOrderedOptions(context, widgetId)
            val count = options.size
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val index = prefs.getInt("idx_$widgetId", 0).coerceIn(0, count - 1)
            val views = RemoteViews(context.packageName, R.layout.widget_quick_launch)

            val minHeightDp = manager.getAppWidgetOptions(widgetId)
                ?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 68) ?: 68
            views.setViewVisibility(R.id.wquick_dots, if (minHeightDp in 1..61) View.GONE else View.VISIBLE)

            options.forEachIndexed { pos, opt ->
                if (pos >= slideViewIds.size) return@forEachIndexed
                views.setTextViewText(slideTitleIds[pos], "● ${opt.title}")
                val colorRes = if (opt.isAccent) R.color.widget_accent else R.color.widget_text_primary
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    views.setColor(slideTitleIds[pos], "setTextColor", colorRes)
                } else {
                    views.setTextColor(slideTitleIds[pos], ContextCompat.getColor(context, colorRes))
                }

                val open = Intent(context, QuickToolActivity::class.java).apply {
                    putExtra("extra_destination", opt.route)
                    putExtra("extra_scientific", false)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                views.setOnClickPendingIntent(
                    slideViewIds[pos],
                    PendingIntent.getActivity(
                        context,
                        widgetId * 50 + 10 + pos,
                        open,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
            }

            when (direction) {
                1 -> views.showNext(R.id.wquick_flipper)
                -1 -> views.showPrevious(R.id.wquick_flipper)
                else -> views.setDisplayedChild(R.id.wquick_flipper, index)
            }

            val dots = (0 until count).joinToString(" ") { if (it == index) "●" else "○" }
            views.setTextViewText(R.id.wquick_dots, dots)

            val prevIntent = Intent(context, QuickLaunchWidgetProvider::class.java).apply {
                action = ACTION_PREV
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            }
            views.setOnClickPendingIntent(
                R.id.wquick_prev,
                PendingIntent.getBroadcast(
                    context,
                    widgetId * 50 + 1,
                    prevIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            val nextIntent = Intent(context, QuickLaunchWidgetProvider::class.java).apply {
                action = ACTION_NEXT
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            }
            views.setOnClickPendingIntent(
                R.id.wquick_next,
                PendingIntent.getBroadcast(
                    context,
                    widgetId * 50 + 2,
                    nextIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            manager.updateAppWidget(widgetId, views)
        }
    }
}
