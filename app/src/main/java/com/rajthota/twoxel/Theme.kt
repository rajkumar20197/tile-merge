package com.rajthota.twoxel

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

val Background = Color(0xFF0F1420)
val BoardFrame = Color(0xFF212B3C)
val EmptyCell = Color(0xFF1A2333)
val PrimaryText = Color(0xFFF2F5FA)
val MutedText = Color(0xFF8A97AD)
val Accent = Color(0xFF3DDC97)
val InkOnLight = Color(0xFF0E1219)

/**
 * Tile ramp: slate blue at the low end, climbing through cyan and teal into
 * violet and coral so the rare high tiles are the brightest things on screen.
 *
 * The lowest tile is kept clearly lighter than [EmptyCell] so a 2 never reads
 * as an empty square.
 */
private val tileColors = mapOf(
    2 to Color(0xFF3C5170),
    4 to Color(0xFF4C6A94),
    8 to Color(0xFF2E86B0),
    16 to Color(0xFF23A6C4),
    32 to Color(0xFF1FBFA9),
    64 to Color(0xFF3DDC97),
    128 to Color(0xFF8B7BF5),
    256 to Color(0xFFA45FE8),
    512 to Color(0xFFC94FE0),
    1024 to Color(0xFFEC4899),
    2048 to Color(0xFFFF7043),
)

fun tileColor(value: Int): Color = tileColors[value] ?: Color(0xFFFFD166)

/**
 * Picks ink by measured contrast rather than a hand-kept list, so adding a tile
 * colour above can never leave unreadable text behind.
 */
fun tileTextColor(value: Int): Color =
    if (tileColor(value).luminance() > 0.4f) InkOnLight else PrimaryText

@Composable
fun TwoxelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            background = Background,
            surface = Background,
            onPrimary = InkOnLight,
            onBackground = PrimaryText,
            onSurface = PrimaryText,
        ),
        content = content,
    )
}
