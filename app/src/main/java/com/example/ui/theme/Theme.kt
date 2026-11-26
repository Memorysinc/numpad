package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.KeyboardThemeMode

@Immutable
data class NumPadExtendedColors(
    val keypadBackground: Color,
    val keyFill: Color,
    val keyPressedFill: Color,
    val keyDigitInk: Color,
    val keySubLabelInk: Color,
    val keyShadow: Color,
    val keyBorder: Color,
    val handlePill: Color,
    val midpointGuide: Color,
    val zoneSuccessBg: Color,
    val zoneSuccessFg: Color,
    val zoneOverHalfBg: Color,
    val zoneOverHalfFg: Color,
)

private val LightExtendedColors = NumPadExtendedColors(
    keypadBackground = Color(0xFFFAFAFC),
    keyFill = PureWhiteSurface,
    keyPressedFill = KeyPressedLight,
    keyDigitInk = InkPrimary,
    keySubLabelInk = Color(0xFF1F242D),
    keyShadow = KeyShadowLight,
    keyBorder = Color(0xFFF0F2F7),
    handlePill = Color(0xFFCBD5E1),
    midpointGuide = CobaltPrimary,
    zoneSuccessBg = EmeraldContainer,
    zoneSuccessFg = Color(0xFF047857),
    zoneOverHalfBg = AmberContainer,
    zoneOverHalfFg = Color(0xFFB45309),
)

private val DarkExtendedColors = NumPadExtendedColors(
    keypadBackground = Color(0xFF11161F),
    keyFill = KeySurfaceDark,
    keyPressedFill = KeyPressedDark,
    keyDigitInk = DarkInkPrimary,
    keySubLabelInk = DarkInkSecondary,
    keyShadow = KeyShadowDark,
    keyBorder = Color(0xFF283344),
    handlePill = Color(0xFF475569),
    midpointGuide = CobaltDarkPrimary,
    zoneSuccessBg = EmeraldDarkContainer,
    zoneSuccessFg = EmeraldDarkActive,
    zoneOverHalfBg = AmberDarkContainer,
    zoneOverHalfFg = AmberDarkMore,
)

val LocalNumPadColors = staticCompositionLocalOf { LightExtendedColors }

private val NumPadDarkColorScheme = darkColorScheme(
    primary = CobaltDarkPrimary,
    onPrimary = Color(0xFF0A192F),
    primaryContainer = CobaltDarkContainer,
    onPrimaryContainer = OnCobaltDarkContainer,
    secondary = DarkInkSecondary,
    onSecondary = ObsidianCanvas,
    background = ObsidianCanvas,
    onBackground = DarkInkPrimary,
    surface = ObsidianSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkBorder,
    outlineVariant = Color(0xFF1E293B),
)

private val NumPadLightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = InkSecondary,
    onSecondary = Color.White,
    background = PorcelainCanvas,
    onBackground = InkPrimary,
    surface = PureWhiteSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftElevatedSurface,
    onSurfaceVariant = InkSecondary,
    outline = LightBorder,
    outlineVariant = Color(0xFFEAEFF6),
)

@Composable
fun NumPadTheme(
    themeMode: KeyboardThemeMode = KeyboardThemeMode.LIGHT,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        KeyboardThemeMode.LIGHT -> false
        KeyboardThemeMode.DARK -> true
        KeyboardThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) NumPadDarkColorScheme else NumPadLightColorScheme
    val extendedColors = if (useDark) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalNumPadColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content,
        )
    }
}
