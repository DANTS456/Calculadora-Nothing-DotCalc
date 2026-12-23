package com.example.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.UserPreferences
import com.example.data.model.AppDestination
import com.example.data.model.CalculatorTool
import com.example.data.model.HistoryCategory
import com.example.data.repository.CalculatorRepository
import com.example.data.repository.RateRefreshResult
import com.example.engine.MathEvaluator
import com.example.engine.MeasureUnit
import com.example.engine.StatsEngine
import com.example.engine.StatsResult
import com.example.engine.UnitCategory
import com.example.engine.UnitConverterEngine
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.pow

data class CalcUiState(
    val expression: String = "",
    val previewResult: String = "",
    val errorMessage: String? = null,
    val justEvaluated: Boolean = false,
    val isScientific: Boolean = false,
    val isInverse: Boolean = false,
    val isDegree: Boolean = true
)

data class CurrencyUiState(
    val amountInput: String = "100",
    val fromCode: String = "USD",
    val toCode: String = "MXN",
    val ratesFromUsd: Map<String, Double> = emptyMap(),
    val isLoading: Boolean = false,
    val lastUpdated: Long = 0L,
    val errorMessage: String? = null,
    val isLiveSource: Boolean = false
)

data class TipUiState(
    val billInput: String = "450",
    val tipPercent: Float = 15f,
    val peopleCount: Int = 2,
    val roundUp: Boolean = false
)

data class DiscountUiState(
    val priceInput: String = "1200",
    val discountPercentInput: String = "20",
    val extraDiscountPercentInput: String = "0",
    val showExtraOptions: Boolean = false,
    val taxPercentInput: String = "0"
) {
    val discountPercent: Double get() = (discountPercentInput.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
    val extraDiscountPercent: Double get() = (extraDiscountPercentInput.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
    val taxPercent: Double get() = (taxPercentInput.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
}

data class StatsUiState(
    val inputText: String = "",
    val numbers: List<Double> = listOf(12.0, 18.0, 22.0, 22.0, 30.0, 36.0),
    val result: StatsResult? = StatsEngine.compute(listOf(12.0, 18.0, 22.0, 22.0, 30.0, 36.0))
)

data class BmiUiState(
    val isMetric: Boolean = true,
    val weightKg: Float = 70f,
    val heightCm: Float = 172f,
    val weightLb: Float = 154f,
    val heightIn: Float = 68f
)

data class UnitConverterUiState(
    val category: UnitCategory = UnitCategory.LENGTH,
    val inputValue: String = "1",
    val fromUnitId: String = "m",
    val toUnitId: String = "ft"
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CalculatorRepository(application)

    private val _currentDestination = MutableStateFlow(AppDestination.CALCULATOR)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    val preferences: StateFlow<UserPreferences> = repository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val history: StateFlow<List<CalculationHistoryEntity>> = repository.historyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _calcState = MutableStateFlow(CalcUiState())
    val calcState: StateFlow<CalcUiState> = _calcState.asStateFlow()

    private val _currencyState = MutableStateFlow(CurrencyUiState())
    val currencyState: StateFlow<CurrencyUiState> = _currencyState.asStateFlow()

    private val _tipState = MutableStateFlow(TipUiState())
    val tipState: StateFlow<TipUiState> = _tipState.asStateFlow()

    private val _discountState = MutableStateFlow(DiscountUiState())
    val discountState: StateFlow<DiscountUiState> = _discountState.asStateFlow()

    private val _statsState = MutableStateFlow(StatsUiState())
    val statsState: StateFlow<StatsUiState> = _statsState.asStateFlow()

    private val _bmiState = MutableStateFlow(BmiUiState())
    val bmiState: StateFlow<BmiUiState> = _bmiState.asStateFlow()

    private val _unitState = MutableStateFlow(UnitConverterUiState())
    val unitState: StateFlow<UnitConverterUiState> = _unitState.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage = _snackbarMessage.asSharedFlow()

    private val _showDockCustomizer = MutableStateFlow(false)
    val showDockCustomizer: StateFlow<Boolean> = _showDockCustomizer.asStateFlow()

    private val _customizerTargetSlot = MutableStateFlow<Int?>(null)
    val customizerTargetSlot: StateFlow<Int?> = _customizerTargetSlot.asStateFlow()

    private val _showWidgetsSheet = MutableStateFlow(false)
    val showWidgetsSheet: StateFlow<Boolean> = _showWidgetsSheet.asStateFlow()

    private val _showHistorySheet = MutableStateFlow(false)
    val showHistorySheet: StateFlow<Boolean> = _showHistorySheet.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.purgeNonCalculatorHistory()
        }
        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                _calcState.update { it.copy(isDegree = prefs.isDegree) }
                _currencyState.update { current ->
                    current.copy(
                        fromCode = prefs.currencyFrom,
                        toCode = prefs.currencyTo,
                        lastUpdated = maxOf(current.lastUpdated, prefs.currencyLastUpdated)
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.currencyRatesFlow.collect { cached ->
                if (cached.isNotEmpty()) {
                    _currencyState.update { it.copy(ratesFromUsd = cached) }
                }
            }
        }
        // Auto-fetch live currency rates on startup
        autoRefreshCurrencyIfStale(force = false)
    }

    fun navigateTo(destination: AppDestination) {
        _currentDestination.value = destination
        if (destination == AppDestination.DIVISAS) {
            autoRefreshCurrencyIfStale(force = false)
        }
    }

    fun handleLaunchIntent(intent: Intent?) {
        val route = intent?.getStringExtra("extra_destination") ?: return
        val dest = AppDestination.fromKey(route)
        _currentDestination.value = dest
        if (intent.getBooleanExtra("extra_scientific", false)) {
            _calcState.update { it.copy(isScientific = true) }
        }
        if (dest == AppDestination.DIVISAS) {
            autoRefreshCurrencyIfStale(force = false)
        }
    }

    fun openDockCustomizer(slotIndex: Int? = null) {
        _customizerTargetSlot.value = slotIndex
        _showDockCustomizer.value = true
    }

    fun closeDockCustomizer() {
        _showDockCustomizer.value = false
        _customizerTargetSlot.value = null
    }

    fun setDockSlot(slotIndex: Int, tool: CalculatorTool?) {
        viewModelScope.launch {
            repository.setDockSlot(slotIndex, tool)
            val label = tool?.titleEs ?: "Vacío"
            _snackbarMessage.tryEmit("Acceso ${slotIndex + 1}: $label")
        }
    }

    fun openWidgetsSheet() {
        _showWidgetsSheet.value = true
    }

    fun closeWidgetsSheet() {
        _showWidgetsSheet.value = false
    }

    fun openHistorySheet() {
        _showHistorySheet.value = true
    }

    fun closeHistorySheet() {
        _showHistorySheet.value = false
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    // --- CALCULATOR ---
    fun toggleScientific() {
        _calcState.update { it.copy(isScientific = !it.isScientific) }
    }

    fun toggleInverse() {
        _calcState.update { it.copy(isInverse = !it.isInverse) }
    }

    fun toggleDegreeMode() {
        val newDeg = !_calcState.value.isDegree
        _calcState.update { state ->
            val preview = MathEvaluator.evaluatePreview(state.expression, newDeg) ?: ""
            state.copy(isDegree = newDeg, previewResult = preview)
        }
        viewModelScope.launch {
            repository.setDegreeMode(newDeg)
        }
    }

    fun appendToken(token: String) {
        _calcState.update { state ->
            val isOperator = token in listOf("+", "-", "×", "÷", "^")
            val base = when {
                state.justEvaluated && !isOperator && token !in listOf("%", "!", ")") -> ""
                else -> state.expression
            }
            // Prevent double binary operators
            val next = if (isOperator && base.isNotEmpty() && base.last() in charArrayOf('+', '-', '×', '÷', '^')) {
                base.dropLast(1) + token
            } else {
                base + token
            }
            val preview = MathEvaluator.evaluatePreview(next, state.isDegree) ?: ""
            state.copy(
                expression = next,
                previewResult = if (preview == next.replace(",", "")) "" else preview,
                errorMessage = null,
                justEvaluated = false
            )
        }
    }

    fun appendParenthesisSmart() {
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            val last = base.lastOrNull()
            val token = if (openCount > closeCount && last != null && (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!' || last == '%')) {
                ")"
            } else {
                "("
            }
            val next = base + token
            val preview = MathEvaluator.evaluatePreview(next, state.isDegree) ?: ""
            state.copy(expression = next, previewResult = preview, errorMessage = null, justEvaluated = false)
        }
    }

    fun backspace() {
        _calcState.update { state ->
            if (state.expression.isEmpty()) return@update state
            val functions = listOf("asin(", "acos(", "atan(", "sinh(", "cosh(", "tanh(", "sin(", "cos(", "tan(", "log(", "ln(", "abs(")
            val matchedFn = functions.find { state.expression.endsWith(it) }
            val next = if (matchedFn != null) {
                state.expression.dropLast(matchedFn.length)
            } else {
                state.expression.dropLast(1)
            }
            val preview = MathEvaluator.evaluatePreview(next, state.isDegree) ?: ""
            state.copy(
                expression = next,
                previewResult = preview,
                errorMessage = null,
                justEvaluated = false
            )
        }
    }

    fun clearAll() {
        _calcState.update {
            it.copy(expression = "", previewResult = "", errorMessage = null, justEvaluated = false)
        }
    }

    fun evaluateExpression() {
        val state = _calcState.value
        val expr = state.expression.trim()
        if (expr.isEmpty()) return
        when (val res = MathEvaluator.evaluate(expr, state.isDegree)) {
            is MathEvaluator.EvalResult.Success -> {
                val category = if (state.isScientific || containsScientificToken(expr)) {
                    HistoryCategory.SCI.code
                } else {
                    HistoryCategory.CALC.code
                }
                _calcState.update {
                    it.copy(
                        expression = res.formatted.replace(",", ""),
                        previewResult = "",
                        errorMessage = null,
                        justEvaluated = true
                    )
                }
                viewModelScope.launch {
                    repository.saveHistory(expr, res.formatted, category)
                }
            }
            is MathEvaluator.EvalResult.Error -> {
                _calcState.update { it.copy(errorMessage = res.messageEs) }
            }
        }
    }

    private fun containsScientificToken(expr: String): Boolean {
        val markers = listOf("sin", "cos", "tan", "ln", "log", "√", "∛", "^", "π", "e", "!", "abs")
        return markers.any { expr.contains(it, ignoreCase = true) }
    }

    fun loadFromHistory(entry: CalculationHistoryEntity, useResult: Boolean = true) {
        val cleaned = if (useResult) {
            entry.result.replace(",", "").replace(Regex("[^0-9.\\-×÷+^()πe]"), "")
                .ifBlank { entry.result }
        } else {
            entry.expression
        }
        _calcState.update {
            it.copy(
                expression = cleaned,
                previewResult = MathEvaluator.evaluatePreview(cleaned, it.isDegree) ?: "",
                errorMessage = null,
                justEvaluated = false
            )
        }
        _showHistorySheet.value = false
        _currentDestination.value = AppDestination.CALCULATOR
    }

    // --- HISTORY ---
    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { repository.deleteHistory(id) }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _snackbarMessage.tryEmit("Historial borrado")
        }
    }

    // --- CURRENCY ---
    fun autoRefreshCurrencyIfStale(force: Boolean = false) {
        val last = _currencyState.value.lastUpdated
        val staleMs = 15 * 60 * 1000L // 15 min
        val isStale = System.currentTimeMillis() - last > staleMs || _currencyState.value.ratesFromUsd.isEmpty()
        if (!force && !isStale) return

        viewModelScope.launch {
            _currencyState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.refreshLiveRates()) {
                is RateRefreshResult.Success -> {
                    _currencyState.update {
                        it.copy(
                            ratesFromUsd = res.rates,
                            lastUpdated = res.updatedAt,
                            isLoading = false,
                            errorMessage = null,
                            isLiveSource = true
                        )
                    }
                    notifyCurrencyWidgets()
                    if (force) {
                        _snackbarMessage.tryEmit("Tasas actualizadas en vivo")
                    }
                }
                is RateRefreshResult.Failure -> {
                    _currencyState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = res.errorEs,
                            isLiveSource = false
                        )
                    }
                }
            }
        }
    }

    private fun notifyCurrencyWidgets() {
        try {
            val intent = Intent(getApplication(), com.example.widget.CurrencyWidgetProvider::class.java).apply {
                action = android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE
            }
            getApplication<Application>().sendBroadcast(intent)
        } catch (_: Exception) {
        }
    }

    fun setCurrencyAmount(raw: String) {
        val sanitized = raw.filter { it.isDigit() || it == '.' }.take(14)
        if (sanitized.count { it == '.' } <= 1) {
            _currencyState.update { it.copy(amountInput = sanitized) }
        }
    }

    fun setCurrencyFrom(code: String) {
        _currencyState.update { it.copy(fromCode = code) }
        viewModelScope.launch {
            repository.setCurrencyPair(code, _currencyState.value.toCode)
            saveWidgetCurrencyPair(code, _currencyState.value.toCode)
        }
    }

    fun setCurrencyTo(code: String) {
        _currencyState.update { it.copy(toCode = code) }
        viewModelScope.launch {
            repository.setCurrencyPair(_currencyState.value.fromCode, code)
            saveWidgetCurrencyPair(_currencyState.value.fromCode, code)
        }
    }

    fun swapCurrencies() {
        val current = _currencyState.value
        val newFrom = current.toCode
        val newTo = current.fromCode
        _currencyState.update { it.copy(fromCode = newFrom, toCode = newTo) }
        viewModelScope.launch {
            repository.setCurrencyPair(newFrom, newTo)
            saveWidgetCurrencyPair(newFrom, newTo)
        }
    }

    private fun saveWidgetCurrencyPair(from: String, to: String) {
        val sp = getApplication<Application>().getSharedPreferences(CalculatorRepository.WIDGET_PREFS, android.content.Context.MODE_PRIVATE)
        sp.edit().putString("pair_from", from).putString("pair_to", to).apply()
        notifyCurrencyWidgets()
    }

    fun convertAmount(amount: Double, from: String, to: String, rates: Map<String, Double>): Double? {
        if (rates.isEmpty()) return null
        val fromRate = if (from == "USD") 1.0 else rates[from] ?: return null
        val toRate = if (to == "USD") 1.0 else rates[to] ?: return null
        if (fromRate <= 0.0) return null
        return (amount / fromRate) * toRate
    }

    // --- TIP ---
    fun setTipBill(raw: String) {
        val clean = raw.filter { it.isDigit() || it == '.' }.take(12)
        if (clean.count { it == '.' } <= 1) _tipState.update { it.copy(billInput = clean) }
    }

    fun setTipPercent(pct: Float) {
        _tipState.update { it.copy(tipPercent = pct.coerceIn(0f, 50f)) }
    }

    fun setTipPeople(count: Int) {
        _tipState.update { it.copy(peopleCount = count.coerceIn(1, 30)) }
    }

    fun toggleTipRoundUp() {
        _tipState.update { it.copy(roundUp = !it.roundUp) }
    }

    // --- DISCOUNT ---
    fun setDiscountPrice(raw: String) {
        val clean = raw.filter { it.isDigit() || it == '.' }.take(12)
        if (clean.count { it == '.' } <= 1) _discountState.update { it.copy(priceInput = clean) }
    }

    private fun sanitizePercentInput(raw: String, max: Double = 100.0): String? {
        val clean = raw.filter { it.isDigit() || it == '.' }.take(6)
        if (clean.count { it == '.' } > 1) return null
        val parsed = clean.toDoubleOrNull()
        return if (clean.isEmpty() || parsed == null || parsed <= max) clean else null
    }

    fun setDiscountPercentInput(raw: String) {
        val clean = sanitizePercentInput(raw, 100.0) ?: return
        _discountState.update { it.copy(discountPercentInput = clean) }
    }

    fun setExtraDiscountPercentInput(raw: String) {
        val clean = sanitizePercentInput(raw, 100.0) ?: return
        _discountState.update { it.copy(extraDiscountPercentInput = clean) }
    }

    fun setTaxPercentInput(raw: String) {
        val clean = sanitizePercentInput(raw, 100.0) ?: return
        _discountState.update { it.copy(taxPercentInput = clean) }
    }

    fun toggleExtraDiscountOptions() {
        _discountState.update { it.copy(showExtraOptions = !it.showExtraOptions) }
    }

    // --- STATS / MEDIAS ---
    fun setStatsInput(raw: String) {
        _statsState.update { it.copy(inputText = raw) }
    }

    fun addStatsNumbersFromInput() {
        val raw = _statsState.value.inputText.trim()
        if (raw.isEmpty()) return
        val parsed = StatsEngine.parseBulkNumbers(raw)
        if (parsed.isEmpty()) {
            _snackbarMessage.tryEmit("Ingresa números válidos separados por coma o espacio")
            return
        }
        _statsState.update { state ->
            val updated = state.numbers + parsed
            state.copy(inputText = "", numbers = updated, result = StatsEngine.compute(updated))
        }
    }

    fun removeStatsNumberAt(index: Int) {
        _statsState.update { state ->
            if (index !in state.numbers.indices) return@update state
            val updated = state.numbers.toMutableList().apply { removeAt(index) }
            state.copy(numbers = updated, result = StatsEngine.compute(updated))
        }
    }

    fun clearStatsNumbers() {
        _statsState.update { it.copy(numbers = emptyList(), result = null, inputText = "") }
    }

    fun loadStatsPreset(values: List<Double>) {
        _statsState.update { it.copy(numbers = values, result = StatsEngine.compute(values)) }
    }

    // --- BMI / IMC ---
    fun setBmiMetric(metric: Boolean) {
        _bmiState.update { it.copy(isMetric = metric) }
    }

    fun setBmiWeightKg(value: Float) {
        _bmiState.update { it.copy(weightKg = value.coerceIn(20f, 250f)) }
    }

    fun setBmiHeightCm(value: Float) {
        _bmiState.update { it.copy(heightCm = value.coerceIn(100f, 230f)) }
    }

    fun setBmiWeightLb(value: Float) {
        _bmiState.update { it.copy(weightLb = value.coerceIn(45f, 550f)) }
    }

    fun setBmiHeightIn(value: Float) {
        _bmiState.update { it.copy(heightIn = value.coerceIn(40f, 90f)) }
    }

    fun computeBmi(state: BmiUiState): Triple<Double, String, Pair<Double, Double>> {
        val bmi = if (state.isMetric) {
            val m = state.heightCm / 100.0
            state.weightKg / m.pow(2)
        } else {
            (state.weightLb / state.heightIn.toDouble().pow(2)) * 703.0
        }
        val label = when {
            bmi < 18.5 -> "Bajo peso"
            bmi < 25.0 -> "Normal"
            bmi < 30.0 -> "Sobrepeso"
            bmi < 35.0 -> "Obesidad I"
            bmi < 40.0 -> "Obesidad II"
            else -> "Obesidad III"
        }
        val healthyRange = if (state.isMetric) {
            val m = state.heightCm / 100.0
            Pair(18.5 * m * m, 24.9 * m * m)
        } else {
            val h = state.heightIn.toDouble()
            Pair((18.5 * h * h) / 703.0, (24.9 * h * h) / 703.0)
        }
        return Triple(bmi, label, healthyRange)
    }

    // --- UNIT CONVERTER (SI & IMPERIAL) ---
    fun selectUnitCategory(category: UnitCategory) {
        val (from, to) = UnitConverterEngine.defaultPair(category)
        _unitState.update {
            it.copy(
                category = category,
                fromUnitId = from.id,
                toUnitId = to.id
            )
        }
    }

    fun setUnitInput(raw: String) {
        val filtered = raw.filterIndexed { index, c ->
            c.isDigit() || c == '.' || (c == '-' && index == 0)
        }.take(14)
        if (filtered.count { it == '.' } <= 1) {
            _unitState.update { it.copy(inputValue = filtered) }
        }
    }

    fun setUnitFrom(unit: MeasureUnit) {
        _unitState.update { it.copy(fromUnitId = unit.id) }
    }

    fun setUnitTo(unit: MeasureUnit) {
        _unitState.update { it.copy(toUnitId = unit.id) }
    }

    fun swapUnits() {
        _unitState.update { it.copy(fromUnitId = it.toUnitId, toUnitId = it.fromUnitId) }
    }
}
