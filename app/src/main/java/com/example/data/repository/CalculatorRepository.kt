package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.CurrencyRateEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.UserPreferences
import com.example.data.model.CalculatorTool
import com.example.data.remote.NetworkModule
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

sealed class RateRefreshResult {
    data class Success(val rates: Map<String, Double>, val updatedAt: Long, val provider: String) : RateRefreshResult()
    data class Failure(val errorEs: String) : RateRefreshResult()
}

class CalculatorRepository(private val context: Context) {
    private val dao = AppDatabase.getInstance(context).appDao()
    private val prefs = PreferencesManager(context)

    val historyFlow: Flow<List<CalculationHistoryEntity>> = dao.observeHistory()
    val preferencesFlow: Flow<UserPreferences> = prefs.preferences

    val currencyRatesFlow: Flow<Map<String, Double>> = dao.observeCurrencyRates().map { list ->
        list.associate { it.code to it.rateFromUsd }
    }

    suspend fun saveHistory(expression: String, result: String, category: String) {
        if (expression.isBlank() || result.isBlank()) return
        dao.insertHistory(
            CalculationHistoryEntity(
                expression = expression.trim(),
                result = result.trim(),
                category = category,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteHistory(id: Long) = dao.deleteHistoryById(id)

    suspend fun purgeNonCalculatorHistory() = dao.purgeNonCalculatorHistory()

    suspend fun clearHistory() = dao.clearHistory()

    suspend fun setDockSlot(index: Int, tool: CalculatorTool?) = prefs.setDockSlot(index, tool)

    suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)

    suspend fun setDegreeMode(isDegree: Boolean) = prefs.setDegreeMode(isDegree)

    suspend fun setCurrencyPair(from: String, to: String) = prefs.setCurrencyPair(from, to)

    suspend fun refreshLiveRates(): RateRefreshResult = withContext(Dispatchers.IO) {
        try {
            val response = NetworkModule.exchangeRateApi.getLatestRates("USD")
            if (response.result.equals("success", ignoreCase = true) && response.rates.isNotEmpty()) {
                val now = System.currentTimeMillis()
                val entities = response.rates.map { (code, rate) ->
                    CurrencyRateEntity(
                        code = code.uppercase(),
                        rateFromUsd = rate,
                        updatedAt = now
                    )
                }
                dao.upsertCurrencyRates(entities)
                prefs.setCurrencyMeta(now, "open.er-api.com")
                // Mirror key rate snapshot to SharedPreferences for fast home-screen widget reads
                saveWidgetRates(response.rates, now)
                RateRefreshResult.Success(
                    rates = response.rates.mapKeys { it.key.uppercase() },
                    updatedAt = now,
                    provider = "open.er-api.com"
                )
            } else {
                RateRefreshResult.Failure("No se pudieron obtener las tasas actuales.")
            }
        } catch (e: Exception) {
            RateRefreshResult.Failure("Sin conexión. Mostrando última caché disponible.")
        }
    }

    suspend fun getCachedRatesMap(): Map<String, Double> = withContext(Dispatchers.IO) {
        dao.getCurrencyRatesSnapshot().associate { it.code to it.rateFromUsd }
    }

    private fun saveWidgetRates(rates: Map<String, Double>, updatedAt: Long) {
        val sp = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
        val editor = sp.edit()
        rates.forEach { (k, v) -> editor.putFloat("rate_${k.uppercase()}", v.toFloat()) }
        editor.putLong("rates_updated_at", updatedAt)
        editor.apply()
    }

    companion object {
        const val WIDGET_PREFS = "dotcalc_widget_prefs"
    }
}
