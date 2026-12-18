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

/**
 * Obsidian Glass and Bento: OLED-black canvas, translucent "glass" surfaces
 * (white washes over black), crisp hairline borders and one cool mint accent.
 */
object Obsidian {
    val Canvas = Color(0xFF08090B)
    val Glass = Color(0x0FFFFFFF)        // ~6% white wash
    val GlassStrong = Color(0x1AFFFFFF)  // ~10% white wash
    val Hairline = Color(0x1FFFFFFF)     // ~12% white hairline
    val Accent = Color(0xFF7CF2CF)
    val OnAccent = Color(0xFF00281E)
    val TextPrimary = Color(0xFFF2F4F3)
    val TextSecondary = Color(0xFF8C938F)
    val Sheet = Color(0xFF14171A)
}

private val ObsidianColors = darkColorScheme(
    primary = Obsidian.Accent,
    onPrimary = Obsidian.OnAccent,
    primaryContainer = Color(0xFF173B31),
    onPrimaryContainer = Obsidian.Accent,
    secondaryContainer = Color(0xFF173B31),
    onSecondaryContainer = Obsidian.Accent,
    background = Obsidian.Canvas,
    onBackground = Obsidian.TextPrimary,
    surface = Obsidian.Canvas,
    onSurface = Obsidian.TextPrimary,
    surfaceVariant = Obsidian.Glass,
    onSurfaceVariant = Obsidian.TextSecondary,
    surfaceContainer = Obsidian.Glass,
    surfaceContainerLow = Obsidian.Sheet,
    surfaceContainerHigh = Color(0xFF1B1F23),
    surfaceContainerHighest = Color(0xFF22262B),
    outline = Color(0xFF5B625E),
    outlineVariant = Obsidian.Hairline,
    error = Color(0xFFFF7A7A),
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.6.sp),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
)

@Composable
fun DayglowTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ObsidianColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
