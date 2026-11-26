package com.widgetcounter.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.widgetcounter.app.data.Paper

private val Light = lightColorScheme(
    primary = Paper.inkDay,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6E4DF),
    onPrimaryContainer = Paper.inkDay,
    secondary = Paper.softInkDay,
    onSecondary = Color.White,
    background = Color(0xFFF4F3F0),
    onBackground = Paper.inkDay,
    surface = Color(0xFFF4F3F0),
    onSurface = Paper.inkDay,
    surfaceVariant = Color(0xFFE9E7E2),
    onSurfaceVariant = Paper.softInkDay,
    surfaceContainerLowest = Paper.day,
    surfaceContainerLow = Color(0xFFFAF9F7),
    surfaceContainer = Paper.day,
    surfaceContainerHigh = Paper.day,
    surfaceContainerHighest = Color(0xFFEDEBE6),
    outline = Color(0xFF8E909A),
    outlineVariant = Paper.ruleDay,
    error = Color(0xFFB3261E),
)

private val Dark = darkColorScheme(
    primary = Paper.inkNight,
    onPrimary = Paper.night,
    primaryContainer = Color(0xFF34363E),
    onPrimaryContainer = Paper.inkNight,
    secondary = Paper.softInkNight,
    onSecondary = Paper.night,
    background = Color(0xFF141518),
    onBackground = Paper.inkNight,
    surface = Color(0xFF141518),
    onSurface = Paper.inkNight,
    surfaceVariant = Color(0xFF2A2C32),
    onSurfaceVariant = Paper.softInkNight,
    surfaceContainerLowest = Color(0xFF101114),
    surfaceContainerLow = Color(0xFF1A1B20),
    surfaceContainer = Paper.night,
    surfaceContainerHigh = Color(0xFF25262C),
    surfaceContainerHighest = Color(0xFF2C2E35),
    outline = Color(0xFF8A8C94),
    outlineVariant = Paper.ruleNight,
    error = Color(0xFFF2B8B5),
)

private val Base = Typography()
private val Type = Base.copy(
    headlineLarge = Base.headlineLarge.copy(fontWeight = FontWeight.Bold),
    headlineMedium = Base.headlineMedium.copy(fontWeight = FontWeight.Bold),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.Bold),
)

private val ChipShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun WidgetCounterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        typography = Type,
        shapes = ChipShapes,
        content = content,
    )
}
