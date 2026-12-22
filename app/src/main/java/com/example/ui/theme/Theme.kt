package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ZalQuantityColors(
    val power: Color,
    val powerContainer: Color,
    val voltage: Color,
    val voltageContainer: Color,
    val current: Color,
    val currentContainer: Color,
    val resistance: Color,
    val resistanceContainer: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val cardBorder: Color,
    val subtleSurface: Color,
    val keySurface: Color,
    val keyOperatorSurface: Color,
    val pluginBg: Color,
    val pluginContent: Color,
    val isDark: Boolean,
)

private val DarkQuantityColors = ZalQuantityColors(
    power = PowerAmber,
    powerContainer = PowerAmberContainerDark,
    voltage = VoltageCyan,
    voltageContainer = VoltageCyanContainerDark,
    current = CurrentCoral,
    currentContainer = CurrentCoralContainerDark,
    resistance = ResistanceEmerald,
    resistanceContainer = ResistanceEmeraldContainerDark,
    success = ResistanceEmerald,
    warning = WarningOrange,
    danger = ErrorCrimson,
    cardBorder = SlateBorder,
    subtleSurface = SlateDeep,
    keySurface = SlateElevated,
    keyOperatorSurface = VoltageCyanContainerDark,
    pluginBg = PowerAmber,
    pluginContent = SlateVoid,
    isDark = true,
)

private val LightQuantityColors = ZalQuantityColors(
    power = PowerAmberDark,
    powerContainer = PowerAmberContainerLight,
    voltage = VoltageCyanDark,
    voltageContainer = VoltageCyanContainerLight,
    current = CurrentCoralDark,
    currentContainer = CurrentCoralContainerLight,
    resistance = ResistanceEmeraldDark,
    resistanceContainer = ResistanceEmeraldContainerLight,
    success = ResistanceEmeraldDark,
    warning = Color(0xFFEA580C),
    danger = Color(0xFFDC2626),
    cardBorder = BlueprintBorder,
    subtleSurface = BlueprintPanel,
    keySurface = BlueprintSurface,
    keyOperatorSurface = VoltageCyanContainerLight,
    pluginBg = PowerAmberDark,
    pluginContent = Color.White,
    isDark = false,
)

val LocalZalColors = staticCompositionLocalOf { DarkQuantityColors }

object ZalTheme {
    val colors: ZalQuantityColors
        @Composable
        @ReadOnlyComposable
        get() = LocalZalColors.current
}

private val ZalDarkColorScheme = darkColorScheme(
    primary = PowerAmber,
    onPrimary = SlateVoid,
    primaryContainer = PowerAmberContainerDark,
    onPrimaryContainer = Color(0xFFFDE68A),
    secondary = VoltageCyan,
    onSecondary = SlateVoid,
    secondaryContainer = VoltageCyanContainerDark,
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = ResistanceEmerald,
    onTertiary = SlateVoid,
    tertiaryContainer = ResistanceEmeraldContainerDark,
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = SlateVoid,
    onBackground = SlateTextPrimary,
    surface = SlateDeep,
    onSurface = SlateTextPrimary,
    surfaceVariant = SlatePanel,
    onSurfaceVariant = SlateTextSecondary,
    outline = SlateBorder,
    outlineVariant = Color(0xFF1E293B),
    error = ErrorCrimson,
    onError = Color.White,
    surfaceContainerLowest = SlateVoid,
    surfaceContainerLow = SlateDeep,
    surfaceContainer = SlatePanel,
    surfaceContainerHigh = SlateElevated,
    surfaceContainerHighest = Color(0xFF253554),
)

private val ZalLightColorScheme = lightColorScheme(
    primary = PowerAmberDark,
    onPrimary = Color.White,
    primaryContainer = PowerAmberContainerLight,
    onPrimaryContainer = Color(0xFF78350F),
    secondary = VoltageCyanDark,
    onSecondary = Color.White,
    secondaryContainer = VoltageCyanContainerLight,
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = ResistanceEmeraldDark,
    onTertiary = Color.White,
    tertiaryContainer = ResistanceEmeraldContainerLight,
    onTertiaryContainer = Color(0xFF064E3B),
    background = BlueprintBg,
    onBackground = BlueprintTextPrimary,
    surface = BlueprintSurface,
    onSurface = BlueprintTextPrimary,
    surfaceVariant = BlueprintPanel,
    onSurfaceVariant = BlueprintTextSecondary,
    outline = BlueprintBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = BlueprintPanel,
    surfaceContainerHigh = Color(0xFFE2E8F0),
    surfaceContainerHighest = Color(0xFFCBD5E1),
)

val ZalShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ZalCalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) ZalDarkColorScheme else ZalLightColorScheme
    val quantityColors = if (darkTheme) DarkQuantityColors else LightQuantityColors

    CompositionLocalProvider(LocalZalColors provides quantityColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ZalTypography,
            shapes = ZalShapes,
            content = content,
        )
    }
}
