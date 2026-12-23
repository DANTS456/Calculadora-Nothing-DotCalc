package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

class QuickLaunchWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = prefs.getInt("idx_$widgetId", 0)

        when (intent.action) {
            ACTION_NEXT -> {
                val next = (current + 1) % SLIDE_COUNT
                prefs.edit().putInt("idx_$widgetId", next).apply()
                updateWidget(context, AppWidgetManager.getInstance(context), widgetId, direction = 1)
            }
            ACTION_PREV -> {
                val prev = if (current - 1 < 0) SLIDE_COUNT - 1 else current - 1
                prefs.edit().putInt("idx_$widgetId", prev).apply()
                updateWidget(context, AppWidgetManager.getInstance(context), widgetId, direction = -1)
            }
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ed = prefs.edit()
        appWidgetIds.forEach { ed.remove("idx_$it") }
        ed.apply()
    }

    companion object {
        const val ACTION_NEXT = "com.aistudio.dotcalc.ACTION_QUICK_NEXT"
        const val ACTION_PREV = "com.aistudio.dotcalc.ACTION_QUICK_PREV"
        private const val PREFS_NAME = "dotcalc_quick_widget"
        private const val SLIDE_COUNT = 7

        private val slides = listOf(
            Triple(R.id.wslide_calc, "calc", false),
            Triple(R.id.wslide_div, "divisas", false),
            Triple(R.id.wslide_units, "unidades", false),
            Triple(R.id.wslide_tip, "propinas", false),
            Triple(R.id.wslide_desc, "descuentos", false),
            Triple(R.id.wslide_stats, "medias", false),
            Triple(R.id.wslide_imc, "imc", false)
        )

        fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int,
            direction: Int = 0
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val index = prefs.getInt("idx_$widgetId", 0).coerceIn(0, SLIDE_COUNT - 1)
            val views = RemoteViews(context.packageName, R.layout.widget_quick_launch)

            when (direction) {
                1 -> views.showNext(R.id.wquick_flipper)
                -1 -> views.showPrevious(R.id.wquick_flipper)
                else -> views.setDisplayedChild(R.id.wquick_flipper, index)
            }
            // Keep index visually aligned even after launcher restarts
            if (direction == 0) {
                views.setDisplayedChild(R.id.wquick_flipper, index)
            }

            val dots = (0 until SLIDE_COUNT).joinToString(" ") { if (it == index) "●" else "○" }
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

            slides.forEachIndexed { idx, (viewId, route, sci) ->
                val open = Intent(context, com.example.QuickToolActivity::class.java).apply {
                    putExtra("extra_destination", route)
                    putExtra("extra_scientific", sci)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                views.setOnClickPendingIntent(
                    viewId,
                    PendingIntent.getActivity(
                        context,
                        widgetId * 50 + 10 + idx,
                        open,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
            }

            manager.updateAppWidget(widgetId, views)
        }
    }
}
