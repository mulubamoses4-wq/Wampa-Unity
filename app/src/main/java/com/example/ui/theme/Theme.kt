package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = WampaTealPrimary,
    onPrimary = Color.White,
    primaryContainer = WampaMintTint,
    onPrimaryContainer = WampaDeepEmerald,
    secondary = WampaGold,
    onSecondary = Color.White,
    secondaryContainer = WampaGoldSoft,
    onSecondaryContainer = WampaGoldDark,
    tertiary = WampaBrightMint,
    onTertiary = Color(0xFF062C17),
    background = WampaCanvasLight,
    onBackground = WampaInkLight,
    surface = WampaCardLight,
    onSurface = WampaInkLight,
    surfaceVariant = Color(0xFFE8EEEC),
    onSurfaceVariant = WampaMutedLight,
    outline = WampaDividerLight,
    outlineVariant = Color(0xFFD0DBD8),
    error = WampaDanger,
    onError = Color.White,
    errorContainer = WampaDangerSoft,
    onErrorContainer = WampaDanger
)

private val DarkColors = darkColorScheme(
    primary = WampaBrightMint,
    onPrimary = Color(0xFF052B16),
    primaryContainer = WampaMintTintDark,
    onPrimaryContainer = Color(0xFFB3F0D2),
    secondary = WampaGold,
    onSecondary = Color(0xFF2B1C00),
    secondaryContainer = Color(0xFF3E2D0A),
    onSecondaryContainer = WampaGoldSoft,
    tertiary = WampaTealPrimary,
    onTertiary = Color.White,
    background = WampaCanvasDark,
    onBackground = WampaInkDark,
    surface = WampaCardDark,
    onSurface = WampaInkDark,
    surfaceVariant = Color(0xFF222E35),
    onSurfaceVariant = WampaMutedDark,
    outline = WampaDividerDark,
    outlineVariant = Color(0xFF2E3D46),
    error = Color(0xFFEF5350),
    onError = Color.Black
)

val WampaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun WampaUnityTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = scheme,
        typography = WampaTypography,
        shapes = WampaShapes,
        content = content
    )
}
