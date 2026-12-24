package com.example.ui.screens

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.DotBadge
import com.example.ui.components.NothingCard
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.nothing
import com.example.widget.BmiWidgetProvider
import com.example.widget.CalculatorWidgetProvider
import com.example.widget.CurrencyWidgetProvider
import com.example.widget.MiniTipWidgetProvider
import com.example.widget.QuickLaunchWidgetProvider

private data class QuickSlidePreview(
    val title: String,
    val isAccent: Boolean = false
)

private val quickSlides = listOf(
    QuickSlidePreview("CALCULADORA"),
    QuickSlidePreview("DIVISAS EN VIVO"),
    QuickSlidePreview("MEDIDAS SI / ENG", isAccent = true),
    QuickSlidePreview("PROPINAS"),
    QuickSlidePreview("DESCUENTOS"),
    QuickSlidePreview("MEDIAS / STATS"),
    QuickSlidePreview("IMC / SALUD")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetsSheet(
    onNotify: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val pagerState = rememberPagerState(pageCount = { quickSlides.size })

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.nothing.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "WIDGETS DE INICIO (5)",
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 20.sp,
                    letterSpacing = 1.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Widgets interactivos estilo Nothing OS 5. El icono de la app también incluye capa monocromática para temas de Nothing OS.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.nothing.mutedText
                )
            }

            // Widget 1: Despliegue Rápido (Swipeable Horizontal Pager Preview)
            NothingCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                borderColor = MaterialTheme.nothing.signalRed.copy(alpha = 0.65f),
                contentPadding = 16.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DotBadge(text = "4 × 1 · DESPLIEGUE", dotColor = MaterialTheme.nothing.signalRed)
                        Text(
                            text = "DESLIZA ↔",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp,
                            color = MaterialTheme.nothing.signalRed
                        )
                    }

                    // Live interactive swipe preview!
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.Black)
                            .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(18.dp))
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(30.dp)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF28282E)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("‹", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) { page ->
                                val item = quickSlides[page]
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF121215))
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "● ${item.title}",
                                        fontFamily = MonoFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.isAccent) MaterialTheme.nothing.signalRed else Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(30.dp)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.nothing.signalRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("›", color = MaterialTheme.nothing.keyEqualsText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
                        ) {
                            repeat(quickSlides.size) { i ->
                                Box(
                                    modifier = Modifier
                                        .size(if (i == pagerState.currentPage) 7.dp else 5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (i == pagerState.currentPage) MaterialTheme.nothing.signalRed
                                            else Color(0xFF42424A)
                                        )
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Despliegue Rápido",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Desliza o pulsa ‹ › para elegir entre 7 opciones. Los títulos se adaptan automáticamente al reducir el tamaño y sigue el tema y estilo del sistema.",
                            fontSize = 12.sp,
                            color = MaterialTheme.nothing.mutedText
                        )
                    }

                    PinWidgetButton(
                        label = "AÑADIR DESPLIEGUE RÁPIDO",
                        accent = true,
                        testTag = "pin_quick_widget_button"
                    ) {
                        requestPinWidget(
                            context = context,
                            providerClass = QuickLaunchWidgetProvider::class.java,
                            label = "Despliegue Rápido",
                            onNotify = onNotify
                        )
                    }
                }
            }

            // Widget 2: IMC en Colores 2x2
            NothingCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                borderColor = MaterialTheme.nothing.cardBorderStrong,
                contentPadding = 16.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DotBadge(text = "2 × 2 · IMC", dotColor = MaterialTheme.nothing.liveGreen)
                        Text("SALUD", fontFamily = MonoFontFamily, fontSize = 10.sp, color = MaterialTheme.nothing.mutedText)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.Black)
                                .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(18.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("IMC", fontFamily = MonoFontFamily, fontSize = 9.sp, color = Color(0xFF9A9AA0))
                                Text(
                                    "EDIT",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 8.sp,
                                    color = Color.White,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFF28282E))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                            Column {
                                Text("23.7", fontFamily = DotMatrixFontFamily, fontSize = 24.sp, color = Color(0xFF2EC27E))
                                Text("● NORMAL", fontFamily = MonoFontFamily, fontSize = 9.sp, color = Color(0xFF2EC27E))
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1A1A1E))
                                    .padding(vertical = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("70 kg · 172 cm", fontFamily = MonoFontFamily, fontSize = 8.sp, color = Color(0xFF9A9AA0))
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("IMC en Colores", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("Resultado codificado por color según la OMS. Toca el widget o mantén pulsado → Ajustes para cambiar peso y estatura.", fontSize = 12.sp, color = MaterialTheme.nothing.mutedText)
                        }
                    }

                    PinWidgetButton(
                        label = "AÑADIR WIDGET IMC",
                        accent = false,
                        testTag = "pin_bmi_widget_button"
                    ) {
                        requestPinWidget(
                            context = context,
                            providerClass = BmiWidgetProvider::class.java,
                            label = "IMC en Colores",
                            onNotify = onNotify
                        )
                    }
                }
            }

            // Widget 3: Mini Propina Rápida 2x2
            NothingCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                borderColor = MaterialTheme.nothing.cardBorderStrong,
                contentPadding = 16.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DotBadge(text = "2 × 2 · COMPACTO")
                        Text("PROPINAS", fontFamily = MonoFontFamily, fontSize = 10.sp, color = MaterialTheme.nothing.mutedText)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.Black)
                                .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(18.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("PROP.", fontFamily = MonoFontFamily, fontSize = 9.sp, color = Color(0xFF9A9AA0))
                                Text(
                                    "15%",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 8.sp,
                                    color = MaterialTheme.nothing.keyEqualsText,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.nothing.signalRed)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                            Column {
                                Text("$575", fontFamily = DotMatrixFontFamily, fontSize = 22.sp, color = Color.White)
                                Text("+$75", fontFamily = MonoFontFamily, fontSize = 9.sp, color = MaterialTheme.nothing.signalRed)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                MiniKey("−50", false, false, Modifier.weight(1f))
                                MiniKey("+50", true, false, Modifier.weight(1f))
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Propina Rápida 2×2", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("Incluye opción 5% a 25%. Toca el total para escribir cualquier importe de la cuenta.", fontSize = 12.sp, color = MaterialTheme.nothing.mutedText)
                        }
                    }

                    PinWidgetButton(
                        label = "AÑADIR PROPINA 2×2",
                        accent = false,
                        testTag = "pin_mini_tip_widget_button"
                    ) {
                        requestPinWidget(
                            context = context,
                            providerClass = MiniTipWidgetProvider::class.java,
                            label = "Propina Rápida 2×2",
                            onNotify = onNotify
                        )
                    }
                }
            }

            // Widget 4: Calculadora Interactiva 4x4
            NothingCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                borderColor = MaterialTheme.nothing.cardBorderStrong,
                contentPadding = 16.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DotBadge(text = "4 × 4 · INTERACTIVO")
                        Text("DOTCALC", fontFamily = MonoFontFamily, fontSize = 10.sp, color = MaterialTheme.nothing.mutedText)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.Black)
                            .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(18.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF101012))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text("128 × 4 = 512", fontFamily = MonoFontFamily, fontSize = 14.sp, color = Color.White)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("7", "8", "9", "÷").forEach { k -> MiniKey(k, k == "÷", false, Modifier.weight(1f)) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("4", "5", "6", "=").forEach { k -> MiniKey(k, false, k == "=", Modifier.weight(1f)) }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Calculadora Dot", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text("Opera directamente en tu pantalla de inicio y guarda resultados en el historial.", fontSize = 12.sp, color = MaterialTheme.nothing.mutedText)
                    }

                    PinWidgetButton(
                        label = "AÑADIR CALCULADORA",
                        accent = true,
                        testTag = "pin_calc_widget_button"
                    ) {
                        requestPinWidget(
                            context = context,
                            providerClass = CalculatorWidgetProvider::class.java,
                            label = "Calculadora Dot",
                            onNotify = onNotify
                        )
                    }
                }
            }

            // Widget 5: Divisas en Vivo 4x2
            NothingCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                borderColor = MaterialTheme.nothing.cardBorderStrong,
                contentPadding = 16.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DotBadge(text = "4 × 2 · EN VIVO", dotColor = MaterialTheme.nothing.liveGreen)
                        Text("DIVISAS", fontFamily = MonoFontFamily, fontSize = 10.sp, color = MaterialTheme.nothing.mutedText)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.Black)
                            .border(1.dp, MaterialTheme.nothing.cardBorder, RoundedCornerShape(18.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("USD → MXN", fontFamily = MonoFontFamily, fontSize = 11.sp, color = Color(0xFF9A9AA0))
                            Text(
                                "↻",
                                fontSize = 11.sp,
                                color = MaterialTheme.nothing.keyEqualsText,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.nothing.signalRed)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text("1 USD = 20.15 MXN", fontFamily = DotMatrixFontFamily, fontSize = 19.sp, color = Color.White)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            MiniKey("‹", false, false, Modifier.width(26.dp))
                            MiniKey("MXN", false, true, Modifier.weight(1f))
                            MiniKey("EUR", false, false, Modifier.weight(1f))
                            MiniKey("GBP", false, false, Modifier.weight(1f))
                            MiniKey("›", false, false, Modifier.width(26.dp))
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Carrusel de Divisas", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text("Muestra tus 3 divisas favoritas rotando automáticamente en el intervalo que elijas en Ajustes (4s–60s).", fontSize = 12.sp, color = MaterialTheme.nothing.mutedText)
                    }

                    PinWidgetButton(
                        label = "AÑADIR DIVISAS",
                        accent = false,
                        testTag = "pin_currency_widget_button"
                    ) {
                        requestPinWidget(
                            context = context,
                            providerClass = CurrencyWidgetProvider::class.java,
                            label = "Divisas en Vivo",
                            onNotify = onNotify
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PinWidgetButton(
    label: String,
    accent: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (accent) MaterialTheme.nothing.signalRed else MaterialTheme.colorScheme.onSurface,
            contentColor = if (accent) MaterialTheme.nothing.keyEqualsText else MaterialTheme.colorScheme.background
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag(testTag)
    ) {
        Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(
            text = "  $label",
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun MiniKey(label: String, isLight: Boolean, isRed: Boolean, modifier: Modifier = Modifier) {
    val bg = when {
        isRed -> MaterialTheme.nothing.signalRed
        isLight -> Color(0xFFEDEDEA)
        else -> Color(0xFF1F1F22)
    }
    val fg = when {
        isRed -> MaterialTheme.nothing.keyEqualsText
        isLight -> Color.Black
        else -> Color.White
    }
    Box(
        modifier = modifier
            .height(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = fg)
    }
}

private fun requestPinWidget(
    context: Context,
    providerClass: Class<*>,
    label: String,
    onNotify: (String) -> Unit
) {
    val provider = ComponentName(context, providerClass)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = AppWidgetManager.getInstance(context)
        if (manager.isRequestPinAppWidgetSupported) {
            val callbackIntent = Intent(context, providerClass)
            val successCallback = PendingIntent.getBroadcast(
                context,
                providerClass.name.hashCode(),
                callbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val ok = manager.requestPinAppWidget(provider, null, successCallback)
            if (ok) {
                onNotify("Confirma \"$label\" en la pantalla de inicio")
                return
            }
        }
    }
    onNotify("Mantén pulsada tu pantalla de inicio → Widgets → DotCalc")
}
