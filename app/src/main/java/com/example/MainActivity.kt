package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppDestination
import com.example.ui.screens.AveragesScreen
import com.example.ui.screens.BmiScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CurrencyScreen
import com.example.ui.screens.DiscountScreen
import com.example.ui.screens.DockCustomizerSheet
import com.example.ui.screens.HistoryBottomSheet
import com.example.ui.screens.TipScreen
import com.example.ui.screens.TopAppHeaderAndDock
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.screens.WidgetsSheet
import com.example.ui.theme.DotCalcTheme
import com.example.ui.theme.ThemeMode
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.handleLaunchIntent(intent)

        setContent {
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val destination by viewModel.currentDestination.collectAsStateWithLifecycle()
            val showCustomizer by viewModel.showDockCustomizer.collectAsStateWithLifecycle()
            val customizerSlot by viewModel.customizerTargetSlot.collectAsStateWithLifecycle()
            val showWidgets by viewModel.showWidgetsSheet.collectAsStateWithLifecycle()
            val showHistory by viewModel.showHistorySheet.collectAsStateWithLifecycle()

            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()

            // Stable ordered page list: Calc -> pinned Slot 1 -> pinned Slot 2 -> remaining tools
            val pages = remember(prefs.dockSlot1, prefs.dockSlot2) {
                buildList {
                    add(AppDestination.CALCULATOR)
                    prefs.dockSlot1?.destination?.let { if (!contains(it)) add(it) }
                    prefs.dockSlot2?.destination?.let { if (!contains(it)) add(it) }
                    AppDestination.entries.forEach { if (!contains(it)) add(it) }
                }
            }

            val pagerState = rememberPagerState(
                initialPage = pages.indexOf(destination).coerceAtLeast(0),
                pageCount = { pages.size }
            )

            // Sync ViewModel destination -> Pager with smooth lateral slide animation
            LaunchedEffect(destination, pages) {
                val targetIndex = pages.indexOf(destination)
                if (targetIndex >= 0 && targetIndex != pagerState.currentPage) {
                    pagerState.animateScrollToPage(
                        page = targetIndex,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
            }

            // Sync user finger swipe -> ViewModel destination without feedback loops
            LaunchedEffect(pagerState, pages) {
                snapshotFlow { pagerState.settledPage }
                    .distinctUntilChanged()
                    .collect { settled ->
                        val pageDest = pages.getOrNull(settled) ?: return@collect
                        if (pageDest != viewModel.currentDestination.value) {
                            viewModel.navigateTo(pageDest)
                        }
                    }
            }

            LaunchedEffect(Unit) {
                viewModel.snackbarMessage.collect { msg ->
                    snackbarHostState.showSnackbar(msg)
                }
            }

            // Back button returns from secondary tools back to main calculator
            BackHandler(enabled = destination != AppDestination.CALCULATOR) {
                viewModel.navigateTo(AppDestination.CALCULATOR)
            }

            DotCalcTheme(themeMode = prefs.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                        containerColor = MaterialTheme.colorScheme.background,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets(0, 0, 0, 0)
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            TopAppHeaderAndDock(
                                currentDestination = pages.getOrElse(pagerState.currentPage) { destination },
                                dockSlot1 = prefs.dockSlot1,
                                dockSlot2 = prefs.dockSlot2,
                                themeMode = prefs.themeMode,
                                onNavigate = { target ->
                                    viewModel.navigateTo(target)
                                },
                                onOpenSlotCustomizer = { viewModel.openDockCustomizer(it) },
                                onOpenWidgets = { viewModel.openWidgetsSheet() },
                                onCycleTheme = {
                                    val next = when (prefs.themeMode) {
                                        ThemeMode.LIGHT -> ThemeMode.DARK
                                        ThemeMode.DARK -> ThemeMode.SYSTEM
                                        ThemeMode.SYSTEM -> ThemeMode.LIGHT
                                    }
                                    viewModel.setThemeMode(next)
                                }
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .weight(1f)
                            ) {
                                // Swipe left/right smoothly between every calculator tool!
                                // Each page collects ONLY its own StateFlow so keypresses never recompose sibling screens.
                                HorizontalPager(
                                    state = pagerState,
                                    key = { pages[it].routeKey },
                                    beyondViewportPageCount = 1,
                                    modifier = Modifier.fillMaxSize()
                                ) { pageIndex ->
                                    when (pages[pageIndex]) {
                                        AppDestination.CALCULATOR -> {
                                            val calcState by viewModel.calcState.collectAsStateWithLifecycle()
                                            val history by viewModel.history.collectAsStateWithLifecycle()
                                            CalculatorScreen(
                                                state = calcState,
                                                recentHistory = history,
                                                onAppendToken = viewModel::appendToken,
                                                onSmartParen = viewModel::appendParenthesisSmart,
                                                onBackspace = viewModel::backspace,
                                                onClear = viewModel::clearAll,
                                                onEvaluate = viewModel::evaluateExpression,
                                                onToggleScientific = viewModel::toggleScientific,
                                                onToggleInverse = viewModel::toggleInverse,
                                                onToggleDegree = viewModel::toggleDegreeMode,
                                                onOpenHistory = viewModel::openHistorySheet,
                                                onReuseHistory = { viewModel.loadFromHistory(it, true) }
                                            )
                                        }

                                        AppDestination.DIVISAS -> {
                                            val currencyState by viewModel.currencyState.collectAsStateWithLifecycle()
                                            CurrencyScreen(
                                                state = currencyState,
                                                convert = viewModel::convertAmount,
                                                onAmountChange = viewModel::setCurrencyAmount,
                                                onSelectFrom = viewModel::setCurrencyFrom,
                                                onSelectTo = viewModel::setCurrencyTo,
                                                onSwap = viewModel::swapCurrencies,
                                                onRefresh = { viewModel.autoRefreshCurrencyIfStale(force = true) }
                                            )
                                        }

                                        AppDestination.PROPINAS -> {
                                            val tipState by viewModel.tipState.collectAsStateWithLifecycle()
                                            TipScreen(
                                                state = tipState,
                                                onBillChange = viewModel::setTipBill,
                                                onTipPercentChange = viewModel::setTipPercent,
                                                onPeopleChange = viewModel::setTipPeople,
                                                onToggleRoundUp = viewModel::toggleTipRoundUp
                                            )
                                        }

                                        AppDestination.DESCUENTOS -> {
                                            val discountState by viewModel.discountState.collectAsStateWithLifecycle()
                                            DiscountScreen(
                                                state = discountState,
                                                onPriceChange = viewModel::setDiscountPrice,
                                                onDiscountChange = viewModel::setDiscountPercentInput,
                                                onExtraDiscountChange = viewModel::setExtraDiscountPercentInput,
                                                onTaxChange = viewModel::setTaxPercentInput,
                                                onToggleExtra = viewModel::toggleExtraDiscountOptions
                                            )
                                        }

                                        AppDestination.MEDIAS -> {
                                            val statsState by viewModel.statsState.collectAsStateWithLifecycle()
                                            AveragesScreen(
                                                state = statsState,
                                                onInputChange = viewModel::setStatsInput,
                                                onAddNumbers = viewModel::addStatsNumbersFromInput,
                                                onRemoveAt = viewModel::removeStatsNumberAt,
                                                onClearAll = viewModel::clearStatsNumbers,
                                                onLoadPreset = viewModel::loadStatsPreset
                                            )
                                        }

                                        AppDestination.IMC -> {
                                            val bmiState by viewModel.bmiState.collectAsStateWithLifecycle()
                                            BmiScreen(
                                                state = bmiState,
                                                computeBmi = viewModel::computeBmi,
                                                onSetMetric = viewModel::setBmiMetric,
                                                onWeightKgChange = viewModel::setBmiWeightKg,
                                                onHeightCmChange = viewModel::setBmiHeightCm,
                                                onWeightLbChange = viewModel::setBmiWeightLb,
                                                onHeightInChange = viewModel::setBmiHeightIn
                                            )
                                        }

                                        AppDestination.UNIDADES -> {
                                            val unitState by viewModel.unitState.collectAsStateWithLifecycle()
                                            UnitConverterScreen(
                                                state = unitState,
                                                onSelectCategory = viewModel::selectUnitCategory,
                                                onValueChange = viewModel::setUnitInput,
                                                onSelectFrom = viewModel::setUnitFrom,
                                                onSelectTo = viewModel::setUnitTo,
                                                onSwap = viewModel::swapUnits
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (showHistory) {
                            val history by viewModel.history.collectAsStateWithLifecycle()
                            HistoryBottomSheet(
                                items = history,
                                onReuseItem = viewModel::loadFromHistory,
                                onDeleteItem = viewModel::deleteHistoryItem,
                                onClearAll = viewModel::clearAllHistory,
                                onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onDismiss = viewModel::closeHistorySheet
                            )
                        }

                        if (showCustomizer) {
                            DockCustomizerSheet(
                                initialSlot = customizerSlot,
                                slot1 = prefs.dockSlot1,
                                slot2 = prefs.dockSlot2,
                                onSetSlot = viewModel::setDockSlot,
                                onDismiss = viewModel::closeDockCustomizer
                            )
                        }

                        if (showWidgets) {
                            WidgetsSheet(
                                onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                onDismiss = viewModel::closeWidgetsSheet
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleLaunchIntent(intent)
    }
}
