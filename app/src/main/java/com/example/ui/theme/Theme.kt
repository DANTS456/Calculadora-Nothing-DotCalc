package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode(val labelEs: String) {
    LIGHT("Claro"),
    DARK("Oscuro"),
    SYSTEM("Sistema")
}

@Immutable
data class NothingExtras(
    val isDark: Boolean,
    val cardSurface: Color,
    val cardBorder: Color,
    val cardBorderStrong: Color,
    val keyNumber: Color,
    val keyNumberText: Color,
    val keyFunction: Color,
    val keyFunctionText: Color,
    val keyOperator: Color,
    val keyOperatorText: Color,
    val keyEquals: Color,
    val keyEqualsText: Color,
    val dotGrid: Color,
    val mutedText: Color,
    val signalRed: Color,
    val signalRedSoft: Color,
    val liveGreen: Color,
    val amber: Color,
    val blue: Color
)

private val DarkNothingExtras = NothingExtras(
    isDark = true,
    cardSurface = NtDarkSurface,
    cardBorder = NtDarkBorder,
    cardBorderStrong = NtDarkBorderStrong,
    keyNumber = NtDarkKeyNumber,
    keyNumberText = NtDarkOnSurface,
    keyFunction = NtDarkKeyFunction,
    keyFunctionText = NtDarkOnSurface,
    keyOperator = NtDarkKeyOperator,
    keyOperatorText = NtDarkKeyOperatorText,
    keyEquals = NothingRed,
    keyEqualsText = Color.White,
    dotGrid = NtDarkDotPattern,
    mutedText = NtDarkOnMuted,
    signalRed = NothingRed,
    signalRedSoft = NothingRedSoft,
    liveGreen = NtLiveGreen,
    amber = NtAmber,
    blue = NtBlue
)

private val LightNothingExtras = NothingExtras(
    isDark = false,
    cardSurface = NtLightSurface,
    cardBorder = NtLightBorder,
    cardBorderStrong = NtLightBorderStrong,
    keyNumber = NtLightKeyNumber,
    keyNumberText = NtLightOnSurface,
    keyFunction = NtLightKeyFunction,
    keyFunctionText = NtLightOnSurface,
    keyOperator = NtLightKeyOperator,
    keyOperatorText = NtLightKeyOperatorText,
    keyEquals = NothingRed,
    keyEqualsText = Color.White,
    dotGrid = NtLightDotPattern,
    mutedText = NtLightOnMuted,
    signalRed = NothingRed,
    signalRedSoft = NothingRedSoft,
    liveGreen = NtLiveGreen,
    amber = NtAmber,
    blue = NtBlue
)

private fun contrastingForeground(background: Color, preferred: Color): Color {
    val bgLum = background.luminance()
    val prefLum = preferred.luminance()
    val ratio = (maxOf(bgLum, prefLum) + 0.05f) / (minOf(bgLum, prefLum) + 0.05f)
    return if (ratio >= 4.2f) {
        preferred
    } else if (bgLum > 0.45f) {
        Color(0xFF0D0D0F)
    } else {
        Color.White
    }
}

private fun systemNothingExtras(scheme: ColorScheme, isDark: Boolean): NothingExtras {
    val eqBg = scheme.primary
    val eqFg = contrastingForeground(eqBg, scheme.onPrimary)
    val opBg = scheme.onSurface
    val opFg = contrastingForeground(opBg, scheme.surface)
    return NothingExtras(
        isDark = isDark,
        cardSurface = if (isDark) scheme.surfaceContainerLow else scheme.surfaceContainerLowest,
        cardBorder = scheme.outlineVariant,
        cardBorderStrong = scheme.outline.copy(alpha = 0.72f),
        keyNumber = if (isDark) scheme.surfaceContainerHigh else scheme.surfaceContainerLowest,
        keyNumberText = scheme.onSurface,
        keyFunction = if (isDark) scheme.surfaceContainerHighest else scheme.surfaceContainerHigh,
        keyFunctionText = scheme.onSurface,
        keyOperator = opBg,
        keyOperatorText = opFg,
        keyEquals = eqBg,
        keyEqualsText = eqFg,
        dotGrid = scheme.outlineVariant.copy(alpha = if (isDark) 0.45f else 0.55f),
        mutedText = scheme.onSurfaceVariant,
        signalRed = eqBg,
        signalRedSoft = scheme.primaryContainer,
        liveGreen = NtLiveGreen,
        amber = NtAmber,
        blue = NtBlue
    )
}

val LocalNothingExtras = staticCompositionLocalOf { DarkNothingExtras }

val MaterialTheme.nothing: NothingExtras
    @Composable
    @ReadOnlyComposable
    get() = LocalNothingExtras.current

private val DarkColorScheme = darkColorScheme(
    primary = NothingRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3E0A0E),
    onPrimaryContainer = Color(0xFFFFDADA),
    secondary = NtDarkOnSurface,
    onSecondary = NtDarkBackground,
    secondaryContainer = NtDarkKeyFunction,
    onSecondaryContainer = NtDarkOnSurface,
    tertiary = NtDarkOnMuted,
    onTertiary = NtDarkBackground,
    background = NtDarkBackground,
    onBackground = NtDarkOnSurface,
    surface = NtDarkSurface,
    onSurface = NtDarkOnSurface,
    surfaceVariant = NtDarkSurfaceVariant,
    onSurfaceVariant = NtDarkOnMuted,
    outline = NtDarkBorder,
    outlineVariant = NtDarkBorder.copy(alpha = 0.6f)
)

private val LightColorScheme = lightColorScheme(
    primary = NothingRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5E6),
    onPrimaryContainer = Color(0xFF6B090E),
    secondary = NtLightOnSurface,
    onSecondary = NtLightSurface,
    secondaryContainer = NtLightKeyFunction,
    onSecondaryContainer = NtLightOnSurface,
    tertiary = NtLightOnMuted,
    onTertiary = NtLightSurface,
    background = NtLightBackground,
    onBackground = NtLightOnSurface,
    surface = NtLightSurface,
    onSurface = NtLightOnSurface,
    surfaceVariant = NtLightSurfaceVariant,
    onSurfaceVariant = NtLightOnMuted,
    outline = NtLightBorder,
    outlineVariant = NtLightBorder.copy(alpha = 0.7f)
)

private val DotCalcShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun DotCalcTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }

    val context = LocalContext.current
    val useSystemStyle = themeMode == ThemeMode.SYSTEM && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val colorScheme = when {
        useSystemStyle && useDark -> dynamicDarkColorScheme(context)
        useSystemStyle -> dynamicLightColorScheme(context)
        useDark -> DarkColorScheme
        else -> LightColorScheme
    }

    val extras = when {
        useSystemStyle -> systemNothingExtras(colorScheme, useDark)
        useDark -> DarkNothingExtras
        else -> LightNothingExtras
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !useDark
                controller.isAppearanceLightNavigationBars = !useDark
            }
        }
    }

    CompositionLocalProvider(LocalNothingExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = DotCalcShapes,
            content = content
        )
    }
}
