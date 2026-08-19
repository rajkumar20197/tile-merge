package com.rajthota.tilemerge

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Background = Color(0xFFFAF8EF)
val BoardFrame = Color(0xFFBBADA0)
val EmptyCell = Color(0xFFCDC1B4)
val DarkText = Color(0xFF776E65)
val LightText = Color(0xFFF9F6F2)
val Accent = Color(0xFF8F7A66)

/** Classic merge-puzzle tile palette, keyed by tile value. */
private val tileColors = mapOf(
    2 to Color(0xFFEEE4DA),
    4 to Color(0xFFEDE0C8),
    8 to Color(0xFFF2B179),
    16 to Color(0xFFF59563),
    32 to Color(0xFFF67C5F),
    64 to Color(0xFFF65E3B),
    128 to Color(0xFFEDCF72),
    256 to Color(0xFFEDCC61),
    512 to Color(0xFFEDC850),
    1024 to Color(0xFFEDC53F),
    2048 to Color(0xFFEDC22E),
)

fun tileColor(value: Int): Color = tileColors[value] ?: Color(0xFF3C3A32)

fun tileTextColor(value: Int): Color = if (value <= 4) DarkText else LightText

@Composable
fun TileMergeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Accent,
            background = Background,
            surface = Background,
            onPrimary = LightText,
            onBackground = DarkText,
            onSurface = DarkText,
        ),
        content = content,
    )
}
