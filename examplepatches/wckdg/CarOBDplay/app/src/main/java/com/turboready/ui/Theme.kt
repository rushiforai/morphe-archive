package com.turboready.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object TR {
    /** Accent follows the badge theme ("cold" colour) – red by default. */
    val accent = mutableStateOf(Color(0xFFE1251B))
    val Red: Color get() = accent.value
    val Black = Color(0xFF07070A)
    val Card = Color(0xFF111114)
    val CardHi = Color(0xFF17171B)
    val Line = Color(0xFF26262D)
    val RedDeep = Color(0xFFA3120B)
    val White = Color(0xFFFFFFFF)
    val Text2 = Color(0xFF9A9AA3)
    val Text3 = Color(0xFF6B6B74)
    val Ice = Color(0xFF8FD8FF)
    val Ok = Color(0xFFEDEDED)
}

@Composable
private fun scheme() = darkColorScheme(
    primary = TR.Red,
    onPrimary = TR.White,
    primaryContainer = TR.RedDeep,
    onPrimaryContainer = TR.White,
    secondary = TR.White,
    onSecondary = TR.Black,
    background = TR.Black,
    onBackground = TR.White,
    surface = TR.Black,
    onSurface = TR.White,
    surfaceVariant = TR.Card,
    onSurfaceVariant = TR.Text2,
    outline = TR.Line,
    outlineVariant = TR.Line,
    error = Color(0xFFFF6B60),
    surfaceContainerHigh = TR.CardHi,
    surfaceContainerHighest = TR.CardHi,
)

private val base = Typography()
private val typography = Typography(
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Light, letterSpacing = 6.sp, fontSize = 22.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 2.4.sp),
    bodyLarge = base.bodyLarge.copy(fontSize = 15.sp),
    bodyMedium = base.bodyMedium.copy(fontSize = 14.sp),
    bodySmall = base.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = base.labelLarge.copy(letterSpacing = 1.2.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun TurboTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme(), typography = typography, content = content)
}
