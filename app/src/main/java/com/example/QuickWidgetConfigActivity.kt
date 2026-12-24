package com.example

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PreferencesManager
import com.example.data.local.UserPreferences
import com.example.ui.components.DotBadge
import com.example.ui.theme.DisplayGroteskFontFamily
import com.example.ui.theme.DotCalcTheme
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.nothing
import com.example.widget.QuickLaunchWidgetProvider
import com.example.widget.QuickWidgetOption
import kotlin.math.roundToInt

/**
 * Widget configuration Activity launched when the user long-presses the
 * "Despliegue Rápido" home screen widget and taps Settings / Configure.
 * Features fluid drag-and-drop reordering with lift physics, real-time sibling
 * displacement, drop-slot indicator, and full system/Nothing OS 5 theme adaptation.
 */
class QuickWidgetConfigActivity : ComponentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        enableEdgeToEdge()

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val initialOrder = QuickLaunchWidgetProvider.getOrderedOptions(this, appWidgetId)
        val prefsManager = PreferencesManager(this)

        setContent {
            val prefs by prefsManager.preferences.collectAsStateWithLifecycle(initialValue = UserPreferences())
            DotCalcTheme(themeMode = prefs.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    QuickWidgetConfigScreen(
                        initialOptions = initialOrder,
                        onSave = { ordered ->
                            QuickLaunchWidgetProvider.saveOrderedOptions(
                                context = this@QuickWidgetConfigActivity,
                                widgetId = appWidgetId,
                                options = ordered
                            )
                            val manager = AppWidgetManager.getInstance(this@QuickWidgetConfigActivity)
                            QuickLaunchWidgetProvider.updateWidget(
                                context = this@QuickWidgetConfigActivity,
                                manager = manager,
                                widgetId = appWidgetId,
                                direction = 0
                            )
                            val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                            setResult(RESULT_OK, result)
                            finish()
                        },
                        onCancel = { finish() }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickWidgetConfigScreen(
    initialOptions: List<QuickWidgetOption>,
    onSave: (List<QuickWidgetOption>) -> Unit,
    onCancel: () -> Unit
) {
    val options = remember { mutableStateListOf<QuickWidgetOption>().apply { addAll(initialOptions) } }
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val itemHeight = 58.dp
    val itemSpacing = 10.dp
    val slotStepDp = itemHeight + itemSpacing
    val slotStepPx = with(density) { slotStepDp.toPx() }
    val totalHeight = slotStepDp * options.size - itemSpacing

    var draggedRoute by remember { mutableStateOf<String?>(null) }
    var dragStartIndex by remember { mutableIntStateOf(-1) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var hoverIndex by remember { mutableIntStateOf(-1) }

    // Determine which option would be #1 live even mid-drag
    val previewFirstOption = remember(options.toList(), draggedRoute, dragStartIndex, hoverIndex) {
        if (draggedRoute != null && dragStartIndex in options.indices && hoverIndex in options.indices) {
            when {
                hoverIndex == 0 -> options[dragStartIndex]
                dragStartIndex == 0 -> options.getOrNull(1)
                else -> options.firstOrNull()
            }
        } else {
            options.firstOrNull()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DotBadge(text = "AJUSTES · WIDGET", dotColor = MaterialTheme.nothing.signalRed)
            IconButton(
                onClick = onCancel,
                modifier = Modifier.testTag("widget_config_close")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Cerrar ajustes",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Ordenar opciones",
                fontFamily = DisplayGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Arrastra cualquier tarjeta hacia arriba o abajo para reorganizar el widget.",
                fontSize = 13.sp,
                color = MaterialTheme.nothing.mutedText
            )
        }

        // Live preview of #1 title-only slide adapting to the active theme
        if (previewFirstOption != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.nothing.cardSurface)
                    .border(1.dp, MaterialTheme.nothing.cardBorderStrong, RoundedCornerShape(22.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.nothing.keyFunction),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "‹",
                            color = MaterialTheme.nothing.keyFunctionText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "● ${previewFirstOption.title}",
                            fontFamily = MonoFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (previewFirstOption.isAccent) {
                                MaterialTheme.nothing.signalRed
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.nothing.keyEquals),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "›",
                            color = MaterialTheme.nothing.keyEqualsText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = "VISTA PREVIA · INICIAL (1/${options.size})",
                    fontFamily = MonoFontFamily,
                    fontSize = 9.sp,
                    color = MaterialTheme.nothing.mutedText,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }

        // Tactile Drag-and-Drop Reorder Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState(), enabled = draggedRoute == null)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(totalHeight)
            ) {
                // Recessed drop-slot placeholder glowing underneath the dragged card
                if (draggedRoute != null && hoverIndex in options.indices) {
                    val slotY by animateFloatAsState(
                        targetValue = hoverIndex * slotStepPx,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "drop_slot_y"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight)
                            .zIndex(0f)
                            .graphicsLayer { translationY = slotY }
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.nothing.signalRedSoft.copy(alpha = 0.35f))
                            .border(
                                width = 1.5.dp,
                                color = MaterialTheme.nothing.signalRed.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(18.dp)
                            )
                    )
                }

                // Option cards positioned continuously with real-time parting & lift animations
                options.forEachIndexed { index, option ->
                    key(option.route) {
                        val isDragged = draggedRoute == option.route
                        val isDraggingAny = draggedRoute != null

                        // Compute where this card visually belongs right now
                        val visualSlot = if (isDraggingAny && dragStartIndex in options.indices && hoverIndex in options.indices) {
                            when {
                                isDragged -> hoverIndex
                                hoverIndex > dragStartIndex && index in (dragStartIndex + 1)..hoverIndex -> index - 1
                                hoverIndex < dragStartIndex && index in hoverIndex until dragStartIndex -> index + 1
                                else -> index
                            }
                        } else {
                            index
                        }

                        val maxY = (options.size - 1) * slotStepPx
                        val desiredY = if (isDragged) {
                            (dragStartIndex * slotStepPx + dragOffsetY).coerceIn(-slotStepPx * 0.2f, maxY + slotStepPx * 0.2f)
                        } else {
                            visualSlot * slotStepPx
                        }

                        // Instant 1:1 finger tracking while dragging; silky spring settling on drop & sibling displacement
                        val animatedY by animateFloatAsState(
                            targetValue = desiredY,
                            animationSpec = if (isDragged) {
                                snap()
                            } else {
                                spring(
                                    dampingRatio = 0.78f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            },
                            label = "card_y_${option.route}"
                        )

                        // Lift animation when grabbed
                        val scale by animateFloatAsState(
                            targetValue = if (isDragged) 1.04f else if (isDraggingAny) 0.985f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "card_scale_${option.route}"
                        )
                        val elevation by animateDpAsState(
                            targetValue = if (isDragged) 18.dp else 0.dp,
                            animationSpec = tween(140),
                            label = "card_elevation_${option.route}"
                        )
                        val alpha by animateFloatAsState(
                            targetValue = if (isDragged) 1f else if (isDraggingAny) 0.84f else 1f,
                            animationSpec = tween(140),
                            label = "card_alpha_${option.route}"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = when {
                                isDragged -> MaterialTheme.nothing.signalRed
                                visualSlot == 0 -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                else -> MaterialTheme.nothing.cardBorder
                            },
                            animationSpec = tween(140),
                            label = "card_border_${option.route}"
                        )
                        val containerColor by animateColorAsState(
                            targetValue = when {
                                isDragged -> MaterialTheme.colorScheme.surfaceVariant
                                else -> MaterialTheme.nothing.cardSurface
                            },
                            animationSpec = tween(140),
                            label = "card_bg_${option.route}"
                        )

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = containerColor,
                            border = BorderStroke(if (isDragged) 1.5.dp else 1.dp, borderColor),
                            shadowElevation = elevation,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(itemHeight)
                                .zIndex(if (isDragged) 10f else 1f)
                                .graphicsLayer {
                                    translationY = animatedY
                                    scaleX = scale
                                    scaleY = scale
                                    this.alpha = alpha
                                }
                                .pointerInput(option.route, slotStepPx) {
                                    detectDragGestures(
                                        onDragStart = {
                                            val currentIdx = options.indexOfFirst { it.route == option.route }
                                            if (currentIdx >= 0) {
                                                draggedRoute = option.route
                                                dragStartIndex = currentIdx
                                                hoverIndex = currentIdx
                                                dragOffsetY = 0f
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            }
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            if (draggedRoute != option.route) return@detectDragGestures
                                            dragOffsetY += dragAmount.y
                                            val rawSlot = dragStartIndex + (dragOffsetY / slotStepPx).roundToInt()
                                            val clampedSlot = rawSlot.coerceIn(0, options.lastIndex)
                                            if (clampedSlot != hoverIndex) {
                                                hoverIndex = clampedSlot
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        },
                                        onDragEnd = {
                                            val from = dragStartIndex
                                            val to = hoverIndex
                                            if (from in options.indices && to in options.indices && from != to) {
                                                val moved = options.removeAt(from)
                                                options.add(to, moved)
                                            }
                                            draggedRoute = null
                                            dragStartIndex = -1
                                            hoverIndex = -1
                                            dragOffsetY = 0f
                                        },
                                        onDragCancel = {
                                            draggedRoute = null
                                            dragStartIndex = -1
                                            hoverIndex = -1
                                            dragOffsetY = 0f
                                        }
                                    )
                                }
                                .testTag("widget_order_item_${option.route}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "0${visualSlot + 1}",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (visualSlot == 0 || isDragged) {
                                        MaterialTheme.nothing.signalRed
                                    } else {
                                        MaterialTheme.nothing.mutedText
                                    }
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (option.isAccent) {
                                                MaterialTheme.nothing.signalRed
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = option.title,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.DragHandle,
                                    contentDescription = "Arrastrar ${option.title}",
                                    tint = if (isDragged) {
                                        MaterialTheme.nothing.signalRed
                                    } else {
                                        MaterialTheme.nothing.mutedText
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    options.clear()
                    options.addAll(QuickLaunchWidgetProvider.defaultOptions)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                },
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.nothing.cardBorderStrong),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("widget_config_reset")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ORDEN BASE",
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Button(
                onClick = { onSave(options.toList()) },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.nothing.keyEquals,
                    contentColor = MaterialTheme.nothing.keyEqualsText
                ),
                modifier = Modifier
                    .weight(1.25f)
                    .height(50.dp)
                    .testTag("widget_config_save")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "GUARDAR",
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}
