package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CalculatorTool
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dotcalc_prefs")

data class UserPreferences(
    val dockSlot1: CalculatorTool? = CalculatorTool.DIVISAS,
    val dockSlot2: CalculatorTool? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isDegree: Boolean = true,
    val currencyFrom: String = "USD",
    val currencyTo: String = "MXN",
    val currencyLastUpdated: Long = 0L,
    val currencyProvider: String = ""
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val DOCK_SLOT_1 = stringPreferencesKey("dock_slot_1")
        val DOCK_SLOT_2 = stringPreferencesKey("dock_slot_2")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val IS_DEGREE = booleanPreferencesKey("is_degree")
        val CURRENCY_FROM = stringPreferencesKey("currency_from")
        val CURRENCY_TO = stringPreferencesKey("currency_to")
        val CURRENCY_LAST_UPDATED = longPreferencesKey("currency_last_updated")
        val CURRENCY_PROVIDER = stringPreferencesKey("currency_provider")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val s1Raw = prefs[Keys.DOCK_SLOT_1]
        val s2Raw = prefs[Keys.DOCK_SLOT_2]
        val slot1 = when (s1Raw) {
            null -> CalculatorTool.DIVISAS
            "NONE" -> null
            else -> CalculatorTool.fromNameOrNull(s1Raw)
        }
        val slot2 = when (s2Raw) {
            null -> null
            "NONE" -> null
            else -> CalculatorTool.fromNameOrNull(s2Raw)
        }
        val theme = prefs[Keys.THEME_MODE]?.let { name ->
            ThemeMode.entries.find { it.name == name }
        } ?: ThemeMode.SYSTEM

        UserPreferences(
            dockSlot1 = slot1,
            dockSlot2 = slot2,
            themeMode = theme,
            isDegree = prefs[Keys.IS_DEGREE] ?: true,
            currencyFrom = prefs[Keys.CURRENCY_FROM] ?: "USD",
            currencyTo = prefs[Keys.CURRENCY_TO] ?: "MXN",
            currencyLastUpdated = prefs[Keys.CURRENCY_LAST_UPDATED] ?: 0L,
            currencyProvider = prefs[Keys.CURRENCY_PROVIDER] ?: ""
        )
    }

    suspend fun setDockSlot(index: Int, tool: CalculatorTool?) {
        context.dataStore.edit { prefs ->
            val key = if (index == 0) Keys.DOCK_SLOT_1 else Keys.DOCK_SLOT_2
            prefs[key] = tool?.name ?: "NONE"
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDegreeMode(isDegree: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.IS_DEGREE] = isDegree }
    }

    suspend fun setCurrencyPair(from: String, to: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CURRENCY_FROM] = from.uppercase()
            prefs[Keys.CURRENCY_TO] = to.uppercase()
        }
    }

    suspend fun setCurrencyMeta(updatedAt: Long, provider: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CURRENCY_LAST_UPDATED] = updatedAt
            prefs[Keys.CURRENCY_PROVIDER] = provider
        }
    }
}
