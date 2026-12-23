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
import com.example.data.local.AppDatabase
import com.example.data.local.CalculationHistoryEntity
import com.example.data.model.HistoryCategory
import com.example.engine.MathEvaluator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CalculatorWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id ->
            updateWidget(context, appWidgetManager, id)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_CALC_KEY) {
            val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            val key = intent.getStringExtra(EXTRA_KEY) ?: return
            if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return

            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            var expr = prefs.getString("expr_$widgetId", "") ?: ""
            var justEval = prefs.getBoolean("eval_$widgetId", false)
            val isOp = key in listOf("+", "-", "×", "÷")

            when (key) {
                "AC" -> {
                    expr = ""
                    justEval = false
                }
                "BACK" -> {
                    if (expr.isNotEmpty()) expr = expr.dropLast(1)
                    justEval = false
                }
                "=" -> {
                    if (expr.isNotBlank()) {
                        val original = expr
                        when (val res = MathEvaluator.evaluate(expr, isDegree = true)) {
                            is MathEvaluator.EvalResult.Success -> {
                                expr = res.formatted.replace(",", "")
                                justEval = true
                                val pending = goAsync()
                                CoroutineScope(Dispatchers.IO).launch {
                                    try {
                                        AppDatabase.getInstance(context).appDao().insertHistory(
                                            CalculationHistoryEntity(
                                                expression = original,
                                                result = res.formatted,
                                                category = HistoryCategory.CALC.code
                                            )
                                        )
                                    } finally {
                                        pending.finish()
                                    }
                                }
                            }
                            is MathEvaluator.EvalResult.Error -> {
                                prefs.edit()
                                    .putString("expr_$widgetId", expr)
                                    .putString("err_$widgetId", res.messageEs)
                                    .apply()
                                updateWidget(context, AppWidgetManager.getInstance(context), widgetId)
                                return
                            }
                        }
                    }
                }
                else -> {
                    val base = if (justEval && !isOp && key != "%") "" else expr
                    expr = if (isOp && base.isNotEmpty() && base.last() in charArrayOf('+', '-', '×', '÷')) {
                        base.dropLast(1) + key
                    } else {
                        base + key
                    }
                    justEval = false
                }
            }

            prefs.edit()
                .putString("expr_$widgetId", expr)
                .putBoolean("eval_$widgetId", justEval)
                .remove("err_$widgetId")
                .apply()

            updateWidget(context, AppWidgetManager.getInstance(context), widgetId)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        appWidgetIds.forEach { id ->
            editor.remove("expr_$id").remove("eval_$id").remove("err_$id")
        }
        editor.apply()
    }

    companion object {
        const val ACTION_CALC_KEY = "com.aistudio.dotcalc.ACTION_CALC_KEY"
        const val EXTRA_KEY = "extra_key"
        private const val PREFS_NAME = "dotcalc_calc_widget_state"

        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val expr = prefs.getString("expr_$widgetId", "") ?: ""
            val error = prefs.getString("err_$widgetId", null)
            val preview = error ?: MathEvaluator.evaluatePreview(expr, isDegree = true)?.let {
                if (it == expr) "" else "= $it"
            } ?: ""

            val views = RemoteViews(context.packageName, R.layout.widget_calculator)
            views.setTextViewText(R.id.widget_calc_expr, expr.ifEmpty { "0" })
            views.setTextViewText(R.id.widget_calc_preview, preview)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                putExtra("extra_destination", "calc")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                widgetId * 100 + 99,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_calc_open_app, openPending)
            views.setOnClickPendingIntent(R.id.widget_calc_display_box, openPending)

            val bindings = listOf(
                R.id.wbtn_0 to "0", R.id.wbtn_1 to "1", R.id.wbtn_2 to "2", R.id.wbtn_3 to "3",
                R.id.wbtn_4 to "4", R.id.wbtn_5 to "5", R.id.wbtn_6 to "6", R.id.wbtn_7 to "7",
                R.id.wbtn_8 to "8", R.id.wbtn_9 to "9", R.id.wbtn_dot to ".", R.id.wbtn_pct to "%",
                R.id.wbtn_add to "+", R.id.wbtn_sub to "-", R.id.wbtn_mul to "×", R.id.wbtn_div to "÷",
                R.id.wbtn_clear to "AC", R.id.wbtn_back to "BACK", R.id.wbtn_eq to "="
            )
            bindings.forEachIndexed { idx, (viewId, token) ->
                val intent = Intent(context, CalculatorWidgetProvider::class.java).apply {
                    action = ACTION_CALC_KEY
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    putExtra(EXTRA_KEY, token)
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    widgetId * 100 + idx,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(viewId, pi)
            }

            manager.updateAppWidget(widgetId, views)
        }

        fun updateAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, CalculatorWidgetProvider::class.java))
            ids.forEach { updateWidget(context, mgr, it) }
        }
    }
}
