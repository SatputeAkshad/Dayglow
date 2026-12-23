package com.daytoday.dayglow.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Horizon: neutral graphite, one sun-amber accent, and blue that only ever means water. */
object Horizon {
    val Canvas = Color(0xFF111214)
    val Raised = Color(0xFF1A1B1E)
    val Line = Color(0xFF2A2B2E)
    val Text = Color(0xFFEDEDEA)
    val Muted = Color(0xFF9A9A96)
    val Sun = Color(0xFFF5B54A)
    val Water = Color(0xFF6FB7E8)
    val Deep = Color(0xFF1E3A52)
    val OnDeep = Color(0xFFB9D9EF)
}

private val Colors = darkColorScheme(
    primary = Horizon.Sun,
    onPrimary = Color(0xFF2A1B00),
    primaryContainer = Horizon.Sun,
    onPrimaryContainer = Color(0xFF2A1B00),
    secondaryContainer = Horizon.Line,
    onSecondaryContainer = Horizon.Text,
    background = Horizon.Canvas,
    onBackground = Horizon.Text,
    surface = Horizon.Canvas,
    onSurface = Horizon.Text,
    surfaceVariant = Horizon.Raised,
    onSurfaceVariant = Horizon.Muted,
    surfaceContainer = Horizon.Raised,
    surfaceContainerLow = Horizon.Raised,
    surfaceContainerHigh = Horizon.Raised,
    surfaceContainerHighest = Horizon.Line,
    outline = Color(0xFF6A6B6E),
    outlineVariant = Horizon.Line,
    error = Color(0xFFFF8A80),
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Medium),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun DayglowTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = AppTypography, shapes = AppShapes, content = content)
}
